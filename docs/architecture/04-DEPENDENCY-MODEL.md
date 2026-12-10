# 04｜模块依赖关系与分层规则

状态：架构基线草案，待确认。依赖只能指向公开契约；禁止循环依赖。

## 1. 业务模块依赖图

```mermaid
flowchart TB
    Shell[App Shell]
    UI[Presentation / Screens]
    Tx[Transaction]
    Cat[Category]
    Stats[Statistics]
    Budget[Budget]
    DM[Data Management]
    Settings[Settings]
    Infra[Platform & Storage Adapters]

    Shell --> UI
    UI --> Tx
    UI --> Cat
    UI --> Stats
    UI --> Budget
    UI --> DM
    UI --> Settings

    Tx -->|分类有效性契约| Cat
    Stats -->|流水只读查询契约| Tx
    Stats -->|分类元数据契约| Cat
    Budget -->|流水统计/只读契约| Tx
    Budget -->|分类范围契约| Cat
    Budget -->|设置查询契约（必要时）| Settings

    DM -->|导入/导出契约| Tx
    DM -->|导入/导出契约| Cat
    DM -->|导入/导出契约| Budget

    Tx -.-> Infra
    Cat -.-> Infra
    Settings -.-> Infra
    DM -.-> Infra
```

箭头表示调用/依赖公开能力，虚线表示模块实现依赖具体适配器。实际代码中由装配层绑定实现。

## 2. 依赖矩阵

| 调用方 | 可依赖 | 禁止依赖 |
|---|---|---|
| App Shell | 各模块公开入口、Presentation | 模块内部实现 |
| Presentation | 各模块公开用例/查询和 UI State 映射 | DAO、Entity、数据库、其他模块内部类 |
| Transaction | Category 公开分类校验契约、自身 Domain | Statistics、Budget、UI、Room 具体类型 |
| Category | 自身 Domain | Transaction 的内部实现、UI |
| Statistics | Transaction 只读契约、Category 元数据契约 | Transaction DAO/表、UI |
| Budget | Transaction 只读契约、Category 契约、必要时 Settings 契约 | Transaction 私有表、UI |
| Data Management | 各模块导入/导出契约、文件适配器 | 其他模块 DAO/私有表 |
| Settings | 自身公开设置契约和适配器 | 业务模块内部实现 |

## 3. 分层依赖规则

- Presentation → Domain 公共用例/查询。
- Domain → 语言无关业务语义与抽象端口；不依赖 Android、Compose、Room。
- Data Adapter → Domain 端口；实现持久化、文件和平台能力。
- App Shell → 装配 Presentation、模块入口与适配器。
- 禁止 Domain → Presentation/Data 实现。
- 禁止业务模块依赖 App Shell。
- 禁止跨模块引用私有包、内部 DAO、Room Entity、ViewModel 或 Composable。

## 4. 重要边界说明

- Transaction 使用 Category 校验接口，Category 不反向依赖 Transaction，避免循环依赖。
- Statistics 和 Budget 只读取 Transaction 的公开查询结果，不直接访问交易表。
- Data Management 是协调者，不是数据库管理员；每个模块仍拥有自己的数据写入权。
- Settings 不是全局状态桶。其他模块只读取被明确批准的设置字段。
- 公共基础模块只容纳稳定、通用、无业务归属的能力；不要将所有 DTO、工具类都放入 common。

## 5. 物理工程结构建议

```text
:app
:core:contracts
:core:common          # 仅稳定通用能力，按需
:feature:transaction
:feature:category
:feature:statistics
:feature:budget
:feature:data-management
:feature:settings
```

首期可先在单 Gradle module 中通过 package、接口可见性和依赖规则保持同样边界；代码出现后再决定是否拆子模块。未拆 Gradle module 不代表可以跨边界访问内部实现。
