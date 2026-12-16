"""在模块内运行 python training/lab.py 05 --output target/first 等命令。"""
import argparse
import hashlib
import json
import platform
import time
from pathlib import Path

TITLES = (
    "模型加载与推理", "分词与损失掩码", "全量微调", "冻结层微调", "LoRA", "QLoRA",
    "LoRA 变体", "软提示、IA³ 与 Adapter", "指令微调", "多轮对话", "工具调用", "知识蒸馏",
    "偏好优化", "强化学习", "领域继续预训练", "句向量、分类与重排", "独立评测", "合并与部署",
)
HERE = Path(__file__).resolve().parent


def run_one(number, output, args):
    if number in (12, 13, 14):
        from experiments.alignment import run
        return run(number, output)
    if number == 17:
        from evaluation.metrics import evaluate
        path = args.predictions or args.output / "03/predictions.jsonl"
        if not args.predictions and not path.exists():
            from experiments.foundations import run
            baseline = output / "baseline"
            baseline.mkdir()
            run(3, baseline)
            path = baseline / "predictions.jsonl"
        return {"source": str(path), "sha256": hashlib.sha256(path.read_bytes()).hexdigest(), **evaluate(path)}
    if number == 18:
        from export.ollama_demo import export_and_check
        return export_and_check(args.model, output, args.ollama_tag)
    from experiments.foundations import run
    return run(number, output)


def main(argv=None):
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("experiment", help="01 至 18，all 按顺序执行，list 查看目录")
    parser.add_argument("--output", type=Path, help="新的实验根目录")
    parser.add_argument("--model", type=Path, help="18 使用本地 SmolLM2-135M-Instruct")
    parser.add_argument("--ollama-tag", help="18 可选，创建本地新标签并用 Spring AI 验证")
    parser.add_argument("--predictions", type=Path, help="17 可选，自备 text/gold/before/after JSONL")
    args = parser.parse_args(argv)
    if args.experiment == "list":
        for number, title in enumerate(TITLES, 1):
            print(f"{number:02}  {title}")
        return
    if args.experiment == "all":
        selected = range(1, 19)
    elif args.experiment.isdecimal() and 1 <= int(args.experiment) <= 18:
        selected = [int(args.experiment)]
    else:
        parser.error("实验编号须为 01～18 或 all / list")
    if args.output is None:
        parser.error("请指定 --output 新目录")
    if 18 in selected:
        if not args.model or not all((args.model / name).is_file()
                for name in ("config.json", "tokenizer.json", "model.safetensors")):
            parser.error("18 需要 --model 指向本地完整的 SmolLM2-135M-Instruct")
    elif args.model or args.ollama_tag:
        parser.error("--model 和 --ollama-tag 仅供实验 18 使用")
    if args.predictions and (17 not in selected or not args.predictions.is_file()):
        parser.error("--predictions 仅供实验 17 使用，且必须是已存在的文件")
    args.output.mkdir(parents=True, exist_ok=False)
    import torch
    torch.set_num_threads(min(4, torch.get_num_threads()))
    report = {"python": platform.python_version(), "torch": str(torch.__version__), "experiments": {}}
    for number in selected:
        key = f"{number:02}"
        title = TITLES[number - 1]
        print(f"[{key}] {title}", flush=True)
        output = args.output / key
        output.mkdir()
        start = time.perf_counter()
        result = run_one(number, output, args)
        if not isinstance(result, dict) or not result:
            raise ValueError(f"{key} 未产生实验结果")
        item = {"title": title, "seconds": round(time.perf_counter() - start, 4), "metrics": result}
        report["experiments"][key] = item
        for path, data in [(output / "result.json", item), (args.output / "report.json", report)]:
            path.write_text(json.dumps(data, ensure_ascii=False, allow_nan=False, indent=2) + "\n", encoding="utf-8")
        print(f"  {item['seconds']}s  {output / 'result.json'}", flush=True)


if __name__ == "__main__":
    main()
