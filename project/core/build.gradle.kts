plugins {
    id("com.google.devtools.ksp")
}

dependencies {
    compileOnly(project(":api"))
    // TabooLib IoC 注解（@Service / @Inject 等）：插件只做接管与 relocate，不自动进编译期，
    // 用到注解的模块需自行声明。与私服最新运行时（1.3.x 线）对齐——历史错位（注解 1.1.0
    // vs 运行时 1.2.0-SNAPSHOT）虽能编译，但注解 API 演进后会出现编译期缺方法的隐蔽坑
    compileOnly("top.wcpe.taboolib.ioc:taboolib-ioc-annotation:1.3.1")
    // IoC 容器运行时 API（bean/beanOrNull 等组合根取 bean 的扩展函数）：
    // 与注解同为 compileOnly——运行期由插件接管的 IoC 运行时（iocVersion 钉定的版本）提供
    compileOnly("top.wcpe.taboolib.ioc:taboolib-ioc-core:1.3.1")
    // EasyQuery KSP 处理器 (生成 EntityProxy 类)
    compileOnly("com.easy-query:sql-api-proxy:3.1.82")
    // EasyQuery 核心运行时与 SQLite 方言：compileOnly 不打包，运行期由
    // TemplatePlugin.kt 的 @RuntimeDependency 在首次启动时下载到 TabooLib 隔离类加载器
    compileOnly("com.easy-query:sql-core:3.1.82")
    compileOnly("com.easy-query:sql-sqlite:3.1.82")
    // SQLite JDBC 驱动（xerial）：同上，运行期下载
    compileOnly("org.xerial:sqlite-jdbc:3.46.1.3")
    ksp("com.easy-query:sql-ksp-processor:3.1.82")

    testImplementation(project(":api"))
    testImplementation("org.junit.jupiter:junit-jupiter:5.11.4")
    // compileOnly 不传递进测试类路径：测试要构造 EasyEntityQuery 直连内存库，
    // 必须显式声明实现层依赖（与 main 的 compileOnly 同坐标同版本，语义不同不共享声明）
    testImplementation("com.easy-query:sql-api-proxy:3.1.82")
    testImplementation("com.easy-query:sql-core:3.1.82")
    // 仓储层单测与生产同一方言（SQLite 内存库），不用 H2——H2 不支持内联 COMMENT DDL
    testImplementation("com.easy-query:sql-sqlite:3.1.82")
    testImplementation("org.xerial:sqlite-jdbc:3.46.1.3")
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
