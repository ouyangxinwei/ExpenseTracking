# 跨模块错误契约与错误码目录

状态：设计提案；错误码冻结前需模块负责人评审。

## 1. 统一错误对象

```json
{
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
- details：可选结构化上下文，不得包含密码、敏感数据或内部堆栈。
- retryable：是否可安全重试；业务校验错误通常为 false。

## 2. 错误码命名

格式：MODULE_CATEGORY_REASON，全大写蛇形命名。错误码发布后不得随意改变含义。

## 3. 第一批候选错误码

| 模块 | 错误码 | 含义 | 通常可重试 |
|---|---|---|---|
| Transaction | TRANSACTION_VALIDATION_AMOUNT_INVALID | 金额必须大于零 | 否 |
| Transaction | TRANSACTION_RESOURCE_NOT_FOUND | 流水不存在 | 否 |
| Transaction | TRANSACTION_CONFLICT_VERSION_MISMATCH | 更新版本冲突 | 视场景 |
| Category | CATEGORY_RESOURCE_NOT_FOUND | 分类不存在 | 否 |
| Category | CATEGORY_VALIDATION_INACTIVE | 分类已停用 | 否 |
| Category | CATEGORY_VALIDATION_TYPE_MISMATCH | 分类类型与流水类型不匹配 | 否 |
| Statistics | STATISTICS_VALIDATION_PERIOD_INVALID | 统计期间无效 | 否 |
| DataManagement | IMPORT_SCHEMA_UNSUPPORTED | 导入文件版本不支持 | 否 |
| Infrastructure | STORAGE_OPERATION_FAILED | 本地存储操作失败 | 视故障类型 |

## 4. 错误映射责任

- 业务模块产生本模块领域错误。
- Application Orchestration 将跨模块失败映射为用例级结果，不吞掉原始错误语义。
- Presentation 根据 messageKey 显示本地化文案。
- 不把 SQL 异常、Room 异常或堆栈直接暴露为公共错误契约。

## 5. 待冻结事项

需确认错误对象是否采用上述四字段、是否增加 correlationId，以及错误码是否由单一总目录维护。首期建议统一目录，模块负责维护各自命名空间。
