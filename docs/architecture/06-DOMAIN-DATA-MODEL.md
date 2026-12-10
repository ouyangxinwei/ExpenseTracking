# 06｜领域模型、数据所有权与持久化边界

状态：架构基线草案，待确认。与 database/schema.json 配套；本文定义领域语义和所有权，不替代数据库 Schema。

## 1. 核心领域概念

- Transaction（流水）：一笔收入或支出事实，金额为正数最小货币单位，方向由类型表达。
- Category（分类）：流水分类定义，具有收入/支出类型和启停状态。
- Budget（预算）：某一期间、某一范围和币种下的计划金额。
- Money（金额）：金额数值与币种的组合；不可只传递一个无币种的数字。
- Reporting Period（统计期间）：明确的起止日期或年月，使用统一边界规则。
- User Settings（用户设置）：默认币种、显示偏好等，不替代流水上已记录的历史事实。

## 2. 数据所有权

| 数据 | 所有模块 | 写入权 | 读取方式 |
|---|---|---|---|
| transactions | Transaction | Transaction | 公开查询/只读契约 |
| categories | Category | Category | 公开查询/校验契约 |
| budgets | Budget | Budget | 公开预算查询 |
| settings | Settings | Settings | 公开设置查询 |
| 导入导出文件/备份元数据 | Data Management | Data Management | 文件管理契约 |

共享数据库文件只是一种物理部署方式，不改变逻辑所有权。任何模块不得直接更新其他模块拥有的表。

## 3. 现有逻辑 Schema 对照

当前 database/schema.json 定义：
- transactions：流水字段、金额正数、分类引用、币种、交易日期和审计时间。
- categories：分类类型、名称、启用状态、排序。
- budgets：已标记为后续阶段。
- 预留默认币种、日期/时区策略和初始分类待确认项。

## 4. 当前需要统一的语义

1. 金额精度：保持整数最小货币单位，禁止 Float/Double。币种小数位规则应来自明确的币种规则表或受控配置。
2. 交易日期：当前 Schema 使用 YYYY-MM-DD；设计书与契约统一采用日历日期语义，不把它误作 UTC 时间戳。
3. 审计时间：统一 UTC 时间表达，明确单位；不得与交易日期混用。
4. 币种：每笔流水保留 currencyCode；默认币种只影响新建默认值，不应静默改变历史流水。
5. 分类历史：分类停用优先，历史流水仍能显示原分类信息；外键删除规则与业务策略必须一致。
6. 预算唯一性：总预算和分类预算的唯一键、重叠规则需在预算开发前确定。
7. ID：数据库主键可使用本地整数，但跨语言/跨模块契约需要稳定且明确的序列化规范。

## 5. 持久化适配

- Domain 不知道 Room、SQLite、DAO、Entity。
- Transaction Adapter 将领域模型映射到 Room Entity；Category、Budget、Settings 同理。
- 数据库迁移由持久化实现负责，但迁移意图必须与逻辑 Schema 版本一致。
- 当前单库可以由一个 Room Database 实现；模块拥有各自 DAO/Repository 适配边界。
- 导入恢复应先校验完整数据集与引用，再采用事务/安全替换策略，避免部分导入。

## 6. Schema 维护规则

database/schema.json 是当前逻辑数据库结构基准。新增或修改持久化字段时先更新 Schema，再实现对应 Adapter 和迁移。业务契约与数据库 Schema 不应混为一份：业务契约服务于模块协作，数据库 Schema 服务于持久化结构。
