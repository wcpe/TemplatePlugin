import io.izzel.taboolib.gradle.*

plugins {
    id("base-conventions")
    id("quality-conventions")
}

taboolib {
    // 覆盖 base-conventions 的 subproject=true：本模块是装配主插件，不是库子模块
    subproject = false
    description {
        name(rootProject.name)
        desc("TabooLib Bukkit 插件模板")
        contributors {
            name("WCPE")
        }
        dependencies {

        }
    }
    env {
        install(Basic)
        install(Bukkit)
        install(BukkitUtil)
        install(BukkitUI)
        install(CommandHelper)
        install(I18n)
    }

}
taboolibIoc {
    autoTakeover(true)
    // IoC 运行时与编译期注解（project/core 的 taboolib-ioc-annotation）必须同线：
    // 不一致时新版注解 API 在运行期 NoSuchMethodError
    iocVersion(providers.gradleProperty("iocVersion").get())
    analysisFailOnError(true)
}

dependencies {
    taboo(project(":api"))
    taboo(project(":project:core"))
}

tasks {
    jar {
        archiveBaseName.set(rootProject.name)
        // 打包说明：taboo(project(...)) 已经把子模块 jar（含资源）解压进最终插件 JAR，
        // 显式 from(sourceSets.output) 属重复打包（实测去掉后 jar 内容一致：254 类 + 资源齐全）。
        // 但 dependsOn 必须保留：taboo 配置只把子模块 jar 当输入，不自动声明任务顺序，
        // 单跑 clean assemble / :plugin:jar 时会因 api jar 不存在而失败。
        dependsOn(project(":api").tasks.named("jar"))
        dependsOn(project(":project:core").tasks.named("jar"))
    }
}
