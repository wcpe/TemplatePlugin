---
paths:
  - "**/src/main/**/*.kt"
  - "**/src/main/**/*.java"
---

# Bukkit 线程边界规则

> 适用于所有运行期代码。Bukkit/Paper 服务端对象是**非线程安全的实时状态**，线程边界是正确性问题，不是性能优化。

## 1. 禁止异步直接访问 Bukkit live state

除非目标 API 的官方文档明确声明线程安全或提供专用异步入口，否则异步线程禁止直接访问 Bukkit / Paper / Folia 的运行期对象与全局查询，包括但不限于：

- `Player` / `Entity` / `World` / `Location` / `Inventory` / `Scoreboard`。
- `Bukkit.getOnlinePlayers()`、`Bukkit.getPlayer(...)`、`Bukkit.getEntity(...)`。
- `world.players`、`entity.location`、`entity.world`、`player.inventory`。
- 任何会读写区块、实体、玩家、背包、计分板或发起 Bukkit 事件的调用。

"只是读一下"不视为例外；这些对象代表服务端实时状态，异步读取同样可能竞态或触发平台保护。

## 2. live handle 与快照边界

- `Player` / `Entity` / `World` / `Inventory` / `Scoreboard` 等 Bukkit 对象是 live handle，只能在主线程 / 玩家线程 / 区域线程内短暂使用，**不得跨线程缓存、传入异步任务或作为快照保存**。
- `Location` 默认按 live state 处理：进入异步前必须复制为不可变值，至少包含 `worldKey`（或世界名）与坐标，不保留 `World` 引用。
- 异步代码只能消费项目自有快照、值对象、UUID、worldKey、坐标等稳定数据；如需再次触碰 Bukkit 对象，必须重新调度回安全线程。

## 3. 允许异步执行的内容

- 外部服务调用、持久化访问（EasyQuery 数据库 IO）、HTTP / 文件 IO、YAML/JSON 解析。
- 资源索引、压缩、纯 CPU 计算。
- 读取本项目自己维护的不可变快照、并发容器或值对象。

## 4. 标准线程模型：三段式

涉及 Bukkit live state 的路径必须拆成三段：

1. **主线程**：读取 Bukkit live state 并生成快照（UUID、坐标、必要字段）。
2. **异步线程**：执行 IO、解析、聚合等重活，只消费快照。
3. **主线程**：回写 Bukkit 状态、发消息、更新实体或玩家可见状态。

不得为了减少一次调度而在异步线程直接触碰 Bukkit live state。

## 5. 调度入口约定

- 调度优先使用 TabooLib 提供的执行器（`submit` / `submitAsync` 等平台抽象），或 `Bukkit.getScheduler()` 的 `runTask` / `runTaskAsynchronously`；**任选其一后在项目内保持统一**，不要同一模块混用两套。
- **禁止**新建裸 `Thread` / `newFixedThreadPool` 处理 Bukkit 相关业务——游离线程池在插件卸载后不会被收回，会导致类加载器泄漏与"插件还在跑"的假活。
- 需要周期 / 延迟任务时使用调度器的 timer / later 语义并**持有返回的句柄**，在插件 `disable` / 业务结束时 `cancel()`，不得泄漏周期任务。
- 异步任务抛出未捕获异常时必须记录中文 ERROR 日志；不得静默吞掉（见 [logging.md](logging.md)）。
- 若目标服务器环境可能为 Folia：不假设存在全局主线程，调度前先确认归属（玩家 / 区域 / 全局），不确定时 fail-fast 输出中文 WARN，不降级为异步直接执行。

## 6. 数据库与 IO 纪律

- EasyQuery 查询 / 写入默认视为阻塞 IO：**不得在服务端主线程执行**可能产生明显延迟的数据库调用；小规模本地 SQLite 查询如需在主线程执行，必须在代码注释中说明理由（如启动装配期一次性加载）。
- 事务边界内不混入 Bukkit API 调用；先完成事务，再回到主线程应用结果。

## 7. 测试要求

新增或修复线程调度逻辑时，用单元测试覆盖可测试的部分：

- 快照生成逻辑是纯函数、可在无 Bukkit 环境下测试。
- 调度编排（先异步后回主线程）可注入测试调度器验证顺序。
- 已确认无法单测的平台粘合代码，在验收清单中说明由真机测试覆盖。
