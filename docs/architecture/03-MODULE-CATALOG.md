# 03｜模块目录、职责与数据所有权

状态：正式架构基线（用户于 2026-12-11 确认；个别细节仍按文内待决项管理）。

## 1. 模块总表

| 模块 | 主要职责 | 拥有的数据/规则 | 不负责 |
|---|---|---|---|
| App Shell / Composition Root | 启动、导航、依赖装配、平台生命周期 | 应用装配配置 | 业务规则 |
| Application Orchestration | 编排跨模块用例、事务边界、默认值注入 | 用例流程和协调策略 | 业务数据所有权、DAO 实现 |
| Transaction | 流水新增、读取、修改、删除、金额/日期/币种不变量 | transactions、流水领域规则 | 分类生命周期、统计、预算、UI 框架 |
| Category | 分类定义、类型、排序、启停、分类查询与校验 | categories、分类生命周期规则 | 流水 CRUD、统计 |
| Statistics | 月度汇总、分类维度汇总、趋势等只读分析 | 统计口径与计算规则 | 修改/拥有流水、分类维护 |
| Budget | 总预算/分类预算及预算使用情况 | budgets、预算规则 | 拥有流水/分类事实 |
| Data Management | 导入、导出、备份、恢复和格式版本协调 | 文件格式、导入导出任务状态 | 直接操作其他模块私有表 |
| Settings | 默认币种、显示偏好和用户设置 | settings | 隐式控制其他模块业务规则 |

## 2. 核心模块详细边界

### Transaction
**负责**
- Create / Update / Delete / Get / List Transaction。
- 金额必须大于零；类型明确为 INCOME/EXPENSE；币种和交易日期语义明确。
- 对外提供只读交易事实查询，供 Statistics、Budget 使用。
- 拥有流水持久化与查询实现。

**不负责**
- 创建、改名、停用分类。
- 统计口径、预算规则、UI 展示。
- 不直接依赖 Category 模块。分类引用的跨模块有效性由 Application Orchestration 在写入用例边界协调校验。

### Category
**负责**
- Create / Update / Reorder / Activate / Deactivate / List / Get Category。
- 分类名称、类型、状态和展示元数据的规则。
- 提供分类存在、启用、类型匹配等公开查询能力。

**不负责**
- 流水 CRUD、金额计算、预算计算。
- 不依赖 Transaction。分类停用不删除历史流水。

### Statistics
**负责**
- GetMonthlySummary、GetCategoryBreakdown、GetTrend。
- 统计日期范围、分组、收支合计和结余的语义。
- 返回按 currencyCode、categoryId 分组的结果。

**依赖**
- 仅依赖 Transaction 的只读事实查询契约。
- 不依赖 Category；页面/应用组合层负责将 categoryId 与分类名称、图标、颜色组合。
- 不直接访问交易表、DAO 或 Room。

**金额规则**
- 同一统计结果只能汇总同一币种。
- 多币种结果必须分组返回，不能直接相加。
- 跨币种换算不属于当前范围。

## 3. 其他模块边界

### Budget
- 拥有 budgets；预算记录明确保存 currencyCode。
- 可通过 Transaction 只读契约计算使用额。
- 分类预算的 categoryId 是引用，不代表拥有分类。
- 创建/修改预算时由应用协调层验证分类是否适用。
- 不依赖 Settings；默认值由协调层显式传入。

### Data Management
- 定义文件格式、版本校验、导入导出和备份恢复流程。
- 各业务模块提供自己的导入/导出公开端口。
- Data Management 不直接操作其他模块 DAO、Entity 或私有表。

### Settings
- 只拥有用户设置。
- 默认币种用于新建流水/预算表单的初始值；每条业务命令仍显式携带 currencyCode。
- 修改默认币种不得改变历史流水和已有预算。

### Application Orchestration
- 协调跨模块用例，例如“校验分类并创建流水”“校验分类并创建预算”“导入数据集”。
- 负责明确的调用顺序、错误映射和首期本地数据库事务边界。
- 只依赖公开契约，不拥有各模块的领域规则和持久化实现。
- 不应成为无限制的通用服务层；只放确实跨模块的用例编排。

## 4. 数据所有权规则

- 每份业务数据只有一个模块是权威写入者。
- 其他模块通过公开命令/查询契约读取或请求变更。
- 可共享同一 Room 数据库文件，但 DAO/Repository 归属对应模块；禁止跨模块直接注入 DAO。
- 跨模块使用 DTO/契约模型，不传 Room Entity。
- Statistics/Budget 不复制维护交易事实；必要缓存必须定义失效和重建规则。

## 5. 模块内部建议结构

每个业务模块可以独立包含：
- contract / public API
- application use cases
- domain model and rules
- data adapter / persistence mapping
- module-owned presentation（若模块有独立页面）
- module documentation / examples

App Shell 负责组合和导航；共享 UI 组件可放入无业务规则的 Design System/Core UI。

## 6. 模块完成定义

模块负责人至少交付：职责边界、不负责事项、契约版本、输入输出示例、错误码、依赖清单、数据归属、Schema/迁移影响、实现入口、未完成项、集成说明和验证状态。

## 7. 已批准的模块独立基线

用户于 **2026-12-11** 正式确认模块采用垂直切片方式独立交付。每个业务模块可以由一名开发人员或 AI 独立负责，至少包含自己的公开契约、用例、领域规则、数据适配器、模块文档及所属页面（如有）。

Transaction、Category、Statistics 的职责与依赖以本文件第 2 节为准：Transaction 不依赖 Category；Category 不依赖 Transaction；Statistics 只依赖 Transaction 只读事实查询契约，不负责分类元数据。Application Orchestration 负责跨模块用例协调，不拥有业务数据。

