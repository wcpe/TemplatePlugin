package top.wcpe.mc.plugin.template.core.database.repository

import com.easy.query.api.proxy.client.EasyEntityQuery
import top.wcpe.mc.plugin.template.core.database.entity.PlayerGreetingEntity
import top.wcpe.taboolib.ioc.annotation.Service
import java.time.LocalDateTime

/**
 * 玩家打招呼统计仓储（持久化示例）.
 *
 * 直接持有 [EasyEntityQuery] 而不是依赖 DatabaseManager：这样单元测试可以用
 * H2 内存库构造一个独立 client 注入，不需要启动插件与 IoC 容器。
 * 生产环境的接线在 DatabaseManager（容器启动后调用 [attach]）。
 */
@Service("playerGreetingRepository")
class PlayerGreetingRepository {
    @Volatile
    private var entityQuery: EasyEntityQuery? = null

    /** 注入运行期 client（由 DatabaseManager 在初始化完成后调用）. */
    fun attach(entityQuery: EasyEntityQuery) {
        this.entityQuery = entityQuery
    }

    private fun requireQuery(): EasyEntityQuery = checkNotNull(entityQuery) { "PlayerGreetingRepository 尚未接线上 EasyEntityQuery（数据库初始化未完成）" }

    /** 按 UUID 查询统计记录，不存在返回 null. */
    fun findByUuid(uuid: String): PlayerGreetingEntity? =
        requireQuery()
            .queryable(PlayerGreetingEntity::class.java)
            .where { it.playerUuid().eq(uuid) }
            .firstOrNull()

    /**
     * 记录一次打招呼并返回累计次数.
     *
     * 并发模型：先尝试插入（新玩家快路径）；撞主键说明已存在记录，
     * 转为原子 SQL 递增（set-columns increment）。注意不能反过来先 update 后 insert：
     * 全新空表上 update 本身就会以"表不存在"失败，首插永远走不到（单元测试实测抓出）。
     * 并发场景下两个线程同时插入时其一撞键转递增，最终计数正确。
     * 调用方必须在异步线程使用（数据库 IO 不进主线程）。
     */
    fun recordGreeting(uuid: String): Int {
        val eq = requireQuery()
        val entity =
            PlayerGreetingEntity().apply {
                playerUuid = uuid
                greetCount = 1
                lastGreetAt = LocalDateTime.now()
            }
        try {
            eq.insertable(entity).executeRows()
        } catch (ignored: Exception) {
            // 撞主键（含并发双插）：记录已存在，原子递增；
            // 计数正确性由 SQL 原子性保证，不依赖读改写
            eq
                .updatable(PlayerGreetingEntity::class.java)
                .setColumns { it.greetCount().increment() }
                .where { it.playerUuid().eq(uuid) }
                .executeRows()
        }
        // 同步刷新时间戳（不影响计数的正确性，失败不致命）
        eq
            .updatable(PlayerGreetingEntity::class.java)
            .setColumns { it.lastGreetAt().set(LocalDateTime.now()) }
            .where { it.playerUuid().eq(uuid) }
            .executeRows()
        return findByUuid(uuid)?.greetCount ?: 1
    }
}
