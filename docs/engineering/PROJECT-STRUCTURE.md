# 工程结构规划

状态：Gradle 工程结构已定稿，8 模块骨架已创建；业务实现尚未开始。最终模块清单、依赖矩阵和装配规则以 [GRADLE-STRUCTURE.md](GRADLE-STRUCTURE.md) 为唯一实施基准。

## 1. 设计目标

- 保持已批准的模块化单体和垂直切片架构。
- 每个业务模块可由一个开发人员/AI 独立负责。
- 模块间只通过公开契约协作，不访问彼此私有 DAO、Entity、Repository 或 UI。
- 业务规则与 Kotlin、Compose、Room 解耦。
- 所有业务模块的主键和跨模块引用统一采用 UUID 字符串；数据库存储不得退回自增 Long。
- 避免为了“看起来模块化”而拆出大量没有独立价值的基础模块。

## 2. 已确定的逻辑目录

逻辑目录与 Gradle 物理拆分相对应，已按最终模块清单固定如下：

    ExpenseTracking/
    ├─ app/
    ├─ core/design-system/
    ├─ feature/
    │  ├─ transaction/
    │  ├─ category/
    │  ├─ statistics/
    │  ├─ budget/
    │  ├─ data-management/
    │  └─ settings/
    ├─ database/schema.json
    └─ docs/
       ├─ architecture/
       ├─ contracts/
       └─ engineering/
说明：当前仓库已建立 `docs/contracts/`，并已确定为 JSON Schema 与契约文档的唯一权威位置。Gradle 工程不另建 `:core:contracts`，也不复制第二份 Schema。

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

首期不拆 API/Impl 双模块。只有未来出现明确编译隔离、独立发布或依赖规模需求时，才单独评审某个模块的 API/Impl 拆分。

## 7. 数据库与模块边界

- 首期可以共享一个 SQLite 文件。
- 每张表只有一个模块拥有写入权。
- Transaction 模块拥有 transactions 表及其 DAO/Repository。
- Category 模块拥有 categories 表及其 DAO/Repository。
- Statistics 不拥有交易表，不直接访问交易 DAO/表。
- 跨模块事务由 :app 中的 Application Orchestration 通过应用级事务端口协调；Room Database 聚合和事务 Adapter 也放在 :app。
- database/schema.json 只描述逻辑持久化结构，不是模块调用契约。

## 8. 工程结构实施顺序（定稿）

1. 已冻结 docs/contracts/ 为 JSON Schema 唯一权威目录，UUID 与审计时间表示、错误对象已确定。
2. 首批 Transaction、Category、Statistics 和通用错误契约 v1.0 已冻结。
3. Gradle 模块清单、依赖矩阵、Application Orchestration 与 Room Database 物理位置已定稿。
4. 已创建 Gradle settings、根构建配置和 :app 最小启动入口。
5. 已建立 6 个 Feature 模块与 Design System 模块，并配置依赖矩阵。
6. 已加入契约 Schema 校验、Gradle 依赖边界检查入口。
7. 待生成 Gradle Wrapper，并在本地 Android SDK/JDK 环境完成首次 Sync/构建。

当前完成工程骨架，不包含业务用例、数据库 Entity/DAO、导航流程或实际业务页面。


## 9. 最终设计入口

工程实施必须以 [GRADLE-STRUCTURE.md](GRADLE-STRUCTURE.md) 为准。该文件已明确 8 个子模块、依赖方向、禁止建立的空壳模块、Room 数据库聚合、跨模块事务和工程创建前检查清单。


## 10. 工程骨架与工具链

当前实际构建配置与版本选择见 [BUILD-TOOLCHAIN.md](BUILD-TOOLCHAIN.md)，模块实施以 [GRADLE-STRUCTURE.md](GRADLE-STRUCTURE.md) 为准。根工程提供 `validateContracts`、`verifyModuleBoundaries` 和 `checkArchitecture` 任务。Gradle Wrapper 和首次本地构建仍待完成。
