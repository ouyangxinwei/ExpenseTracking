# 06｜领域模型、数据所有权与持久化边界

状态：正式架构基线（用户于 2026-12-11 确认；个别细节仍按文内待决项管理）。

## 1. 核心领域概念

- Transaction：收入或支出事实，金额为正数最小货币单位，方向由类型表达。
- Category：分类定义，具有收支类型、展示元数据和启停状态。
- Statistics：只读分析规则，不拥有交易事实数据。
- Budget：某一期间、范围和币种下的计划金额。
- Money：金额数值与币种组合；禁止无币种金额。
- Reporting Period：明确起止日期/月份，月份查询使用 [月初, 下月月初)。
- User Settings：默认币种和显示偏好，不替代历史业务事实。

## 2. 数据所有权

| 数据 | 所有模块 | 写入权 | 读取方式 |
|---|---|---|---|
| transactions | Transaction | Transaction | 公开只读事实查询契约 |
| categories | Category | Category | 公开分类查询/校验契约 |
| budgets | Budget | Budget | 公开预算查询 |
| settings | Settings | Settings | 公开设置查询 |
| 导入导出文件/备份元数据 | Data Management | Data Management | 文件管理契约 |

共享数据库文件不改变逻辑所有权。任何模块不得直接更新其他模块拥有的表。

## 3. Transaction 与 Category 的关系

- Transaction 只保存 categoryId 引用，不拥有分类定义。
- 物理数据库可使用外键保证被引用分类存在；这不意味着 Transaction Domain 依赖 Category 模块。
- 分类启用状态和收支类型匹配属于跨模块业务校验，由 Application Orchestration 调用 Category 契约执行。
- 首期单库需要将最终分类校验与流水写入放在同一数据库事务边界。
- 分类停用不删除历史流水；历史流水仍可通过 categoryId 展示分类信息。
- 当前 Schema 未保存 categoryNameSnapshot，因此分类改名后历史记录显示旧名称还是新名称仍需用户确认。

## 4. 金额、币种和统计

1. 金额使用整数最小货币单位，禁止 Float/Double。
2. 每笔流水和预算都必须保存 currencyCode。
3. 默认币种只用于新建输入初始值，不得静默修改历史记录。
4. 统计只能在相同 currencyCode 内求和；多币种应分别分组。
5. 跨币种换算不属于首期；未来实现必须明确汇率来源、汇率时间和舍入规则。
6. 币种小数位不得假设一律为两位，应使用明确的币种规则。

## 5. 日期与时间

- transactionDate 是日历日期 YYYY-MM-DD，不是 UTC 时间戳。
- 月度查询使用半开区间 [当月第一天, 下月第一天)，避免月底和时区边界错误。
- createdAt/updatedAt 是审计时间，统一采用 UTC RFC 3339 字符串，固定三位毫秒并以 Z 结尾：`YYYY-MM-DDTHH:mm:ss.SSSZ`。
- 不用本地化显示字符串作为持久化或契约值。

## 6. 其他领域约束

- Category 停用优先于物理删除；外键 RESTRICT 保护历史引用。
- Category 类型与 Transaction 类型匹配需由应用用例校验，单纯 FK 无法保证。
- Budget 的 categoryId 是外部引用，分类范围校验由应用协调层完成。
- 预算唯一键、总预算/分类预算叠加规则需在 Budget 开发前确定。
- 流水物理删除或软删除策略仍需产品确认。
- **ID 已正式确定：所有业务主键和跨模块引用统一使用 UUID 字符串；本地数据库同样使用 UUID 字符串，不使用自增 Long 业务主键。**

## 7. 持久化适配

- Domain 不知道 Room、SQLite、DAO、Entity。
- 各模块 Adapter 将领域模型映射到持久化模型。
- 单一 SQLite 文件可以共享，但 DAO/Repository 归属各自模块。
- 数据库迁移由持久化实现负责，迁移意图与逻辑 Schema 版本一致。
- 导入恢复先校验完整数据集和引用，再在应用层事务协调下安全写入。

## 8. Schema 维护规则

database/schema.json 是当前逻辑数据库结构基准。业务契约服务模块协作，数据库 Schema 服务持久化结构，两者不能混为一份。Schema 中的 Kotlin 映射字段仅是当前实现提示，不能成为跨语言契约。

## 9. 正式架构基线确认

用户于 **2026-12-11** 正式确认：模块化单体 + 领域分层 + Application Orchestration；Transaction 与 Category 独立，Statistics 仅依赖 Transaction 只读契约；模块垂直切片独立交付；跨模块使用语言无关 JSON 契约；逻辑模块边界先于 Gradle 物理拆分。

因此，领域数据所有权和持久化适配必须遵循本文件第 2–8 节。共享 SQLite 文件不改变模块数据所有权；任何模块不得直接写入其他模块的数据。尚未决定的分类名称快照、删除策略、预算唯一键等事项仍需在对应功能开发前单独确认。



## 10. UUID 标识符标准（2026-12-11 用户确认）

- Transaction、Category、Budget 等业务实体主键统一使用 UUID 字符串。
- 跨模块引用字段（例如 categoryId）必须与被引用主键使用相同 UUID 表示。
- JSON 契约使用 `type: string`、`format: uuid`；数据库逻辑 Schema 使用字符串类型并标记 UUID 格式。
- ID 由数据所属模块生成；导入导出保留原 ID。
- Kotlin/Room 的具体 UUID 映射和索引实现属于技术适配细节，不改变跨语言语义。


## 11. 审计时间标准（2026-12-11 用户确认）

- 所有持久化审计字段 `createdAt`、`updatedAt` 使用 UTC RFC 3339 字符串，固定三位毫秒并以 `Z` 结尾。
- 示例：`2026-12-11T01:30:00.000Z`。
- 业务日期 `transactionDate` 仍使用 `YYYY-MM-DD`，不得转换成午夜 UTC 时间戳。
- 创建命令不得接受客户端传入审计时间；由系统在成功创建/更新时生成。
- `createdAt` 创建后不变；`updatedAt` 在每次成功修改时更新。
- Kotlin 可映射为 `Instant`，Room 持久化采用 TEXT；具体类型转换属于技术适配，不改变契约格式。
