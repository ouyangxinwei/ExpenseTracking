# 第二阶段执行路线图：公共契约与工程结构

状态：进行中；Batch 1 已建立第一批契约草案，UUID 字符串 ID 已获用户确认并进入全仓同步；工程尚未创建。

## 阶段目标

把正式架构基线转化为机器可校验的公共契约和可执行的工程结构方案。

## 工作批次

### Batch 1：公共基础规则（当前）
- JSON Schema 标准和契约目录策略。
- ID、金额、币种、日期、审计时间。
- 错误对象、错误码和版本兼容规则。
- 跨模块事务边界。

交付：已建立 `docs/contracts/` 下公共规范、错误码目录、事务边界说明和首批草案 Schema。

### Batch 2：核心业务契约
- Transaction 创建、更新、删除、只读查询。
- Category 查询、校验和停用。
- Statistics 月度汇总、分类汇总和趋势。
- Budget 与 Data Management 后续模块的扩展契约边界。

交付：每个用例的 Request/Response JSON Schema、错误映射和样例。

### Batch 3：契约评审与冻结
- UUID 字符串 ID 已确认，并已同步至首批相关契约 Schema 与数据库逻辑模型。
- 继续解决审计时间格式等剩余待决事项。
- 校验 Schema 可解析、示例通过 Schema。
- 明确兼容性规则和版本策略。
- 用户批准首批契约基线。

### Batch 4：工程结构定稿
- 确定 Application Orchestration 的物理位置。
- 确定 Gradle 子模块数量和依赖矩阵。
- 确定模块内部目录和 API 可见性。
- 形成 settings.gradle.kts / build.gradle.kts 的规划清单（此时仍可先不写代码）。

### Batch 5：工程骨架（需另行进入实施）
- 创建 Gradle 工程和模块空壳。
- 加入 JSON Schema 校验任务。
- 加入模块依赖边界检查。
- 建立最小可构建基线。

## 当前待决事项

1. UUID ID 已确认；检查所有业务主键、外键、契约字段和数据库 Schema 是否一致。
2. 审计时间：UTC RFC 3339 字符串，还是 UTC epoch milliseconds。
3. JSON Schema 唯一权威目录：当前采用 `docs/contracts/`，后续评估是否需迁移。
4. 错误对象是否采用 code/messageKey/details/retryable，是否增加 correlationId。
5. Application Orchestration 首期放在 `:app`，还是单独 Gradle 模块。
6. Feature 模块是否先按业务模块各自建立 Gradle 子模块，是否需要 API/Impl 双模块。

## 退出条件

- 首批公共契约已获得用户确认并冻结。
- 工程结构依赖无环且与批准架构一致。
- 模块目录、所有权和交接要求明确。
- 未确认事项有明确负责人和决策时间点。
