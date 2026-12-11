# 模块所有权与工程依赖矩阵

状态：逻辑所有权与依赖基线已确认；Gradle 物理模块以 [GRADLE-STRUCTURE.md](GRADLE-STRUCTURE.md) 为准。

## 1. 模块所有权

| 模块 | 唯一写入数据 | 对外公开能力 | 允许读取的其他模块能力 |
|---|---|---|---|
| Transaction | transactions | 创建/修改/删除/读取流水；只读交易事实查询 | 无业务模块依赖 |
| Category | categories | 分类 CRUD、启停、分类有效性校验 | 无业务模块依赖 |
| Statistics | 无交易事实写入 | 月度汇总、分类汇总、趋势查询 | Transaction 只读事实契约 |
| Budget | budgets | 预算 CRUD、预算使用情况 | Transaction 只读事实契约 |
| Data Management | 导入导出任务/文件元数据 | 导入、导出、备份、恢复 | 各模块 Import/Export 公开契约 |
| Settings | settings | 默认币种、显示偏好查询/修改 | 无业务模块内部依赖 |
| Application Orchestration | 无业务主数据 | 跨模块用例协调 | 各模块公开契约 |
| App Shell | 无业务数据 | 启动、导航、装配 | Presentation 与公开应用入口 |

## 2. 允许依赖矩阵

| 调用方 | 允许依赖 | 明确禁止 |
|---|---|---|
| Transaction | 自身 Domain/Ports/Adapters | Category、Statistics、Budget 内部实现 |
| Category | 自身 Domain/Ports/Adapters | Transaction、Statistics、Budget 内部实现 |
| Statistics | Transaction 只读查询契约 | Category、Transaction DAO/Entity/表 |
| Budget | Transaction 只读查询契约 | Category 内部实现、Settings 内部实现、Transaction DAO |
| Data Management | 模块 Import/Export 契约 | 其他模块私有表、DAO、Entity |
| Application Orchestration | 所有相关模块公开契约 | 模块内部 Repository/DAO/Entity |
| Presentation | 本模块用例、注入的应用操作入口 | DAO、跨模块私有实现 |
| App Shell | 模块公开入口、平台能力 | 业务规则实现细节 |

## 3. 依赖图（逻辑）

```mermaid
flowchart TB
  Shell[App Shell / Composition Root]
  UI[Feature-owned Presentation]
  Orchestration[Application Orchestration]
  Tx[Transaction]
  Cat[Category]
  Stats[Statistics]
  Budget[Budget]
  DM[Data Management]
  Settings[Settings]

  Shell --> UI
  Shell --> Orchestration
  UI --> Orchestration
  Orchestration --> Tx
  Orchestration --> Cat
  Orchestration --> Stats
  Orchestration --> Budget
  Orchestration --> DM
  Orchestration --> Settings
  Stats -->|read-only contract| Tx
  Budget -->|read-only contract| Tx
  DM -->|import/export contracts| Tx
  DM -->|import/export contracts| Cat
  DM -->|import/export contracts| Budget
```

注意：这是逻辑协作关系，不代表 UI 模块必须在 Gradle 编译依赖上直接依赖 Application Orchestration。物理依赖必须避免循环；Presentation 可通过 App Shell 注入操作回调或模块定义的输入端口。

## 4. 模块交付责任

每个模块负责人维护：
- 本模块公开契约及示例；
- 领域规则和边界行为；
- 本模块数据 Schema 与迁移说明；
- 依赖清单和禁止依赖；
- 页面/交互（如有）；
- 错误码；
- 构建入口、完成状态、已知问题。

公共契约的变更由契约维护者协调，受影响模块负责人必须评审。


## 5. Gradle 物理依赖定稿

最终采用 8 个模块：:app、:core:design-system、:feature:transaction、:feature:category、:feature:statistics、:feature:budget、:feature:data-management、:feature:settings。App Orchestration 和 Room Database Composition Root 位于 :app。Statistics/Budget 仅依赖 Transaction 公开只读契约；Data Management 依赖各业务模块公开 Import/Export 契约。所有 Feature 禁止依赖 :app。完整矩阵、Room Entity/DAO 装配例外和禁止拆分的模块见 [GRADLE-STRUCTURE.md](GRADLE-STRUCTURE.md)。
