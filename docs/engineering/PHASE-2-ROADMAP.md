# 第二阶段执行路线图：公共契约与工程结构

状态：设计阶段已完成；首批公共契约 v1.0 已冻结，Gradle 工程结构已定稿；工程尚未创建。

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
- 已逐份解析首批 JSON Schema，JSON 语法检查通过；完整 Draft 2020-12 Validator 和 format assertion 尚未运行，示例验证仍是工程骨架阶段待办。
- 明确兼容性规则和版本策略。
- 用户批准首批契约基线。

### Batch 4：工程结构定稿（已完成）
- 已定稿 8 个 Gradle 子模块及各自职责。
- Application Orchestration 和 Room Database Composition Root 放在 :app。
- 已确定模块依赖矩阵、Feature 内部目录、公开 API 和 DAO 装配规则。
- 详细基准见 GRADLE-STRUCTURE.md。

### Batch 5：工程骨架（等待用户明确授权）
- 创建 Gradle 工程和模块空壳。
- 加入 JSON Schema 校验任务。
- 加入模块依赖边界检查。
- 建立最小可构建基线。

## 当前待决事项

- 工程创建时确认应用包名、minSdk/targetSdk 和当时稳定版 Android/Kotlin/Compose/Room 工具链。
- 工程创建时选择并配置 JSON Schema 校验工具，确保 Draft 2020-12 与 format assertion 均启用。
- 首批范围之外的 Transaction 更新/删除、Category 管理、Statistics 分类汇总/趋势等契约，按功能开发顺序另行设计。

## 退出条件

- 首批公共契约 v1.0 已冻结。
- Gradle 结构和依赖矩阵已定稿，逻辑依赖无环。
- 模块目录、所有权和交接要求明确。
- 工程骨架尚未实施，等待用户另行授权。
