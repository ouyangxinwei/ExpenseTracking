# 工程结构规划

状态：Gradle 工程结构已于 2026-12-11 定稿；尚未创建工程。最终模块清单、依赖矩阵和装配规则以 [GRADLE-STRUCTURE.md](GRADLE-STRUCTURE.md) 为唯一实施基准。

## 1. 设计目标

- 保持已批准的模块化单体和垂直切片架构。
- 每个业务模块可由一个开发人员/AI 独立负责。
- 模块间只通过公开契约协作，不访问彼此私有 DAO、Entity、Repository 或 UI。
- 业务规则与 Kotlin、Compose、Room 解耦。
- 所有业务模块的主键和跨模块引用统一采用 UUID 字符串；数据库存储不得退回自增 Long。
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
├─ database/
│  └─ schema.json                 # Room/SQLite 逻辑结构，不是业务 API 契约
└─ docs/
   ├─ architecture/
   ├─ contracts/
   └─ engineering/
```

说明：当前仓库已建立 `docs/contracts/`，本阶段暂定其为 JSON Schema 与契约文档的唯一权威位置。只有未来契约规模或自动生成工具确有需要时，才考虑迁移到根目录 `contracts/`；迁移必须一次性完成并更新所有链接，禁止同时维护两份权威 Schema。

## 3. 最终 Gradle 映射（已定稿）

```text
:app
:core:design-system
:feature:transaction
:feature:category
:feature:statistics
:feature:budget
:feature:data-management
:feature:settings
```

共 8 个 Gradle 子模块。明确不建立 :core:contracts、:core:application-orchestration、:core:database，也不拆分 API/Impl。详细理由、允许依赖矩阵和实施约束见最终定稿文件。

## 4. Application Orchestration 的物理位置

逻辑上必须独立于业务模块，负责跨模块用例协调；物理位置已确定为 `:app` 的 `application/orchestration` 包中。

首期不提取为独立 Gradle 模块；未来只有出现明确复用/编译隔离需求并能证明依赖无环时，才重新评估：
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

## 8. 工程结构实施顺序（定稿）

1. 已冻结 docs/contracts/ 为 JSON Schema 唯一权威目录，UUID 与审计时间表示、错误对象已确定。
2. 首批 Transaction、Category、Statistics 和通用错误契约 v1.0 已冻结。
3. Gradle 模块清单、依赖矩阵、Application Orchestration 与 Room Database 物理位置已定稿。
4. 下一阶段在用户明确授权后，建立 Gradle settings、根构建配置和 :app。
5. 按依赖顺序建立 Feature/Core 模块。
6. 加入契约 Schema 校验与依赖边界检查。
7. 建立模块交接模板和本地构建入口。

当前仍只完成设计定稿，不创建 Gradle 文件或 Kotlin 源码。


## 9. 最终设计入口

工程实施必须以 [GRADLE-STRUCTURE.md](GRADLE-STRUCTURE.md) 为准。该文件已明确 8 个子模块、依赖方向、禁止建立的空壳模块、Room 数据库聚合、跨模块事务和工程创建前检查清单。
