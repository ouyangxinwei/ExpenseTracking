# 公共契约设计

状态：第一版设计草案（2026-12-11）；总体原则已批准，具体字段与格式仍待逐项确认。

## 目标

定义业务模块之间稳定、语言无关、可验证的输入输出。契约描述业务语义，不描述 Kotlin class、Room Entity、DAO、Compose State 或 Android API。

## 目录结构

```text
docs/contracts/
├─ README.md
├─ COMMON-CONTRACT-RULES.md
├─ ERROR-CATALOG.md
├─ CROSS-MODULE-TRANSACTION.md
├─ transaction/v1/
│  └─ create-transaction.request.schema.json
├─ category/v1/
│  ├─ validate-category.request.schema.json
│  └─ validate-category.response.schema.json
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
| JSON Schema | Draft 2020-12 | 建议作为标准，待确认工具链 |
| 字段命名 | lowerCamelCase | 推荐 |
| ID | 全部业务 ID 统一使用 UUID 字符串；数据库也使用 UUID 字符串 | **已确认（2026-12-11）** |
| 交易日期 | ISO 8601 日期 YYYY-MM-DD | 推荐 |
| 审计时间 | UTC RFC 3339 字符串 | 待确认 |
| 金额 | 整数最小货币单位 + currencyCode | 已有领域原则 |
| 错误 | 稳定 code + messageKey + details + retryable | 推荐 |
| 事件 | MVP 暂不引入，优先同步查询/命令 | 推荐 |
| 版本 | 契约目录按主版本隔离，兼容性规则见公共规范 | 推荐 |

## 首批契约范围

- Transaction：创建流水请求/响应、只读事实查询请求/响应。
- Category：校验分类是否存在、启用且类型匹配。
- Statistics：按月份读取汇总请求/响应，不访问交易数据库。
- Application Orchestration：编排分类校验与流水写入。
- Error：跨模块稳定错误对象。

## 重要限制

本阶段只形成契约草案和工程规划，不创建 Android/Gradle 工程，不实现 Kotlin 类。UUID 字符串 ID 已获确认，正在同步至全部 Schema 与逻辑数据库模型；审计时间等其他未决项仍需确认后才能冻结正式 v1 契约。

## 已建立的草案 Schema

- `transaction/v1/create-transaction.request.schema.json`
- `transaction/v1/create-transaction.response.schema.json`
- `transaction/v1/query-transaction-facts.request.schema.json`
- `transaction/v1/query-transaction-facts.response.schema.json`
- `category/v1/validate-category.request.schema.json`
- `category/v1/validate-category.response.schema.json`
- `statistics/v1/monthly-summary.query.schema.json`
- `statistics/v1/monthly-summary.response.schema.json`

当前均为草案；UUID 字符串 ID 规则已确认并正在落实，其他字段与时间格式仍未冻结。JSON Schema 的 `format: date` 等格式约束需要校验工具启用相应格式断言；仅能解析 JSON 不等于通过 Schema 校验。
