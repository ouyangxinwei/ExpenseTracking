# ExpenseTracking AI 开发指引

开始任务前阅读：

1. [总体架构资料集](docs/architecture/README.md)（八份总体设计资料）
2. [架构差距分析](docs/ARCHITECTURE_GAP_ANALYSIS.md)
3. [开发与代码规范](docs/DEVELOPMENT_RULES.md)
4. [开发设计书](docs/DEVELOPMENT_DESIGN.md)
5. [公共契约设计](docs/contracts/README.md)
6. [工程结构规划](docs/engineering/PROJECT-STRUCTURE.md)
7. [数据库 JSON 结构](database/schema.json)
8. [Gradle 工程结构定稿](docs/engineering/GRADLE-STRUCTURE.md)
9. [构建工具链基线](docs/engineering/BUILD-TOOLCHAIN.md)

执行约定：

- 所有日常开发直接在 `main` 分支，不创建功能分支，不要求 PR。
- 当前阶段开发优先，暂不安排测试；不得把未执行的测试描述为通过。
- 数据库表结构先更新 `database/schema.json`，再实现 Room 数据层。
- 修改范围保持最小；涉及架构、数据库和金额规则的重大决定先说明影响。
- 每批完成后汇报修改文件、功能状态、数据结构变化和未完成事项。


## 当前阶段：项目暂时暂停（2026-12-11）

- 当前只维护状态记录，不继续新增业务代码、模块交接包或工程配置。
- 暂停原因与提交效率复盘见 [PROJECT-STATUS-AND-COMMIT-REVIEW.md](docs/engineering/PROJECT-STATUS-AND-COMMIT-REVIEW.md)。
- 恢复开发前先确认提交策略：按一个完整、可审查的工作批次合并相关文件，避免每个文件单独形成一次提交；不为追求提交数量拆分工作。
- 用户明确恢复开发前，不自动继续 Gradle Wrapper、本地构建或业务模块实现。

## 已完成阶段：Gradle 工程骨架与模块交接准备

- 总体架构、首批公共契约 v1.0 和 8 模块 Gradle 结构均已获用户确认。
- 已在 main 建立 Gradle settings、根构建配置、Version Catalog、8 个 Android Gradle 子模块和最小 App Shell。
- 模块依赖以 docs/engineering/GRADLE-STRUCTURE.md 为准；禁止 Feature 依赖 :app，禁止访问其他模块内部 DAO、Entity、Repository、ViewModel 或 Composable。
- 根工程提供 validateContracts、verifyModuleBoundaries 和 checkArchitecture 任务；契约 Schema 权威来源仍是 docs/contracts/。
- 工具链基线见 docs/engineering/BUILD-TOOLCHAIN.md。当前暂定 applicationId 为 com.ouyangxinwei.expensetracking、minSdk 26；发布前复核。
- Gradle Wrapper 脚本/JAR 尚未提交；首次本地 Gradle Sync/构建尚未执行。
- 当前只完成骨架，不开始业务功能，除非用户另行安排模块开发。
- 开发继续直接在 main，不创建功能分支或 PR。
- 当前不安排应用单元/UI/集成测试；静态契约校验是独立的工程质量任务，不能描述为应用测试通过。
- 不得声称已完成构建、安装、运行或测试；只报告实际执行结果。
