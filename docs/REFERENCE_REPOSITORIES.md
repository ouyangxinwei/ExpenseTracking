# 参考 GitHub 仓库与技术标准

本文整理 ExpenseTracking 可参照的开源项目和官方编码规范。参考项目用于学习设计与实现方式，不是本项目的运行依赖，也不代表 ExpenseTracking 已实现对应功能。

## 一、记账业务参考项目

### 1. Money-app-android

- 仓库：https://github.com/2155957130/Money-app-android
- 原始项目资料记录的方向：Kotlin、Room、本地离线手动记账。
- 建议重点查看：
  - 收入、支出的基本录入流程。
  - 流水与分类的数据关系。
  - Room Entity、DAO 和本地持久化。
  - 新增、编辑、删除、查询的业务闭环。
- 对应 ExpenseTracking：P1 数据层、P2 核心记账流程。
- 注意：该仓库的当前可访问性、最新代码、许可证和依赖版本，接手开发时需重新核实；不要仅凭历史说明复制代码。

### 2. monay

- 仓库：https://github.com/zouyahui/monay
- 原始项目资料记录的方向：Kotlin、Jetpack Compose、Room、MVVM。
- 建议重点查看：
  - Compose 页面组织和 UI 状态管理。
  - ViewModel 与 UI 的职责边界。
  - Room 数据访问与业务逻辑的组织。
  - 工程目录、依赖和模块划分。
- 对应 ExpenseTracking：P0 工程准备、P1 数据层、P2 页面实现。
- 注意：仓库当前状态、许可证和技术版本需重新核实；若无法访问，应以官方 Android 示例作为架构依据。

### 3. AutoBookKeepingBeta

- 仓库：https://github.com/FuShengDuoBuYu/AutoBookKeepingBeta
- 项目说明：https://github.com/FuShengDuoBuYu/AutoBookKeepingBeta/wiki
- 已查阅的公开说明显示：这是一个 Java Android 自动记账项目，涉及通知账单识别、手动记账、分类、报表和云端同步；项目代码主要位于 `AutoBookKeeping/`，包含 `app/`、页面、服务和资源等目录。
- 建议重点查看：
  - 手动记账和账单管理的业务场景。
  - 分类、查询和月度报表的功能设计。
  - 通知识别的整体流程及其误判处理。
  - 后续自动化功能的权限、隐私和数据安全风险。
- 对应 ExpenseTracking：P3 统计、后续增强功能研究。
- 使用边界：
  - 该项目以 Java 和通知读取为主，不作为 Kotlin / Compose 编码标准。
  - 通知识别、云端同步、登录等不属于当前离线 MVP。
  - 不复制其权限或自动识别实现；未来若考虑相关功能，必须先单独评估隐私、权限、合规和用户授权。

## 二、Android 官方示例与架构参考

### 4. Android Architecture Samples

- 仓库：https://github.com/android/architecture-samples
- 定位：Android 架构工具和模式示例；当前主线示例包含 Jetpack Compose、单 Activity、Navigation Compose、每个页面/功能对应的 ViewModel、Flow / Coroutines、Repository、Room 本地数据源和依赖注入。
- 建议重点查看：
  - `app/`：应用入口与整体组织。
  - Presentation：Compose Screen 与 ViewModel 的职责分配。
  - Data：Repository、Room DAO 和数据源边界。
  - Flow / Coroutines：响应式数据和异步操作。
- 对应 ExpenseTracking：MVVM、Presentation / Domain / Data 分层和数据访问方式。
- 不必照搬：示例中的远程数据源、测试体系、Hilt 配置或产品 flavor；按 ExpenseTracking 当前需求选择。

### 5. Compose Samples

- 仓库：https://github.com/android/compose-samples
- 定位：Android 官方 Jetpack Compose 独立示例集合，覆盖不同复杂度和 UI 场景。
- 建议重点查看：
  - Material 3 组件与主题。
  - 表单、文本输入和用户交互。
  - 列表、导航和页面状态。
  - 深色 / 浅色主题、动态颜色和自适应布局。
  - 可复用 Composable 的组织方式。
- 对应 ExpenseTracking：记账录入、流水列表、分类管理、统计页面和主题。

### 6. Now in Android

- 仓库：https://github.com/android/nowinandroid
- 定位：使用 Kotlin 和 Jetpack Compose 构建的完整 Android 示例应用，适合观察较大型项目的模块组织和端到端实现。
- 建议重点查看：
  - `app/`：应用入口与组装。
  - `core/`：可复用基础能力。
  - `feature/`：按功能组织模块。
  - `build-logic/`：Gradle 构建逻辑。
  - `docs/`：架构与工程说明。
  - UI、Repository、数据流和 Material 3 的整体配合。
- 对应 ExpenseTracking：工程逐渐扩大后的模块化、依赖边界和完整应用组织。
- 不必照搬：该项目的规模、模块数量、网络同步、依赖注入和测试配置不一定适合当前 MVP。先保持简单，确有需要再模块化。

## 三、Kotlin 官方编码规范

### 7. Kotlin Coding Conventions

- 官方文档：https://kotlinlang.org/docs/coding-conventions.html
- Kotlin 官方文档源码/项目：https://github.com/JetBrains/kotlin
- 建议重点遵循：
  - 包名、文件名、类名、函数名和属性命名。
  - 源文件与包结构组织。
  - 缩进、空格、换行和格式化。
  - 不可变数据优先（`val`、只读集合）。
  - 空安全、Lambda、扩展函数和惯用语法。
- 对应 ExpenseTracking：所有 Kotlin 源代码的基础风格标准。
- 建议 Android Studio / IntelliJ 使用 Kotlin 官方代码风格，并在项目规则允许时启用格式检查。

## 四、参考标准优先级

遇到不同项目写法不一致时，按以下顺序决策：

1. 用户对 ExpenseTracking 的最新明确要求。
2. ExpenseTracking 的 `docs/DEVELOPMENT_DESIGN.md` 产品与技术设计。
3. ExpenseTracking 的 `docs/DEVELOPMENT_RULES.md` 项目开发约束。
4. Kotlin 官方 Coding Conventions（语言风格）。
5. Android Architecture Samples（架构模式）。
6. Compose Samples（Compose UI 实现）。
7. Now in Android（完整工程组织，按需借鉴）。
8. 三个记账业务项目（业务流程和功能设计参考）。

参考项目不是强制模板。不要为了模仿大型项目而给 MVP 增加不必要的复杂度。

## 五、按开发阶段使用参考库

| ExpenseTracking 工作内容 | 首选参照 | 辅助参照 |
|---|---|---|
| Kotlin 命名、格式、文件组织 | Kotlin Coding Conventions | Android 官方示例 |
| Android 分层、ViewModel、Repository | Architecture Samples | Now in Android |
| Compose 页面、表单、主题、列表 | Compose Samples | Now in Android |
| Room、本地数据持久化 | Architecture Samples | Money-app-android（核实后） |
| 收支录入、分类、流水 | Money-app-android、monay（核实后） | AutoBookKeepingBeta |
| 月度汇总、报表和统计 | AutoBookKeepingBeta | 其他记账项目 |
| 大型工程模块化 | Now in Android | Architecture Samples |
| 自动通知识别 | AutoBookKeepingBeta（仅研究） | 不纳入当前 MVP |

## 六、借鉴代码前的检查清单

- [ ] 确认仓库当前可访问，检查默认分支和最近提交。
- [ ] 阅读 LICENSE，确认是否允许计划中的使用、修改和分发。
- [ ] 检查 Kotlin、AGP、Compose、Room 等依赖版本是否兼容。
- [ ] 检查 API 是否过时，以及是否存在安全或隐私风险。
- [ ] 明确要借鉴的是业务流程、架构思想还是具体代码。
- [ ] 若复制或改编代码，保留所需版权声明和许可证文本。
- [ ] 将采用的方案与 ExpenseTracking 设计书和开发规范核对。

## 七、与当前项目开发策略的关系

- ExpenseTracking 仍以本项目设计书和开发规范为准。
- 当前阶段开发优先、暂缓测试；参考项目中的测试配置不意味着当前必须引入。
- 数据库逻辑结构先维护在 `database/schema.json`，再同步实现 Room。
- 当前 MVP 以本地离线记账为核心，不因参考项目具有云端、登录或自动识别功能而扩大范围。
