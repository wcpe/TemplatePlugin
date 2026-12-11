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
        // 内联子模块输出进最终 JAR：TabooLib 隔离类加载器看不到未内联的外部模块。
        // 显式 dependsOn：from(sourceSets.output) 对子模块产物的依赖是隐式的，
        // 单跑 assemble 会以 "Property has implicit dependency" 失败（api 的 jar 输出）。
        from(project(":api").sourceSets["main"].output)
        from(project(":project:core").sourceSets["main"].output)
        dependsOn(project(":api").tasks.named("jar"))
        dependsOn(project(":project:core").tasks.named("jar"))
    }
}
