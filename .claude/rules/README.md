# 规则索引

本目录规则约束本仓库一切协作（人类与 AI 代理），**核心目标：防止漂移**——架构、范围、决策、质量都不偏离既定方向。项目规则优先于全局规则（如有冲突以本目录为准）。

| 规则 | 防什么漂移 |
|---|---|
| [packaging.md](packaging.md) | **领域边界漂移**：分包结构、禁平铺、禁垃圾桶包名、禁循环包依赖 |
| [threading.md](threading.md) | **线程漂移**：Bukkit live state 只能在主线程 / 玩家线程 / 区域线程访问，异步只消费快照 |
| [scope-discipline.md](scope-discipline.md) | **范围漂移**：只做当前需求该做的，禁镀金 / 禁预留空壳 |
| [decision-alignment.md](decision-alignment.md) | **决策漂移**：动手前对齐架构文档与既定决策，不静默推翻 |
| [testing-and-quality.md](testing-and-quality.md) | **质量漂移**：验证门与质量底线，完成以证据为准 |
| [testing.md](testing.md) | **测试风格漂移**：JUnit 命名 / 中文 `@DisplayName` / 禁读源码做字符串断言 |
| [static-analysis.md](static-analysis.md) | **风格漂移**：静态检查工具链与 CI 门禁纪律 |
| [public-api-language.md](public-api-language.md) | **对外 API 语言漂移**：`api` 模块公开类型限定纯 Java |
| [logging.md](logging.md) | **日志漂移**：禁手写插件名前缀、禁 `println`、高频路径不逐条打日志 |
| [comments.md](comments.md) | 注释中文 + Javadoc 首句 ASCII 句点约定 |
| [config-files.md](config-files.md) | YAML 配置命名与逐字段中文注释规范 |
| [git-commit.md](git-commit.md) | 提交信息规范、禁入库内容、PR 粒度 |

> 完整构建与协作流程见 [../../CONTRIBUTING.md](../../CONTRIBUTING.md) 与 [../../README.md](../../README.md)。
