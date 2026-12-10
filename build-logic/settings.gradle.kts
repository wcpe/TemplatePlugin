// build-logic 复合构建：约定插件的唯一载体。
// 目录结构即插件 id：src/main/kotlin/<name>.gradle.kts 的插件 id 就是 <name>。
rootProject.name = "build-logic"

// 与根构建共享同一个版本目录文件，避免两份版本真源漂移。
// 这是复制而非引用是因为复合构建的 catalog 必须在自身设置里声明；
// 内容必须与 gradle/libs.versions.toml 逐字一致（CI/审查时注意同步）。
dependencyResolutionManagement {
    versionCatalogs {
        create("libs") {
            from(files("../gradle/libs.versions.toml"))
        }
    }
}

pluginManagement {
    repositories {
        mavenLocal()
        maven("https://maven-central.storage-download.googleapis.com/maven2/")
        maven("https://maven.wcpe.top/repository/maven-public/")
        mavenCentral()
        gradlePluginPortal()
    }
}
