"""实验 12～14。一个输入对应一个动作 token，可以直接计算完整策略分布和 KL。"""
import copy
import json
import time
from pathlib import Path

import torch
from torch import nn
from torch.nn import functional as F

from evaluation.metrics import evaluate

ACTIONS = ["询问时间", "查询空位", "推荐房间", "建议改期"]
# 同一问题有不同业务状态。每列是一个场景，最后两行只用于评测。
SCENARIOS = [
    ("想预订会议室，时间未定", "周一开会，尚未查空位", "周一有空位", "周一会议室已满"),
    ("想开会但没定几点", "周二下午，空位待查", "周二下午有空房", "周二下午满员"),
    ("不确定开会时间", "周三十点，还没查空位", "周三十点有空位", "周三十点全部订满"),
    ("订一间房，时间还没给", "今天两点，等待查询", "今天两点有空房", "今天两点无空房，已满"),
    ("开会时间尚未确定", "明天上午，尚未查询", "明天上午房间空闲", "明天上午房间订满了"),
    ("预订房间，开会时间待定", "周四下午，还没有查询", "周四下午有空房", "周四下午已满"),
    ("明天开会，没定具体时间", "周五十点，空位还没查", "周五十点有空位", "周五十点会议室订满了"),
]


def examples():
    train, test = [[(text, action) for scenario in group for action, text in enumerate(scenario)]
                   for group in (SCENARIOS[:-2], SCENARIOS[-2:])]
    vocab = sorted(set("".join(text for text, _ in train)))

    def vectorize(rows):
        # 字袋基线，词表只从训练集提取。未知字在测试时不增加维度。
        x = torch.tensor([[text.count(char) for char in vocab] for text, _ in rows], dtype=torch.float32)
        return F.normalize(x), torch.tensor([action for _, action in rows])
    return vocab, vectorize(train), vectorize(test), test


def policy(size, width):
    return nn.Sequential(nn.Linear(size, width), nn.Tanh(), nn.Linear(width, len(ACTIONS)))


def update(optimizer, loss):
    if not torch.isfinite(loss):
        raise ArithmeticError("训练损失出现非有限值")
    optimizer.zero_grad(set_to_none=True)
    loss.backward()
    optimizer.step()


def preference_loss(method, logp, reference, chosen, rejected, beta=.5):
    """DPO 算相对参考策略的优势。ORPO 比较赔率。KTO 可拆成好坏两个批次。"""
    row = torch.arange(len(chosen))
    pos, neg = logp[row, chosen], logp[row, rejected]
    if method == "orpo":
        def log_odds(log_prob):
            return log_prob - torch.log(-torch.expm1(log_prob.clamp_max(-1e-7)))
        return -pos.mean() - beta * F.logsigmoid(log_odds(pos) - log_odds(neg)).mean()
    if method == "simpo":
        # 动作长度均为 1，平均对数概率等于该动作本身的对数概率。
        return -F.logsigmoid(beta * (pos - neg) - .3).mean()
    ratio = logp - reference
    plus, minus = ratio[row, chosen], ratio[row, rejected]
    if method == "dpo":
        return -F.logsigmoid(beta * (plus - minus)).mean()
    if method == "kto":
        # 这里只有四个动作，使用精确 KL 代替采样估计，参照点不参与求导。
        kl = (logp.exp() * ratio).sum(-1).mean().detach()
        return .5 * (torch.sigmoid(beta * (kl - plus)).mean() +
                     torch.sigmoid(beta * (minus - kl)).mean())
    raise ValueError(method)


def reinforce(net, x, gold, method):
    """一次决策即终止。PPO 的回报等于即时奖励，GRPO 使用同题八次采样。"""
    value = nn.Linear(x.shape[1], 1) if method == "ppo" else None
    params = list(net.parameters()) + ([] if value is None else list(value.parameters()))
    optimizer = torch.optim.Adam(params, lr=.025)
    rewards = []
    for _ in range(40):
        with torch.no_grad():
            old = net(x).log_softmax(-1)
            sampled = torch.multinomial(old.exp(), num_samples=8, replacement=True)
            old_log = old.gather(1, sampled)
            reward = (sampled == gold[:, None]).float() * 2 - 1
            rewards.append(reward.mean().item())
            if value is not None:
                advantage = reward - value(x)
            else:
                advantage = (reward - reward.mean(1, keepdim=True)) / (
                    reward.std(1, keepdim=True, unbiased=False) + 1e-6)
        for _ in range(3):
            logp = net(x).log_softmax(-1)
            ratio = (logp.gather(1, sampled) - old_log).exp()
            loss = -torch.minimum(ratio * advantage, ratio.clamp(.8, 1.2) * advantage).mean()
            if value is not None:
                loss = loss + .5 * F.mse_loss(value(x).expand_as(reward), reward)
            update(optimizer, loss)
    return {"first_reward": rewards[0], "last_reward": rewards[-1], "samples": len(x) * 8 * len(rewards)}


def run(number: int, output: Path):
    torch.manual_seed(23)
    vocab, (x, gold), (held, _), cases = examples()
    base = policy(len(vocab), 12)
    report = {}

    def save(name, net, initial, extra):
        folder = output / name
        folder.mkdir()
        weights = folder / "policy.pt"
        torch.save({"state": net.state_dict(), "vocab": vocab, "actions": ACTIONS,
                    "width": net[0].out_features}, weights)
        checkpoint = torch.load(weights, map_location="cpu", weights_only=True)
        restored = policy(len(vocab), checkpoint["width"])
        restored.load_state_dict(checkpoint["state"])
        with torch.no_grad():
            before = initial(held).argmax(-1)
            start = time.perf_counter()
            logits = restored(held)
            duration = time.perf_counter() - start
            torch.testing.assert_close(net(held), logits)
            after = logits.argmax(-1)
            delta = sum((a - b).abs().sum().item() for a, b in zip(net.parameters(), initial.parameters()))
        path = folder / "predictions.jsonl"
        with path.open("x", encoding="utf-8") as out:
            for (text, y), a, b in zip(cases, before.tolist(), after.tolist(), strict=True):
                row = {"text": text, "gold": ACTIONS[y], "before": ACTIONS[a], "after": ACTIONS[b]}
                print(json.dumps(row, ensure_ascii=False), file=out)
        report[name] = {**evaluate(path), **extra, "weight_delta": delta,
                        "params": sum(p.numel() for p in net.parameters()), "batch_ms": duration * 1000}

    if number == 12:
        teacher = policy(len(vocab), 64)
        fresh = copy.deepcopy(teacher)
        temperature = 2.
        for name, net, initial in (("teacher", teacher, fresh), ("student", copy.deepcopy(base), base),
                                   ("distilled", copy.deepcopy(base), base)):
            optimizer = torch.optim.Adam(net.parameters(), lr=.02)
            for _ in range(32):
                logits = net(x)
                loss = F.cross_entropy(logits, gold)
                if name == "distilled":
                    soft = (teacher(x).detach() / temperature).softmax(-1)
                    kl = F.kl_div((logits / temperature).log_softmax(-1), soft, reduction="batchmean")
                    loss = .5 * loss + .5 * temperature ** 2 * kl
                update(optimizer, loss)
            save(name, net, initial, {"final_objective": loss.item()})
    elif number == 13:
        # 所有不合适的动作各组成一对，四条路线用同一个冻结参照模型和相同训练预算。
        indexes, rejected = zip(*[(i, j) for i, label in enumerate(gold.tolist())
                                  for j in range(len(ACTIONS)) if j != label])
        xx = x[list(indexes)]
        chosen = gold[list(indexes)]
        bad = torch.tensor(rejected)
        reference = base(xx).log_softmax(-1).detach()
        for name in ("dpo", "orpo", "kto", "simpo"):
            net = copy.deepcopy(base)
            optimizer = torch.optim.Adam(net.parameters(), lr=.025)
            for _ in range(40):
                loss = preference_loss(name, net(xx).log_softmax(-1), reference, chosen, bad)
                update(optimizer, loss)
            save(name, net, base, {"pairs": len(bad), "final_objective": loss.item()})
    elif number == 14:
        for name in ("ppo", "grpo"):
            torch.manual_seed(23)
            net = copy.deepcopy(base)
            save(name, net, base, reinforce(net, x, gold, name))
    else:
        raise ValueError(number)
    return report
