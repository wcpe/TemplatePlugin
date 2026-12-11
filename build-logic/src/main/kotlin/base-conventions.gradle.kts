// 基础约定：TabooLib/IoC、仓库链、Java 8 字节码、JUnit 5。纯契约模块（api）不 apply。

import io.izzel.taboolib.gradle.Basic
import io.izzel.taboolib.gradle.Bukkit
import io.izzel.taboolib.gradle.BukkitUI
import io.izzel.taboolib.gradle.BukkitUtil
import io.izzel.taboolib.gradle.CommandHelper
import io.izzel.taboolib.gradle.I18n
import io.izzel.taboolib.gradle.TabooLibExtension
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.tasks.KotlinCompile

plugins {
    java
    kotlin("jvm")
    id("io.izzel.taboolib")
    id("top.wcpe.taboolib.ioc")
}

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
    version { taboolib = providers.gradleProperty("taboolibVersion").get() }
}

repositories {
    mavenLocal()
    maven("https://maven-central.storage-download.googleapis.com/maven2/")
    maven("https://maven.wcpe.top/repository/maven-public/")
    // ink.ptms.core 的 NMS 运行时依赖（v12004 mapped/universal）只发布在 TabooLib 官方仓
    maven("https://repo.tabooproject.org/repository/releases/")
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

// JDK 17 工具链编译，--release 8 产出 Java 8 字节码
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

tasks.withType<Test>().configureEach {
    useJUnitPlatform()
}
