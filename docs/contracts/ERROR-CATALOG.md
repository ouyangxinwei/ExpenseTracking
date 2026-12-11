# 跨模块错误契约与错误码目录

状态：首批公共错误契约 v1.0 已冻结（2026-12-11）。错误码新增或语义变更须按契约变更流程评审。

## 1. 统一错误对象

```json
{
  "contractVersion": "1.0",
  "code": "TRANSACTION_VALIDATION_AMOUNT_INVALID",
  "messageKey": "transaction.amount.invalid",
  "details": {
    "field": "amountMinor"
  },
  "retryable": false
}
```

字段定义：
- code：稳定、机器可读的错误码，不随 UI 语言变化。
- messageKey：本地化消息键；具体文本由 Presentation 层提供。
- details：可选结构化对象，不得包含密码、敏感数据或内部堆栈。
- retryable：是否可安全重试；业务校验错误通常为 false。

## 2. 错误码命名

格式：MODULE_CATEGORY_REASON，全大写蛇形命名。错误码发布后不得随意改变含义。

## 3. 首批错误码注册表

| 模块 | 错误码 | 含义 | 通常可重试 |
|---|---|---|---|
| Transaction | TRANSACTION_VALIDATION_AMOUNT_INVALID | 金额必须大于零 | 否 |
| Transaction | TRANSACTION_RESOURCE_NOT_FOUND | 流水不存在 | 否 |
| Transaction | TRANSACTION_CONFLICT_VERSION_MISMATCH | 更新版本冲突 | 视场景 |
| Category | CATEGORY_RESOURCE_NOT_FOUND | 分类不存在 | 否 |
| Category | CATEGORY_VALIDATION_INACTIVE | 分类已停用 | 否 |
| Category | CATEGORY_VALIDATION_TYPE_MISMATCH | 分类类型与流水类型不匹配 | 否 |
| Statistics | STATISTICS_VALIDATION_PERIOD_INVALID | 统计期间无效 | 否 |
| DataManagement | DATA_MANAGEMENT_IMPORT_SCHEMA_UNSUPPORTED | 导入文件版本不支持 | 否 |
| Infrastructure | INFRASTRUCTURE_STORAGE_OPERATION_FAILED | 本地存储操作失败 | 视故障类型 |

## 4. 错误映射责任

- 业务模块产生本模块领域错误。
- Application Orchestration 将跨模块失败映射为用例级结果，不吞掉原始错误语义。
- Presentation 根据 messageKey 显示本地化文案。
- 不把 SQL 异常、Room 异常或堆栈直接暴露为公共错误契约。

## 5. v1.0 冻结决定

- 对象字段：`code`、`messageKey`、可选 `details`、`retryable`；前三项中 `details` 可省略，其余字段必填。
- 不加入 `correlationId`：首期为同进程本地模块调用，不需要在业务错误契约中加入分布式追踪字段。未来跨进程/远程 API 可在传输封装层增加关联标识。
- 本目录为统一错误码注册表，各模块维护自己的命名空间。
- 未知错误码必须可作为字符串接收；调用方不得因未识别错误码而崩溃。
