
pluginManagement {
    repositories {
        mavenLocal()
        // 仓库链（中美双侧实证后的取舍，勿随手调序）：
        // 1. maven-central.storage-download.googleapis.com 是 Google 官方 Central GCS 镜像，
        //    内容与 Central 一致、带校验和，实测中美两侧都可达，排第一顺位覆盖绝大多数构件。
        //    不用 maven.wcpe.top 当聚合首选：其 Nexus 代理对拉取过慢的大 JAR 会缓存毒化 404
        //    （实测 kotlin-compiler-embeddable-2.3.21.jar：POM 200、JAR 404），
        //    而 Gradle 命中 POM 的仓库后 JAR 不回退其他仓库，直接解析失败。
        // 2. wcpe 只服务 TabooLib 生态 fork 构件（它的独占来源），过滤后放在门户之前——
        //    插件门户对 wcpe 定制版本会先返回 303 指向 Central，Gradle 把这次重定向当成
        //    "marker 已解析"，后续仓库不再查询，于是 wcpe 上的 fork marker 永远轮不到。
        // 3. 不用阿里云镜像：实证其从 GitHub 美国 runner 虽 curl 可达但代理回源慢，
        //    曾导致 CI 插件解析超时全灭；而 GCS + 门户已全覆盖，它是多余的不稳定变量。
        maven("https://maven-central.storage-download.googleapis.com/maven2/")
        maven("https://maven.wcpe.top/repository/maven-public/") {
            content {
                includeGroup("io.izzel.taboolib")
                includeGroup("top.wcpe.taboolib.ioc")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}

plugins {
    // 允许 Gradle 按需自动下载缺失的编译工具链 JDK（本项目固定用 JDK 17 工具链编译）
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

// 根项目名：决定最终插件 JAR 名与 api 模块 artifactId；克隆模板后改成你的插件名
rootProject.name = "TemplatePlugin"

include("api")
include("project:core")
include("plugin")
