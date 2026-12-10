# ExpenseTracking AI 开发指引

开始任务前阅读：

1. [开发与代码规范](docs/DEVELOPMENT_RULES.md)
2. [开发设计书](docs/DEVELOPMENT_DESIGN.md)
3. [数据库 JSON 结构](database/schema.json)

执行约定：

- 所有日常开发直接在 `main` 分支，不创建功能分支，不要求 PR。
- 当前阶段开发优先，暂不安排测试；不得把未执行的测试描述为通过。
- 数据库表结构先更新 `database/schema.json`，再实现 Room 数据层。
- 修改范围保持最小；涉及架构、数据库和金额规则的重大决定先说明影响。
- 每批完成后汇报修改文件、功能状态、数据结构变化和未完成事项。
