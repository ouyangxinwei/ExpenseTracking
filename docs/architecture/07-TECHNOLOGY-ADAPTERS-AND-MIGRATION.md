# 07｜技术适配边界与语言迁移策略

状态：正式架构基线（用户于 2026-12-11 确认；个别细节仍按文内待决项管理）。

## 1. 技术分层

| 领域 | 当前技术 | 允许出现的位置 |
|---|---|---|
| Android 生命周期、权限、文件选择 | Android SDK | App Shell / Platform Adapter |
| 页面和交互 | Jetpack Compose | Presentation |
| 页面状态 | ViewModel、StateFlow | Presentation |
| 业务规则 | Kotlin 当前实现 | Domain 实现内部；业务语义需可移植 |
| 本地持久化 | Room / SQLite | Data Adapter |
| 逻辑数据定义 | JSON Schema | contracts / database 文档 |
| 文件导入导出 | CSV、JSON、Android 文件 API | Data Management + Platform Adapter |

## 2. 禁止技术泄漏

- Domain 不引用 Android Context、Compose、Room 注解、DAO 或具体数据库 API。
- 跨模块 DTO 不直接使用 Kotlin 专属对象或框架状态对象。
- UI 文案、格式化和导航不放进领域规则。
- 业务计算不放进 Composable 或 Room DAO SQL 中形成不可见规则。
- 平台专属功能通过接口/端口隔离，避免核心业务依赖 Android 生命周期。

## 3. 迁移策略

1. 冻结并标记当前业务契约版本。
2. 盘点模块公开能力、数据所有权和外部依赖。
3. 选择目标模块与新语言实现范围。
4. 在新语言中实现同一契约和业务规则。
5. 用契约样例核对输入输出、错误码、边界值和金额/日期语义。
6. 通过适配层切换调用方；保留回滚路径和数据兼容策略。
7. 完成数据迁移/兼容后，再移除旧实现。

## 4. 可替换与需保持稳定的内容

可替换：Compose UI、ViewModel、Room Adapter、文件访问实现、模块内部语言和框架。

需保持稳定或经过正式变更：业务规则、模块职责、契约字段语义、金额单位、日期口径、错误码、数据所有权和历史数据策略。

## 5. 迁移限制

- 语言迁移不是自动转换，也不是零成本。
- 若未来仍是纯 Android 客户端，Go 未必适合作为 Android UI 层；不同语言应按运行平台和模块边界选择。
- 跨进程/网络调用会增加序列化、故障、权限、延迟和版本管理成本，不应为了语言可替换而提前引入。
- 若改变业务规则，应视为业务变更而不是技术迁移。

## 6. 首期原则

当前先使用 Kotlin + Jetpack Compose + Room 实现 Android 离线应用，但代码组织必须遵守以上隔离边界。架构优先保证业务规则可移植，不要求 MVP 同时开发第二种语言。

## 7. 正式架构基线确认

用户于 **2026-12-11** 正式确认以下原则：模块化单体、领域分层和 Application Orchestration；Transaction/Category 相互独立，Statistics 只依赖 Transaction 只读契约；业务模块采用垂直切片；跨模块使用语言无关 JSON 契约，不暴露 Kotlin、Room、Compose 类型；先确认逻辑模块边界，再决定 Gradle 子模块数量。

Kotlin、Android、Compose、Room 仅是首期实现技术。未来迁移语言时应保持已批准的业务语义和契约，替换模块实现与技术适配器；不承诺零成本迁移，也不要求首期同时开发第二种语言。

