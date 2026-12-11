# 工程结构规划

状态：工程结构设计提案；尚未批准 Gradle 子模块数量，尚未创建工程。

## 1. 设计目标

- 保持已批准的模块化单体和垂直切片架构。
- 每个业务模块可由一个开发人员/AI 独立负责。
- 模块间只通过公开契约协作，不访问彼此私有 DAO、Entity、Repository 或 UI。
- 业务规则与 Kotlin、Compose、Room 解耦。
- 避免为了“看起来模块化”而拆出大量没有独立价值的基础模块。

## 2. 推荐的逻辑目录

逻辑目录不依赖 Gradle 是否拆分，建议先固定如下：

```text
ExpenseTracking/
├─ app/
│  └─ src/main/
│     ├─ application/             # App 级用例装配/协调入口
│     ├─ navigation/
│     └─ platform/
├─ core/
│  ├─ contracts/                  # JSON Schema 的校验/生成工具与版本索引
│  └─ design-system/              # 无业务规则的通用 UI
├─ features/
│  ├─ transaction/
│  │  ├─ contract/                # 本模块公开能力说明/适配
│  │  ├─ application/
│  │  ├─ domain/
│  │  ├─ data/
│  │  ├─ presentation/
│  │  └─ docs/
│  ├─ category/                   # 同样的垂直切片结构
│  ├─ statistics/
│  ├─ budget/
│  ├─ data-management/
│  └─ settings/
├─ contracts/                     # 语言无关 JSON Schema（权威来源）
│  ├─ common/
│  ├─ transaction/v1/
│  ├─ category/v1/
│  ├─ statistics/v1/
│  ├─ budget/v1/
│  └─ data-management/v1/
├─ database/
│  └─ schema.json                 # Room/SQLite 逻辑结构，不是业务 API 契约
└─ docs/
   ├─ architecture/
   ├─ contracts/
   └─ engineering/
```

说明：仓库当前已有 `database/schema.json` 和 `docs/contracts/`。上面的 `contracts/` 根目录是未来将 JSON Schema 从说明文档中提升为机器校验资产的候选位置；本次不移动现有文件，避免在契约目录尚未冻结时造成重复权威来源。下一步应决定 JSON Schema 的最终唯一存放位置。

## 3. 推荐 Gradle 映射（候选）

```text
:app
:core:design-system
:core:contracts                 # 仅在需要生成/共享运行时 DTO 时建立
:core:application-orchestration # 仅在依赖方向可保持无环时独立建立
:feature:transaction
:feature:category
:feature:statistics
:feature:budget
:feature:data-management
:feature:settings
```

这是候选，不是已批准的最终拆分。第一阶段至少应保证每个 feature 有独立逻辑目录和清晰 public API。是否为所有 feature 建立 Gradle 子模块，需在依赖图和构建配置阶段最终确认。

## 4. Application Orchestration 的物理位置

逻辑上必须独立于业务模块，负责跨模块用例协调；物理上可先放在 `:app` 的 `application/orchestration` 包中。

只有在以下条件成立时，才将其提取为 `:core:application-orchestration`：
- 它只依赖各模块公开 API；
- 业务模块不反向依赖该协调模块；
- Presentation 可通过注入的接口/回调调用协调用例；
- Gradle 依赖图无环。

不允许为了单独建模块而制造循环依赖。

## 5. Feature 内部标准结构

每个业务模块采用相同概念分层，但不强制所有模块文件数量相同：

- contract：公开命令/查询/DTO/错误映射；JSON Schema 是语言无关权威契约。
- application：本模块用例和流程。
- domain：实体、值对象、不变量和业务规则。
- data：Repository 实现、Room Adapter、映射器。
- presentation：页面、ViewModel、UI State、用户交互。
- docs：模块说明、契约样例、交接与验收记录。

Domain 不依赖 Android、Compose、Room。Presentation 不直接访问 DAO。Data 不拥有跨模块业务规则。

## 6. API 隔离策略

首期建议先用 Gradle 模块边界和公开包/接口控制依赖。Transaction 的只读事实查询接口是 Statistics、Budget 的唯一交易依赖面；Category 的校验接口是 Application Orchestration 的唯一分类依赖面。

若仅靠包可见性无法阻止内部实现被引用，再将高复用模块拆为 `:feature:transaction:api` + `:feature:transaction:impl` 等 API/实现子模块。不要一开始就为所有模块机械地拆成 API 与 Impl。

## 7. 数据库与模块边界

- 首期可以共享一个 SQLite 文件。
- 每张表只有一个模块拥有写入权。
- Transaction 模块拥有 transactions 表及其 DAO/Repository。
- Category 模块拥有 categories 表及其 DAO/Repository。
- Statistics 不拥有交易表，不直接访问交易 DAO/表。
- 跨模块事务由 Application Orchestration 通过应用级事务端口协调；具体 Room 实现放在 Adapter/Composition Root。
- database/schema.json 只描述逻辑持久化结构，不是模块调用契约。

## 8. 工程结构实施顺序

1. 冻结 JSON Schema 权威目录、ID 与时间表示、错误对象。
2. 冻结 Transaction、Category、Statistics 的首批公开契约。
3. 冻结模块依赖矩阵和 Application Orchestration 物理位置。
4. 建立 Gradle settings、根构建配置和 :app。
5. 按模块依赖顺序建立 feature/core 模块。
6. 建立契约校验任务和依赖边界检查。
7. 建立模块交接模板和本地构建入口。

本阶段只规划，不创建 Gradle 文件或 Kotlin 源码。
