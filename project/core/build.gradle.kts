plugins {
    id("base-conventions")
    id("quality-conventions")
    id("com.google.devtools.ksp")
}

dependencies {
    compileOnly(project(":api"))
    // IoC 注解与容器 API：compileOnly，运行期由插件接管的 IoC 运行时提供
    compileOnly(libs.taboolib.ioc.annotation)
    compileOnly(libs.taboolib.ioc.core)
    // EasyQuery 与 SQLite 驱动：compileOnly 不打包，运行期由组合根的 @RuntimeDependency 首启下载
    compileOnly(libs.easyquery.api.proxy)
    compileOnly(libs.easyquery.core)
    compileOnly(libs.easyquery.sqlite)
    compileOnly(libs.sqlite.jdbc)
    ksp(libs.easyquery.ksp)

    testImplementation(project(":api"))
    testImplementation(libs.junit.jupiter)
    // compileOnly 不进测试类路径，测试需显式声明
    testImplementation(libs.easyquery.api.proxy)
    testImplementation(libs.easyquery.core)
    // 单测与生产同一方言（SQLite），不用 H2——不支持内联 COMMENT DDL
    testImplementation(libs.easyquery.sqlite)
    testImplementation(libs.sqlite.jdbc)
    // Gradle 9 起测试执行器不再自带 launcher，缺失即启动失败
    testRuntimeOnly(libs.junit.platform.launcher)
}

kotlin {
    sourceSets.main {
        kotlin.srcDir("build/generated/ksp/main/kotlin")
    }
}