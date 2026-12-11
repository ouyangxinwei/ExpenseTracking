# 04｜模块依赖关系与分层规则

状态：正式架构基线（用户于 2026-12-11 确认；个别细节仍按文内待决项管理）。

## 1. 推荐依赖图

```mermaid
flowchart TB
    Shell[App Shell / Composition Root]
    UI[Feature-owned Presentation]
    App[Application Orchestration]
    Tx[Transaction]
    Cat[Category]
    Stats[Statistics]
    Budget[Budget]
    DM[Data Management]
    Settings[Settings]
    Infra[Platform and Storage Adapters]

    Shell --> UI
    Shell --> App
    UI --> App
    App --> Tx
    App --> Cat
    App --> Stats
    App --> Budget
    App --> DM
    App --> Settings

    Stats -->|read-only facts contract| Tx
    Budget -->|read-only facts contract| Tx
    DM -->|import/export contracts| Tx
    DM -->|import/export contracts| Cat
    DM -->|import/export contracts| Budget

    Tx -.-> Infra
    Cat -.-> Infra
    Budget -.-> Infra
    Settings -.-> Infra
    DM -.-> Infra
```

说明：
- 实线表示编译时依赖/公开契约调用；虚线表示实现层使用适配器。
- Application Orchestration 是跨模块用例协调点，不是业务数据所有者。
- Transaction 不依赖 Category；Category 不依赖 Transaction。
- Statistics 只依赖 Transaction 只读查询契约，不依赖 Category。
- Budget 只依赖 Transaction 的只读事实查询；分类有效性由应用协调层校验。
- Settings 不作为 Budget/Transaction 的隐式依赖。

## 2. 依赖矩阵

| 调用方 | 允许依赖 | 禁止依赖 |
|---|---|---|
| App Shell | Feature 公开入口、Application Orchestration、平台适配器 | 业务规则、模块私有实现 |
| Feature Presentation | 本模块用例/状态、应用协调用例 | DAO、Entity、其他模块内部类 |
| Application Orchestration | 各模块公开命令/查询契约 | 各模块 DAO、Entity、内部 Repository |
| Transaction | 自身 Domain、持久化端口 | Category/Statistics/Budget、UI、Android、Room 具体类型 |
| Category | 自身 Domain、持久化端口 | Transaction/Statistics/Budget、UI |
| Statistics | Transaction 只读事实查询契约 | Category、Transaction DAO/表、Room |
| Budget | Transaction 只读事实查询契约、自身 Domain | Category/Settings 内部、Transaction DAO/表 |
| Data Management | 各模块导入/导出契约、文件端口 | 其他模块 DAO/Entity/私有表 |
| Settings | 自身 Domain 和存储端口 | 其他业务模块内部实现 |

## 3. 关键业务校验放置

- Transaction 的金额、类型、币种和交易日期等自身不变量由 Transaction Domain 校验。
- 分类存在、启用、类型匹配由 Application Orchestration 调用 Category 公开查询契约校验。
- 首期单库实现应确保最终校验和写入处于同一数据库事务边界，防止校验与保存之间分类状态变化。
- 该协调流程不允许绕过模块 API 直接访问 DAO。

## 4. 分层依赖规则

- Feature Presentation → 本模块用例/状态或 Application Orchestration。
- Application Orchestration → 各模块公开契约。
- Domain → 语言无关业务语义与抽象端口；不依赖 Android、Compose、Room。
- Data Adapter → 实现 Domain 定义的持久化/平台端口。
- App Shell → 装配 Presentation、Orchestration 和 Adapter。
- 业务模块不得依赖 App Shell。
- 禁止跨模块引用私有包、DAO、Room Entity、ViewModel、Composable 或框架状态对象。

## 5. 模块独立交付建议

业务模块采用垂直切片：契约、用例、领域规则、数据适配器及该模块自己的页面可以由同一模块负责人交付。共享设计系统只放通用 UI，不放业务规则。

## 6. 物理工程结构候选

```text
:app
:core:contracts
:core:application-orchestration
:core:design-system
:feature:transaction
:feature:category
:feature:statistics
:feature:budget
:feature:data-management
:feature:settings
```

这是候选映射，不是立即拆分要求。确认总体架构后，再根据工程规模决定 Gradle 子模块粒度；无论是否拆分，逻辑依赖边界都必须保持。

## 7. 正式批准的依赖基线

用户于 **2026-12-11** 正式确认本文件第 1–5 节的逻辑依赖规则。关键约束如下：

- Transaction 与 Category 无直接模块依赖。
- Statistics 只依赖 Transaction 只读事实查询契约，不依赖 Category。
- Budget 通过 Transaction 只读事实查询契约读取使用额；分类引用由 Application Orchestration 校验。
- 跨模块业务流程由 Application Orchestration 协调；模块之间不得访问彼此内部 DAO、Entity、Repository 或 UI。
- 业务模块按垂直切片独立交付；物理 Gradle 模块数量尚不固定，先落实逻辑边界。
- JSON 契约不得暴露 Kotlin、Room、Compose 等技术类型。

本文件中的候选工程树仅用于映射逻辑边界，不构成必须立即创建这些 Gradle 子模块的决定。



## 8. 工程结构规划入口

逻辑目录、Gradle 映射候选、Application Orchestration 物理位置和 API 隔离策略见 [工程结构规划](../engineering/PROJECT-STRUCTURE.md)；模块所有权和依赖矩阵见 [模块所有权与依赖矩阵](../engineering/MODULE-OWNERSHIP-AND-DEPENDENCIES.md)。上述物理工程安排仍为提案，需在契约评审后确认。
