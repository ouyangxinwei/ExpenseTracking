# 第二阶段执行路线图：公共契约与工程结构

状态：**方案调整，等待进入实施（2026-12-11）**。公共契约与 Gradle 结构设计已完成；8 模块骨架和契约校验入口已创建；首次本地构建待完成。下一阶段不再并行扩展模块，而是按[最小端到端业务闭环实施计划](MINIMUM-END-TO-END-MVP-PLAN.md)先完成一条支出记账闭环。

## 阶段目标

把正式架构基线转化为机器可校验的公共契约和可执行的工程结构方案。

## 工作批次

### Batch 1：公共基础规则（已完成）
- 已确定 JSON Schema Draft 2020-12 和 docs/contracts/ 唯一权威目录。
- 已确定 UUID、金额、币种、业务日期和 UTC RFC 3339 固定毫秒审计时间。
- 已冻结错误对象、首批错误码和版本兼容规则。
- 已明确跨模块事务边界。

交付：已建立 `docs/contracts/` 下公共规范、错误码目录、事务边界说明和首批 v1.0 Schema。

### Batch 2：核心业务契约（首批范围已完成）
- 已冻结 Transaction 创建与只读事实查询契约。
- 已冻结 Category 分类校验契约。
- 已冻结 Statistics 月度汇总查询契约。
- Transaction 更新/删除、Category CRUD/停用、Statistics 分类汇总/趋势仍属于后续扩展批次。

交付：首批用例的 Request/Response JSON Schema、错误映射和样例已完成；未列入首批的用例保留后续。

### Batch 3：契约评审与冻结（已完成）
- UUID 字符串 ID 已确认并同步。
- UTC RFC 3339 固定毫秒审计时间已确认并同步。
- 首批 8 份业务 Schema、通用错误 Schema 和审计时间 Schema 已冻结为 v1.0。
- 已逐份解析首批 JSON Schema；GitHub Actions 的 Contract validation 工作流已成功运行（run #1，结论 success），执行 Draft 2020-12 meta-schema 检查、FormatChecker 和声明样例校验。
- 明确兼容性规则和版本策略。
- 用户批准首批契约基线。

### Batch 4：工程结构定稿（已完成）
- 已定稿 8 个 Gradle 子模块及各自职责。
- Application Orchestration 和 Room Database Composition Root 放在 :app。
- 已确定模块依赖矩阵、Feature 内部目录、公开 API 和 DAO 装配规则。
- 详细基准见 GRADLE-STRUCTURE.md。

### Batch 5：工程骨架（基础文件已建立，当前暂停）
- [x] 创建 Gradle settings、根构建配置和 Version Catalog。
- [x] 建立 8 个 Gradle 子模块及 Android Manifest。
- [x] 配置模块依赖方向和 Compose/Room/KSP 基础插件。
- [x] 建立最小 App Shell 与 Design System Theme 占位。
- [x] 加入 JSON Schema Draft 2020-12 + format assertion 校验脚本与 GitHub Actions（首次工作流运行成功）。
- [x] 加入 Gradle 模块依赖边界检查任务。
- [ ] 生成 Gradle Wrapper 脚本和 JAR。
- [ ] 在本地 JDK/Android SDK 环境完成首次 Gradle Sync/构建；本阶段不扩大为业务测试。

## 当前待决事项

- 生成并提交 Gradle Wrapper；首次本地构建后确认 AGP/Gradle/Kotlin/KSP 组合。
- 发布前确认当前暂定的 applicationId 与 minSdk 26。
- 明确 Room schema 导出和数据库迁移文件的目录策略。
- 首批范围之外的 Transaction 更新/删除、Category 管理、Statistics 分类汇总/趋势等契约，按功能开发顺序另行设计。

## 退出条件

- 首批公共契约 v1.0 已冻结。
- Gradle 结构和依赖矩阵已定稿，逻辑依赖无环。
- 模块目录、所有权和交接要求明确。
- 8 模块骨架已创建；Wrapper 和首次本地构建尚待完成。


## 方向调整记录（2026-12-11）

- 用户确认采用“先完成一条端到端最小业务闭环，证明技术方案和核心业务可正常工作，再逐步扩展”的路线。
- Step 1 从 Gradle Wrapper、首次构建和模块边界检查开始；随后只实现 App、Design System 最小范围、Category 和 Transaction。
- Statistics、Budget、Data Management、Settings 暂不开发业务功能。
- 首条闭环的完整步骤和验收标准见 [MINIMUM-END-TO-END-MVP-PLAN.md](MINIMUM-END-TO-END-MVP-PLAN.md)。
- 本次只记录决策与计划，未开始代码实施；开始实施仍按用户后续安排。
- 提交效率规则见 [PROJECT-STATUS-AND-COMMIT-REVIEW.md](PROJECT-STATUS-AND-COMMIT-REVIEW.md)。
