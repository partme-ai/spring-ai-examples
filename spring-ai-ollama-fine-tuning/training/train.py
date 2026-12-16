"""用本地 Llama 架构指令模型训练 LoRA。仅计算助手回复的损失。"""
import argparse
import json
import shutil
from pathlib import Path


def dataset(path):
    examples = []
    for number, line in enumerate(path.read_text(encoding="utf-8").splitlines(), 1):
        row = json.loads(line)
        if not isinstance(row, dict) or any(
                not isinstance(row.get(key), str) or not row[key].strip() for key in ("question", "answer")):
            raise ValueError(f"第 {number} 行需要非空 question 和 answer")
        examples.append((row["question"], row["answer"]))
    if not examples:
        raise ValueError("训练集为空")
    return examples


def train(args):
    examples = dataset(args.data)
    if args.steps < 1 or args.output.exists():
        raise ValueError("steps 必须为正数，输出目录必须是新目录")

    import torch
    from peft import LoraConfig, get_peft_model
    from transformers import AutoModelForCausalLM, AutoTokenizer, TokenizersBackend

    torch.manual_seed(7)
    # SmolLM2 的 tokenizer.json 包含逐位数字规则，GPT2Tokenizer 会将其重置为 ByteLevel。
    tokenizer_type = TokenizersBackend if args.smollm else AutoTokenizer
    tokenizer = tokenizer_type.from_pretrained(args.model, local_files_only=True)
    base = AutoModelForCausalLM.from_pretrained(
        args.model, local_files_only=True, use_safetensors=True, dtype=torch.float32)
    config = LoraConfig(task_type="CAUSAL_LM", r=8, lora_alpha=16, target_modules=["q_proj", "v_proj"])
    model = get_peft_model(base, config)
    model.print_trainable_parameters()
    samples = []
    for question, answer in examples:
        user = [{"role": "user", "content": question}]
        # Transformers 5 默认返回 BatchEncoding，掩码需要按 token ID 的位置计算。
        prefix = tokenizer.apply_chat_template(user, add_generation_prompt=True, return_dict=False)
        full = tokenizer.apply_chat_template(user + [{"role": "assistant", "content": answer}], return_dict=False)
        if len(full) > 512 or full[:len(prefix)] != prefix or len(full) <= len(prefix):
            raise ValueError("样本超过 512 tokens，或模型的聊天模板不支持此示例")
        inputs = torch.tensor([full])
        labels = inputs.clone()
        labels[:, :len(prefix)] = -100
        samples.append({"input_ids": inputs, "labels": labels})

    @torch.no_grad()
    def mean_loss():
        model.eval()
        return sum(model(**sample).loss.item() for sample in samples) / len(samples)

    trainable = sum(p.numel() for p in model.parameters() if p.requires_grad)
    before = mean_loss()
    model.train()
    optimizer = torch.optim.AdamW([p for p in model.parameters() if p.requires_grad], lr=0.001)
    for step in range(args.steps):
        optimizer.zero_grad(set_to_none=True)
        loss = model(**samples[step % len(samples)]).loss
        if not torch.isfinite(loss):
            raise ValueError("训练损失异常")
        loss.backward()
        torch.nn.utils.clip_grad_norm_(model.parameters(), 1.0)
        optimizer.step()
    after = mean_loss()
    print(f"training loss {before:.4f} -> {after:.4f}", flush=True)
    args.output.mkdir(parents=True, exist_ok=False)
    model.save_pretrained(args.output / "adapter")
    if args.merge:
        merged = args.output / "merged"
        model.merge_and_unload(safe_merge=True).half().save_pretrained(merged)
        tokenizer.save_pretrained(merged)
        if args.smollm:
            export_smollm(merged, examples)
        else:
            (merged / "Modelfile").write_text("FROM .\nPARAMETER temperature 0\n", encoding="utf-8")
    return {"loss_before": before, "loss_after": after, "trainable": trainable, "steps": args.steps}


def export_smollm(merged, examples):
    """为不支持 Digits 的 Ollama MLX 后端导出等效的逐位数字分词规则。"""
    from tokenizers import Regex, Tokenizer
    from tokenizers.pre_tokenizers import ByteLevel, Sequence, Split

    path = merged / "tokenizer.json"
    original = Tokenizer.from_file(str(path))
    converted = Tokenizer.from_file(str(path))
    rules = json.loads(path.read_text(encoding="utf-8"))["pre_tokenizer"]
    if rules.get("pretokenizers", [None])[0] != {"type": "Digits", "individual_digits": True}:
        raise ValueError("--smollm 仅适用于本例 SmolLM2-135M-Instruct 的分词规则")
    converted.pre_tokenizer = Sequence([Split(Regex(r"\p{N}"), behavior="isolated"),
                                        ByteLevel(add_prefix_space=False, trim_offsets=True, use_regex=True)])
    texts = ["Room 1B, 23.", "Floor 17.", "现在是2026年。", "hello!\n  123  world"]
    texts.extend(text for pair in examples for text in pair)
    for text in texts:
        if original.encode(text).ids != converted.encode(text).ids:
            raise ValueError("转换前后的样例 token 不一致")
    converted.save(str(path))
    shutil.copyfile(Path(__file__).with_name("Modelfile"), merged / "Modelfile")


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--model", required=True, type=Path, help="本地模型目录")
    parser.add_argument("--data", type=Path, default=Path(__file__).with_name("rooms.jsonl"))
    parser.add_argument("--output", type=Path, required=True)
    parser.add_argument("--steps", type=int, default=12)
    parser.add_argument("--merge", action="store_true")
    parser.add_argument("--smollm", action="store_true", help="适配 SmolLM2-135M-Instruct 的 Ollama 模板")
    options = parser.parse_args()
    if options.smollm and not options.merge:
        parser.error("--smollm 需要同时指定 --merge")
    train(options)
