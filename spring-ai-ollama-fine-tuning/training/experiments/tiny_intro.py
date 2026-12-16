"""离线教学模型。词表只取训练文本，每次从同一随机种子在本地做一次微型预训练。"""
import json
from itertools import chain
from pathlib import Path

import torch
from torch.nn.utils.rnn import pad_sequence
from transformers import LlamaConfig, LlamaForCausalLM


def _read(name):
    path = Path(__file__).resolve().parents[1] / "datasets" / (name + ".json")
    return json.loads(path.read_text(encoding="utf-8"))


CORPUS = _read("language")
INTENTS = _read("intents")
TASKS = _read("conversation")


class Vocabulary:
    pad, bos, eos, unknown = range(4)
    role = {"user": 4, "assistant": 5, "tool": 6}

    def __init__(self, train_text):
        self.tokens = ["<pad>", "<bos>", "<eos>", "<unk>", "<user>", "<assistant>", "<tool>"]
        self.tokens += sorted(set("".join(train_text)))
        self.index = {token: i for i, token in enumerate(self.tokens)}

    def encode(self, text):
        return [self.index.get(char, self.unknown) for char in text]

    def decode(self, ids):
        return "".join(self.tokens[i] for i in ids if i not in (self.pad, self.bos, self.eos, *self.role.values()))


VOCAB = Vocabulary(chain(
    CORPUS["base"], CORPUS["general_train"], CORPUS["domain_train"],
    (text for group in INTENTS.values() for text in group["train"]),
    (text for task in TASKS.values() for row in task["train"] for text in row)
))


def dialogue(vocab, history):
    """标记每段助手内容及结束符。用户、工具和角色符仅提供上下文。"""
    inputs, labels = [], []
    for role, text in history:
        if role not in vocab.role or not isinstance(text, str) or not text.strip():
            raise ValueError("角色无效或消息为空")
        segment = vocab.encode(text) + [vocab.eos]
        inputs.extend([vocab.role[role], *segment])
        labels.append(-100)
        labels.extend(segment if role == "assistant" else [-100] * len(segment))
    if not history or history[0][0] != "user" or history[-1][0] != "assistant":
        raise ValueError("对话必须从用户提问开始，以助手回答结束")
    return inputs, labels


def batch(samples):
    inputs, labels = zip(*samples)
    ids = pad_sequence([torch.tensor(row) for row in inputs], batch_first=True, padding_value=VOCAB.pad)
    if ids.shape[1] > 128:
        raise ValueError("教学模型每条样本最多 128 个 token")
    targets = pad_sequence([torch.tensor(row) for row in labels], batch_first=True, padding_value=-100)
    return {"input_ids": ids, "attention_mask": ids.ne(VOCAB.pad).long(), "labels": targets}


def lm_batch(lines):
    examples = []
    for text in lines:
        ids = [VOCAB.bos, *VOCAB.encode(text), VOCAB.eos]
        examples.append((ids, ids))
    return batch(examples)


@torch.no_grad()
def evaluate(model, tensors):
    model.eval()
    value = model(**tensors).loss.item()
    if not torch.isfinite(torch.tensor(value)):
        raise ValueError("损失非有限值")
    return value


def fit(model, tensors, steps, lr, *, adaptive=False):
    """单个微型全批次，按真实反向传播更新；AdaLoRA 必须在清梯度前重新分配预算。"""
    parameters = [p for p in model.parameters() if p.requires_grad]
    before = evaluate(model, tensors)
    opt = torch.optim.AdamW(parameters, lr=lr)
    model.train()
    for step in range(steps):
        opt.zero_grad(set_to_none=True)
        loss = model(**tensors).loss
        loss.backward()
        torch.nn.utils.clip_grad_norm_(parameters, 1.0, error_if_nonfinite=True)
        opt.step()
        if adaptive:
            model.base_model.update_and_allocate(step)
    return {"steps": steps, "loss_before": before, "loss_after": evaluate(model, tensors),
            "trainable": sum(p.numel() for p in parameters), "total": sum(p.numel() for p in model.parameters())}


def new_model():
    config = LlamaConfig(vocab_size=len(VOCAB.tokens), hidden_size=48, intermediate_size=96,
                         num_hidden_layers=2, num_attention_heads=4, num_key_value_heads=4,
                         max_position_embeddings=128, pad_token_id=VOCAB.pad, bos_token_id=VOCAB.bos,
                         eos_token_id=VOCAB.eos, use_cache=False, attention_dropout=0.0)
    return LlamaForCausalLM(config)


def pretrained():
    torch.manual_seed(37)
    model = new_model()
    scores = fit(model, lm_batch(CORPUS["base"]), steps=25, lr=0.006)
    return model, scores


@torch.inference_mode()
def generate(model, prefix, count=32):
    """只解码新 token，贪心生成，不查看参考答案。"""
    seq = list(prefix)
    model.eval()
    for _ in range(count):
        token = model(input_ids=torch.tensor([seq])).logits[0, -1].argmax().item()
        if token == VOCAB.eos:
            break
        seq.append(token)
    return VOCAB.decode(seq[len(prefix):])


def write_jsonl(path, rows):
    with path.open("w", encoding="utf-8") as fp:
        for row in rows:
            print(json.dumps(row, ensure_ascii=False, allow_nan=False), file=fp)


def predictions(output, texts, gold, before, after):
    rows = [dict(text=x, gold=y, before=a, after=b) for x, y, a, b in zip(texts, gold, before, after, strict=True)]
    write_jsonl(output / "predictions.jsonl", rows)
    return {"count": len(rows), "correct_before": sum(r["before"] == r["gold"] for r in rows),
            "correct_after": sum(r["after"] == r["gold"] for r in rows)}
