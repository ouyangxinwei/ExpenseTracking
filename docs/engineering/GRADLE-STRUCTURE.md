# Gradle 工程结构定稿

状态：8 模块 Gradle 骨架已建立（2026-12-11）；业务功能尚未实现，首次本地 Gradle Sync/构建待执行。项目当前暂时暂停，详见 PROJECT-STATUS-AND-COMMIT-REVIEW.md。

## 1. 定稿原则

- 工程采用模块化单体，不拆微服务。
- 每个主要业务能力一个 Gradle Feature 模块，模块内部按垂直切片分层。
- App Shell 是 Composition Root，负责导航、依赖装配、应用级跨模块编排和 Room 数据库组装。
- 业务模块只依赖自身实现和明确批准的其他模块公开契约。
- 不建立没有明确职责的 common、utils、contracts、database 空壳模块。
- JSON Schema 的唯一权威来源仍为仓库 docs/contracts/；不建立重复的 Kotlin DTO 契约模块。
- API/Impl 暂不拆成双模块；先通过 Gradle 模块边界、公开接口和 Kotlin internal 控制内部实现。

## 2. 最终 Gradle 子模块清单

    :app
    :core:design-system
    :feature:transaction
    :feature:category
    :feature:statistics
    :feature:budget
    :feature:data-management
    :feature:settings

共 8 个 Gradle 子模块（包含 :app）。

| Gradle 模块 | 类型 | 职责 |
|---|---|---|
| :app | Android Application | App Shell、导航、Composition Root、Application Orchestration、Room Database 组装、应用级事务执行器 |
| :core:design-system | Android Library | 无业务含义的 Compose 设计系统、主题、通用 UI 组件 |
| :feature:transaction | Android Library | Transaction 的 contract、application、domain、data、presentation |
| :feature:category | Android Library | Category 的 contract、application、domain、data、presentation |
| :feature:statistics | Android Library | Statistics 的 contract、application、domain、data、presentation |
| :feature:budget | Android Library | Budget 的 contract、application、domain、data、presentation |
| :feature:data-management | Android Library | 导入、导出、备份、恢复及格式校验 |
| :feature:settings | Android Library | 默认币种、显示偏好和其他用户设置 |

首期所有 Feature 模块均采用一个 Gradle 模块内的垂直切片，不进一步拆分为 domain/data/presentation Gradle 子模块。每个模块的内部目录按实际职责建立，不要求没有内容的层级目录。

## 3. 明确不建立的模块

- 不建立 :core:contracts：JSON Schema 是语言无关契约权威来源；运行时 Kotlin 类型由各业务模块按契约映射，不需要单独 DTO 模块。
- 不建立 :core:application-orchestration：首期 Application Orchestration 放在 :app 内，避免 Feature Presentation 对协调模块的反向依赖和 Gradle 环依赖。
- 不建立 :core:database：首期 Room Database 聚合与迁移入口放在 :app；各 Feature 拥有自己的 Entity、DAO 和 Repository Adapter。App 只在 Room Database 注册时引用各模块 Entity/DAO，不得把它们用于业务逻辑或对其他 Feature 转发。
- 不建立独立 API/Impl 双模块：当前公开契约通过模块公开接口表达，内部实现保持模块内聚。只有未来编译隔离或依赖规模确有需要时再评估拆分。

## 4. 依赖方向

逻辑依赖如下：

- :app → 所有 Feature、:core:design-system
- 每个 Feature → :core:design-system
- :feature:statistics → :feature:transaction（只读事实公开契约）
- :feature:budget → :feature:transaction（只读事实公开契约）
- :feature:data-management → Transaction、Category、Budget、Settings 的 Import/Export 公开契约
- Transaction 与 Category 不互相依赖。
- 所有 Feature 均不得依赖 :app。
- 禁止任何循环依赖。

### 4.1 允许依赖矩阵

| 模块 | 允许的 Gradle 项目依赖 |
|---|---|
| :app | 所有 Feature、:core:design-system |
| :core:design-system | 无业务 Feature 依赖 |
| :feature:transaction | :core:design-system |
| :feature:category | :core:design-system |
| :feature:statistics | :feature:transaction、:core:design-system |
| :feature:budget | :feature:transaction、:core:design-system |
| :feature:data-management | Transaction、Category、Budget、Settings、:core:design-system |
| :feature:settings | :core:design-system |

### 4.2 跨模块调用规则

- Gradle 依赖只允许调用方访问被依赖 Feature 的公开契约/接口。
- Feature 内部实现、Repository 实现、ViewModel、Composable 私有状态和 DAO 不得作为跨模块业务 API。
- Statistics/Budget 只能使用 Transaction 的只读事实查询契约，不得访问 Transaction 数据库表、Entity 或 DAO。
- Data Management 只能使用各模块公开的 Import/Export 接口，不得遍历或直接读写其他模块私有表。
- Feature Presentation 不依赖 App Orchestration；App Shell 通过参数、回调或注入的操作接口将应用用例接入页面。

## 5. Application Orchestration 与事务位置

Application Orchestration 物理上放在：

    :app
    └─ src/main/kotlin/<package>/
       └─ application/
          └─ orchestration/
             ├─ transaction/
             └─ data-management/

它负责跨模块用例顺序、分类校验、错误映射、事务边界和模块能力装配，不拥有 Transaction/Category 领域规则和业务主数据。

首期共享一个 Room/SQLite 数据库。Room Database 的聚合入口与应用级 ApplicationTransactionRunner Adapter 放在 :app。各 Feature 自己定义并拥有 Entity、DAO、Repository Adapter；App 在 Room @Database 注册实体和 DAO，并把生成的 DAO 注入对应 Feature Adapter。App 对 Entity/DAO 的引用严格限于数据库组装和依赖注入，不得在 App 业务逻辑中直接查询或修改业务表。

分类最终校验与流水写入由 App Orchestration 在同一个 Room 数据库事务中协调。参与的 Feature Adapter 必须使用同一个数据库实例/事务上下文。分类启停写入也必须与该事务规则兼容。不得让 Transaction 模块直接调用 Category 内部 DAO。

## 6. Feature 内部目录规范

    feature/<name>/src/main/
    └─ kotlin/<package>/
       ├─ contract/       # 对外公开接口、请求/响应映射、错误码
       ├─ application/    # 本模块用例和流程
       ├─ domain/         # 纯业务模型、值对象、不变量、规则
       ├─ data/
       │  ├─ local/       # 本模块 Room Entity/DAO
       │  ├─ repository/  # Repository 实现
       │  └─ mapper/
       └─ presentation/   # Compose 页面、ViewModel、UI State

按模块实际需要创建目录，不要求每个模块机械地包含所有目录。Domain 不依赖 Android、Compose、Room；Presentation 不直接访问 DAO；Data 不拥有跨模块业务规则。

## 7. Gradle 根目录与配置组织

    ExpenseTracking/
    ├─ settings.gradle.kts
    ├─ build.gradle.kts
    ├─ gradle/
    │  └─ libs.versions.toml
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

- 插件与依赖版本集中由 Version Catalog 管理。
- 插件版本在根构建配置统一声明，子模块只应用插件。
- Android SDK、Kotlin、Compose、Room 等版本在实际建工程时结合当时稳定版本确定；本文件不提前锁定可能过期的版本号。
- settings.gradle.kts 只 include 上述 8 个模块。
- 不在首期引入自定义 Gradle Convention Plugin；重复配置真实出现后再抽取。
- JSON Schema 校验工具链后续加入构建/CI；校验必须启用 format assertion。

## 8. 目录与命名约定

| 项目 | 约定 |
|---|---|
| Gradle project path | 全小写 kebab-case |
| 目录 | 与 Gradle project path 对应 |
| Kotlin package | 全小写，按组织域名和模块命名 |
| Feature 公开 API | 放在 contract 包，保持最小 |
| 内部实现 | 不标记为公共 API；优先使用 Kotlin internal |
| 业务 ID | UUID 字符串 |
| 审计时间 | UTC RFC 3339 固定三位毫秒，Z 结尾 |
| 数据库 | 单 Room/SQLite 文件，表写入权按模块隔离 |

## 9. 工程创建前检查清单

- [ ] 首批公共契约 v1.0 冻结。
- [ ] 所有模块的业务数据所有权与依赖矩阵一致。
- [ ] App Orchestration、Room Database 聚合和事务执行器位置明确。
- [x] 确认各 Feature 的 Android Library 插件和 Compose 开启范围。
- [x] 设置初始包名、minSdk/targetSdk 和版本基线（包名及 minSdk 为发布前可复核的初始假设）。
- [ ] 明确 Room schema 导出与迁移文件保存位置。
- [x] 配置契约 Schema 校验工具和 format assertion。
- [ ] 生成并提交 Gradle Wrapper 脚本及 JAR。
- [ ] 在本地 Android SDK/JDK 环境完成首次 Gradle Sync 与最小构建。

## 10. 实施状态与边界

本文件既记录最终工程结构，也记录已实施的骨架现状：8 个 Gradle 子模块、根构建配置、Version Catalog、基础 Manifest、最小 App Shell、Design System Theme 和契约/模块边界校验入口均已提交。它们只代表工程骨架，不代表业务功能已经实现。

尚未完成：Gradle Wrapper 脚本及 JAR、首次本地 Gradle Sync/构建、Room schema 导出与迁移目录策略。未实际执行的构建和检查不得标记为通过。当前项目已暂时暂停，不继续扩大实施范围；恢复条件和状态以 PROJECT-STATUS-AND-COMMIT-REVIEW.md 为准。
