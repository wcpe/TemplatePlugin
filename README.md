# TemplatePlugin

基于 [TabooLib](https://github.com/TabooLib/taboolib) 6.x 的 **Bukkit 插件开发模板**：开箱即用的 Gradle 多模块结构，内置依赖注入、持久化、对外 API 发布与一套工程规范。

## 特性

- **多模块分层**：`api`（对外契约）/ `project:core`（业务实现）/ `plugin`（组装打包）。
- **依赖注入**：集成 `top.wcpe.taboolib.ioc`，自动接管 IoC 与 relocate。
- **持久化**：KSP + [EasyQuery](https://github.com/dromara/easy-query) Code First，编译期生成 EntityProxy。
- **对外 API 发布**：`api` 模块配置 `maven-publish`（含源码 JAR），公开类型走纯 Java 保证干净 ABI。
- **国际化**：内置 TabooLib `I18n` 模块。
- **代码质量审查**：内置 Java（PMD / Checkstyle / SpotBugs / FindSecBugs / Error Prone）与 Kotlin（detekt / ktlint）质量门禁，外加 JUnit 5 测试，全部默认挂入 `check` —— 质量门禁与构建同一条命令（`build` = assemble + check），无需额外接线，在 CI 中作为构建的前置阻断，详见 [CODE_QUALITY.md](docs/CODE_QUALITY.md)。
- **工程规范**：`.claude/rules/` 覆盖注释 / 配置 / 测试 / 对外 API / 提交；附发版技能。

技术栈与模块拓扑详见 [ARCHITECTURE.md](ARCHITECTURE.md)。

## 模块结构

| 模块 | 路径 | 职责 |
| --- | --- | --- |
| `api` | `api/` | 对外契约：接口 / 注解 / 枚举 / DTO（Java），发布到 Maven。 |
| `project:core` | `project/core/` | 业务实现：服务、仓库、领域逻辑、EasyQuery 持久化（Kotlin）。 |
| `plugin` | `plugin/` | 组装层：TabooLib 描述 + IoC 接管，打包产出最终插件 JAR。 |

### 自带的最小可运行示例

模板不是空骨架，仓库自带一套能编译、能过门禁、能运行的示例代码，可直接作为起点改写，也可以整块删掉：

| 文件 | 作用 |
| --- | --- |
| [api/src/main/java/top/wcpe/mc/plugin/template/api/GreetingService.java](api/src/main/java/top/wcpe/mc/plugin/template/api/GreetingService.java) | 对外契约接口，唯一方法 `String welcome(String playerName)`；示范 `api` 模块的 Java 写法与 2 空格缩进。 |
| [project/core/src/main/kotlin/top/wcpe/mc/plugin/template/core/service/GreetingServiceImpl.kt](project/core/src/main/kotlin/top/wcpe/mc/plugin/template/core/service/GreetingServiceImpl.kt) | 用 `@Service("greetingService")` 交给 IoC 容器托管并实现上述接口。 |
| [project/core/src/main/kotlin/top/wcpe/mc/plugin/template/core/command/TemplateCommand.kt](project/core/src/main/kotlin/top/wcpe/mc/plugin/template/core/command/TemplateCommand.kt) | 命令示例，注册后可用 `/template greet <玩家名>`。 |
| [project/core/src/main/kotlin/top/wcpe/mc/plugin/template/core/TemplatePlugin.kt](project/core/src/main/kotlin/top/wcpe/mc/plugin/template/core/TemplatePlugin.kt) | 组合根：`@RuntimeDependency` 声明运行期依赖（首启下载）、`@Awake` 生命周期装配。 |
| [project/core/src/main/kotlin/top/wcpe/mc/plugin/template/core/database/DatabaseManager.kt](project/core/src/main/kotlin/top/wcpe/mc/plugin/template/core/database/DatabaseManager.kt) | 持久化入口：装配 EasyEntityQuery（H2）并在启动期 Code First 建表；含失败降级语义。 |
| [project/core/src/main/kotlin/top/wcpe/mc/plugin/template/core/database/entity/PlayerGreetingEntity.kt](project/core/src/main/kotlin/top/wcpe/mc/plugin/template/core/database/entity/PlayerGreetingEntity.kt) | 实体示例：`@Table`/`@EntityProxy`/`@Column`（comment + dbType），KSP 编译期生成代理类。 |
| [project/core/src/main/kotlin/top/wcpe/mc/plugin/template/core/database/repository/PlayerGreetingRepository.kt](project/core/src/main/kotlin/top/wcpe/mc/plugin/template/core/database/repository/PlayerGreetingRepository.kt) | 仓储示例：代理 DSL 查询、先插后撞键转原子递增的正确并发形态。 |
| [project/core/src/main/resources/lang/zh_CN.yml](project/core/src/main/resources/lang/zh_CN.yml) | i18n 文案；示范 `sendLang` 的参数个数与节点名的对应规则。 |
| [project/core/src/test/kotlin/top/wcpe/mc/plugin/template/core/service/GreetingServiceImplTest.kt](project/core/src/test/kotlin/top/wcpe/mc/plugin/template/core/service/GreetingServiceImplTest.kt) | 两个 JUnit 5 测试，示范「方法名英文 lowerCamelCase + 中文 `@DisplayName`」的测试规范。 |
| [project/core/src/test/kotlin/top/wcpe/mc/plugin/template/core/database/repository/PlayerGreetingRepositoryTest.kt](project/core/src/test/kotlin/top/wcpe/mc/plugin/template/core/database/repository/PlayerGreetingRepositoryTest.kt) | 仓储层行为测试：与生产同一方言（H2 内存库）验证 EasyQuery 真实行为。 |

## 快速开始

```bash
git clone <仓库地址>
cd TemplatePlugin

# 质量门禁 + 测试，任一违规即失败（工具链固定 JDK 17，产出 Java 8 字节码）
./gradlew check

# 构建发行版本（产物在 plugin/build/libs/）
./gradlew build
```

`build` 就是 assemble + check，门禁不需要单独跑。构建/配置过程需要 **JDK 17**（与 CI 一致）。

最短验证路径：

1. 跑 `./gradlew check` —— PMD / Checkstyle / SpotBugs / Error Prone / detekt / ktlint 与 JUnit 5 测试一起执行，任一违规即失败。覆盖率报告**不在** `check` 里，需要时另跑 `./gradlew koverXmlReport`（含 `src/main/kotlin` 的模块）或 `./gradlew jacocoTestReport`。
2. `./gradlew build` 后把 `plugin/build/libs/` 下的 JAR 放进服务端，启动后输入 `/template greet <玩家名>` —— 示例命令会从 IoC 容器取到 `GreetingService`，并按 `zh_CN.yml` 的节点回复一句带参数的问候；再用 `/template stats <玩家名>` 查询被打招呼次数——首次启动时 TabooLib 会下载运行期依赖（EasyQuery/H2 驱动），随后统计经 EasyQuery 写入 `plugins/<插件名>/template.mv.db`（详见 [docs/OPERATIONS.md](docs/OPERATIONS.md)）。

若基于本模板新建项目，请先完成下方 [首次使用修改清单](#首次使用修改清单)。

## 构建发行版本

发行版本用于正常使用，不含 TabooLib 本体。

```
./gradlew build
```

## 构建开发版本

开发版本包含 TabooLib 本体，用于开发者使用，但不可运行。

```
./gradlew taboolibBuildApi -PDeleteCode
```

> 参数 `-PDeleteCode` 表示移除所有逻辑代码以减少体积。

## 发布版本

仓库内置四个 GitHub Actions 工作流，全部跑在 GitHub 托管的 `ubuntu-latest` 上（公开仓库免费），无需自托管 runner：

| 工作流 | 触发方式 | 说明 |
| --- | --- | --- |
| CI | push / PR 到 `master` | 单步 `build`（= assemble + check）；带 tag 的提交自动跳过（该提交已在推送/PR 阶段验证过） |
| 开发快照 | **master 推送自动触发**（仅产物相关路径），也可手动触发 | 滚动刷新 `snapshot` 预发布，产物文件名带 `<版本>-<短SHA>-<日期>` 标识 |
| 预览版发布 | **仅手动触发** | Actions → 预览版发布 → Run workflow；发布/刷新 `latest` 预发布 |
| Release | **推送 `v*` 标签** | 发布正式版 Release，附带依据合并 PR 自动生成的变更说明 |

### 发布正式版

1. 把 `gradle.properties` 的 `version=` 更新为目标版本号并提交；
2. 打标签并推送：

```bash
git tag v0.0.1
git push origin v0.0.1
```

标签版本必须与 `gradle.properties` 一致，否则工作流会拒绝发布。带后缀的标签（如 `v1.0.0-rc.1`）会被标记为预发布。

> Release 说明中的「What's Changed」由 GitHub 依据**已合并的 PR** 自动生成，因此建议变更一律走 PR；直接推送到 master 的提交不会出现在其中。

### 发布预览版

在 Actions 页面手动触发「预览版发布」工作流即可。它会把 `latest` 标签移到触发时的提交，并以 `预览版 latest-<短SHA>-<日期>` 为名刷新该预发布，产物文件名同样带该标识，与正式版互不覆盖。

### 开发快照

master 上涉及产物内容（源码 / 构建脚本 / wrapper）的推送会自动触发「开发快照」工作流：滚动刷新 `snapshot` 预发布，产物文件名带 `<版本>-<短SHA>-<日期>` 标识。快照随时可能被下一次推送覆盖，与手动触发的预览版（`latest`）和正式版互不覆盖；纯文档类推送不会触发。**快照只在 `version` 带 `-SNAPSHOT` 后缀且提交未带 tag 时发布**——发版窗口（正式号）与 tag 提交都自动跳过而非报错，正式版产物由 v* tag 的 release 通道负责；快照用 `assemble` 构建（质量门禁由 CI 在同一推送负责，不重复跑 check）。

## 首次使用修改清单

克隆模板后，按以下清单把项目标识替换为你自己的（逐项核对，避免遗漏）：

- [ ] **group / 版本**：`gradle.properties` 的 `group=top.wcpe.mc.plugin.template` 改为你的 group；`version=` 设为起始版本。
- [ ] **项目名**：把 `settings.gradle.kts` 中的 `rootProject.name = "TemplatePlugin"` 改为你的插件名。它决定最终插件 JAR 名与 `api` 模块的 `artifactId`（如 `TemplatePlugin` → `templateplugin-api`）。
- [ ] **插件描述与作者**：`plugin/build.gradle.kts` 的 `description { ... }` —— `desc("TabooLib Bukkit 插件模板")` 是占位描述，改成你的插件简介；`contributors { name("WCPE") }` 改成你的名字。
- [ ] **代码包名**：把 `top.wcpe.mc.plugin.template` 整体替换为你的 group 对应路径——[自带示例](#自带的最小可运行示例) 那 5 个文件所在的包目录也要一并替换。
- [ ] **示例代码**：[自带示例](#自带的最小可运行示例) 可以**整块删掉**（删净 `api/src/main/java`、`project/core/src/{main,test}/kotlin`、`project/core/src/main/resources/lang` 即得空骨架），也可以保留作为起点改写；若删除，记得同时清掉 `zh_CN.yml` 里遗留的 `greet:` 节点。
- [ ] **Maven 发布目标**：`api/build.gradle.kts` 的 `releasesRepoUrl` / `snapshotsRepoUrl` 改为你的私服地址；发布凭据 `username` / `password` 配在 `~/.gradle/gradle.properties`。**若不需要对外发布**，可删除远程仓库段、只保留 `mavenLocal()`。
- [ ] **依赖仓库（注意保留）**：根 `build.gradle.kts` 与 `settings.gradle.kts` 中的 `https://maven.wcpe.top/repository/maven-public/` 是 `top.wcpe.taboolib.ioc` 等依赖的来源，**作为依赖源应保留**；它与上一条的"发布目标"是两回事。
- [ ] **依赖镜像（按网络环境取舍）**：构建脚本默认前置 Google 官方 Central GCS 镜像，Gradle 分发走腾讯云镜像，适合大陆网络且全球可达。若你的构建环境访问境外仓库无障碍，可以删掉镜像段只留官方仓。
- [ ] **更新日志链接**：`CHANGELOG.md` 底部的 `your-org/your-repo` 改为你的仓库地址。
- [ ] **runner 环境**：四个工作流默认跑在 GitHub 托管的 `ubuntu-latest` 上，公开仓库免费、开箱即用。若你的 fork 是私有仓库且用量敏感，或要迁回自托管 runner，改四个 workflow 的 `runs-on` 并注意自托管环境下 `~/.gradle` 持久存在、`cache: gradle` 可以去掉。
- [ ] **许可证**：`LICENSE` 默认版权归属 `WCPE`（`Copyright (c) 2026 WCPE`），改成你的名字，或更换为你需要的协议。
- [ ] **安全说明**：`SECURITY.md` 的漏洞报告渠道是占位内容，改成你的私下报告渠道；攻击面与密钥管理两节随业务演进同步更新。
- [ ] **本文件**：把上方标题、简介改成你的项目信息。

## 文档

| 文档 | 说明 |
| --- | --- |
| [AGENTS.md](AGENTS.md) | AI 代理与协作者的单一入口手册：快速导航、硬规则红线、开发流程。 |
| [ARCHITECTURE.md](ARCHITECTURE.md) | 模块拓扑、技术栈、构建系统、分层约定。 |
| [API.md](docs/API.md) | 对外 API 模块定位、发布坐标、接入方式、编写约定。 |
| [CONTRIBUTING.md](CONTRIBUTING.md) | 开发环境、构建、编码与提交规范、PR 流程。 |
| [SECURITY.md](SECURITY.md) | 信任模型、敏感数据边界、漏洞报告渠道。 |
| [OPERATIONS.md](docs/OPERATIONS.md) | 运维手册：部署要求、首启依赖下载、备份、热重载、常见排障。 |
| [CODE_QUALITY.md](docs/CODE_QUALITY.md) | 代码质量与安全审查工具链：工具清单、运行方式、规则配置。 |
| [CHANGELOG.md](CHANGELOG.md) | 更新日志（历史归档于 `docs/changelog/`）。 |
| `.claude/rules/` | 强制工程规范（注释 / 配置 / 测试 / 对外 API / 提交）。 |
| `.claude/skills/release-version/` | 本地发版流程技能。 |

## 许可证

本项目基于 [MIT 许可证](LICENSE) 开源。
