package top.wcpe.mc.plugin.template.core.database

import com.easy.query.api.proxy.client.DefaultEasyEntityQuery
import com.easy.query.api.proxy.client.EasyEntityQuery
import com.easy.query.core.bootstrapper.EasyQueryBootstrapper
import com.easy.query.sqlite.config.SQLiteDatabaseConfiguration
import org.sqlite.SQLiteDataSource
import taboolib.common.platform.function.info
import taboolib.common.platform.function.warning
import top.wcpe.mc.plugin.template.core.database.entity.PlayerGreetingEntity
import top.wcpe.mc.plugin.template.core.database.repository.PlayerGreetingRepository
import java.io.File

/**
 * 数据库入口（持久化示例）.
 *
 * 职责唯一：装配 EasyEntityQuery（SQLite 文件库）并在启动期执行一次 Code First 建表。
 * 设计要点：
 * - SQLite 用 xerial 驱动自带的 SQLiteDataSource，不经 DriverManager——
 *   运行期驱动 jar 由 TabooLib 隔离类加载器加载，DriverManager 自动注册路径不可控；
 * - SQLite 是文件锁库，单连接语义足够，不引入 HikariCP 连接池（多一层依赖多一份重载风险）；
 * - 初始化失败必须 visible：打 WARN 并跳过，插件其余功能（打招呼命令的非统计部分）不受影响，
 *   仓储层未接线时调用会以 checkNotNull 快速失败并给出中文提示。
 */
class DatabaseManager {
    @Volatile
    private var initialized = false

    /**
     * 启动期初始化（允许在主线程执行，属 ENABLE 启动准备例外）.
     *
     * detekt 豁免说明（TooGenericExceptionCaught）：启动装配的降级语义要求"任何"初始化失败
     * （驱动缺失、IO、方言、建表 DDL）都走同一条降级路径——统计功能不可用但不阻断插件加载。
     * 逐类型列举异常反而漏掉未来构件的异常类型，违背 fail-visible 的初衷。
     *
     * @param dataFolder 插件数据目录（plugins/<插件名>/）
     * @param repository 需要接线的仓储实例（来自 IoC 容器）
     */
    @Suppress("TooGenericExceptionCaught")
    fun initialize(
        dataFolder: File,
        repository: PlayerGreetingRepository,
    ) {
        try {
            val dbFile = File(dataFolder, "template.db")
            dataFolder.mkdirs()
            val dataSource =
                SQLiteDataSource().apply {
                    url = "jdbc:sqlite:${dbFile.absolutePath}"
                }
            val client =
                EasyQueryBootstrapper
                    .defaultBuilderConfiguration()
                    .setDefaultDataSource(dataSource)
                    .useDatabaseConfigure(SQLiteDatabaseConfiguration())
                    .build()
            val entityQuery: EasyEntityQuery = DefaultEasyEntityQuery(client)
            // Code First：按实体注解建表/对齐表结构，禁止手写 CREATE TABLE
            entityQuery.databaseCodeFirst
                .syncTableCommand(listOf(PlayerGreetingEntity::class.java))
                .executeWithTransaction { arg -> arg.commit() }
            repository.attach(entityQuery)
            initialized = true
            info("数据库初始化完成：${dbFile.name}（SQLite，Code First 建表 1 张）")
        } catch (ex: Exception) {
            warning("数据库初始化失败，打招呼统计功能不可用：${ex.javaClass.simpleName}: ${ex.message}")
        }
    }

    fun isInitialized(): Boolean = initialized
}
