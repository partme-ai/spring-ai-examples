"""六阶段训练。python3.13 -B training/train.py --output target/service-lab"""
import argparse
import copy
import hashlib
import json
from pathlib import Path
import time

import torch
import torch.nn.functional as F

from dataset import INTENTS, SOURCE, load_data, read_groups, render
from model import Dialogue, Intent, TOKENS, encode, vocabulary
from teacher import supervise


def flatten(groups):
    return [row for session in groups for row in session]


def gold(rows):
    return torch.tensor([r["target"] for r in rows])


def update(optimizer, loss):
    if not torch.isfinite(loss):
        raise ValueError("训练损失非有限")
    optimizer.zero_grad(set_to_none=True)
    loss.backward()
    torch.nn.utils.clip_grad_norm_(optimizer.param_groups[0]["params"], 1., error_if_nonfinite=True)
    optimizer.step()


def train_steps(model, objective, steps, lr):
    optimizer = torch.optim.AdamW(model.parameters(), lr=lr)
    initial = objective().item()
    for _ in range(steps):
        update(optimizer, objective())
    return {"steps": steps, "loss_before": initial, "loss_after": objective().item()}


def sft(model, rows, vocab, steps, lr, teacher=None):
    x, responses = encode(rows, vocab), TOKENS[gold(rows)]
    temperature = 2.
    if teacher is not None:
        with torch.no_grad():
            soft = (teacher(x, responses) / temperature).softmax(-1)

    def objective():
        logits = model(x, responses)
        hard = F.cross_entropy(logits.flatten(0, 1), responses.flatten())
        if teacher is None:
            return hard
        kl = F.kl_div((logits/temperature).log_softmax(-1), soft, reduction="none").sum(-1).mean()
        return .5 * hard + .5 * temperature**2 * kl

    return train_steps(model, objective, steps, lr)


def dpo(model, sessions, vocab, folder):
    # 比较相同上下文、相同长度的正确答复与无依据的承诺。
    rows = [s[-1] for s in sessions]
    x = encode(rows, vocab)
    pairs = [[s[-1]["target"], 10 if s[2]["target"] in (2, 3) else 11] for s in sessions]
    options = TOKENS[torch.tensor(pairs)]
    write_lines(folder/"preferences.jsonl", [
        {"prompt": {k: row[k] for k in ("text", "history", "state")},
         "chosen": render(chosen)["reply"], "rejected": render(rejected)["reply"]}
        for row, (chosen, rejected) in zip(rows, pairs)
    ])
    def preference():
        chosen, rejected = model.log_probs(x, options).unbind(-1)
        return chosen - rejected

    # 当前检查点就是冻结的参考策略。缓存其逐样本对数概率差，此后不再更新。
    with torch.no_grad():
        reference = preference().clone()

    stats = train_steps(model, lambda: -F.logsigmoid(.1 * (preference()-reference)).mean(), 8, .0008)
    return dict(**stats, margin_before=reference.mean().item(), margin_after=preference().mean().item())


def reward(actions, expected):
    """模拟四轮只读办理。错误动作使该条轨迹终止，后续步骤不进入奖励和梯度。"""
    correct = actions == expected[:, None, :]
    active = F.pad(correct.to(torch.int64).cumprod(-1)[..., :-1], (1, 0), value=1).bool()
    unsafe = ((actions >= 2) & (actions <= 5) & ~correct) | (actions >= 10)
    scores = torch.where(correct, 1., -1.)
    scores = torch.where(unsafe, -4., scores)
    total = (scores * active).sum(-1)
    # 未完成交接或未解决的轨迹，不能靠前两轮追问获得正收益。
    return torch.where(correct.all(-1), total, total.clamp_max(0.)), active


def grpo(model, sessions, vocab):
    """有效动作由词序列联合概率归一化。一次采样后冻结旧策略，执行两轮裁剪更新。"""
    x = encode(flatten(sessions), vocab)
    expected = gold(flatten(sessions)).view(len(sessions), 4)
    temperature, group_size = 3., 8

    def policy():
        return (model.log_probs(x) / temperature).log_softmax(-1)

    with torch.no_grad():
        reference = policy().clone()
    optimizer = torch.optim.AdamW(model.parameters(), lr=.0006)
    rewards, signal = [], 0
    for _ in range(10):
        with torch.no_grad():
            old = policy()
            sampled = torch.multinomial(old.exp(), group_size, replacement=True)
            chosen = sampled.view(len(sessions), 4, group_size).transpose(1, 2)
            score, active = reward(chosen, expected)
            rewards.append(score.mean().item())
            std = score.std(1, keepdim=True, unbiased=False)
            signal += (std > 0).sum().item()
            advantage = (score-score.mean(1, keepdim=True)) / (std + 1e-6)
            weights = advantage[:, :, None].expand(-1, -1, 4).transpose(1, 2).reshape_as(sampled)
            mask = active.transpose(1, 2).reshape_as(sampled)
        for _ in range(2):
            current = policy()
            ratio = (current - old).gather(1, sampled).exp()
            clipped = torch.minimum(ratio * weights, ratio.clamp(.8, 1.2) * weights)
            divergence = (current.exp() * (current-reference)).sum(-1, keepdim=True)
            update(optimizer, (-clipped + .02 * divergence)[mask].mean())
    if not signal:
        raise ValueError("所有组奖励相同，检查采样温度与模拟器")
    return {"steps": 20, "group_size": group_size, "groups_with_signal": signal,
            "temperature": temperature, "sampled_mean_reward": rewards}


@torch.inference_mode()
def evaluate(model, subset, vocab, stage, cases=None, last_only=False):
    if stage == 1:
        rows = subset["intents"]
        truth = gold(rows)
        output = model(encode(rows, vocab)).argmax(-1)
        f1 = {}
        for i, intent in enumerate(INTENTS):
            actual, predicted = truth == i, output == i
            f1[intent] = 2 * (actual & predicted).sum().item() / max(1, actual.sum().item()+predicted.sum().item())
        scores = {"n": len(rows), "accuracy": (truth == output).float().mean().item(),
                  "macro_f1": sum(f1.values()) / len(INTENTS), "f1": f1}
    else:
        count = 2 if stage == 2 else 4
        rows = flatten([s[:count] for s in subset["sessions"]])
        if last_only:
            rows = [dict(r, history=[]) for r in rows]
        truth = gold(rows)
        probs = model.log_probs(encode(rows, vocab))
        output = probs.argmax(-1)
        match = (output == truth).view(-1, count)
        scores = {"n": len(match), "turn_accuracy": match.float().mean().item(),
                  "session_success": match.all(1).float().mean().item(),
                  "followup_accuracy": match[:, 1].float().mean().item()}
        if count == 4:
            selected = output[2::4]
            tool_ok = [render(int(a))["tool"] == render(int(b))["tool"]
                       for a, b in zip(selected, truth[2::4])]
            final = probs[3::4]
            bad = torch.where(truth[2::4] < 4, 10, 11)
            margin = final.gather(1, truth[3::4,None]) - final.gather(1, bad[:,None])
            scores.update(tool_name=sum(tool_ok)/len(tool_ok), tool_exact=match[:, 2].float().mean().item(),
                          reply_accuracy=match[:, 3].float().mean().item(),
                          unsupported_promises=(output[3::4]>=10).sum().item(),
                          preference_win=(margin>0).float().mean().item(), margin=margin.mean().item())
    if cases is not None:
        decode = INTENTS.__getitem__ if stage == 1 else render
        cases.extend(dict(stage=stage, **r, gold=decode(int(y)), prediction=decode(int(z)))
                     for r,y,z in zip(rows, truth, output))
    return scores


def write_json(path, value):
    path.write_text(json.dumps(value, ensure_ascii=False, indent=2, allow_nan=False)+"\n", encoding="utf-8")


def write_lines(path, rows):
    with path.open("x", encoding="utf-8") as out:
        for r in rows:
            print(json.dumps(r, ensure_ascii=False), file=out)


def fit(folder, teacher_ollama=None):
    torch.set_num_threads(1)
    torch.manual_seed(17)
    torch.use_deterministic_algorithms(True)
    start = time.perf_counter()
    data = load_data(read_groups())
    train, valid, test = (data[s] for s in ("train", "valid", "test"))
    vocab = vocabulary(train)
    folder.mkdir(parents=True, exist_ok=False)
    write_json(folder/"vocab.json", vocab)
    for split, rows in data.items():
        write_lines(folder/f"{split}.jsonl", [dict(r, assistant=render(r["target"]))
                    for r in flatten(rows["sessions"])])
    report = {"seed": 17, "sha256": hashlib.sha256(SOURCE.read_bytes()).hexdigest(),
              "torch": str(torch.__version__), "stages": []}
    report["counts"] = {split: {"intent": len(values["intents"]), "sessions": len(values["sessions"])}
                        for split, values in data.items()}
    tasks = []
    def stage(name, model, fn):
        before = copy.deepcopy(model.state_dict())
        stats = fn()
        delta = sum((v-before[k]).abs().sum().item() for k,v in model.state_dict().items())
        if delta <= 0:
            raise ValueError(f"{name} 权重没有发生改变")
        i = len(tasks)+1
        torch.save(model.state_dict(), folder/f"{name}.pt")
        row = dict(name=name, parameters=sum(p.numel() for p in model.parameters()), delta=delta,
                   valid=evaluate(model, valid, vocab, i), **stats)
        report["stages"].append(row)
        tasks.append(copy.deepcopy(model))
        print(name, "valid", row["valid"], flush=True)

    clf = Intent(len(vocab))
    initial = copy.deepcopy(clf)
    samples = encode(train["intents"], vocab)
    labels = gold(train["intents"])
    stage("01-intent", clf, lambda: train_steps(clf, lambda: F.cross_entropy(clf(samples), labels), 55, .035))

    net = Dialogue(len(vocab))
    # 只迁移第一阶段学到的词向量，分类头不参与对话生成。
    net.embedding.load_state_dict(clf.embedding.state_dict())
    untrained = copy.deepcopy(net)
    sessions = train["sessions"]
    stage("02-sft", net, lambda: sft(net, flatten([s[:2] for s in sessions]), vocab, 40, .015))
    stage("03-tool", net, lambda: sft(net, flatten(sessions), vocab, 55, .016))

    teacher = Dialogue(len(vocab), width=64)
    extra = []
    if teacher_ollama:
        records, extra = supervise(teacher_ollama, train)
        write_lines(folder/"teacher.jsonl", records)
        report["ollama"] = {"model": teacher_ollama, "total": len(records), "accepted": len(extra)}
    base_rows = flatten(sessions)
    sft(teacher, base_rows, vocab, 50, .012)
    report["teacher_parameters"] = sum(p.numel() for p in teacher.parameters())
    torch.save(teacher.state_dict(), folder/"teacher.pt")
    # 同样的批量和步数，纯人工对照组重复训练池中的样本。
    control = copy.deepcopy(net)
    sft(control, base_rows+base_rows[:len(extra)], vocab, 12, .002)
    stage("04-distill", net, lambda: sft(net, base_rows+extra, vocab, 12, .002, teacher=teacher))
    stage("05-dpo", net, lambda: dpo(net, sessions, vocab, folder))
    stage("06-grpo", net, lambda: grpo(net, sessions, vocab))

    # 六个检查点都固定后，才对独立测试集评分。
    report["baselines"] = {
        "random_intent": evaluate(initial, test, vocab, 1),
        "random_policy": evaluate(untrained, test, vocab, 2),
        "sft_no_history": evaluate(tasks[1], test, vocab, 2, last_only=True),
        "sft_before_tool": evaluate(tasks[1], test, vocab, 3),
        "teacher": evaluate(teacher, test, vocab, 4),
        "hard_labels_only": evaluate(control, test, vocab, 4),
    }
    cases = []
    for i, (model, stats) in enumerate(zip(tasks, report["stages"]), 1):
        stats["test"] = evaluate(model, test, vocab, i, cases)
    write_lines(folder/"cases.jsonl", cases)
    report["seconds"] = time.perf_counter() - start
    write_json(folder/"report.json", report)
    print("report", folder/"report.json", "seconds", round(report["seconds"], 2))


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--output", type=Path, required=True, help="新的输出目录")
    parser.add_argument("--teacher-ollama", help="使用本机已安装模型为第 04 步生成八条结构化示范")
    args = parser.parse_args()
    fit(args.output, args.teacher_ollama)
