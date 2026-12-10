
pluginManagement {
    // build-logic 复合构建：约定插件（base-conventions / quality-conventions）
    // 的唯一载体。各模块自行 apply 需要的约定，不再由根脚本 subprojects 广播
    includeBuild("build-logic")
    repositories {
        mavenLocal()
        // Google 官方 Central GCS 镜像排第一顺位：内容与 Central 一致、带校验和，
        // 中美两侧都可达（大陆本地与 GitHub 托管 runner 都实测通过），覆盖绝大多数构件。
        maven("https://maven-central.storage-download.googleapis.com/maven2/")
        // wcpe 私服是 TabooLib fork 与 IoC 构件的独占来源，必须排在插件门户之前：
        // 门户对 wcpe 定制版本会先返回 303 指向 Central，Gradle 把这次重定向当成
        // "marker 已解析"，后续仓库不再查询，于是 wcpe 上的 fork marker 永远轮不到
        maven("https://maven.wcpe.top/repository/maven-public/")
        mavenCentral()
        gradlePluginPortal()
    }
}

plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version (providers.gradleProperty("foojayVersion").get())
}

// 根项目名：决定最终插件 JAR 名与 api 模块 artifactId；克隆模板后改成你的插件名
rootProject.name = "TemplatePlugin"

include("api")
include("project:core")
include("plugin")
