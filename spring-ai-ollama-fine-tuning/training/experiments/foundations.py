"""为 lab.py 提供实验 01–11、15–16。所有指标均从当次模型前向计算得到。"""
import json
from copy import deepcopy
from pathlib import Path

import torch
from safetensors import safe_open
from safetensors.torch import load_model, save_model
from torch import nn
from torch.nn import functional as F
from torch.nn.utils.rnn import pad_sequence
from transformers import LlamaForCausalLM, LlamaForSequenceClassification

from .peft_layers import METHODS, STEPS, NF4Linear, classifier
from .tiny_intro import (CORPUS, INTENTS, TASKS, VOCAB, batch, dialogue, evaluate,
                         fit, generate, lm_batch, new_model, predictions, pretrained, write_jsonl)


def _tokenize(texts):
    if not texts or any(not isinstance(x, str) or not x.strip() or len(x) > 120 for x in texts):
        raise ValueError("每个分类输入需要 1～120 个字符")
    # 各句按左侧补齐，最后一个有效位置均为 EOS，软提示的池化位置也保持一致。
    inputs = [torch.tensor([VOCAB.bos, *VOCAB.encode(text), VOCAB.eos]) for text in texts]
    x = pad_sequence(inputs, batch_first=True, padding_value=VOCAB.pad, padding_side="left")
    return dict(input_ids=x, attention_mask=x.ne(VOCAB.pad).long())


def _intent_data(split):
    rows = [(text, idx) for idx, group in enumerate(INTENTS.values()) for text in group[split]]
    texts, ids = zip(*rows)
    return texts, {**_tokenize(texts), "labels": torch.tensor(ids)}


def _labels(logits):
    names = list(INTENTS)
    return [names[i] for i in logits.argmax(-1).tolist()]


def _metadata(method):
    return {"method": method, "vocab": json.dumps(VOCAB.tokens), "labels": json.dumps(list(INTENTS))}


def predict_intents(directory, texts):
    """从本地分类检查点严格重载，支持实验 03–08（含各子目录）。"""
    path = Path(directory) / "classifier.safetensors"
    with safe_open(path, framework="pt") as checkpoint:
        meta = checkpoint.metadata() or {}
    method = meta.get("method")
    # safetensors 可能附加词嵌入权重的共享别名，只比对本实验负责的三个字段。
    known = any(method in methods for methods in METHODS.values())
    if not known or any(meta.get(k) != v for k, v in _metadata(method).items()):
        raise ValueError("模型方法、词表或标签顺序与当前实验不一致")
    model = classifier(new_model(), method)
    load_model(model, path, strict=True)
    model.eval()
    with torch.inference_mode():
        return _labels(model(**_tokenize(texts)).logits)


def _classification(base, method, output):
    output.mkdir(exist_ok=True)
    _, train = _intent_data("train")
    texts, test = _intent_data("test")
    model = classifier(base, method)

    @torch.inference_mode()
    def predict():
        model.eval()
        return _labels(model(input_ids=test["input_ids"], attention_mask=test["attention_mask"]).logits)

    before = predict()
    scores = fit(model, train, STEPS, 0.01, adaptive=method == "adalora")
    after = predict()
    gold = [list(INTENTS)[y] for y in test["labels"].tolist()]
    scores.update(predictions(output, texts, gold, before, after))
    # 保存完整小模型，包括 PiSSA 修改过的残余权重、NF4 的码字及尺度。
    save_model(model, output / "classifier.safetensors", metadata=_metadata(method))
    if predict_intents(output, texts) != after:
        raise RuntimeError("分类检查点重载后预测不同")
    names = [n for n, p in model.named_parameters() if p.requires_grad]
    (output / "trainable.txt").write_text("\n".join(names) + "\n", encoding="utf-8")
    if method == "qlora":
        layers = [m for m in model.modules() if isinstance(m, NF4Linear)]
        # 张量移到 buffer 后仍按每个 4 bit 权重一个参数计入总规模。
        scores.update(nf4_layers=len(layers), packed_bytes=sum(m.packed.nbytes for m in layers),
                      scale_bytes=sum(m.scale.nbytes for m in layers))
        scores["total"] += 2 * scores["packed_bytes"]
    if method == "adalora":
        scores["final_rank"] = {k: sum(v) for k, v in model.peft_config["default"].rank_pattern.items()}
    return {"method": method, **scores}


def _reload(base, scores, output):
    path = output / "model"
    base.save_pretrained(path)
    loaded = LlamaForCausalLM.from_pretrained(path, local_files_only=True, use_safetensors=True)
    prefix = [VOCAB.bos, *VOCAB.encode("你好")]
    continuation = generate(loaded, prefix)
    if generate(base, prefix) != continuation:
        raise RuntimeError("模型重新加载后续写结果不同")
    return {**scores, "prefix_ids": prefix, "input": VOCAB.decode(prefix), "generated": continuation}


def _mask(base, output):
    messages = [("user", "订单A"), ("assistant", "查物流"), ("tool", "运输中"), ("assistant", "您的包裹在运输中")]
    ids, labels = dialogue(VOCAB, messages)
    rows = [{"input": VOCAB.tokens[i], "id": i, "label": label} for i, label in zip(ids, labels)]
    write_jsonl(output / "tokens.jsonl", rows)
    return {"all_tokens": len(ids), "supervised": sum(i >= 0 for i in labels),
            "loss_unmasked": evaluate(base, batch([(ids, ids)])),
            "loss_assistant_only": evaluate(base, batch([(ids, labels)]))}


def _tool_roundtrip(model, request, generated, expected, tool_result, answer):
    """只读模拟器。调用、参数与当前案例完全匹配后才返回订单信息。"""
    try:
        if json.loads(generated) != json.loads(expected):
            return False, False
    except ValueError:
        return False, False
    # 用模型生成的调用构造上下文，不以标准调用代填。
    turns = [("user", request), ("assistant", generated), ("tool", tool_result)]
    ids = []
    for role, value in turns:
        ids.extend([VOCAB.role[role], *VOCAB.encode(value), VOCAB.eos])
    return True, generate(model, [*ids, VOCAB.role["assistant"]]) == answer


def _sft(base, number, output):
    task, roles = {
        9: ("instruction", ("user", "assistant")),
        10: ("multiturn", ("user", "assistant", "user", "assistant")),
        11: ("tool", ("user", "assistant", "tool", "assistant")),
    }[number]
    train = batch([dialogue(VOCAB, list(zip(roles, row, strict=True))) for row in TASKS[task]["train"]])
    # 留出集按指定上下文逐轮评测。调用、回答分开评分，避免将金标返回误算为工具执行。
    prompts, texts, gold = [], [], []
    for row in TASKS[task]["test"]:
        history = []
        for role, text in zip(roles, row, strict=True):
            history.append((role, text))
            if role == "assistant":
                ids, _ = dialogue(VOCAB, history)
                prompts.append(ids[:-(len(VOCAB.encode(text)) + 1)])
                texts.append(json.dumps(history[:-1], ensure_ascii=False))
                gold.append(text)
    before = [generate(base, ids) for ids in prompts]
    scores = fit(base, train, steps=100, lr=0.004)
    after = [generate(base, ids) for ids in prompts]
    scores.update(predictions(output, texts, gold, before, after))
    if number == 11:
        results = [_tool_roundtrip(base, row[0], generated, *row[1:])
                   for row, generated in zip(TASKS[task]["test"], after[::2], strict=True)]
        scores["tool_calls"] = len(results)
        scores["correct_calls"] = sum(valid for valid, _ in results)
        scores["correct_replies"] = sum(a == b for a, b in zip(after[1::2], gold[1::2]))
        scores["completed"] = sum(done for _, done in results)
    base.save_pretrained(output / "model")
    return {"task": task, **scores}


def _cpt(base, output):
    result = {}
    probes = {name: lm_batch(CORPUS[name + "_test"]) for name in ("general", "domain")}
    for kind, name in [("general", "cpt"), ("domain", "dapt")]:
        model = deepcopy(base)
        scores = fit(model, lm_batch(CORPUS[kind + "_train"]), steps=30, lr=0.001)
        for group, data in probes.items():
            scores[group + "_before"] = evaluate(base, data)
            scores[group + "_after"] = evaluate(model, data)
        model.save_pretrained(output / name)
        result[name] = scores
    return result


def _rank_faq(encoder, embed, texts, test, output):
    """先用独立句向量召回三条标题，再联合编码每个问题和候选标题，重新排序。"""
    path = Path(__file__).resolve().parents[1] / "datasets" / "faq.json"
    topics = json.loads(path.read_text(encoding="utf-8"))
    titles = [topics[label] for label in INTENTS]
    with torch.no_grad():
        retrieved = (embed(test) @ embed(_tokenize(titles)).T).topk(3).indices
    # 使用训练集构造同一问题的所有正负标题对，保留原始双塔编码器。
    config = deepcopy(encoder.config)
    config.num_labels = 1
    ranker = LlamaForSequenceClassification(config)
    ranker.model.load_state_dict(encoder.state_dict())
    questions, train = _intent_data("train")
    inputs = _tokenize([q + "？" + t for q in questions for t in titles])
    opt = torch.optim.AdamW(ranker.parameters(), lr=0.002)
    ranker.train()
    for _ in range(20):
        opt.zero_grad(set_to_none=True)
        scores = ranker(**inputs).logits.view(len(questions), len(titles))
        F.cross_entropy(scores, train["labels"]).backward()
        torch.nn.utils.clip_grad_norm_(ranker.parameters(), 1.0, error_if_nonfinite=True)
        opt.step()
    ranker.eval()
    ranker.save_pretrained(output / "ranker")
    with torch.no_grad():
        pairs = [q + "？" + titles[i] for q, ids in zip(texts, retrieved.tolist()) for i in ids]
        scores = ranker(**_tokenize(pairs)).logits.view_as(retrieved)
        reordered = retrieved.gather(1, scores.argsort(dim=1, descending=True))
    rows = [{"text": q, "gold": titles[y], "top3": [titles[i] for i in a], "reranked": [titles[i] for i in b]}
            for q, y, a, b in zip(texts, test["labels"], retrieved, reordered, strict=True)]
    write_jsonl(output / "ranking.jsonl", rows)
    return {"recall_hits": sum(r["gold"] in r["top3"] for r in rows),
            "retrieval_correct": sum(r["gold"] == r["top3"][0] for r in rows),
            "rerank_correct": sum(r["gold"] == r["reranked"][0] for r in rows)}


def _sentence_fit(base, output):
    """SetFit 的两个阶段。先拟合同类和异类余弦相似度，再冻结句向量训练分类头。"""
    _, train = _intent_data("train")
    texts, test = _intent_data("test")
    encoder = base.model
    labels = train["labels"]

    def embed(data):
        mask = data["attention_mask"]
        hidden = encoder(input_ids=data["input_ids"], attention_mask=mask).last_hidden_state
        return F.normalize((hidden * mask.unsqueeze(-1)).sum(1) / mask.sum(1, keepdim=True), dim=-1)

    def classify():
        torch.manual_seed(101)
        encoder.eval()
        with torch.no_grad():
            features = embed(train)
            probe = embed(test)
        head = nn.Linear(features.size(1), len(INTENTS))
        opt = torch.optim.AdamW(head.parameters(), lr=0.03)
        for _ in range(60):
            opt.zero_grad(set_to_none=True)
            F.cross_entropy(head(features), labels).backward()
            opt.step()
        return head, _labels(head(probe))

    _, before = classify()
    pairs = torch.triu_indices(len(labels), len(labels), offset=1)
    same = (labels[pairs[0]] == labels[pairs[1]]).float()

    def loss():
        vectors = embed(train)
        sim = (vectors[pairs[0]] * vectors[pairs[1]]).sum(-1)
        return F.mse_loss(sim, same)

    encoder.train()
    opt = torch.optim.AdamW(encoder.parameters(), lr=0.001)
    initial = loss().item()
    for _ in range(40):
        opt.zero_grad(set_to_none=True)
        loss().backward()
        torch.nn.utils.clip_grad_norm_(encoder.parameters(), 1.0, error_if_nonfinite=True)
        opt.step()
    head, after = classify()
    encoder.save_pretrained(output / "encoder")
    save_model(head, output / "head.safetensors")
    gold = [list(INTENTS)[i] for i in test["labels"]]
    return {"positive_pairs": int(same.sum()), "negative_pairs": int((1 - same).sum()),
            "loss_before": initial, "loss_after": loss().item(),
            **_rank_faq(encoder, embed, texts, test, output),
            **predictions(output, texts, gold, before, after)}


def run(number: int, output: Path) -> dict:
    if number not in {*METHODS, 1, 2, 9, 10, 11, 15, 16}:
        raise ValueError(f"未支持的实验编号 {number}")
    torch.set_num_threads(1)
    base, scores = pretrained()
    (output / "vocab.json").write_text(json.dumps(VOCAB.tokens, ensure_ascii=False), encoding="utf-8")
    if number == 1:
        return _reload(base, scores, output)
    if number == 2:
        return _mask(base, output)
    if number in METHODS:
        methods = METHODS[number]
        if len(methods) == 1:
            return _classification(base, methods[0], output)
        return {m: _classification(base, m, output / m) for m in methods}
    if number in {9, 10, 11}:
        return _sft(base, number, output)
    if number == 15:
        return _cpt(base, output)
    return _sentence_fit(base, output)
