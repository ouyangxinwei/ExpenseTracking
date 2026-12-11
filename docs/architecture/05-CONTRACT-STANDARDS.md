# 05｜跨模块接口与语言无关契约规范

状态：正式架构基线（用户于 2026-12-11 确认；个别细节仍按文内待决项管理）。

## 1. 契约层级

1. 业务命令：请求改变业务状态，例如 CreateTransaction。
2. 业务查询：读取业务数据，例如 ListTransactions。
3. 数据契约：输入、输出、DTO、枚举、日期和金额单位。
4. 错误契约：稳定错误码、含义和恢复建议。
5. 事件契约：模块间需要通知业务事实时使用，首期可选。

JSON Schema 用于定义结构、类型、必填、可空、枚举、格式和约束；它不替代完整业务说明。必要时可为外部/跨进程 API 增加 OpenAPI，但当前不需要先建设 HTTP 服务。

## 2. 命名和版本

- 契约字段使用稳定、语言无关的命名；建议 lowerCamelCase JSON 字段。
- 契约必须有 contractVersion 或明确的文件版本。
- 兼容性优先：新增可选字段通常可兼容；删除字段、改变类型/单位/语义、收紧约束属于破坏性变更。
- 破坏性变更必须给出迁移方案、受影响模块和过渡期。
- 不以 Kotlin class 名称或包路径作为契约身份。

## 3. 基础数据约定

- ID：所有业务主键和跨模块引用统一使用 UUID 字符串；JSON Schema 使用 `type: string` 与 `format: uuid`，数据库也存储 UUID 字符串。禁止自增 Long 业务 ID。
- 金额：整数最小货币单位 + ISO 4217 currencyCode；明确币种小数位规则，不使用浮点。
- 日期：业务日期采用 ISO 8601 日期字符串（YYYY-MM-DD）；审计时间采用 UTC RFC 3339 字符串，固定三位毫秒并以 Z 结尾（YYYY-MM-DDTHH:mm:ss.SSSZ），二者不得混用。
- 收支类型：INCOME / EXPENSE。
- 可空：区分字段缺失与显式 null，并在每个契约中定义。
- 排序、分页、时间范围和币种过滤必须明确语义。
- 不把 Room Entity、DAO、Compose State、ViewModel、Flow 或 Android Context 暴露为契约。

## 4. 示例：创建流水命令

```json
{
  "contractVersion": "1.0",
  "amountMinor": 1280,
  "currencyCode": "JPY",
  "type": "EXPENSE",
  "categoryId": "550e8400-e29b-41d4-a716-446655440001",
  "transactionDate": "2026-12-11",
  "note": "Train"
}
```

以上仅示意契约形态；UUID 字符串 ID 标准已于 2026-12-11 获用户确认，示例值仅用于说明格式。

## 5. 错误契约

错误对象建议包含 code（稳定机器可读错误码）、messageKey（可本地化消息标识）、details（可选结构化字段）、retryable（是否可安全重试）。

候选错误码：
- VALIDATION_AMOUNT_INVALID
- VALIDATION_CATEGORY_NOT_FOUND
- VALIDATION_CATEGORY_TYPE_MISMATCH
- RESOURCE_NOT_FOUND
- CONFLICT_VERSION_MISMATCH
- IMPORT_SCHEMA_UNSUPPORTED
- STORAGE_OPERATION_FAILED

错误码需由模块目录统一登记，避免重复定义或含义漂移。

## 6. 事件契约（按需）

候选事件：TransactionCreated、TransactionUpdated、TransactionDeleted、CategoryDeactivated。事件至少包含 eventVersion、eventId、occurredAt、aggregateId。不得将 Kotlin Flow/Channel 或具体消息框架作为事件协议。

## 7. 契约变更流程

提出变更 → 列出兼容性与受影响模块 → 更新契约定义和示例 → 更新调用方/适配器 → 更新文档与版本记录。未经评审不得单方面破坏已发布契约。

## 8. 待确认项

- 已确认跨模块 ID 统一采用 UUID 字符串。
- 日期和审计时间的外部序列化格式已确认：业务日期 YYYY-MM-DD；审计时间 UTC RFC 3339 固定毫秒格式。
- 首期是否需要事件，还是仅使用模块查询接口。
- JSON Schema 唯一权威目录已确定为 docs/contracts/。

## 9. 正式架构基线与仍待决契约

用户于 **2026-12-11** 正式确认：采用模块化单体和 Application Orchestration；Transaction 与 Category 独立，Statistics 只依赖 Transaction 只读契约；模块采用垂直切片；跨模块使用语言无关 JSON 契约，不暴露 Kotlin/Room/Compose 类型；先确认逻辑边界，再决定 Gradle 子模块数量。

本文件第 1–7 节的契约原则据此成为强制基线。第 8 节中 UUID 字符串 ID 已通过后续独立决策于 2026-12-11 确认；审计时间序列化、事件使用方式及 Schema 组织方式仍待进一步决定。



## 10. 第二阶段契约草案

详细字段规范、错误码、跨模块事务边界和首批 JSON Schema 草案统一维护于 [docs/contracts](../contracts/README.md)。本文件定义架构原则，具体 Request/Response Schema 不应重复维护在本文件中。UUID 字符串 ID 已确认；审计时间格式仍保持草案状态。


## 11. 审计时间与首批契约冻结

用户于 2026-12-11 确认：审计时间统一为 UTC RFC 3339 字符串，固定三位毫秒并以 `Z` 结尾。通用 Schema 见 [audit-timestamp.schema.json](../contracts/common/v1/audit-timestamp.schema.json)。首批公共契约 v1.0 的范围、错误对象和冻结规则见 [contracts README](../contracts/README.md)。
