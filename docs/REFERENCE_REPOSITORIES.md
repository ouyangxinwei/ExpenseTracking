# 参考 GitHub 仓库

本文整理自原始构想文档 `ooooWiki/96-2027plan/03-项目文档/文档01-记账支出追踪.md` 中列出的三个 GitHub 项目。

这些仓库用于技术学习、架构比较和功能设计参考。它们不是 ExpenseTracking 的依赖，也不代表本项目已实现相同功能。实际借鉴代码前，应重新检查仓库当前状态、许可证、依赖版本、维护情况和代码质量。

## 1. Money-app-android

- 仓库：[https://github.com/2155957130/Money-app-android](https://github.com/2155957130/Money-app-android)
- 原始文档记录的技术特点：Kotlin + Room，纯离线手动记账，结构较简洁。
- 建议参考：
  - 离线记账的基本流程。
  - 流水与分类的数据组织方式。
  - Room Entity、DAO 和本地数据持久化的实现。
- 适合阶段：P1 数据层、P2 记账闭环。
- 使用边界：以学习基础实现为主，不默认照搬其 UI 或工程结构。

## 2. monay

- 仓库：[https://github.com/zouyahui/monay](https://github.com/zouyahui/monay)
- 原始文档记录的技术特点：Kotlin + Jetpack Compose + Room + MVVM。
- 建议参考：
  - Compose 页面组织和状态管理。
  - ViewModel 与 UI 的职责划分。
  - Room 与业务层之间的数据访问组织。
  - 现代 Android 项目的依赖和代码结构。
- 适合阶段：P0 工程准备、P1 数据层、P2 页面实现。
- 使用边界：重点比较架构和实现方式，结合本项目实际需求取舍。

## 3. AutoBookKeepingBeta

- 仓库：[https://github.com/FuShengDuoBuYu/AutoBookKeepingBeta](https://github.com/FuShengDuoBuYu/AutoBookKeepingBeta)
- 原始文档记录的技术特点：功能相对完整，包含收支记录、分类统计和报表，模块化结构可供参考。
- 建议参考：
  - 收支记录的完整业务场景。
  - 分类统计与报表的组织方式。
  - 功能模块拆分和后续扩展思路。
  - 自动账单识别方向的实现复杂度，仅作为远期研究。
- 适合阶段：P3 统计、P4 分类体验，以及后续增强规划。
- 使用边界：自动识别可能涉及短信权限、通知读取或 OCR，不纳入 MVP；任何相关能力必须单独评估隐私、权限和合规要求。

## 4. 对照使用方法

| 对照维度 | 重点检查 | 在本项目中的用途 |
|---|---|---|
| 工程结构 | 模块、包结构、职责边界 | 确定 Kotlin / Compose 工程组织 |
| UI 与状态 | 页面拆分、ViewModel、状态流 | 优化交互和状态管理 |
| 数据库 | Entity、DAO、关系、迁移 | 设计 Room 数据层 |
| 记账流程 | 新增、编辑、删除、查询 | 完成 MVP 业务闭环 |
| 统计 | 汇总 SQL、分类统计、图表 | 校验统计口径并规划增强 |
| 扩展能力 | 预算、导出、自动识别 | 作为后续版本参考 |

## 5. 参考项目检查清单

在正式借鉴某个仓库前，逐项记录：

- [ ] 当前仓库是否仍可访问。
- [ ] 最近提交时间及维护状态。
- [ ] LICENSE 是否允许计划中的使用方式。
- [ ] Android Gradle Plugin、Kotlin、Compose、Room 等版本是否兼容。
- [ ] 是否存在过时 API 或明显安全问题。
- [ ] 哪些设计值得借鉴，哪些不适合本项目。
- [ ] 若复制或改编代码，是否保留许可证和版权声明。

## 6. 参考原则

1. 以 ExpenseTracking 自身的开发设计书为项目需求基线。
2. 参考仓库只提供候选实现思路，不自动成为技术标准。
3. 优先借鉴清晰、可维护、适合当前阶段的设计。
4. 不因参考项目功能丰富而扩大 MVP 范围。
5. 对外部代码的复制、修改和分发，先确认许可证要求。
