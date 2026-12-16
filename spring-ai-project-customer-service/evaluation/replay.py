"""在同一组随机条件下比较检查点，多次运行模拟器并核对重新加载前后的指标。"""
import argparse
import hashlib
import json
from pathlib import Path
import sys
import time

import torch

sys.path.insert(0, str(Path(__file__).resolve().parents[1]/"training"))
from dataset import SOURCE, load_data, read_groups
from model import Dialogue, Intent, encode
from train import evaluate, flatten, gold, reward


@torch.inference_mode()
def replay(folder, runs=3, temperature=1.):
    if not 1 <= runs <= 1000 or not .05 <= temperature <= 10:
        raise ValueError("重复次数应为 1～1000，温度应为 0.05～10")
    torch.set_num_threads(1)
    vocab = json.loads((folder/"vocab.json").read_text(encoding="utf-8"))
    report = json.loads((folder/"report.json").read_text(encoding="utf-8"))
    if report["sha256"] != hashlib.sha256(SOURCE.read_bytes()).hexdigest():
        raise ValueError("数据集已经变化，不能和旧报告比较")
    test = load_data(read_groups())["test"]
    sessions = test["sessions"]
    x = encode(flatten(sessions), vocab)
    truth = gold(flatten(sessions)).view(len(sessions), 4)
    generator = torch.Generator().manual_seed(127)
    # 各检查点共享每个场景和轮次的均匀随机数，采用逆分布采样，防止随机序列差异左右比较。
    u = torch.rand(len(sessions), runs, 4, 1, generator=generator)
    result = {}
    for stage, stats in enumerate(report["stages"], 1):
        model = (Intent if stage == 1 else Dialogue)(len(vocab))
        model.load_state_dict(torch.load(folder/(stats["name"]+".pt"), weights_only=True, map_location="cpu"))
        model.eval()
        actual = evaluate(model, test, vocab, stage)
        if any(actual[k] != v for k,v in stats["test"].items() if k not in ("margin",)):
            raise ValueError("重新加载后的测试指标与报告不符：" + stats["name"])
        summary = result[stats["name"]] = {"reload_ok": True}
        if stage < 3:
            continue

        t0 = time.perf_counter()
        probs = (model.log_probs(x) / temperature).softmax(-1)
        summary["batch_ms"] = round((time.perf_counter()-t0)*1000, 3)
        cdf = probs.cumsum(-1).view(len(sessions), 1, 4, -1)
        sampled = (cdf < u).sum(-1).clamp_max(probs.size(-1)-1)
        scores, active = reward(sampled, truth)
        success = scores.eq(4)
        calls = ((sampled>=2) & (sampled<=5) & active)
        summary.update(
            successful_runs=int(success.sum()),
            all_runs_pass=int(success.all(1).sum()),
            wrong_calls=int((calls & (sampled != truth[:, None, :])).sum()),
            calls_per_session=round(calls.float().sum(-1).mean().item(), 3),
            unsupported_promises=int(((sampled >= 10) & active).sum()),
            failures=[{"group": s[0]["group"], "passed": int(success[i].sum())}
                      for i,s in enumerate(sessions) if not success[i].all()],
        )
    return dict(runs=runs, temperature=temperature, sessions=len(sessions), stages=result)


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--model", type=Path, required=True)
    parser.add_argument("--runs", type=int, default=3)
    parser.add_argument("--temperature", type=float, default=1.)
    args = parser.parse_args()
    print(json.dumps(replay(args.model, args.runs, args.temperature), ensure_ascii=False, indent=2))
