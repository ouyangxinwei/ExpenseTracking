# 03｜模块目录、职责与数据所有权

状态：架构基线草案，待确认。一个模块可交给一个负责人；模块内部实现由负责人维护，跨模块只依赖公开契约。

## 1. 模块总表

| 模块 | 主要职责 | 拥有的数据/规则 | 不负责 |
|---|---|---|---|
| App Shell | 应用启动、导航、页面组合、依赖装配 | 应用级装配配置 | 任何记账业务规则 |
| Transaction | 收入/支出流水新增、读取、修改、删除与校验 | 流水记录、金额和日期语义 | 分类定义、统计 UI |
| Category | 分类新增、修改、排序、启停及分类类型规则 | 分类定义与生命周期 | 流水金额计算 |
| Statistics | 月度汇总、结余、分类汇总、趋势 | 统计口径与查询计算规则 | 修改流水、直接访问 Room |
| Budget | 总预算/分类预算及预算使用情况 | 预算规则和预算定义 | 拥有流水数据 |
| Data Management | 导入、导出、备份、恢复、格式版本校验 | 文件格式、导入导出任务状态 | 直接读写其他模块私有表 |
| Settings | 默认币种、显示偏好、用户设置 | 设置项及设置版本 | 代替业务模块解释业务规则 |

## 2. 模块职责

### Transaction
公开能力：CreateTransaction、UpdateTransaction、DeleteTransaction、GetTransaction、ListTransactions，以及查询/导出所需的只读契约。
依赖：Category 的分类校验/查询公开端口；自己的持久化适配器。
数据所有权：transactions。其他模块不得直接操作该表。

### Category
公开能力：CreateCategory、UpdateCategory、DeactivateCategory、ListCategories、ValidateCategoryForTransaction。
依赖：自身持久化适配器。
数据所有权：categories。停用不得破坏历史流水显示。

### Statistics
公开能力：GetMonthlySummary、GetCategoryBreakdown、GetTrend。
依赖：Transaction 的只读查询/聚合端口；必要时 Category 的分类元数据契约。
数据所有权：统计规则，不拥有交易事实数据；首期无需单独统计表。

### Budget
公开能力：CreateBudget、UpdateBudget、GetBudget、GetBudgetUsage。
依赖：Transaction 的只读统计端口；Category 的分类范围校验端口；Settings 提供币种/偏好时通过明确接口获取。
数据所有权：budgets。

### Data Management
公开能力：ExportData、ValidateImport、ImportData、CreateBackup、RestoreBackup。
依赖：各模块的公开导出/导入契约；文件系统适配器。
数据所有权：导入导出格式、备份任务元数据；不得拥有或越权修改业务模块数据。

### Settings
公开能力：GetSettings、UpdateSettings。
依赖：自身设置存储适配器。
数据所有权：用户设置。设置默认值与业务数据中的币种字段必须有明确规则，不能隐式覆盖历史流水币种。

### App Shell
公开能力：应用启动与导航入口（平台内部）。
依赖：Presentation 和模块装配入口。不被任何业务模块依赖。

## 3. 数据所有权规则

- 每份业务数据只有一个模块是权威写入者。
- 其他模块只能通过公开查询/命令契约读取或请求变更。
- 可共享同一个 Room 数据库文件，但 DAO/Repository 归属模块；禁止跨模块直接注入 DAO。
- 跨模块需要的数据采用 DTO/查询结果，不传递 Room Entity。
- 统计和预算不复制维护交易事实；必要缓存必须有失效和重建策略。

## 4. 模块完成定义

模块负责人交付时至少提供：职责与边界、契约及版本、输入输出示例、业务错误码、实现入口、依赖和配置、数据归属与迁移影响、已实现/未实现清单、集成说明。
