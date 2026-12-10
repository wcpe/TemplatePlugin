package top.wcpe.mc.plugin.template.core

import taboolib.common.LifeCycle
import taboolib.common.env.RuntimeDependencies
import taboolib.common.env.RuntimeDependency
import taboolib.common.platform.Awake
import taboolib.common.platform.function.getDataFolder
import taboolib.common.platform.function.info
import top.wcpe.mc.plugin.template.core.database.DatabaseManager
import top.wcpe.mc.plugin.template.core.database.repository.PlayerGreetingRepository
import top.wcpe.taboolib.ioc.bean.bean

/**
 * 插件组合根（composition root）.
 *
 * 职责只有两件事：
 * 1. 用 `@RuntimeDependency` 声明运行期依赖——EasyQuery、SQLite 驱动等第三方库
 *    不打包进插件 jar，由 TabooLib 在首次启动时按需下载到隔离类加载器。
 *    坐标前缀 `!` 让构建期 ASM 重定位跳过这些坐标与测试类（不跳过会被改写找不到）。
 * 2. 用 `@Awake` 挂生命周期钩子，完成数据库初始化等启动装配。
 *
 * 新模块的装配仿照本文件：组合根只写装配，不写业务逻辑。
 */
@RuntimeDependencies(
    RuntimeDependency(
        value = "!com.easy-query:sql-core:3.2.13",
        test = "!com.easy.query.core.bootstrapper.EasyQueryBootstrapper",
    ),
    RuntimeDependency(
        value = "!com.easy-query:sql-api-proxy:3.2.13",
        test = "!com.easy.query.api.proxy.client.DefaultEasyEntityQuery",
    ),
    RuntimeDependency(
        value = "!com.easy-query:sql-sqlite:3.2.13",
        test = "!com.easy.query.sqlite.config.SQLiteDatabaseConfiguration",
    ),
    RuntimeDependency(
        value = "!org.xerial:sqlite-jdbc:3.46.1.3",
        test = "!org.sqlite.JDBC",
    ),
)
object TemplatePlugin {
    /**
     * 启动期数据库初始化.
     *
     * ENABLE 阶段允许做数据库初始化（启动准备例外，见 threading.md），
     * 但初始化之后的所有查询/写入必须在异步线程执行。
     */
    @Awake(LifeCycle.ENABLE)
    fun onEnable() {
        val repository = bean<PlayerGreetingRepository>("playerGreetingRepository")
        DatabaseManager().initialize(getDataFolder(), repository)
        info("模板插件已启用")
    }
}
