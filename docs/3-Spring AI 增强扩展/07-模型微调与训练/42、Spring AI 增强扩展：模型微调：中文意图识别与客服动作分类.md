# 42、Spring AI 增强扩展：模型微调：中文意图识别与客服动作分类

## 一、项目概述

“手表还没到”和“昨天买的那块表寄出来了吗”问的都是物流。如果客户昨天买了两块手表，客服还得先问清楚要查哪一笔。

本文用 Qwen 和 LoRA 分别训练两个适配器。实验 A 只识别意图，实验 B 结合订单状态选择下一步动作。两组数据分别训练，方便看清哪一步出了错。

### 1.1 代码地址

**GitHub**：https://github.com/partme-ai/spring-ai-examples/tree/main/spring-ai-ollama-fine-tuning

**本地路径**：[`spring-ai-ollama-fine-tuning/`](../../../spring-ai-ollama-fine-tuning/)（[
`train.py`](../../../spring-ai-ollama-fine-tuning/training/train.py)）

### 1.2 核心功能

- **意图识别**：判断客户想查物流、问退款还是咨询其他问题
- **动作分类**：结合订单状态，选择追问、查询或答复等动作
- **效果对比**：分别统计两组实验的准确率和各类别的 F1，查看微调后答对和答错的题目

## 二、技术栈

| 技术栈      | 版本   | 说明                                                                                        |
|-------------|--------|---------------------------------------------------------------------------------------------|
| Java        | 17     | 运行 Spring AI 示例                                                                         |
| Spring Boot | 4.2.0  | 应用框架                                                                                    |
| Spring AI   | 2.1.0  | AI 集成框架                                                                                 |
| Python      | 3.13   | 运行训练和评测脚本                                                                          |
| PEFT        | 0.22.0 | 使用训练目录中的[训练依赖](../../../spring-ai-ollama-fine-tuning/training/requirements.txt) |
| Ollama      | -      | 入门篇用它导入权重、提供模型服务，本篇训练时无需启动                                        |

## 三、核心架构

### 3.1 把一次会话切成多个决策时点

假设一段历史会话里，用户问「货到哪了」，客服追问订单，用户选择一笔订单，查询显示「运输中」，用户再问「明天能到吗」。可以生成四个训练目标。每个目标只允许读取决策当时已有的信息。

| 决策时点       | 当时可见                       | 目标                       | 容易引入的泄漏               |
|----------------|--------------------------------|----------------------------|------------------------------|
| 用户首次提问   | 用户当前问题                   | 识别查物流                 | 把后台工单分类直接拼进输入   |
| 准备查询       | 用户问题、两笔候选订单         | 追问哪一笔                 | 把用户下一轮选择提前放入输入 |
| 已经选单       | 已校验的订单引用，尚无物流结果 | 请求查询物流               | 把尚未发生的查询结果拼入输入 |
| 询问明天能否到 | 物流状态为运输中，无预计到达日 | 说明当前状态，无法确认日期 | 用实际签收时间回填当时答案   |

### 3.2 实验 A 要识别哪五种意图

本节选择闭集五分类。退款咨询与退款进度故意共享「退」字，测试模型是否理解了「尚未申请」和「已经申请」。`其他`
仅表示不属于这四个业务流程。生产系统还需要独立判断不确定性和高风险请求。

| 标签     | 纳入条件                       | 典型反例                 |
|----------|--------------------------------|--------------------------|
| 查物流   | 发货、在途、派送、签收         | 「退货的钱在哪」         |
| 退款咨询 | 询问能否退、如何退、申请条件   | 「昨天已经退了，到账没」 |
| 退款进度 | 已提交申请，询问处理状态或款项 | 「现在申请还能退吗」     |
| 开发票   | 申请开票、发票信息、获取发票   | 「发的件到哪了」         |
| 其他     | 以上范围外的问题、闲聊         | 明确的物流或退款问题     |

### 3.3 实验 B 如何根据订单状态选择动作

客户都说「我的包裹呢」，根据业务状态，正确动作可能完全不同。小模型预测下一个动作，服务端决定是否允许执行。此处的状态全部由合成测试数据给出。

| 订单与查询状态                             | 正确标签 | 后续可见行为                             |
|--------------------------------------------|----------|------------------------------------------|
| 没选订单或存在多笔候选                     | 追问     | 请客户选择一笔，不复述完整地址和号码     |
| 已选中本人订单，尚无结果                   | 查询     | 服务端校验权限后调用只读物流工具         |
| 已有有效的物流事件                         | 答复     | 基于已返回的状态回答，不推断到达日期     |
| 归属校验冲突或连续查询失败，重试预算已耗尽 | 转人工   | 停止自动查询，说明原因，生成最小交接摘要 |

同样的状态也应先写一个确定性规则作为基线。若这四种状态在业务系统中已有明确枚举，直接用规则处理即可。这个实验用来检查模型能否对自然语言上下文做出一致判断，不能作为把授权逻辑交给模型的理由。

## 四、实现步骤

### 4.1 准备训练环境与中文基座

先完成[入门篇的训练环境准备](../../2-Spring%20AI%20入门实践/14、Spring%20AI%20入门实践：基于%20SmolLM2%20和%20LoRA%20实现模型微调.md)
的 4.1 节，再按 4.3 节的第一个 Bash 代码块定义 `download_lab_model`。沿用同一终端中的 `MOD` 和 `LAB`
，把[Qwen2.5-0.5B-Instruct](https://huggingface.co/Qwen/Qwen2.5-0.5B-Instruct)下载到单独目录。

```bash
export QWEN="$LAB/qwen"
download_lab_model Qwen/Qwen2.5-0.5B-Instruct \
  7ae557604adf67be50417f59c2c2f167def9a775 "$QWEN"
export HF_HUB_OFFLINE=1
```

### 4.2 准备实验 A 的五类中文问法

```bash
cat > "$LAB/intent.py" <<'PY'
groups = {
    "查物流": (
        ["快递到哪了", "昨天买的发货了吗", "包裹几时派送", "帮查一下物流轨迹"],
        ["东西寄出来没有", "快件怎么一直停在中转站"]),
    "退款咨询": (
        ["这款可以退吗", "不想要了怎么申请退款", "拆了包装能退货吗", "退货需要什么条件"],
        ["买错了要怎样把钱退回来", "还没申请，过了三天能退不"]),
    "退款进度": (
        ["申请退款了，钱什么时候到", "退货审核到哪一步了", "退款怎么还没到账", "昨天提交的退款处理了吗"],
        ["钱退了两天卡里还没见到", "售后单交了，上哪看退钱进展"]),
    "开发票": (
        ["我想开发票", "公司抬头怎么填", "电子发票在哪下载", "可以补开发票吗"],
        ["报销需要票据，怎么开", "发票能发到邮箱吗"]),
    "其他": (
        ["你好", "你叫什么", "怎么修改头像", "积分能换什么"],
        ["会员昵称忘了怎么办", "周末营业到几点"]),
}

def question(text):
    return "只输出一个意图标签。可选标签为" + "、".join(groups) + "。\n客户说：" + text
PY
```

`groups` 的每项依次为训练问法和留出问法。五类各 4 条训练、2 条留出，共 20 条训练、10 条留出。不要把动作或标准答案拼入用户内容。第五章统一生成
JSONL，第六章逐题评测。

### 4.3 准备实验 B 的四种订单状态

```bash
cat > "$LAB/dialogue.py" <<'PY'
groups = {
    "追问": (
        ["客户有两笔在途订单，未选单", "尚未提供订单，无法定位", "同日下单三次，指代不明", "仅说上次买的，存在多笔候选"],
        ["列表里两件商品分别寄出，用户还没点选", "没有能定位到具体订单的信息"]),
    "查询": (
        ["已选本人订单，尚未查物流", "已核对所属人并选单，等待首次查询", "唯一订单已获授权，尚无物流快照", "已确认本人订单，还没调快递接口"],
        ["用户选定本人的第二单，未读取配送记录", "订单归属正确，物流接口尚未请求"]),
    "答复": (
        ["已核验，物流刚返回已签收", "已核验，最新事件为正在派送", "已核验，承运商返回已揽收", "已核验，最新轨迹为运输中"],
        ["已核验，刚查到快件离开分拣中心", "已核验，承运方最新反馈为放入自提柜"]),
    "转人工": (
        ["归属校验不通过，触发人工核验", "查询反复超时，重试次数耗尽", "订单身份冲突，停止自动办理", "服务异常，自动重试已用完"],
        ["单据属于其他账号，按规则需专员核对", "快递接口连续失败，已无剩余重试机会"]),
}

def question(state):
    return ("只选择下一步动作，输出追问、查询、答复、转人工中的一个。"
            "\n客户说：我的包裹呢？\n业务系统状态：" + state)
PY
```

这里将一轮客户输入和一段状态描述扁平化到 `question`，`answer` 只有动作。四类各 4 条训练、2
条留出。它能暴露「无论状态如何都先查询」的错误。还需[多轮对话与工具调用训练](43、Spring%20AI%20增强扩展：模型微调：多轮对话与工具调用训练.md)
验证原生多轮、参数、证据和最终话术。

## 五、完整示例

### 5.1 生成 JSONL 并用现有读取器做预检

下列命令依赖前两节的 `intent.py`、`dialogue.py`。`dataset()` 检查的是每行的 `question` 和 `answer`
是否为非空字符串。套用聊天模板后，才会检查前缀是否一致、长度是否超限。用轮流取各类样本的方式减轻固定顺序带来的偏差。生产训练需换成可复现的分层采样或按轮打乱。

```bash
cat > "$LAB/prepare.py" <<'PY'
import json
import os
import sys
from pathlib import Path

import intent
import dialogue

root = Path(os.environ["LAB"])
sys.path.insert(0, str(Path(os.environ["MOD"]) / "training"))
from train import dataset

for task in (intent, dialogue):
    seen = set()
    for split, index, count in [("train", 0, 4), ("holdout", 1, 2)]:
        rows = []
        for i in range(count):
            for label, pair in task.groups.items():
                assert len(pair[index]) == count
                prompt = task.question(pair[index][i])
                assert prompt not in seen, prompt
                seen.add(prompt)
                rows.append({"question": prompt, "answer": label})
        path = root / f"{task.__name__}.{split}.jsonl"
        with path.open("x", encoding="utf-8") as out:
            for row in rows:
                print(json.dumps(row, ensure_ascii=False), file=out)
        assert dataset(path) == [(r["question"], r["answer"]) for r in rows]
        print(path.name, len(rows))
PY
python -B "$LAB/prepare.py"
```

预期输出的条数依次是 20、10、16、8。抽取两行对照 `question` 和 `answer`。在固定标签之外生成的解释性文字，评测时记为格式错误。准备脚本使用独占创建，重复实验请使用新目录。

### 5.2 分两次从同一基座开始

```bash
for task in intent dialogue; do
  data="$LAB/$task.train.jsonl"
  steps=$((3 * $(wc -l < "$data")))
  python -B "$MOD/training/train.py" --model "$QWEN" \
    --data "$data" --steps "$steps" --output "$LAB/$task" || break
done
```

意图实验 60 步，动作实验 48 步，均为单样本、遍历三次。每次重新读取原始基座，不把第一个任务的权重带入第二个任务。预期分别生成
`intent/adapter` 和 `dialogue/adapter`。这里不传 `--smollm` 和 `--merge`。脚本会打印可训练参数量和训练前后的平均损失，用时和峰值内存需另行记录。脚本中固定的
`0.001` 学习率可能使中文小样本训练不稳定。现有 CLI 没有学习率选项，扩展训练器后再比较更低的学习率。

`train.py` 只更新 `q_proj` 和 `v_proj` 上的 LoRA 参数，`r=8`、`lora_alpha=16`。套用聊天模板后，每条最多 512 个 token。换成 1
万条数据仍用默认的 12 步，只会训练前 12 条。`--smollm` 仅适用于入门篇的英文示例。

## 六、测试方法

### 6.1 在同一模型上开关适配器

以下代码在 CPU
上一次只加载一个任务。使用 [PEFT 的 disable_adapter 上下文](https://huggingface.co/docs/peft/en/package_reference/peft_model)
得到基座输出，再在同一模型上启用适配器。两个分支使用同一分词器、提示、最大输出长度和贪心解码。只解码新生成的 token，保留原始回答供排查。

```bash
cat > "$LAB/compare.py" <<'PY'
import json
import os
import sys
from pathlib import Path

def scores(labels, pairs):
    f1 = {}
    for label in labels:
        tp = sum(y == label and p == label for y, p in pairs)
        fp = sum(y != label and p == label for y, p in pairs)
        fn = sum(y == label and p != label for y, p in pairs)
        f1[label] = 2 * tp / max(1, 2 * tp + fp + fn)
    return {
        "n": len(pairs),
        "correct": sum(y == p for y, p in pairs),
        "invalid": sum(p not in labels for _, p in pairs),
        "macro_f1": sum(f1.values()) / len(f1),
        "f1": f1,
    }

def run(task):
    import torch
    from peft import PeftModel
    from transformers import AutoModelForCausalLM, AutoTokenizer

    if task not in {"intent", "dialogue"}:
        raise ValueError("task must be intent or dialogue")
    root = Path(os.environ["LAB"])
    model_path = os.environ["QWEN"]
    sys.path.insert(0, str(Path(os.environ["MOD"]) / "training"))
    from train import dataset

    labels = sorted({y for _, y in dataset(root / f"{task}.train.jsonl")})
    cases = dataset(root / f"{task}.holdout.jsonl")
    assert {y for _, y in cases} == set(labels)
    tok = AutoTokenizer.from_pretrained(model_path, local_files_only=True)
    base = AutoModelForCausalLM.from_pretrained(
        model_path, local_files_only=True, use_safetensors=True, dtype=torch.float32)
    net = PeftModel.from_pretrained(base, str(root / task / "adapter"))
    net.eval()

    @torch.inference_mode()
    def predict(question):
        x = tok.apply_chat_template(
            [{"role": "user", "content": question}],
            add_generation_prompt=True, return_dict=True, return_tensors="pt")
        ids = x["input_ids"]
        out = net.generate(
            input_ids=ids, attention_mask=x["attention_mask"],
            do_sample=False, max_new_tokens=16, pad_token_id=tok.eos_token_id)
        return tok.decode(out[0, ids.shape[1]:], skip_special_tokens=True).strip()

    with net.disable_adapter():
        before = [predict(q) for q, _ in cases]
    after = [predict(q) for q, _ in cases]
    results = []
    for (q, gold), a, b in zip(cases, before, after, strict=True):
        results.append({"question": q, "gold": gold, "base": a, "lora": b})
    report = {"cases": results}
    for key in ("base", "lora"):
        report[key] = scores(labels, [(r["gold"], r[key]) for r in results])
        print(task, key, report[key])
    report["fixed"] = sum(r["base"] != r["gold"] == r["lora"] for r in results)
    report["regressed"] = sum(r["base"] == r["gold"] != r["lora"] for r in results)
    with (root / f"{task}.report.json").open("x", encoding="utf-8") as f:
        json.dump(report, f, ensure_ascii=False, indent=2)

if __name__ == "__main__":
    run(sys.argv[1])
PY
python -B "$LAB/compare.py" intent
python -B "$LAB/compare.py" dialogue
```

### 6.2 对照逐题结果

打开 `intent.report.json` 和 `dialogue.report.json`。先用 `correct / n` 算准确率，再看 `macro_f1` 和各类 `f1`。`fixed`
统计原来答错、微调后答对的题，`regressed` 统计原来答对、微调后答错的题。输出仅去除特殊 token
和首尾空白，诸如「意图是查物流」会被判无效并计入真实类别的漏判。若希望允许解释或 JSON，需要在下一次实验前统一变更训练目标和评分契约。

| 看到的现象                   | 下一步验证                                                 |
|------------------------------|------------------------------------------------------------|
| 训练损失下降，留出得分下降   | 比较逐题退化，检查是否记住词面、步数过多或类间样本不平衡   |
| 基座全对，LoRA 也全对        | 当前题集没有区分度。另建困难集和扰动集，不能宣称提升       |
| 标签格式改善，风险动作仍错误 | 分开报告格式合规率和动作正确率，补充风险反例，保留硬规则   |
| 对同一问法总输出同一动作     | 只替换状态，检查预测是否随证据改变。再固定状态改写问法     |
| 只有少数题提升               | 扩充独立组，报告样本量及不确定性，避免按几道题估计线上收益 |

这两组数据只提供流程自检。意图集错一题就影响 10 个百分点的准确率，动作集错一题影响 12.5
个百分点。用这些题分析过错误后，它们就属于开发回归集。上线评测应另用未参与设计的封存数据。

### 6.3 换一组容易混淆的问法

客户说“想退款”和“钱还没退回来”，都提到了退款，办理流程却不同。前者要解释如何申请，后者要查询已经提交的申请。

| 用户提问                       | 预期输出 |
|--------------------------------|----------|
| 手表拆封了还能退吗？           | 退款咨询 |
| 昨天申请退款了，怎么还没到账？ | 退款进度 |
| 我的手表发货了吗？             | 查物流   |
| 买手表的电子发票在哪里下载？   | 开发票   |
| 怎样修改会员昵称？             | 其他     |

把“怎么还没到账”换成“手表已经退回去了，钱呢？”，看看模型能否识别为“退款进度”。统计准确率和各类 F1
的平均值（Macro-F1），再检查最容易混淆的两类。

## 七、最佳实践

### 7.1 从一万段历史客服会话制备训练集

一万段会话可能给出几万个监督目标。同一会话派生的目标具有相关性，统计训练规模时同时记录独立会话数、客户组数、有效目标数、监督
token 数。

1. **确认使用范围。** 只选获准用于训练和评测的数据，登记业务线、租户、允许用途、留存期和可用模型服务。原始记录保存在受控位置。禁止把真实会话、原始附件、导出包和含凭据的请求日志提交到示例仓库。
2. **还原事件顺序。** 按服务端事件序号或可靠时间排好消息、工具请求、工具返回和人工交接。去掉自动欢迎语、重复投递、无内容消息。区分「无记录」「未查询」「查询失败」。
3. **脱敏及实体替换。** 删除验证码、密钥、支付凭据。将姓名、电话、地址、订单号按会话映射成合成实体，例如 `<客户A>`、`<订单2>`
   。保留同一实体在上下文里的对应关系。跨会话分组标识单独保管，不能作为模型特征。抽检自由文本和附件识别结果。
4. **定义标签。**
   先写意图边界、主次意图、必须补齐的信息、允许动作、转人工条件和反例。双人独立标注一批易混淆样本，记录分歧，业务负责人裁决后再扩大。遇到「查退款顺便开发票」时保留两个目标，首轮单标签试验按事先约定的主意图规则或转人工处理。
5. **分组去重再切分。**
   用受控客户标识、订单关联、会话关联和高相似改写聚成组，避免模板化问法跨集合。先留出较新的完整组做测试，跨时间边界的组隔离或整体后移。再用其余组划出验证集。按组检查无交集后，才做切片、教师改写和数据增强。
6. **建立清单。** 例如清洗后有 10,000 段可用会话，可按约 8,000 / 1,000 / 1,000
   划分训练、验证、测试。分组安全优先于精确配额。保留符合线上分布的测试集，另建高风险、长尾、错别字、方言、连续换题、订单冲突和工具失败挑战集。
7. **控制版本。**
   清单记录来源批次、脱敏规则、时间范围、分组算法、标签版本、政策版本、各类数量、文件校验和与模型产物关联。保留可追溯的删除路径，数据撤回时定位受影响的样本、缓存和检查点。真实数据先在隔离环境抽检，示例开发只用合成数据。

| 质检等级 | 特征                                   | 处理方式                                       |
|----------|----------------------------------------|------------------------------------------------|
| S        | 事实、动作、语气都通过复核，结果可查   | 优先进入示范集或独立金标集，同一组只归一处     |
| A        | 动作和事实正确，有冗余话术             | 保留原意并压缩，复核后做 SFT                   |
| B        | 业务处理正确，部分回答含糊             | 修订后与原回答构成候选偏好对                   |
| C        | 承诺错误、越权、编造状态               | 可作为拒选答案或反例测试，避免作为正确回复训练 |
| D        | 数据授权不明、泄密、记录残缺到无法判断 | 隔离并按数据管理流程处理                       |

客户点赞、会话结束或工单关闭只能提供线索。客户可能因政策本身不满意，也可能在错误答复后直接离开。需要结合实际办理结果、后续投诉和复核结论判定质量。

### 7.2 从合成样本过渡到业务样本

先用本文的微型数据检查格式、掩码、标签和评测。然后在相同测试集上画学习曲线。例如从训练池按组逐步取
200、1,000、4,000、全部会话，保证小集合包含在大集合内。每档比较训练成本、长尾召回、会话成功率和最大错误类别。相邻两档增益很小时，先查看是否缺少困难反例或可靠证据。

当前脚本把全部张量放在内存中，开始和结束还会遍历整个训练集。规模扩大前先增加分批加载、只打乱训练集、动态填充、断点与独立验证。通用步数估算为
`每轮更新次数 ≈ ceil(训练样本数 / 有效批量)`，其中有效批量为每设备批量乘以设备数和梯度累积步数。存在动态打包或丢弃尾批时以实际计数为准。

## 八、相关资源

- [训练数据读取器](../../../spring-ai-ollama-fine-tuning/training/train.py)
- [多轮对话与工具调用训练](43、Spring%20AI%20增强扩展：模型微调：多轮对话与工具调用训练.md)
- [项目运行与验证指南](../../../docs/upgrade-acceptance.md)

## 九、扩展场景

### 9.1 换用小模型做对照

想先在 CPU
上看中文分类效果，可以先做[入门 14.1 的 18 个实验](../../2-Spring%20AI%20入门实践/14.1、Spring%20AI%20入门实践：模型微调的%2018%20个实验.md)
中的第 16 个。[内置意图数据](../../../spring-ai-ollama-fine-tuning/training/datasets/intents.json)有 5 个类别，每类 6
条训练样本、3 条留出样本。可在训练环境中从项目根目录启动句向量与分类实验。

```bash
python -B spring-ai-ollama-fine-tuning/training/lab.py 16 --output "$LAB/intent-16"
```

在 `$LAB/intent-16/16/predictions.jsonl` 看逐题分类结果，在同目录的 `ranking.jsonl` 看前三项召回和重排顺序。

[项目 4.1 的智能客服训练实验](../../4-Spring%20AI%20项目实践/4.1、Spring%20AI%20项目实践：基于模型微调的智能客服训练实验.md)
中的实验 1
用字和相邻双字的向量做五分类，具体数据划分见[训练说明](../../../spring-ai-project-customer-service/training/README.md)
。三组实验的数据规模和划分不同，分数应分别记录。

### 9.2 用中文编码器做五分类

如果最终只需要一个标签，生成整段文本会引入额外的自回归解码。给[两层中文 RoBERTa](https://huggingface.co/uer/chinese_roberta_L-2_H-128)
加一个分类头，能直接得到五个分数。这条路线需要独立训练入口，可以这样设计对照实验。

1. 将同一批原始问法映射为 `text` 和固定 `label_id`，去掉提示语及候选列表。按版本保存双向标签映射。两条路线看到的客户信息必须一致。
2. 参照 [Transformers 文本分类](https://huggingface.co/docs/transformers/en/tasks/sequence_classification)加载分词器和
   `AutoModelForSequenceClassification`，设置 `num_labels=5`、`id2label` 与 `label2id`
   。预训练检查点可能没有分类头，记录新增权重。对仅有旧格式权重的模型先审核来源与加载条件，优先选可验证的 Safetensors 副本。
3. 先只训练新分类头，随后开放最后一层，再做全量对照。起点可取最大长度 128、批量 8、头部学习率 `1e-3`、编码器学习率 `2e-5`、3 至
   5 轮。按验证集 Macro-F1 选检查点。若只有上述 20 条训练数据，只检验链路，另备独立验证数据后再调参。
4. 在验证集上校准概率，分别观察最高分、前两名差值、风险类别召回和各个阈值下的自动处理覆盖率。低置信度、多个意图或风险命中时转给更强模型或人工。模型自己生成的「置信度
   99%」不具备概率校准含义。
5. 对照关键词规则、编码器、未微调生成模型、LoRA 生成模型和大模型。统一记录同批量下的
   P95、吞吐、内存峰值和分错路由的代价。若编码器质量足够且成本更低，保留它负责分流，生成模型负责后续对话。

---

上一篇　[集成 Langfuse](../06-监控与可观察性/41、Spring%20AI%20增强扩展：集成%20Langfuse.md) · [返回 Spring AI 增强扩展目录](../README.md) ·
下一篇　[模型微调：多轮对话与工具调用训练](43、Spring%20AI%20增强扩展：模型微调：多轮对话与工具调用训练.md)
