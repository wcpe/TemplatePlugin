# 分包规范（防领域边界消失）

> 适用于仓库内所有 Kotlin / Java 源码。**包结构是架构的一部分，不是文件摆放的便利。**
> 模板的模块拓扑（`api` 契约 / `project:core` 实现 / `plugin` 组装）见 [../../ARCHITECTURE.md](../../ARCHITECTURE.md)，本规则约束模块**内部**的包组织。

## 1. 禁止平铺展开

- **一个包内直接放置的类型不宜超过约 20 个**（含 class / interface / enum / object / 顶层注解类型）。
- 逼近上限时按**职责**拆出子包，而不是继续往同一个包里加文件；拆出的子包再次逼近上限时继续下钻。
- 数值只是拦"一个包堆几十个类"的明显失控；真正区分垃圾桶的是 §3 的包名黑名单与 §4 的循环依赖禁令。

理由：一个包能在不被察觉的情况下膨胀到几十个类，说明这里没有领域划分，只有"先放着"。平铺包会让领域边界消失，读者无法判断哪些类型属于同一个内聚单元，最终必然出现跨域直接调用。

> **教训**：若拆完两个包互相 import，正确的解法是**调依赖方向**（把写的一侧收到状态自身、或把共享契约上提），不是继续拆或合并回大包。

## 2. 包结构必须表达模块职责

模板三个模块的根包约定：

```
top.wcpe.mc.plugin.template
├── api        ← api 模块根包：只放对外契约（接口 / 注解 / 枚举 / DTO）
└── core       ← project:core 根包：业务实现，按下述职责再分层
    ├── command    ← 命令入口（@CommandHeader / 子命令树）
    ├── service    ← 业务服务实现（@Service，实现 api 接口或内部契约）
    ├── repository ← 持久化访问（EasyQuery 实体与查询）
    └── config     ← 配置加载与重载
```

- `api` 包下**不得**出现 `impl` / `internal` / `support` 语义的子包——它是纯契约，没有任何实现；也**不得**出现任何具体平台/框架实现类型（与 [public-api-language.md](public-api-language.md) 一致）。
- `core` 包下按**领域职责**分层（command / service / repository / config / listener / task 等），不得按"技术分层之外再加一层业务无关的杂物包"。
- `plugin` 模块只做 TabooLib 描述与装配，不新增业务包。
- 包名与模块职责冲突时改包，**不要靠注释解释为什么它不一样**。

## 3. 禁止通用垃圾桶包名

以下包名**一律禁止**（任何层级）：

```
util  utils  common  misc  helper  manager  managers  base
```

- 这类名字不携带任何领域信息，一旦存在就会持续吸收无关类型，成为事实上的垃圾桶。
- 正确做法：**用能表达领域的名字**。
  - ❌ `core/util/TimeUtils.kt`、`core/util/StringHelper.kt`
  - ✅ `core/task/schedule/TickWindow.kt`、`core/config/parse/ValueCoercion.kt`
- 判断标准：如果无法用一句话说明"这个包里放的东西有什么共性"，说明名字没选对。
- 本禁令不影响模块自身的根包（如 `top.wcpe.mc.plugin.template.core`）。

## 4. 禁止循环包依赖

- 同一模块内，包之间不得循环引用（`a` 依赖 `b` 且 `b` 依赖 `a`）。
- 出现循环依赖 = 领域划分错误，必须二选一处理：
  - 把互相依赖的部分上提到它们的**共同父包**；
  - 或抽取共享契约到**更靠近模块根的包**（必要时到 `api` 模块），让双方都只依赖契约。
- **不得**用"把两个包合并成一个大包"来消除循环——那是把问题藏起来，直接违反 §1。

## 5. 依赖方向：api ← core ← plugin

- 依赖箭头只允许 `plugin` → `core` → `api`；`api` 不得依赖 `core`，`core` 不得依赖 `plugin`。
- `api` 公开签名不得引用 `core` 的实现类型（与 public-api-language.md §2.4 同一红线）。
- 命令层（`core/command`）可以依赖服务层（`core/service`），服务层不得反过来依赖命令层——反馈出口用接口/回调表达。

## 6. 违规示例 → 正确做法

| 违规 | 为什么违规 | 正确做法 |
| --- | --- | --- |
| `core/` 根包平铺二十多个类 | 平铺无分层 | 按职责拆 `command` / `service` / `repository` / `config` |
| `core/util/` 承载时间、字符串、调度、配置解析 | 垃圾桶包名 + 跨域混装 | 按归属拆到具体职责包 |
| `api/internal/GreetingImplHints.java` | `api` 里出现实现语义 | 实现细节留在 `core`，`api` 只留契约 |
| `core/service` 依赖 `core/command`，`core/command` 又依赖 `core/service` | 循环包依赖 | 反馈出口抽成接口，服务层只依赖接口 |
| `core/bukkit/PlayerResolver.kt` 只在 core 里散落平台粘合 | 平台细节无归属 | 集中到 `core` 内的明确适配包（如 `core/platform`），或说明其确属业务逻辑 |

## 7. 如何执行

- **人工 review（必须）**：合并前检查包结构——平铺超量、新出现禁用包名、循环依赖，均视为阻塞问题。
- 本规则不追溯既有代码，但**新增类型一律按本规则落包**；改到某处时顺手把它移到正确的包（精准修改原则，不做无关搬迁）。

## 8. 为什么要这么严

包是代码里**唯一不被编译器保护、却又决定阅读顺序**的结构。类名写错会编译失败，包放错谁都不会报错——所以它只会单向腐化：先平铺，再出现 `util`，然后是跨域直接调用，最后没人说得清哪个类属于哪条能力轴。分包规范是模块边界（`api` / `core` / `plugin`）在模块内部的延伸。
