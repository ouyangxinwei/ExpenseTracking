# 01｜总体架构蓝图

状态：正式架构基线（用户于 2026-12-11 确认；个别细节仍按文内待决项管理）。

## 1. 架构决策

采用**模块化单体（Modular Monolith）+ 领域分层（Clean Architecture 思路）**。首期仍交付一个 Android 离线应用，不拆微服务、不引入服务端，不为模块化增加不必要的运行复杂度。

架构分为四个边界：
1. 产品与业务主线：定义用户场景、业务规则和模块职责，不依赖编程语言。
2. 业务模块：Transaction、Category、Statistics、Budget、Data Management、Settings，各自拥有业务规则和公开契约；跨模块流程由 Application Orchestration 调用公开契约协调。
3. 平台应用壳：Android 启动、导航、页面组合、权限和平台生命周期。
4. 技术适配层：Room/SQLite、文件系统、CSV、Android API 等具体实现，通过适配器实现抽象端口。

## 2. 核心原则

- 先确定端到端业务主线，再确定模块边界，最后实现代码。
- 模块通过稳定的公开契约协作，不访问其他模块内部类、私有表或 UI。
- 业务规则与 Kotlin、Compose、Room、Android API 解耦。
- 每个模块明确唯一责任边界、输入输出、错误、数据所有权和交付标准。
- 共享物理数据库不等于共享数据所有权；每个模块只拥有并维护自己的数据。
- 允许同一进程内调用；未来可替换为进程间/API 通信，但不预先建设微服务。
- 不为抽象而抽象；只有真实跨模块共享能力才进入公共基础设施。
- 迁移语言时重写适配器和模块实现，保留已批准的业务语义与语言无关契约。

## 3. 总体分层

```text
用户
 │
 ▼
Android App Shell（启动、导航、装配）
 │
 ▼
Presentation（Compose 页面、ViewModel、UI State）
 │ 只调用模块公开用例/查询
 ▼
Application Orchestration（跨模块用例协调）
 │
 ▼
Business Modules（领域规则、用例、公开端口）
 ├─ Transaction
 ├─ Category
 ├─ Statistics
 ├─ Budget
 ├─ Data Management
 └─ Settings
 │
 ▼
Adapters / Infrastructure（模块内部实现）
 ├─ Room / SQLite
 ├─ 文件与 CSV
 ├─ Android 平台能力
 └─ 时间、币种等外部适配
```

Domain 不依赖 Presentation、Android、Room 或具体实现。各模块的 Data Adapter 实现本模块或领域层定义的端口。业务模块按垂直切片组织，页面可由所属模块负责；App Shell 只做导航与装配。

## 4. 目标运行形态

- 首期：单 Android App、单进程、本地 Room 数据库、离线运行。
- 模块隔离：先通过 Gradle 模块/包边界、可见性和依赖规则实现；是否拆成独立 Gradle module 以工程规模和并行交付需要决定。
- 后续：可增加文件备份、导入导出、多账户、多币种；云同步或服务端属于单独架构决策，不属于当前基线。

## 5. 设计边界

本架构不承诺换语言零成本。目标是避免技术实现渗透业务设计，降低迁移范围和联动成本。任何业务语义变化仍需走契约变更流程。

## 6. 已确认的正式架构决策

用户于 **2026-12-11** 正式确认以下架构基线：

1. **总体架构：** 模块化单体（Modular Monolith）+ 领域分层，并设置 Application Orchestration 跨模块协调层。
2. **核心模块关系：** Transaction 与 Category 相互独立；Statistics 仅依赖 Transaction 的只读事实查询契约。
3. **模块独立程度：** 业务模块采用垂直切片，各自管理公开契约、用例、领域规则、数据适配器及自身页面（如有）。
4. **跨语言接口：** 模块间使用语言无关 JSON 契约；不得暴露 Kotlin、Room、Compose 等实现类型。
5. **工程拆分策略：** 先固定逻辑模块、职责和依赖边界，再按工程规模决定 Gradle 子模块数量。

以上五项为已批准基线，不再属于待确认提案。尚未确认的领域细节和契约细节仍按各文档的待决事项管理。

