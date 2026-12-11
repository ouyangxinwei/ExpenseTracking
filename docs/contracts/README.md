# 公共契约设计

状态：首批公共契约 v1.0 已冻结（2026-12-11）；后续扩展契约仍按路线图逐批设计。

## 目标

定义业务模块之间稳定、语言无关、可验证的输入输出。契约描述业务语义，不描述 Kotlin class、Room Entity、DAO、Compose State 或 Android API。

## 目录结构

```text
docs/contracts/
├─ README.md
├─ COMMON-CONTRACT-RULES.md
├─ ERROR-CATALOG.md
├─ CROSS-MODULE-TRANSACTION.md
├─ common/v1/
│  ├─ error.schema.json
│  └─ audit-timestamp.schema.json
├─ transaction/v1/
│  ├─ create-transaction.request.schema.json
│  ├─ create-transaction.response.schema.json
│  ├─ query-transaction-facts.request.schema.json
│  └─ query-transaction-facts.response.schema.json
├─ category/v1/
│  ├─ validate-category.request.schema.json
│  ├─ validate-category.response.schema.json
│  ├─ query-categories.request.schema.json
│  └─ query-categories.response.schema.json
└─ statistics/v1/
   └─ monthly-summary.query.schema.json
```

## 契约原则

1. JSON Schema Draft 2020-12 作为结构校验标准。
2. 每个契约都必须说明用途、字段语义、单位、可空规则、错误和版本。
3. 模块调用是同进程内的公开契约调用；首期不建设 HTTP 服务或微服务。
4. JSON 是跨模块边界的数据表达格式，不要求每次本地调用都必须进行网络传输。
5. 契约示例是设计草案，不代表相关功能已经实现。
6. 数据库 Schema 与模块契约分开维护；Room/SQLite 的主键类型不能自动决定跨模块 ID 格式。

## 当前设计提案

| 主题 | 推荐方案 | 状态 |
|---|---|---|
| JSON Schema | Draft 2020-12 | **标准已确认；Validator/format assertion 工具链待工程阶段配置** |
| 字段命名 | lowerCamelCase | 推荐 |
| ID | 全部业务 ID 统一使用 UUID 字符串；数据库也使用 UUID 字符串 | **已确认（2026-12-11）** |
| 交易日期 | ISO 8601 日期 YYYY-MM-DD | **已确认** |
| 审计时间 | UTC RFC 3339，固定三位毫秒并以 Z 结尾 | **已确认并冻结** |
| 金额 | 整数最小货币单位 + ISO 4217 currencyCode | **已确认** |
| 错误 | code + messageKey + 可选 details + retryable | **已确认并冻结** |
| 事件 | MVP 暂不引入，优先同步查询/命令 | 推荐 |
| 版本 | 首批 contractVersion 为 1.0；破坏性变更升级主版本 | **已确认并冻结** |

## 首批契约范围

- Transaction：创建流水请求/响应、只读事实查询请求/响应。
- Category：查询指定收支类型的启用分类；校验分类是否存在、启用且类型匹配。
- Statistics：按月份读取汇总请求/响应，不访问交易数据库。
- Application Orchestration：编排分类校验与流水写入。
- Error：跨模块稳定错误对象。

## 首批契约冻结范围

首批 v1.0 已冻结：Transaction 创建请求/响应、Transaction 只读事实查询请求/响应、Category 校验请求/响应、Statistics 月度汇总查询/响应，以及通用错误对象。冻结仅表示契约字段、类型、格式和语义基线确定，不代表功能已经实现。

首批冻结规则：UUID 字符串 ID；业务日期 YYYY-MM-DD；审计时间 UTC RFC 3339 固定毫秒格式；金额使用整数最小货币单位并携带 ISO 4217 币种；错误对象使用 code、messageKey、可选 details、retryable，不增加 correlationId；契约目录 `docs/contracts/` 是唯一权威位置。

本阶段仍不创建 Android/Gradle 工程或 Kotlin 类。

## 已冻结的 v1.0 Schema

- `transaction/v1/create-transaction.request.schema.json`
- `transaction/v1/create-transaction.response.schema.json`
- `transaction/v1/query-transaction-facts.request.schema.json`
- `transaction/v1/query-transaction-facts.response.schema.json`
- `category/v1/validate-category.request.schema.json`
- `category/v1/validate-category.response.schema.json`
- `statistics/v1/monthly-summary.query.schema.json`
- `statistics/v1/monthly-summary.response.schema.json`
- `common/v1/error.schema.json`
- `common/v1/audit-timestamp.schema.json`

首批 8 份业务 Schema、通用错误 Schema 和审计时间 Schema 均为 v1.0 基线。Schema 的 `format` 约束必须在校验时启用格式断言；仅能解析 JSON 不等于通过 Schema 校验。


## 首条 MVP 补充契约（2026-12-11）

为支持新增支出页面选择分类，首条 MVP 增补 Category 分类列表查询契约：

- `category/v1/query-categories.request.schema.json`
- `category/v1/query-categories.response.schema.json`

请求使用 `transactionType` 指定 INCOME 或 EXPENSE。响应只返回该类型下的启用分类，包含 categoryId、name、transactionType、可选 icon/color 和 sortOrder，并按 sortOrder、name 稳定排序。查询不暴露 Room Entity、DAO 或 Kotlin 类型。

这两个 Schema 属于首条 MVP 的必要契约补充，不修改已冻结的 Transaction 创建/查询和 Category 校验 v1.0 契约。默认币种 JPY 是 App 首期配置，不属于 Transaction 公共契约的固定约束；Transaction 契约仍保留 currencyCode，以维持未来多币种扩展能力。
