# 公共契约通用规范

状态：首批公共契约基线已于 2026-12-11 确认并冻结；适用范围见本文件与 contracts/README.md。

## 1. 格式与编码

- JSON 使用 UTF-8。
- Schema 使用 JSON Schema Draft 2020-12。
- 字段采用 lowerCamelCase。
- 枚举值使用稳定的大写字符串，例如 INCOME、EXPENSE。
- 不允许把 Kotlin 类名、包名、Room 类型、Android 类型作为契约标识。
- 不允许依赖语言运行时默认序列化行为。

## 2. ID（正式决定：UUID 字符串）

用户已确认 ExpenseTracking 全部业务模块统一使用 UUID 字符串作为 ID 标准。

- 所有业务实体主键和跨模块外键引用均使用标准 UUID 字符串。
- JSON Schema 使用 `type: string` 与 `format: uuid`。
- 本地数据库主键也使用 UUID 字符串，不使用自增 Long 作为业务主键。
- 记录由其所属模块生成 ID；建议在创建命令进入持久化前生成，确保一次用例内稳定。
- 外部模块把 ID 视为不透明标识，不得解析或依赖 UUID 内部结构。
- 导入/导出必须保留原 ID；不得在导入或迁移时无理由重新生成。
- 所有引用同一实体的字段必须采用同一 UUID 表示，例如 transactions.categoryId 与 categories.id。
- UUID 版本/生成器实现不属于跨语言契约；不得把某一种语言库或平台 API 写入契约。

不得在同一契约版本或数据库 Schema 中混用整数 ID 与 UUID 业务 ID。

## 3. 金额与币种

- 金额使用整数 amountMinor，必须大于零（若是余额/净额等有符号结果，另行定义）。
- 每个金额必须带 currencyCode，使用 ISO 4217 三位大写代码。
- 不允许 Float、Double 或 JSON 小数金额。
- 不允许假设所有币种都具有两位小数。
- 统计结果必须按币种分别汇总；没有明确汇率规则时禁止跨币种相加。

## 4. 日期与时间

- 业务日期使用 YYYY-MM-DD，代表日历日期，不是时间戳。
- 月份使用 YYYY-MM。
- 审计时间统一使用 UTC RFC 3339 字符串，固定毫秒精度：`YYYY-MM-DDTHH:mm:ss.SSSZ`，例如 `2026-12-11T01:30:00.000Z`。
- JSON Schema 使用 `type: string`、`format: date-time`；同时通过 `pattern` 强制 UTC `Z` 结尾和恰好三位毫秒。
- 仅由系统生成的审计时间可写入响应/持久化数据；创建/更新命令不得由客户端指定 `createdAt` 或 `updatedAt`。
- `createdAt` 创建后不可变；`updatedAt` 每次成功修改时更新。两者都表示 UTC 时间点，不是本地时间。
- 日期不得使用本地化显示字符串。
- 交易日期与审计时间是不同概念，禁止互相替代。

## 5. 缺失、null 与默认值

- 必填字段必须出现在 JSON 中。
- 可选字段缺失与显式 null 必须在 Schema 中明确区分。
- 不允许依赖客户端或服务器隐式补齐业务默认值。
- 默认币种由 Application Orchestration/Settings 明确提供给表单初始值；创建流水命令必须显式携带 currencyCode。

## 6. 请求与响应

- 命令请求只包含执行该用例所需的业务输入。
- 创建命令不允许客户端指定由系统生成的 createdAt/updatedAt。
- 查询必须明确排序、分页、日期范围和币种过滤语义。
- 响应只包含该用例所需的数据，不暴露数据库行结构。
- 错误统一遵循 ERROR-CATALOG.md。

## 7. 版本与兼容性

推荐目录采用模块/主版本，例如 transaction/v1。首批冻结契约的 `contractVersion` 固定为 `1.0`。
- 新增可选字段通常可兼容。
- 删除字段、改变字段类型、单位、枚举语义或约束属于破坏性变更。
- 破坏性变更升级主版本，并提供迁移说明。
- 不以应用版本号替代契约版本。
- Schema 的 $id 必须稳定，不能依赖本地文件路径或 Kotlin 类型名。

## 8. 首期调用方式

模块之间在同一进程内调用公开接口。JSON Schema 定义边界数据形状，运行时可以由 Kotlin Adapter 将 JSON 契约映射到内部领域模型。首期不需要 HTTP、消息队列或微服务。
