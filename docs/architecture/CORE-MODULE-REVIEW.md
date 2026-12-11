# 核心模块与依赖关系审查报告

- 审查对象：总体架构资料 01–08，重点 02/03/04/06/08，以及当前 database/schema.json
- 审查范围：业务职责、数据所有权、模块依赖、业务主线、独立开发能力、跨语言可移植性
- 当前状态：审查结论已纳入正式架构基线（用户于 2026-12-11 确认）
- 代码审查状态：仓库 main 未发现 App/Kotlin/Gradle 源代码，因此本报告是设计审查，不是代码实现审计。

## 1. 审查结论

总体采用**模块化单体 + 业务模块垂直切分 + 语言无关契约 + 平台/存储适配器**的方向合理，适合一个人负责一个模块，也适合未来替换实现语言。

但原依赖图不建议直接作为最终工程结构。主要问题：

1. Transaction 直接依赖 Category 校验契约，会让记账核心模块与分类模块形成编译/发布耦合。
2. Statistics 同时依赖 Transaction 和 Category，分类名称展示需求不应变成统计模块的业务依赖。
3. Budget 同时依赖 Transaction、Category、Settings，责任边界过宽；预算应保存自己的币种和分类范围，默认值由用例协调层提供。
4. Data Management 直接协调多个模块，若不明确为应用层用例/导入导出端口，容易变成跨模块数据库管理员。
5. 目前“Presentation 是一个集中层”的表达，可能导致模块负责人只交付业务逻辑，页面又由另一套全局 UI 层实现，独立交付边界不够清楚。
6. 数据 Schema 中数据库外键能保证分类存在，但无法单独保证分类仍启用、且类型与流水匹配；该业务约束必须在写入用例边界校验。
7. 多币种统计没有明确禁止跨币种直接求和；这是金额正确性风险。
8. 分类改名后的历史流水显示策略、跨模块 ID、导入时 ID 冲突等还未决。

**建议的关键修正：把跨模块流程编排放在 Application / Use Case Orchestration 层；各业务模块保持独立，不互相引用内部实现。**

## 2. Transaction / Category / Statistics 审查

### 2.1 Transaction（核心事实模块）

应拥有：
- 流水创建、修改、删除、单条读取、条件查询。
- 金额、币种、收支方向、交易日、备注等流水事实及其不变量。
- 交易数据存储和对外只读查询契约。

不应拥有：
- 分类的创建、命名、排序、启停等分类生命周期。
- 分类 UI、统计报表规则、预算规则。
- Android、Compose、Room 等具体技术类型。

**关键修正：Transaction Domain 不直接依赖 Category 模块。** 创建/修改流水时，应用用例协调器先通过 Category 的公开查询契约校验分类是否存在、启用且类型匹配，再调用 Transaction 写入契约。首期本地单库应在同一数据库事务边界内完成“分类校验 + 流水写入”，避免校验后分类状态变化造成竞态。协调器属于装配/应用层，不属于 Transaction 或 Category 的内部实现。

### 2.2 Category（独立主数据模块）

应拥有：
- 分类定义、收入/支出类型、名称、图标/颜色、排序和启停。
- 分类查询、可用性和类型校验查询契约。
- 分类持久化和生命周期规则。

不应拥有：
- 流水 CRUD、统计、预算计算。
- 对 Transaction 的反向依赖。

规则：
- 分类停用不删除历史流水。
- 停用分类不能用于新流水或将分类改为该分类的新流水。
- 已存在流水仍可通过 categoryId 查询历史分类。
- 分类改名是否同步改变历史流水显示，需要产品确认；当前 Schema 没有 categoryNameSnapshot，不能声称保留了历史名称快照。

### 2.3 Statistics（只读分析模块）

应拥有：
- 月度收入/支出/结余、分类维度汇总、趋势等统计口径和计算规则。
- 统计查询输入、输出及其版本化契约。
- 统计结果不拥有或复制流水事实数据。

依赖建议：
- 只依赖 Transaction 提供的只读交易事实查询契约。
- 不直接依赖 Category；统计结果按 categoryId 分组即可。
- 分类名称、颜色等展示元数据由页面组合层分别读取 Category，再按 categoryId 组合显示。

多币种规则：
- 只能在同一 currencyCode 下汇总。
- 不得将 JPY、USD 等金额直接相加。
- 若用户没有选择单一币种，结果应按币种分组展示；跨币种换算属于未来独立功能，必须有汇率来源和换算时间。

## 3. 建议的模块依赖矩阵

| 模块/层 | 允许依赖 | 不允许依赖 |
|---|---|---|
| App Shell / Composition Root | 各模块公开入口、平台适配器 | 业务规则和私有实现细节 |
| Application Orchestration | Transaction、Category、Statistics 等公开契约 | 各模块 DAO、Entity、私有类 |
| Transaction | 自身 Domain、持久化端口 | Category/Statistics/Budget/UI/Android/Room 具体类 |
| Category | 自身 Domain、持久化端口 | Transaction/Statistics/Budget/UI |
| Statistics | Transaction 只读查询契约 | Category 内部/DAO、Transaction DAO、Room |
| Budget | Transaction 只读统计/事实查询契约 | Category/Settings 内部、Transaction 表 |
| Data Management | 各模块导入导出公开端口、文件端口 | 其他模块 DAO/Entity/私有表 |
| Settings | 自身领域和存储端口 | 其他模块内部实现 |

注意：这里的依赖指编译时/契约层依赖。运行时由 Composition Root 注入具体实现。Transaction 不因应用层在写入前查询 Category 而产生对 Category 实现包的直接依赖。

## 4. 建议的业务调用流程

### 新增或修改流水
1. Presentation 收集用户输入并调用应用用例。
2. Application Orchestrator 校验输入基本格式。
3. Orchestrator 调用 Category 公共查询，确认分类存在、启用、类型匹配。
4. 在本地单库事务边界内完成最终校验并调用 Transaction 写入端口。
5. Transaction 保存流水并返回稳定结果/错误码。
6. 页面刷新流水；Statistics 读取交易事实并计算汇总。
7. UI 将 Statistics 的 categoryId 汇总结果与 Category 展示元数据组合。

### 月度统计
1. Presentation 提供期间与币种过滤条件。
2. Statistics 调用 Transaction 只读查询契约。
3. 按日期范围、币种和收支类型计算。
4. 返回按币种分组、按 categoryId 分组的结果。
5. Presentation 可选读取 Category 元数据用于标签和图标显示。

### 分类停用
1. Category 独立执行停用。
2. 历史 Transaction 不删除、不改写。
3. 新建/修改流水时应用协调器拒绝选择已停用分类。
4. 历史列表仍能显示该分类；如分类元数据被清理，需有明确的“未知/已删除分类”展示策略。

## 5. 其他模块审查

### Budget
- 预算记录应自己保存 currencyCode。
- 分类预算的 categoryId 是外部引用，不拥有分类。
- 创建/修改预算时由应用协调器验证分类范围。
- 预算使用额读取 Transaction 只读查询；Settings 不应成为 Budget 的运行时必需依赖。
- 预算总额与分类预算是否可叠加、唯一键和期间边界需在 Budget 开发前确认。

### Data Management
- 作为导入导出协调用例，不直接写各模块数据库。
- 每个模块提供 Export/Import 契约和验证逻辑。
- 恢复操作需要跨模块原子性策略；首期单数据库可由应用层统一事务协调，未来多存储/多服务再评估补偿流程。

### Settings
- 只负责设置事实和默认值。
- 默认币种用于新建表单初始值，不自动覆盖已有流水或预算币种。
- 业务用例应显式接收币种，不应在 Domain 内隐式读取全局 Settings。

## 6. 垂直模块交付建议

为了支持“一个模块交给一个人”，建议每个业务模块内部都可以包含：
- public contract / API
- application use cases
- domain model and rules
- data adapter / persistence mapping
- module-owned presentation (如该模块有独立页面)
- module documentation and examples

App Shell 只负责导航、应用生命周期、依赖装配和跨模块页面入口。共享 UI 组件放在无业务规则的 design system/core UI 中。

这比把所有页面集中在一个 Presentation 层、再把所有业务逻辑集中在 Domain 层更利于按模块独立交付。具体 Gradle 是否拆分仍待工程骨架阶段决定。

## 7. 当前 Schema 对架构的影响

| Schema 现状 | 审查意见 |
|---|---|
| transactions.categoryId 外键指向 categories | 物理 FK 可保留，但不代表 Transaction Domain 必须依赖 Category 模块 |
| categoryId onDelete RESTRICT | 符合保护历史引用的方向；业务上应停用而非删除 |
| 约束含“category type must match” | SQLite 外键本身不能保证跨表类型匹配，需在应用用例校验 |
| amountMinor 整数 + currencyCode | 正确方向；统计必须按币种分组 |
| transactionDate YYYY-MM-DD | 适合交易日；月份范围使用半开区间 [startDate, nextMonthStart) |
| createdAt/updatedAt | 已统一为 UTC RFC 3339 字符串，固定三位毫秒并以 Z 结尾；数据库 TEXT 存储 |
| budgets.categoryId 外键 | 预算模块持有引用，不代表拥有分类；预算写入也需应用层校验 |

## 8. 必须在架构冻结前决定的事项

| 决策 | 建议 | 原因 |
|---|---|---|
| Transaction 是否直接依赖 Category | 否，由 Application Orchestrator 协调 | 避免核心模块耦合 |
| Statistics 是否依赖 Category | 否，结果返回 categoryId，UI 组合标签 | 避免统计与分类展示耦合 |
| 分类校验位置 | 应用用例协调层，写入边界执行 | 保持领域独立又保证规则 |
| 统计币种 | 只按 currencyCode 分组/过滤 | 避免无效金额求和 |
| 模块 UI 归属 | UI 可由业务模块拥有，App Shell 负责组合 | 支持模块单人交付 |
| 模块物理拆分 | 先逻辑边界，确认后再决定 Gradle 子模块 | 避免过早复杂化 |
| 分类历史名称 | 当前显示实时分类名称，还是保留名称快照 | 当前 Schema 未提供快照字段 |
| 删除流水策略 | 软删除还是物理删除 | 影响审计、备份和统计 |

## 9. 审查后的建议依赖图

```mermaid
flowchart TB
    Shell[App Shell / Composition Root]
    App[Application Orchestration]
    UI[Feature-owned Presentation]
    Tx[Transaction]
    Cat[Category]
    Stats[Statistics]
    Budget[Budget]
    DM[Data Management]
    Settings[Settings]
    Adapters[Platform and Storage Adapters]

    Shell --> UI
    Shell --> App
    UI --> App
    App --> Tx
    App --> Cat
    App --> Stats
    App --> Budget
    App --> DM
    App --> Settings

    Stats -->|read-only transaction facts| Tx
    Budget -->|read-only transaction facts| Tx
    DM -->|public import/export contracts| Tx
    DM -->|public import/export contracts| Cat
    DM -->|public import/export contracts| Budget

    Tx -.-> Adapters
    Cat -.-> Adapters
    Budget -.-> Adapters
    Settings -.-> Adapters
    DM -.-> Adapters
```

箭头表示依赖/调用公开契约；业务模块之间不引用彼此内部实现。Application Orchestration 是跨模块用例的唯一协调位置。Statistics 不依赖 Category。

## 10. 审查边界与批准状态

本次只审查文档和逻辑 Schema，没有 App 源代码可供验证；没有执行构建、测试或数据库迁移。

用户已于 **2026-12-11** 确认总体架构、核心模块关系、模块独立程度、跨语言接口原则和工程拆分策略。因此，本报告第 1–9 节中与上述五项一致的审查结论已成为正式架构基线，不再是待确认建议。报告中列出的具体业务细节和契约选型仍按待决事项管理。


## 11. 后续公共契约决策：UUID 标识符（2026-12-11）

用户已确认所有业务模块统一采用 UUID 字符串作为业务 ID。该决定已同步到公共契约规范、首批包含 ID 字段的 JSON Schema、数据库逻辑 Schema 和开发规范。不得再把整数 Long / 自增 ID 作为业务主键方案；Kotlin/Room 内部实现必须适配该语言无关标准。


## 12. 审计时间标准已确认（2026-12-11）

审计字段统一采用 UTC RFC 3339 固定三位毫秒格式（YYYY-MM-DDTHH:mm:ss.SSSZ）。业务日期仍为 YYYY-MM-DD。该标准已同步到 database/schema.json 和公共 Schema。
