# 静态检查纪律（防风格 / 质量漂移）

> 本仓库已内置完整质量工具链，工具清单、版本与规则配置的权威说明在 [../../docs/CODE_QUALITY.md](../../docs/CODE_QUALITY.md)。本规则只约束**使用纪律**，不重复配置细节。

## 1. 既有工具链（固定事实）

- **Kotlin**：detekt + ktlint。
- **Java**：PMD + Checkstyle + SpotBugs/FindSecBugs + Error Prone。
- **测试**：JUnit 5；覆盖率 Kover（Kotlin 模块）/ JaCoCo（Java 模块）。
- 全部挂在 `./gradlew check`，`build` = assemble + check，任一违规即失败，无需单独接线。

## 2. 强制要求

- **CI 门禁**：lint 与格式检查未过 → 不允许合并（与测试同级，见 [testing-and-quality.md](testing-and-quality.md)）。
- **本地**：提交前跑 `./gradlew check`，不把格式问题留给 CI 才发现。
- **版本固定**：工具与规则版本写死在 `build.gradle.kts` / `config/` 中，不同机器结果一致；升级工具版本走单独提交，不夹在业务改动里。
- **禁止扩大豁免**：禁用某条规则要在配置文件（`config/checkstyle/checkstyle-suppressions.xml` 等）里集中声明并注明原因；不在代码里零散 `@SuppressWarnings` / `@Suppress` 关闭，除非有明确理由并在该行注释写明。
- **不修改门禁为放行服务**：不得为了让本次提交通过而调低门禁严格度（如把 `ignoreFailures` 改 true、提高 `maxWarnings`、删除规则）。确需调整规则集，单独提交并说明理由。

## 3. 新增模块时

- 新模块只要落在根 `subprojects {}` 覆盖范围内即自动继承全部门禁，不需要也不允许另行关闭。
- 含 Java 源码的模块会自动挂载 SpotBugs / Error Prone；纯 Kotlin 模块不挂，属既定设计而非豁免。
