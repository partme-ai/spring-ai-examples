"""实验 03–08。训练条件一致，只改变可更新参数或冻结权重的表示方式。"""
from copy import deepcopy

import torch
from peft import AdaLoraConfig, IA3Config, LoraConfig, PrefixTuningConfig, PromptTuningConfig, get_peft_model
from torch import nn
from torch.nn import functional as F
from transformers import LlamaForSequenceClassification

from .tiny_intro import INTENTS

STEPS = 60
METHODS = {
    3: ("full",),
    4: ("head",),
    5: ("lora",),
    6: ("qlora",),
    7: ("dora", "adalora", "rslora", "pissa"),
    8: ("prompt", "prefix", "p_tuning_v2", "ia3", "adapter"),
}


class Bottleneck(nn.Module):
    """在每层冻结 MLP 的输出后接一条低维残差分支。"""
    def __init__(self, width):
        super().__init__()
        self.down = nn.Linear(width, 8)
        self.up = nn.Linear(8, width)
        nn.init.zeros_(self.up.weight)
        nn.init.zeros_(self.up.bias)

    def forward(self, x):
        return x + self.up(F.gelu(self.down(x)))


class NF4Linear(nn.Module):
    """CPU 教学用冻结线性层。每 64 个权重共用一个尺度，两个 NF4 编号存入一个字节。"""
    # bitsandbytes 的 NF4 码本。反量化在 CPU 完成，不要求 CUDA 内核。
    codebook = torch.tensor([-1., -.6961928, -.5250731, -.3949175, -.2844414, -.1847734, -.0910500, 0.,
                             .0795803, .1609302, .2461123, .3379152, .4407098, .5626170, .7229568, 1.])

    def __init__(self, linear):
        super().__init__()
        if linear.bias is not None or linear.weight.numel() % 64:
            raise ValueError("此处只处理无偏置且元素数为 64 倍数的教学模型投影层")
        self.out_features, self.in_features = linear.weight.shape
        blocks = linear.weight.detach().reshape(-1, 64)
        scale = blocks.abs().amax(1, keepdim=True)
        x = blocks / scale.clamp_min(torch.finfo(blocks.dtype).tiny)
        indices = (x.unsqueeze(-1) - self.codebook).abs().argmin(-1).to(torch.uint8)
        self.register_buffer("packed", indices[:, ::2] << 4 | indices[:, 1::2])
        self.register_buffer("scale", scale)

    def forward(self, x):
        codes = torch.stack((self.packed >> 4, self.packed & 15), dim=-1).flatten(1)
        weight = self.codebook[codes.long()] * self.scale
        return F.linear(x, weight.view(self.out_features, self.in_features))


def classifier(base, method):
    """底座从同一语言模型复制，头部和适配器各次初始化都使用相同种子。"""
    torch.manual_seed(73)
    config = deepcopy(base.config)
    config.num_labels = len(INTENTS)
    model = LlamaForSequenceClassification(config)
    model.model.load_state_dict(base.model.state_dict())
    if method == "full":
        return model
    if method == "head":
        model.model.requires_grad_(False)
        return model

    if method == "adapter":
        model.model.requires_grad_(False)
        for block in model.model.layers:
            block.mlp = nn.Sequential(block.mlp, Bottleneck(config.hidden_size))
        return model
    if method == "ia3":
        scaling = IA3Config(task_type="SEQ_CLS", target_modules=["k_proj", "v_proj", "down_proj"],
                            feedforward_modules=["down_proj"])
        return get_peft_model(model, scaling)
    if method in METHODS[8]:
        opts = dict(task_type="SEQ_CLS", num_virtual_tokens=6)
        if method == "prompt":
            prompt = PromptTuningConfig(**opts)
        else:
            # 对照前缀 MLP 和 P-Tuning v2 的无投影深层前缀。
            prompt = PrefixTuningConfig(**opts, prefix_projection=method == "prefix",
                                        encoder_hidden_size=config.hidden_size)
        return get_peft_model(model, prompt)

    opts = dict(task_type="SEQ_CLS", target_modules=["q_proj", "v_proj"], lora_alpha=8)
    if method == "adalora":
        adapter = AdaLoraConfig(**opts, init_r=6, target_r=2, tinit=5, tfinal=10, deltaT=3, total_step=STEPS)
    else:
        adapter = LoraConfig(**opts, r=4, use_dora=method == "dora", use_rslora=method == "rslora",
                             init_lora_weights="pissa" if method == "pissa" else True)
    model = get_peft_model(model, adapter)
    if method == "qlora":
        # 仅量化解码器中的冻结线性层。训练中的 LoRA 分支与分类头保持 FP32。
        for name, layer in list(model.named_modules()):
            if ".layers." in name and isinstance(layer, nn.Linear) and not layer.weight.requires_grad:
                model.set_submodule(name, NF4Linear(layer))
    return model
