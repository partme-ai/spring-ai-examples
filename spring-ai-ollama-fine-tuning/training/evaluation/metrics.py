"""实验 17。只根据同一批留出题的逐题结果评分，不重新训练或生成答案。"""
from collections import Counter
import json
from pathlib import Path


def evaluate(path: Path):
    rows, seen = [], set()
    for line_no, line in enumerate(path.read_text(encoding="utf-8").splitlines(), 1):
        row = json.loads(line)
        if not isinstance(row, dict) or any(not isinstance(row.get(k), str)
                                            for k in ("text", "gold", "before", "after")):
            raise ValueError(f"{path.name}:{line_no} 缺少 text/gold/before/after 字符串")
        key = row["text"].strip()
        if not key or not row["gold"].strip() or key in seen:
            raise ValueError(f"{path.name}:{line_no} 问题重复，或问题、标准答案为空")
        rows.append(row)
        seen.add(key)
    if not rows:
        raise ValueError("评测集为空")
    # 约定评测集覆盖所有合法标签。无效生成是该真实类别的漏判，不能被过滤掉。
    labels = sorted({r["gold"] for r in rows})

    def score(field):
        counts = Counter((r["gold"], r[field]) for r in rows)
        f1 = {}
        for label in labels:
            tp = counts[label, label]
            predicted = sum(n for (_, p), n in counts.items() if p == label)
            actual = sum(n for (y, _), n in counts.items() if y == label)
            f1[label] = 2 * tp / (predicted + actual)
        return {"accuracy": sum(counts[y, y] for y in labels) / len(rows),
                "macro_f1": sum(f1.values()) / len(labels), "f1": f1,
                "invalid": sum(n for (_, p), n in counts.items() if p not in labels),
                "confusion": {y: {p: n for (g, p), n in counts.items() if g == y} for y in labels}}

    return {"n": len(rows), "before": score("before"), "after": score("after"),
            "fixed": sum(r["before"] != r["gold"] == r["after"] for r in rows),
            "regressed": sum(r["before"] == r["gold"] != r["after"] for r in rows)}
