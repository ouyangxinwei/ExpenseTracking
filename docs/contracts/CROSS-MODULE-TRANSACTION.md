# 跨模块事务边界设计

状态：设计提案；具体 Room 事务适配方式待工程阶段验证。

## 1. 要解决的问题

创建或修改 Transaction 时，必须同时满足：
1. Category 存在；
2. Category 处于启用状态；
3. Category 的 INCOME/EXPENSE 类型与 Transaction 一致；
4. 分类最终校验与流水写入之间不能出现状态竞态。

Transaction 和 Category 已批准为相互独立模块，因此 Transaction 不得直接调用 Category 内部实现。

## 2. 推荐调用顺序

```text
Transaction Presentation
        |
        v
Application Orchestration
        |
        v
ApplicationTransactionRunner
        |
        +---- Category public validation contract
        |
        +---- Transaction public create/update contract
        |
        v
Shared local database transaction
```

Application Orchestration 负责流程，不拥有分类或流水业务规则。

## 3. 事务要求

- 分类校验和流水写入必须处于同一数据库事务边界。
- Category 的停用/修改操作也必须遵守相同的本地数据库事务协调规则。
- 模块只通过公开契约操作数据；不允许协调层直接注入 DAO 或写其他模块私有表。
- 如果校验失败，流水不得写入。
- 如果写入失败，整个用例必须回滚。
- 事务边界实现可以使用 Room/SQLite，但该技术类型不得进入 JSON 契约或 Domain。

## 4. 推荐抽象

Application Orchestration 依赖一个应用级事务执行端口（例如 ApplicationTransactionRunner）。首期 Adapter 使用 Room 的数据库事务实现它。模块 Repository/Adapter 参与同一个数据库事务上下文，但不互相依赖。

具体实现必须在工程阶段验证：Room 事务是否覆盖所有参与的模块 Adapter、并发停用分类时是否满足预期隔离行为。

## 5. 为什么不使用事件或 Saga

首期是单进程、单本地数据库。为一次分类校验和流水写入引入事件总线、消息队列或 Saga 会增加不必要复杂度。若未来拆分服务或数据库，再单独设计分布式一致性。

## 6. 验收场景（设计级）

- 分类不存在：返回 CATEGORY_RESOURCE_NOT_FOUND，不写流水。
- 分类停用：返回 CATEGORY_VALIDATION_INACTIVE，不写流水。
- 分类类型不匹配：返回 CATEGORY_VALIDATION_TYPE_MISMATCH，不写流水。
- 分类校验通过且保存成功：一次提交完成。
- 保存失败：回滚本次用例。
- 并发停用与创建：最终结果必须符合数据库事务隔离策略，不得出现校验后仍使用已停用分类的未定义状态。
