package top.wcpe.mc.plugin.template.core.database

import com.easy.query.api.proxy.client.DefaultEasyEntityQuery
import com.easy.query.api.proxy.client.EasyEntityQuery
import com.easy.query.core.bootstrapper.EasyQueryBootstrapper
import com.easy.query.h2.config.H2DatabaseConfiguration
import org.h2.jdbcx.JdbcDataSource
import taboolib.common.platform.function.info
import taboolib.common.platform.function.warning
import top.wcpe.mc.plugin.template.core.database.entity.PlayerGreetingEntity
import top.wcpe.mc.plugin.template.core.database.repository.PlayerGreetingRepository
import java.io.File

/**
 * 数据库入口（持久化示例）.
 *
 * 职责唯一：装配 EasyEntityQuery（H2 文件库）并在启动期执行一次 Code First 建表。
 * 初始化失败必须 visible：打 WARN 并跳过，插件其余功能不受影响，
 * 仓储层未接线时调用会以 checkNotNull 快速失败并给出中文提示。
 */
class DatabaseManager {
    @Volatile
    private var initialized = false

    /**
     * 启动期初始化（允许在主线程执行，属 ENABLE 启动准备例外）.
     *
     * detekt 豁免说明（TooGenericExceptionCaught）：启动装配的降级语义要求"任何"初始化失败
     * （驱动缺失、IO、方言、建表 DDL）都走同一条降级路径——统计功能不可用但不阻断插件加载。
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
            val dbFile = File(dataFolder, "template")
            dataFolder.mkdirs()
            val dataSource =
                JdbcDataSource().apply {
                    // H2 文件库（不加 .db 后缀，H2 自动补 .mv.db）；
                    // DB_CLOSE_DELAY=-1 防连接关闭时文件句柄泄漏/误删
                    setURL("jdbc:h2:file:${dbFile.absolutePath};DB_CLOSE_DELAY=-1")
                    user = "sa"
                    password = ""
                }
            val client =
                EasyQueryBootstrapper
                    .defaultBuilderConfiguration()
                    .setDefaultDataSource(dataSource)
                    .useDatabaseConfigure(H2DatabaseConfiguration())
                    .build()
            val entityQuery: EasyEntityQuery = DefaultEasyEntityQuery(client)
            // Code First：按实体注解建表/对齐表结构，禁止手写 CREATE TABLE
            entityQuery.databaseCodeFirst
                .syncTableCommand(listOf(PlayerGreetingEntity::class.java))
                .executeWithTransaction { arg -> arg.commit() }
            repository.attach(entityQuery)
            initialized = true
            info("数据库初始化完成：template.mv.db（H2，Code First 建表 1 张）")
        } catch (ex: Exception) {
            warning("数据库初始化失败，打招呼统计功能不可用：${ex.javaClass.simpleName}: ${ex.message}")
        }
    }

    fun isInitialized(): Boolean = initialized
}
