plugins {
    id("com.google.devtools.ksp")
}

dependencies {
    compileOnly(project(":api"))
    // TabooLib IoC 注解（@Service / @Inject 等）：插件只做接管与 relocate，不自动进编译期，
    // 用到注解的模块需自行声明。与私服最新运行时（1.3.x 线）对齐——历史错位（注解 1.1.0
    // vs 运行时 1.2.0-SNAPSHOT）虽能编译，但注解 API 演进后会出现编译期缺方法的隐蔽坑
    compileOnly("top.wcpe.taboolib.ioc:taboolib-ioc-annotation:1.1.0")
    // EasyQuery KSP 处理器 (生成 EntityProxy 类)
    compileOnly("com.easy-query:sql-api-proxy:3.1.82")
    ksp("com.easy-query:sql-ksp-processor:3.1.82")

    testImplementation(project(":api"))
    testImplementation("org.junit.jupiter:junit-jupiter:5.11.4")
    // Gradle 9 起测试执行器不再自带 JUnit Platform launcher：
    // junit-jupiter 只传递 engine 不传递 launcher，缺了会以
    // "Failed to load JUnit Platform" 在启动阶段直接失败。版本与 jupiter 同线（1.x = 5.x）
    testRuntimeOnly("org.junit.platform:junit-platform-launcher:1.11.4")
}

kotlin {
    sourceSets.main {
        kotlin.srcDir("build/generated/ksp/main/kotlin")
    }
}
