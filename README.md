# ExpenseTracking

个人记账与支出追踪 Android 应用。

本仓库用于该应用的需求、架构、数据库、页面、开发阶段和验收标准管理。开发以本仓库的设计文档为准；外部 GitHub 仓库仅作为技术学习和实现参考，不直接视为本项目代码或已实现功能。

## 文档导航

- [总体架构资料集](docs/architecture/README.md)：八份总体设计资料，覆盖总体架构、业务主线、模块职责、依赖、契约、数据、技术迁移和模块治理。
- [架构差距分析](docs/ARCHITECTURE_GAP_ANALYSIS.md)：当前仓库与目标架构的差距和待确认决策。

- [开发设计书](docs/DEVELOPMENT_DESIGN.md)：项目目标、功能范围、技术架构、数据模型、页面、业务规则、开发阶段和验收标准。
- [参考 GitHub 仓库与技术标准](docs/REFERENCE_REPOSITORIES.md)：三个记账业务项目、三个 Android 官方示例，以及 Kotlin 官方编码规范；包含参照重点、适用阶段和借鉴边界。
- [开发与代码规范](docs/DEVELOPMENT_RULES.md)：main-only 开发、开发优先暂缓测试、Kotlin / Compose 分层和数据安全约定。
- [AI 开发指引](AGENTS.md)：AI 编码任务的必读入口。
- [数据库 JSON 结构](database/schema.json)：数据库逻辑表结构的 JSON 基准，后续改表先更新此文件。

## 当前项目原则

- 总体架构、首批公共契约 v1.0 和 Gradle 结构已确认；8 模块 Gradle 骨架与契约校验入口已建立，业务功能尚未实现。

- 所有日常开发直接在 `main` 分支，不创建功能分支，不要求 PR。
- 当前阶段开发优先，暂不安排测试；未执行的测试必须如实标记，不得描述为通过。
- 数据库逻辑结构先维护在 `database/schema.json`，再同步实现 Room / SQLite 数据层；JSON 是结构定义文档，不替代 Room 数据库。

- 首期以 Android 本地离线记账为核心，不依赖网络服务。
- 使用 Kotlin、Jetpack Compose、MVVM、Room。
- 金额使用整数最小货币单位存储，避免浮点精度问题。
- 历史流水应保留；分类停用或删除不得破坏历史记录。
- MVP 先保证记录、查询和基础统计可靠，再扩展预算、图表、导出与备份。

## 状态（2026-12-11：暂时暂停）

项目当前尚未开始业务代码实施。方向已调整为先完成一条最小端到端支出记账闭环，再逐步扩展。具体步骤见[最小端到端业务闭环实施计划](docs/engineering/MINIMUM-END-TO-END-MVP-PLAN.md)。现有工程状态和提交效率复盘见[项目状态与提交效率复盘](docs/engineering/PROJECT-STATUS-AND-COMMIT-REVIEW.md)。


## 第二阶段：公共契约与工程结构

- [公共契约设计](docs/contracts/README.md)
- [工程结构规划](docs/engineering/PROJECT-STRUCTURE.md)
- [Gradle 工程结构定稿](docs/engineering/GRADLE-STRUCTURE.md)
- [模块所有权与依赖矩阵](docs/engineering/MODULE-OWNERSHIP-AND-DEPENDENCIES.md)
- [第二阶段执行路线图](docs/engineering/PHASE-2-ROADMAP.md)
- [构建工具链基线](docs/engineering/BUILD-TOOLCHAIN.md)
- [项目状态与提交效率复盘](docs/engineering/PROJECT-STATUS-AND-COMMIT-REVIEW.md)
- [最小端到端业务闭环实施计划](docs/engineering/MINIMUM-END-TO-END-MVP-PLAN.md)

首批公共契约 v1.0 已冻结，8 个 Gradle 模块已建立。下一阶段优先验证工程基线并实现最小端到端支出闭环；闭环通过前不并行扩展其他业务模块。
