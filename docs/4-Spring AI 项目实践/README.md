# Spring AI 项目实践

## 文章目录

本系列共 7 篇，按学习顺序排列。

| 篇号 | 文章 | 主要内容 |
|---|---|---|
| 1 | [自然语言转 SQL 与酒店推荐](1、Spring%20AI%20项目实践：自然语言转%20SQL%20与酒店推荐.md) | 自然语言转 SQL、酒店推荐入口 |
| 2 | [基于 Spring AI 的综合评价与教师、家长寄语生成](2、Spring%20AI%20项目实践：基于%20Spring%20AI%20的综合评价与教师、家长寄语生成.md) | 提示词、教师评语和家长寄语 |
| 3 | [基于 Spring AI 的小学生成长分析系统](3、Spring%20AI%20项目实践：基于%20Spring%20AI%20的小学生成长分析系统.md) | 成长数据分析与前端展示 |
| 4 | [基于 Spring AI 和微调小模型的智能客服系统](4、Spring%20AI%20项目实践：基于%20Spring%20AI%20和微调小模型的智能客服系统.md) | 意图识别、多轮对话、工具调用与人工转接 |
| 4.1 | [基于模型微调的智能客服训练实验](4.1、Spring%20AI%20项目实践：基于模型微调的智能客服训练实验.md) | 六个客服训练实验、模型评测和成本分析 |
| 5 | [Spring AI Gateway 开源项目实践](5、Spring%20AI%20项目实践：Spring%20AI%20Gateway%20开源项目实践.md) | 路由、限流、配置管理和监控 |
| 6 | [基于 Spring AI、延迟消息与 Tools 实现定时工具调用](6、Spring%20AI%20项目实践：基于%20Spring%20AI、延迟消息与%20Tools%20实现定时工具调用.md) | 延迟消息、定时任务与工具调用 |

## 智能客服学习顺序

先读[模型微调实战](../2-Spring%20AI%20入门实践/14、Spring%20AI%20入门实践：基于%20SmolLM2%20和%20LoRA%20实现模型微调.md)和[18 个微调实验](../2-Spring%20AI%20入门实践/14.1、Spring%20AI%20入门实践：模型微调的%2018%20个实验.md)。运行智能客服系统的规则模式后，完成配套训练实验，再回到智能客服系统第 5.3 节验证模型效果。

## 本仓库示例模块

| 名称 | 代码路径 | 说明 |
|------|----------|------|
| 自然语言转 SQL 与酒店推荐 | [`spring-ai-sql`](../../spring-ai-sql/)、[`spring-ai-project-hotel-recommend`](../../spring-ai-project-hotel-recommend/) | 酒店推荐目前仅有入口 |
| Spring AI 与 PostgresML（可选扩展） | [`spring-ai-postgresml`](../../spring-ai-postgresml/) | 可与自然语言转 SQL 案例对照阅读 |
| 智能客服系统与训练实验 | [`spring-ai-project-customer-service`](../../spring-ai-project-customer-service/) | [训练说明](../../spring-ai-project-customer-service/training/README.md) |

## 网关与大型工程（monorepo 内、非 `spring-ai-examples` 子路径）

| 名称 | 代码路径 | 说明 |
|------|----------|------|
| Spring AI Gateway 开源项目实践 | `spring-ai-gateway/`（工作空间根目录） | LLM API 网关；与教程示例分离 |

## 待建设或仅外部参考（无 `spring-ai-examples` 专用模块）

| 名称 | 状态 | 备注 |
|------|------|------|
| 基于 Spring AI、延迟消息与 Tools 实现定时工具调用 | 待建设 | 需独立示例或引用外部仓库后再挂链接 |
| 基于 Spring AI 的小学生成长分析系统 | 外链 / 待建设 | 见团队 wiki 或产品文档 |
| 基于 Spring AI 的综合评价与教师、家长寄语生成 | 外链 / 待建设 | 同上 |

## 相关目录

[文档总目录](../README.md) · [基础教程](../1-Spring%20AI%20基础教程/README.md) · [入门实践](../2-Spring%20AI%20入门实践/README.md) · [增强扩展](../3-Spring%20AI%20增强扩展/README.md)
