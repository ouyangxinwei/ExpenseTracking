# ExpenseTracking 总体架构资料集

本目录构成 ExpenseTracking 的总体架构设计资料集。八份资料相互配套，作为后续模块独立开发、并行协作和技术迁移的设计基线。

**当前状态：正式架构基线（2026-12-11 用户确认）。** 八份资料中的总体架构、核心模块关系、模块独立方式、跨语言契约原则和工程拆分策略已获用户批准。尚未确认的领域细节仍单独标记为待决。

## 八份总体设计资料

| 编号 | 文档 | 解决的问题 |
|---|---|---|
| 01 | [总体架构蓝图](01-OVERALL-ARCHITECTURE.md) | 系统整体由哪些层次构成，采用什么架构 |
| 02 | [业务主线与核心流程](02-BUSINESS-FLOWS.md) | 用户从记账到查询、统计的完整业务闭环 |
| 03 | [模块目录、职责与数据所有权](03-MODULE-CATALOG.md) | 每个模块做什么、不做什么、拥有哪些数据 |
| 04 | [模块依赖关系与分层规则](04-DEPENDENCY-MODEL.md) | 模块如何调用、依赖方向和禁止关系 |
| 05 | [跨模块接口与语言无关契约](05-CONTRACT-STANDARDS.md) | 模块之间如何约定输入、输出、错误和版本 |
| 06 | [领域模型、数据所有权与持久化边界](06-DOMAIN-DATA-MODEL.md) | 业务数据含义、数据所有权及数据库边界 |
| 07 | [技术适配边界与语言迁移策略](07-TECHNOLOGY-ADAPTERS-AND-MIGRATION.md) | Kotlin/Android/Room 如何隔离，未来如何替换 |
| 08 | [模块独立开发、集成与架构治理](08-MODULE-DELIVERY-AND-GOVERNANCE.md) | 如何分配给不同人员、并行开发、集成和变更 |

## 核心模块审查

- [核心模块与依赖关系审查报告](CORE-MODULE-REVIEW.md)：重点审查 Transaction、Category、Statistics 的边界与依赖，提出 Application Orchestration 协调方案。

## 配套资料

- [架构差距分析](../ARCHITECTURE_GAP_ANALYSIS.md)：当前仓库与目标架构的差距、风险和待办。
- [现有开发设计书](../DEVELOPMENT_DESIGN.md)：产品范围、MVP 和原始技术方案。
- [开发与代码规范](../DEVELOPMENT_RULES.md)：编码、数据、交付和架构约束。
- [数据库逻辑结构](../../database/schema.json)：当前数据库逻辑 Schema。
- [AI 开发指引](../../AGENTS.md)：后续 AI 任务入口。

## 文档使用规则

1. 先阅读本目录 01–04，理解整体架构、业务主线、模块和依赖。
2. 开发某个模块前，必须阅读 03、04、05、06、08。
3. 涉及技术选型或迁移时，阅读 01、05、07。
4. 八份资料中已批准的架构决策是后续设计和开发的强制依据；旧设计书/规范如有冲突，应按本基线同步。
5. 个别业务细节和契约细节仍可能标记为待决；不得把未决项擅自解释为已批准。
6. 架构基线仅代表设计已批准，不代表工程结构、模块代码、构建或测试已经完成。


## 正式架构批准记录

- 批准日期：2026-12-11
- 批准范围：总体架构、核心模块关系、模块独立程度、跨语言接口原则、工程拆分策略。
- 架构基线：模块化单体 + 领域分层 + Application Orchestration；Transaction 与 Category 独立；Statistics 仅依赖 Transaction 只读查询契约；业务模块垂直切片；语言无关 JSON 契约；先逻辑模块后 Gradle 拆分。
- 补充意见：无。
- 详细决策与未决事项：以 01–08 各文档为准。


## 第二阶段资料

- [公共契约设计](../contracts/README.md)：模块间 JSON 契约、基础数据规则和错误标准。
- [工程结构规划](../engineering/PROJECT-STRUCTURE.md)：逻辑目录、Gradle 候选映射与模块内部结构。
- [模块所有权与依赖矩阵](../engineering/MODULE-OWNERSHIP-AND-DEPENDENCIES.md)：模块数据所有权和允许依赖。
- [第二阶段路线图](../engineering/PHASE-2-ROADMAP.md)：公共契约和工程结构的分批交付计划。
