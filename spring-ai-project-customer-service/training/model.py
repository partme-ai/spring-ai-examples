"""可复现的 CPU 小模型。输入先表示用户各轮文本，再预测受业务语法约束的助手回复。"""
import json
import re
from pathlib import Path

import torch
import torch.nn.functional as F
from torch import nn

from dataset import INTENTS, STATES, SCRIPTS, clean, render

# 0 是句首，四个解码位置分别生成一个词。候选串只限定语法，不依赖正确答案。
WORDS = sorted({word for script in SCRIPTS for word in script})
TOKENS = torch.tensor([[WORDS.index(w) + 1 for w in script] for script in SCRIPTS])
WIDTH = 24


def terms(text):
    chars = re.sub(r"\W", "", text).lower()[:48]
    return list(chars) + [chars[i:i+2] for i in range(len(chars)-1)]


def vocabulary(train):
    texts = [e["text"] for e in train["intents"]] + [e["text"] for s in train["sessions"] for e in s]
    return {t: i+1 for i, t in enumerate(sorted({w for text in texts for w in terms(text)}))}


def encode(rows, vocab):
    def ids(text):
        seq = [vocab.get(t, 0) for t in terms(text)]
        return seq + [0] * (96 - len(seq))

    turns, states = [], []
    for row in rows:
        history = row.get("history", [])
        if len(history) > 3:
            history = history[:1] + history[-2:]
        turns.append([ids(t) for t in [""] * (3-len(history)) + history + [row["text"]]])
        states.append(STATES.index(row.get("state", "MISSING")))
    return torch.tensor(turns), torch.tensor(states)


def pooled(embedding, ids):
    return embedding(ids).sum(-2) / (ids != 0).sum(-1, keepdim=True).clamp_min(1).sqrt()


class Intent(nn.Module):
    def __init__(self, size, width=WIDTH):
        super().__init__()
        self.embedding = nn.Embedding(size+1, width, padding_idx=0)
        self.fc = nn.Linear(width, len(INTENTS))

    def forward(self, x):
        return self.fc(pooled(self.embedding, x[0][:, -1]))


class Dialogue(nn.Module):
    def __init__(self, size, width=WIDTH):
        super().__init__()
        self.embedding = nn.Embedding(size+1, width, padding_idx=0)
        self.encoder = nn.GRU(width, width, batch_first=True)
        self.state = nn.Embedding(len(STATES), width)
        self.word = nn.Embedding(len(WORDS)+1, width)
        self.decoder = nn.GRU(width, width, batch_first=True)
        self.out = nn.Linear(width, len(WORDS)+1)

    def forward(self, x, responses):
        ids, state = x
        _, h = self.encoder(pooled(self.embedding, ids))
        h = h + self.state(state).unsqueeze(0)
        # 用同一份历史对候选回复打分，训练时每次只输入回复的前缀。
        if responses.ndim == 3:
            h = h.repeat_interleave(responses.size(1), dim=1)
            responses = responses.flatten(0, 1)
        prefix = F.pad(responses[:, :-1], (1, 0))
        decoded, _ = self.decoder(self.word(prefix), h)
        return self.out(decoded)

    def log_probs(self, x, candidates=None):
        if candidates is None:
            candidates = TOKENS.expand(x[0].size(0), -1, -1)
        logits = self(x, candidates)
        tokens = candidates.flatten(0, 1)
        lp = logits.log_softmax(-1).gather(-1, tokens.unsqueeze(-1)).squeeze(-1)
        return lp.sum(-1).reshape(candidates.shape[:2])


class Predictor:
    """加载分类器和第六阶段策略。所有建议仍要经过应用层校验。"""
    def __init__(self, folder):
        folder = Path(folder)
        self.vocab = json.loads((folder/"vocab.json").read_text(encoding="utf-8"))
        self.intent = Intent(len(self.vocab))
        self.policy = Dialogue(len(self.vocab))
        for model, name in ((self.intent, "01-intent.pt"), (self.policy, "06-grpo.pt")):
            model.load_state_dict(torch.load(folder/name, weights_only=True, map_location="cpu"))
            model.eval()

    @torch.inference_mode()
    def predict(self, item):
        if not isinstance(item, dict):
            raise ValueError("输入需为 JSON 对象")
        history, state = item.get("history", []), item.get("state", "MISSING")
        if not isinstance(history, list) or len(history) > 32 or state not in STATES:
            raise ValueError("历史消息或状态不合法")
        text = clean(item.get("text"))
        row = dict(history=[clean(h) for h in history], text=text, state=state)
        x = encode([row], self.vocab)
        p = self.intent(x).softmax(-1)[0]
        candidate = self.policy.log_probs(x).softmax(-1)[0]
        return dict(intent=INTENTS[p.argmax()], confidence=p.max().item(),
                    actionConfidence=candidate.max().item(), **render(candidate.argmax().item()))
