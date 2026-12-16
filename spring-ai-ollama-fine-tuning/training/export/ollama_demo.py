"""实验 18。先验证 LoRA 与合并权重，再按需导入本机 Ollama 并从 Java 应用复查。"""
from argparse import Namespace
import gc
import os
from pathlib import Path
import re
import subprocess
import sys

from train import dataset, train

TRAINING = Path(__file__).resolve().parents[1]
ROOT = TRAINING.parent.parent


def check_new_tag(tag):
    if not re.fullmatch(r"[a-z0-9][a-z0-9_-]*:[a-z0-9][a-z0-9_.-]*", tag) or tag.endswith(":latest"):
        raise ValueError("请使用新的本地名称和明确版本，例如 spring-ai-orchid:lab-01")
    models = subprocess.check_output(["ollama", "list"], text=True, timeout=30)
    if tag in {line.split()[0] for line in models.splitlines() if line.strip()}:
        raise FileExistsError(f"Ollama 中已存在 {tag}，请换一个标签")


def export_and_check(model, output, tag=None):
    from peft import PeftModel
    import torch
    from transformers import AutoModelForCausalLM, TokenizersBackend

    if tag:
        check_new_tag(tag)
    data = TRAINING / "rooms.jsonl"
    run = output / "rooms"
    metrics = train(Namespace(model=model, output=run, steps=12, data=data, smollm=True, merge=True))
    gc.collect()
    question, gold = dataset(data)[0]
    messages = [{"role": "user", "content": question}]

    def load(path):
        return AutoModelForCausalLM.from_pretrained(path, local_files_only=True, use_safetensors=True,
                                                    dtype=torch.float32).eval()

    @torch.inference_mode()
    def answer(net, path):
        tokenizer = TokenizersBackend.from_pretrained(path, local_files_only=True)
        inputs = tokenizer.apply_chat_template(messages, return_dict=True,
                                               return_tensors="pt", add_generation_prompt=True)
        ids = inputs["input_ids"]
        result = net.generate(input_ids=ids, attention_mask=inputs["attention_mask"],
                              max_new_tokens=12, do_sample=False, pad_token_id=tokenizer.eos_token_id)
        return tokenizer.decode(result[0, ids.shape[1]:], skip_special_tokens=True).strip()

    base = load(model)
    metrics["base_answer"] = answer(base, model)
    tuned = PeftModel.from_pretrained(base, str(run / "adapter")).eval()
    metrics["adapter_answer"] = answer(tuned, model)
    del tuned, base
    gc.collect()
    metrics["merged_answer"] = answer(load(run / "merged"), run / "merged")
    if metrics["adapter_answer"] != gold or metrics["merged_answer"] != gold:
        raise ValueError(f"训练样例在导出前后未命中 {gold}，请检查模板和修订号。{metrics}")
    metrics["spring_ai_checked"] = False
    if tag:
        check_new_tag(tag)
        subprocess.run(["ollama", "create", tag, "-f", "Modelfile"], cwd=run / "merged",
                       timeout=240, check=True)
        subprocess.run([sys.executable, "-B", str(ROOT / "scripts/verify-ollama.py"), "tuned"],
                       cwd=ROOT, env={**os.environ, "OLLAMA_TUNED_MODEL": tag}, check=True, timeout=300)
        metrics.update(spring_ai_checked=True, tag=tag)
    return metrics
