// 质量门禁约定。Kotlin 覆盖率用 Kover、纯 Java 用 JaCoCo；SpotBugs/ErrorProne 仅在有 Java 源码时挂载。
// 各插件默认已把自己的任务挂入 check，不需要任务级接线。

import com.github.spotbugs.snom.SpotBugsExtension
import dev.detekt.gradle.Detekt
import dev.detekt.gradle.extensions.DetektExtension
import org.gradle.api.plugins.quality.Checkstyle
import org.gradle.api.plugins.quality.CheckstyleExtension
import org.gradle.api.plugins.quality.PmdExtension
import org.jlleitschuh.gradle.ktlint.KtlintExtension

plugins {
    id("dev.detekt")
    id("org.jlleitschuh.gradle.ktlint")
    pmd
    checkstyle
}

// 覆盖率：Kotlin 模块用 Kover，Java 模块用 JaCoCo（二者都挂测试 JVM 代理，互斥避免冲突）
if (file("src/main/kotlin").exists()) {
    apply(plugin = "org.jetbrains.kotlinx.kover")
} else {
    apply(plugin = "jacoco")
}

configure<DetektExtension> {
    parallel = true
    ignoreFailures = false
    // 零容忍门禁显式钉死（detekt 2.x 的 maxIssues 已由 failOnSeverity 承接）
    failOnSeverity.set(dev.detekt.gradle.extensions.FailOnSeverity.Error)
    buildUponDefaultConfig = true
    config.setFrom(rootProject.file("config/detekt/detekt.yml"))
}
tasks.withType<Detekt>().configureEach {
    exclude("**/build/**", "**/generated/**")
    reports {
        html.required.set(true)
        checkstyle.required.set(true)
    }
}

configure<KtlintExtension> {
    ignoreFailures.set(false)
    // 排除构建产物；构建脚本沿用 TabooLib DSL 习惯（含通配符 import），不做样式门禁
    filter {
        exclude {
            val path = it.file.path.replace('\\', '/')
            path.contains("/build/") || path.endsWith(".gradle.kts")
        }
    }
}

configure<PmdExtension> {
    toolVersion = providers.gradleProperty("pmdVersion").get()
    isConsoleOutput = true
    ruleSets = listOf("rulesets/java/quickstart.xml")
}

configure<CheckstyleExtension> {
    toolVersion = providers.gradleProperty("checkstyleVersion").get()
    maxWarnings = 0 // 任何告警都视为失败
}
tasks.withType<Checkstyle>().configureEach {
    // checkstyle.xml 里的抑制文件是裸文件名，Checkstyle 按子项目目录解析，
    // 放在根 config/checkstyle/ 下的抑制文件会静默失效，必须给绝对路径
    configProperties?.putAll(
        mapOf(
            "org.checkstyle.google.suppressionfilter.config" to
                rootProject.file("config/checkstyle/checkstyle-suppressions.xml").absolutePath,
            "org.checkstyle.google.suppressionxpathfilter.config" to
                rootProject.file("config/checkstyle/checkstyle-xpath-suppressions.xml").absolutePath
        )
    )
}

// SpotBugs + FindSecBugs 与 Error Prone 都只面向 Java：无 Java 源码的模块不挂载，
// 免得分析 Kotlin 字节码 / 空跑 javac 产生无意义开销与误报
if (file("src/main/java").exists()) {
    apply(plugin = "com.github.spotbugs")
    configure<SpotBugsExtension> {
        toolVersion.set(providers.gradleProperty("spotbugsVersion").get())
        ignoreFailures.set(false)
    }
    dependencies {
        // 版本与 gradle/libs.versions.toml 同步（buildSrc 形态的构建用不了 catalog 访问器，Gradle 限制）
        "spotbugsPlugins"("com.h3xstream.findsecbugs:findsecbugs-plugin:" + providers.gradleProperty("findsecbugsVersion").get())
    }

    apply(plugin = "net.ltgt.errorprone")
    dependencies {
        "errorprone"("com.google.errorprone:error_prone_core:" + providers.gradleProperty("errorproneCoreVersion").get())
    }
}
