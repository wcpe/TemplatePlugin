import io.izzel.taboolib.gradle.*

taboolib {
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
    // 是否启用自动接管：自动注入 IoC 依赖并自动追加 relocate 规则。
    autoTakeover(true)
    // IoC 运行时版本显式钉死并与编译期注解（project/core 的 taboolib-ioc-annotation）对齐。
    // 插件默认接管的 1.2.0-SNAPSHOT 落后于私服最新稳定线 1.3.x；
    // 注解与运行时不一致时，新版注解 API 在运行期会 NoSuchMethodError，必须同升同降
    iocVersion("1.3.1")
    // 静态诊断发现 error 时直接拦截构建。
    analysisFailOnError(true)
}

dependencies {
    taboo(project(":api"))
    taboo(project(":project:core"))
}

tasks {
    jar {
        archiveBaseName.set(rootProject.name)
        // 将所有 project:* 子模块和 api 的编译输出打包进最终 JAR
        from(project(":api").sourceSets["main"].output)
        from(project(":project:core").sourceSets["main"].output)
    }
}
