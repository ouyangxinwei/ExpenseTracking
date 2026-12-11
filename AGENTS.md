# ExpenseTracking AI 开发指引

开始任务前阅读：

1. [总体架构资料集](docs/architecture/README.md)（八份总体设计资料）
2. [架构差距分析](docs/ARCHITECTURE_GAP_ANALYSIS.md)
3. [开发与代码规范](docs/DEVELOPMENT_RULES.md)
4. [开发设计书](docs/DEVELOPMENT_DESIGN.md)
5. [公共契约设计](docs/contracts/README.md)
6. [最小端到端业务闭环实施计划](docs/engineering/MINIMUM-END-TO-END-MVP-PLAN.md)
7. [工程结构规划](docs/engineering/PROJECT-STRUCTURE.md)
8. [数据库 JSON 结构](database/schema.json)
9. [Gradle 工程结构定稿](docs/engineering/GRADLE-STRUCTURE.md)
10. [构建工具链基线](docs/engineering/BUILD-TOOLCHAIN.md)

执行约定：

- 所有日常开发直接在 `main` 分支，不创建功能分支，不要求 PR。
- 先按 [最小端到端业务闭环实施计划](docs/engineering/MINIMUM-END-TO-END-MVP-PLAN.md)完成一条真实业务闭环，再扩展其他模块。
- 本次闭环必须执行必要的构建、运行和端到端验收；不得把未执行的测试描述为通过。
- 数据库表结构先更新 `database/schema.json`，再实现 Room 数据层。
- 修改范围保持最小；涉及架构、数据库和金额规则的重大决定先说明影响。
- 每批完成后汇报修改文件、功能状态、数据结构变化和未完成事项。


## 当前阶段：最小端到端闭环路线已确认（2026-12-11）

- 下一阶段先实现一条新增支出端到端闭环；详细步骤见 MINIMUM-END-TO-END-MVP-PLAN.md。
- 尚未开始代码实施；用户明确安排开始后，从 Step 1 工程基线验证开始。
- 暂停原因与提交效率复盘见 [PROJECT-STATUS-AND-COMMIT-REVIEW.md](docs/engineering/PROJECT-STATUS-AND-COMMIT-REVIEW.md)。
- 恢复开发前先确认提交策略：按一个完整、可审查的工作批次合并相关文件，避免每个文件单独形成一次提交；不为追求提交数量拆分工作。
- 不得跳过闭环验收，也不得同时启动其他业务模块。

## 已完成阶段：Gradle 工程骨架与模块交接准备

- 总体架构、首批公共契约 v1.0 和 8 模块 Gradle 结构均已获用户确认。
- 已在 main 建立 Gradle settings、根构建配置、Version Catalog、8 个 Android Gradle 子模块和最小 App Shell。
- 模块依赖以 docs/engineering/GRADLE-STRUCTURE.md 为准；禁止 Feature 依赖 :app，禁止访问其他模块内部 DAO、Entity、Repository、ViewModel 或 Composable。
- 根工程提供 validateContracts、verifyModuleBoundaries 和 checkArchitecture 任务；契约 Schema 权威来源仍是 docs/contracts/。
- 工具链基线见 docs/engineering/BUILD-TOOLCHAIN.md。当前暂定 applicationId 为 com.ouyangxinwei.expensetracking、minSdk 26；发布前复核。
- Gradle Wrapper 脚本/JAR 尚未提交；首次本地 Gradle Sync/构建尚未执行。
- 当前只完成骨架，业务代码尚未开始；开始实施后只按最小端到端闭环计划推进，不提前并行开发其他模块。
- 开发继续直接在 main，不创建功能分支或 PR。
- 第一条闭环需要执行范围受控的构建、运行和端到端验收；完整自动化测试体系可在闭环之后逐步补充。
- 不得声称已完成构建、安装、运行或测试；只报告实际执行结果。
