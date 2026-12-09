import io.izzel.taboolib.gradle.*
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.tasks.KotlinCompile
import com.github.spotbugs.snom.SpotBugsExtension
import dev.detekt.gradle.Detekt
import dev.detekt.gradle.extensions.DetektExtension
import org.gradle.api.plugins.quality.Checkstyle
import org.gradle.api.plugins.quality.CheckstyleExtension
import org.gradle.api.plugins.quality.PmdExtension
import org.jlleitschuh.gradle.ktlint.KtlintExtension

plugins {
    java
    id("io.izzel.taboolib") version "2.0.39-wcpe.6" apply false
    id("org.jetbrains.kotlin.jvm") version "2.3.21" apply false
    // KSP 自 2.3.0 起版本号与 Kotlin 对齐（不再用 <kotlin>-<ksp> 双段号）；
    // 当前 KSP 最新为 2.3.x，故 Kotlin 钉在同线的 2.3.21 而不是 2.5.x
    id("com.google.devtools.ksp") version "2.3.15" apply false
    id("top.wcpe.taboolib.ioc") version "0.2.1" apply false
    // 代码质量插件：仅声明到 classpath，由 subprojects 统一 apply
    id("com.github.spotbugs") version "6.5.8" apply false
    id("net.ltgt.errorprone") version "5.1.0" apply false
    // detekt 2.x 起插件 id 与坐标迁至 dev.detekt（原 io.gitlab.arturbosch.detekt 停在 1.x）
    id("dev.detekt") version "2.0.0-alpha.5" apply false
    id("org.jlleitschuh.gradle.ktlint") version "14.2.0" apply false
    id("org.jetbrains.kotlinx.kover") version "0.9.11" apply false
}

subprojects {
    apply<JavaPlugin>()
    apply(plugin = "org.jetbrains.kotlin.jvm")
    apply(plugin = "io.izzel.taboolib")
    apply(plugin = "top.wcpe.taboolib.ioc")

    configure<TabooLibExtension> {
        subproject = true
        env {
            install(Basic)
            install(Bukkit)
            install(BukkitUtil)
            install(BukkitUI)
            install(CommandHelper)
            install(I18n)
        }
        version { taboolib = "6.3.0-wcpe.11" }
    }

    repositories {
        mavenLocal()
        // Google 官方 Central GCS 镜像排第一顺位（与 settings.gradle.kts 同策）；
        // wcpe 私服承载 TabooLib fork 与 IoC 构件（独占来源，hosted 而非代理）
        maven("https://maven-central.storage-download.googleapis.com/maven2/")
        maven("https://maven.wcpe.top/repository/maven-public/")
        maven("https://hub.spigotmc.org/nexus/content/repositories/snapshots/")
        maven("https://repo.papermc.io/repository/maven-public/")
        maven("https://oss.sonatype.org/content/repositories/snapshots/")
        maven("https://jitpack.io")
        mavenCentral()

    }

    dependencies {
        compileOnly(kotlin("stdlib"))
        compileOnly("ink.ptms.core:v12004:12004:mapped")
        compileOnly("ink.ptms.core:v12004:12004:universal")
    }

    // 编译工具链固定 JDK 17，产物用 --release 8 产出 Java 8 字节码，
    // 在 Java 8 的服务器上照样能跑。source/target 必须显式对齐 1.8，
    // 否则 Kotlin 会判定 Java 与 Kotlin 的 JVM 目标不一致。
    java {
        toolchain { languageVersion.set(JavaLanguageVersion.of(17)) }
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
    }

    tasks.withType<JavaCompile>().configureEach {
        options.encoding = "UTF-8"
        options.release.set(8)
    }

    tasks.withType<KotlinCompile>().configureEach {
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_1_8)
            freeCompilerArgs.add("-Xjvm-default=all")
        }
    }

    // 测试统一走 JUnit 5：各模块新增测试时不必重复配置
    tasks.withType<Test>().configureEach {
        useJUnitPlatform()
    }

    // ==================== 代码质量 ====================
    // 各插件默认已把自己的任务挂入 check，构建脚本不需要任何任务级接线：
    // detekt / ktlint / PMD / Checkstyle / SpotBugs 与 JUnit 5 测试统一由 check 汇总。
    apply(plugin = "dev.detekt")
    apply(plugin = "org.jlleitschuh.gradle.ktlint")
    apply(plugin = "pmd")
    apply(plugin = "checkstyle")
    // 覆盖率：Kotlin 模块用 Kover，Java 模块用 JaCoCo（二者都挂测试 JVM 代理，互斥避免冲突）
    apply(plugin = if (file("src/main/kotlin").exists()) "org.jetbrains.kotlinx.kover" else "jacoco")

    configure<DetektExtension> {
        parallel = true
        ignoreFailures = false
        // 零容忍门禁：任何严重度的 issue 都使任务失败（默认 Error 级即失败，
        // 这里显式钉死防止上游改默认）。detekt 2.x 已移除 1.x 的 maxIssues，
        // 由 failOnSeverity 承接。
        failOnSeverity.set(dev.detekt.gradle.extensions.FailOnSeverity.Error)
        // 基于官方默认配置叠加项目锁定项：未覆盖的规则跟随钉死的 detekt 版本默认，
        // 不会浮动；锁定项见 config/detekt/detekt.yml
        buildUponDefaultConfig = true
        config.setFrom(rootProject.file("config/detekt/detekt.yml"))
    }
    tasks.withType<Detekt>().configureEach {
        // 排除构建产物与 KSP 生成代码，避免对生成代码误报
        exclude("**/build/**", "**/generated/**")
        reports {
            html.required.set(true)
            // detekt 2.x 起 xml 报告更名 checkstyle（同为 Checkstyle XML 格式）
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
        toolVersion = "7.7.0"
        isConsoleOutput = true
        ruleSets = listOf("rulesets/java/quickstart.xml")
    }

    configure<CheckstyleExtension> {
        toolVersion = "10.21.0"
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
            toolVersion.set("4.8.6")
            ignoreFailures.set(false)
        }
        dependencies {
            "spotbugsPlugins"("com.h3xstream.findsecbugs:findsecbugs-plugin:1.13.0")
        }

        apply(plugin = "net.ltgt.errorprone")
        dependencies {
            "errorprone"("com.google.errorprone:error_prone_core:2.36.0")
        }
    }
}
