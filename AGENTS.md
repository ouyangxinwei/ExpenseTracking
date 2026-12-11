# ExpenseTracking AI 开发指引

开始任务前阅读：

1. [总体架构资料集](docs/architecture/README.md)（八份总体设计资料）
2. [架构差距分析](docs/ARCHITECTURE_GAP_ANALYSIS.md)
3. [开发与代码规范](docs/DEVELOPMENT_RULES.md)
4. [开发设计书](docs/DEVELOPMENT_DESIGN.md)
5. [公共契约设计](docs/contracts/README.md)
6. [工程结构规划](docs/engineering/PROJECT-STRUCTURE.md)
7. [数据库 JSON 结构](database/schema.json)

执行约定：

- 所有日常开发直接在 `main` 分支，不创建功能分支，不要求 PR。
- 当前阶段开发优先，暂不安排测试；不得把未执行的测试描述为通过。
- 数据库表结构先更新 `database/schema.json`，再实现 Room 数据层。
- 修改范围保持最小；涉及架构、数据库和金额规则的重大决定先说明影响。
- 每批完成后汇报修改文件、功能状态、数据结构变化和未完成事项。


## 当前阶段：公共契约设计与工程结构规划

- 总体架构已于 2026-12-11 正式获用户确认，八份架构资料是后续工作的强制依据。
- 首批公共契约 v1.0 已冻结，Gradle 工程结构已定稿；后续以 docs/contracts/README.md 和 docs/engineering/GRADLE-STRUCTURE.md 为执行基准。
- UUID 字符串 ID 已获用户确认，并已同步至公共契约与数据库逻辑 Schema。
- 审计时间已确定为 UTC RFC 3339 固定三位毫秒并以 Z 结尾；首批公共契约 v1.0 已冻结。
- 审计时间已确定为 UTC RFC 3339 固定三位毫秒并以 Z 结尾。
- 工程骨架仍未创建；只有用户明确要求进入实施阶段后才创建 Gradle/Kotlin 文件。
- 首批公共契约 v1.0 已冻结；工程结构定稿后，仍须等待用户明确要求才创建 Gradle 工程或实现业务功能。
- 所有日常开发继续直接在 main 分支，不创建功能分支，不要求 PR。
- 当前 main 未发现 App/Kotlin/Gradle 源代码；不得声称已经完成代码级架构验证、构建或测试。
