# AGENTS.md — TemplatePlugin 项目手册

> 面向在本仓库工作的 AI 代理与人类协作者的**单一入口**。
> 权威真源按优先级：`ARCHITECTURE.md`（怎么建）→ `docs/`（API、质量、运维）→ `.claude/rules/`（怎么协作）。
> 本文与上述冲突时以它们为准；**发现本文过期请改本文，不要改代码去迁就**。

---

## 0. 快速导航

| 我要… | 看 |
|---|---|
| 知道这是什么项目、能不能碰某处 | [§1 项目定位](#1-项目定位) |
| 知道绝对不能做什么 | [§2 硬规则红线](#2-硬规则红线) |
| 加模块 / 改依赖 / 判断代码该放哪 | [§3 模块与分包](#3-模块与分包) |
| 按流程开发一个功能 | [§4 如何开发](#4-如何开发) |
| 写 / 跑测试 | [§5 如何使用测试](#5-如何使用测试) |
| 查协作规则细则 | [§6 规则清单](#6-规则清单) |
| 部署、热重载、真机排障 | [docs/OPERATIONS.md](docs/OPERATIONS.md) |

---

## 1. 项目定位

基于 TabooLib 6.x 的 **Bukkit 插件开发模板**：开箱即用的 Gradle 多模块结构，内置依赖注入、持久化、对外 API 发布与一套工程规范。

**两类使用者，边界双重**：

- **服主**：只碰 YAML 配置与 lang 文案，开箱即用。
- **插件开发者**：只碰对外 API（`api` 模块的 Java 契约）。

**你不属于任何一类**——你在仓库内部，默认只能改内部实现，除非明确要动对外 ABI。

### 语言与工具链锁定

- **对外 API：纯 Java**（`api` 模块，见 `.claude/rules/public-api-language.md`）。内部实现：**Kotlin**。
- 编译工具链固定 **JDK 17**，产物用 `--release 8` 产出 **Java 8 字节码**（可在 Java 8 服务端运行）。
- 注释、提交信息、测试 `@DisplayName` **必须简体中文**。

---

## 2. 硬规则红线

以下任一条违反即视为事故级违规，合并前必须拦下：

1. **主线程禁止数据库 / Redis / HTTP / 文件 IO 与阻塞等待**；异步线程禁止触碰 Bukkit live state（`Player`/`Entity`/`World`/`Inventory` 及其派生查询）。三段式：主线程取快照 → 异步干活 → 主线程回执（`.claude/rules/threading.md`）。
2. **禁止 `println` / `System.out` / `printStackTrace`** 进提交；日志用 TabooLib 平台函数且不手写插件名前缀（`.claude/rules/logging.md`）。
3. **禁止垃圾桶包名**：`util`/`utils`/`common`/`misc`/`helper`/`manager`/`base` 一律不得新建（`.claude/rules/packaging.md`）。
4. **`api` 模块公开类型禁止用 Kotlin 写**，禁止在公开签名中引用内部实现类型（`.claude/rules/public-api-language.md`）。
5. **测试禁止读源码做字符串断言**——断言行为、产物、字节码（`.claude/rules/testing.md`）。
6. **禁止跳过 / 注释 / 删除失败测试**让门禁变绿；验证门未全绿不得 `git commit`（`.claude/rules/testing-and-quality.md`）。
7. **禁止硬编码凭据**（数据库密码、token、私服账号）进源码与配置默认值（`SECURITY.md`）。
8. 提交信息必须 Conventional Commits + 中文标题正文 + **无 AI 署名**（`.claude/rules/git-commit.md`）。

---

## 3. 模块与分包

| 模块 | 职责 | 能写什么 |
|---|---|---|
| `api` | 对外契约（接口/枚举/DTO，纯 Java） | 只放公开 ABI，发布到 Maven |
| `project:core` | 业务实现（Kotlin） | service / command / database / config / listener，按职责分包 |
| `plugin` | 组装打包（TabooLib 描述 + IoC 接管） | 不写业务逻辑 |

依赖方向单向：`plugin` → `core` → `api`，禁止反向。内部包结构细则见 `.claude/rules/packaging.md`。

### 持久化分层（EasyQuery）

```text
core/database/
  DatabaseManager.kt      ← 唯一入口：装配 client + Code First 建表
  entity/                 ← @Table/@EntityProxy 实体（注解即 schema）
  repository/             ← 只写查询与 CRUD，不写业务规则
```

- 建表**禁止手写 SQL**，只能走 EasyQuery Code First。
- 第三方库不打包进 jar：由组合根 `TemplatePlugin.kt` 的 `@RuntimeDependency` 声明，首启时由 TabooLib 下载。新增运行期依赖时**三处同步**：`@RuntimeDependency` 坐标、对应 `compileOnly`、测试用 `testImplementation`。

---

## 4. 如何开发

1. **动手前先读**：`ARCHITECTURE.md` 相关章节 + 改动涉及的 `.claude/rules/*.md`。与既定结构冲突时先提出，不静默违背（`.claude/rules/decision-alignment.md`）。
2. **范围纪律**：只做当前需求该做的，不写"以后可能用"的抽象（`.claude/rules/scope-discipline.md`）。
3. **改业务必配测试**：核心逻辑做成可单测的纯函数/可注入形态；线程调度类逻辑注入测试调度器验证顺序。
4. **提交前**：`./gradlew build` 全绿（= assemble + check，含全部质量门禁与测试）。
5. **变更一律走 PR**：Release 自动笔记只收录合并的 PR，直推 master 不出现在发布说明里。

---

## 5. 如何使用测试

- **单元测试**：`project/core/src/test/`，JUnit 5，方法名英文 lowerCamelCase + 中文 `@DisplayName`。
- **运行**：`./gradlew test`（单模块 `:project:core:test`）；全量门禁 `./gradlew check`。
- **数据库测试范式**：与生产同一方言——SQLite 临时文件库（**不用 H2**，不支持内联 COMMENT DDL；也不用 `:memory:`，连接关闭表即消失）。模板里有现成范例 `PlayerGreetingRepositoryTest`。
- **真机验证**：`./gradlew build` 后把 `plugin/build/libs/` 的 jar 放入服务端 `plugins/`，启动后用 `/template greet <玩家名>` 与 `/template stats <玩家名>` 验证（详见 docs/OPERATIONS.md）。

---

## 6. 规则清单

完整索引见 [.claude/rules/README.md](.claude/rules/README.md)。高频查阅：

| 主题 | 文件 |
|---|---|
| 线程边界 | [.claude/rules/threading.md](.claude/rules/threading.md) |
| 分包规范 | [.claude/rules/packaging.md](.claude/rules/packaging.md) |
| 日志规范 | [.claude/rules/logging.md](.claude/rules/logging.md) |
| 测试风格 | [.claude/rules/testing.md](.claude/rules/testing.md) |
| 验证门 | [.claude/rules/testing-and-quality.md](.claude/rules/testing-and-quality.md) |
| 提交规范 | [.claude/rules/git-commit.md](.claude/rules/git-commit.md) |
| 对外 API | [.claude/rules/public-api-language.md](.claude/rules/public-api-language.md) |

---

## 7. 文档维护与真源核对

- 模块拓扑、技术栈版本变化时同步 `ARCHITECTURE.md` 与 `CHANGELOG.md`（同一次提交）。
- 外部行为变化（新命令、新配置项、新 API）同步 `README.md` 与 `docs/API.md`。
- 本文（AGENTS.md）只放**长期稳定**的导航与红线；易变细节（具体版本号）指向真源文件而不复制数值。
