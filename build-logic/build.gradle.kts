plugins {
    // kotlin-dsl 是预编译脚本插件的官方载体
    `kotlin-dsl`
}

// 不能用 Java 8 目标：第三方 Gradle 插件要求 JDK 11+，压低目标会导致 variant 匹配失败
java {
    toolchain { languageVersion.set(JavaLanguageVersion.of(17)) }
}

repositories {
    mavenLocal()
    maven("https://maven-central.storage-download.googleapis.com/maven2/")
    maven("https://maven.wcpe.top/repository/maven-public/")
    mavenCentral()
    gradlePluginPortal()
}

dependencies {
    // 外部插件必须以 implementation 进类路径（compileOnly 不被预编译插件接受）。
    // 版本与 gradle/libs.versions.toml 逐字对齐，改版本时两处同步
    implementation("org.jetbrains.kotlin:kotlin-gradle-plugin:2.3.21")
    implementation("io.izzel.taboolib:taboolib-gradle-plugin:2.0.39-wcpe.6")
    implementation("top.wcpe.taboolib.ioc:taboolib-ioc-gradle-plugin:0.2.1")
    implementation("dev.detekt:detekt-gradle-plugin:2.0.0-alpha.5")
    implementation("org.jlleitschuh.gradle:ktlint-gradle:14.2.0")
    implementation("com.github.spotbugs.snom:spotbugs-gradle-plugin:6.5.8")
    implementation("net.ltgt.errorprone:net.ltgt.errorprone.gradle.plugin:5.1.0")
}