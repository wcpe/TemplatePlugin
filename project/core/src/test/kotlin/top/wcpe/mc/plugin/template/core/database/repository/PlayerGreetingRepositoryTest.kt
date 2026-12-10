package top.wcpe.mc.plugin.template.core.database.repository

import com.easy.query.api.proxy.client.DefaultEasyEntityQuery
import com.easy.query.core.bootstrapper.EasyQueryBootstrapper
import com.easy.query.h2.config.H2DatabaseConfiguration
import org.h2.jdbcx.JdbcDataSource
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import top.wcpe.mc.plugin.template.core.database.entity.PlayerGreetingEntity
import java.util.UUID

/**
 * 仓储层行为测试（H2 内存库）.
 *
 * 与生产环境同一方言（H2）验证 EasyQuery 映射、查询与递增写入的真实行为：
 * jdbc:h2:mem 是纯内存库，用例之间互不影响，跑完即弃。
 * 不用 H2 的原因：H2 不支持 EasyQuery 生成的内联 COMMENT DDL（实测语法错误 42001），
 * 方言不一致的测试等于测一个永远不会运行的系统。
 */
class PlayerGreetingRepositoryTest {
    private lateinit var repository: PlayerGreetingRepository

    @BeforeEach
    fun setUp() {
        // 临时文件库而非 :memory: 内存库——SQLite 内存库的生命周期绑定连接，
        val dataSource =
            JdbcDataSource().apply {
                setURL("jdbc:h2:mem:test-${UUID.randomUUID()};DB_CLOSE_DELAY=-1")
            }
        val client =
            EasyQueryBootstrapper
                .defaultBuilderConfiguration()
                .setDefaultDataSource(dataSource)
                .useDatabaseConfigure(H2DatabaseConfiguration())
                .build()
        val entityQuery = DefaultEasyEntityQuery(client)
        entityQuery.databaseCodeFirst
            .syncTableCommand(listOf(PlayerGreetingEntity::class.java))
            .executeWithTransaction { arg -> arg.commit() }
        repository = PlayerGreetingRepository()
        repository.attach(entityQuery)
    }

    @Test
    @DisplayName("首次打招呼应插入新记录且计数为 1")
    fun firstGreetingInsertsRowWithCountOne() {
        val uuid = UUID.randomUUID().toString()
        val count = repository.recordGreeting(uuid)
        assertEquals(1, count, "首次打招呼的累计次数应为 1")

        val entity = repository.findByUuid(uuid)
        assertNotNull(entity, "插入后应能按 UUID 查到记录")
        assertEquals(1, entity?.greetCount, "记录中的次数应为 1")
        assertNotNull(entity?.lastGreetAt, "记录应写入最近打招呼时间")
    }

    @Test
    @DisplayName("重复打招呼应原子递增计数")
    fun repeatedGreetingsIncrementCount() {
        val uuid = UUID.randomUUID().toString()
        repository.recordGreeting(uuid)
        repository.recordGreeting(uuid)
        val count = repository.recordGreeting(uuid)
        assertEquals(3, count, "三次打招呼后的累计次数应为 3")
    }

    @Test
    @DisplayName("查询不存在的玩家应返回 null 而不是抛异常")
    fun findUnknownUuidReturnsNull() {
        val entity = repository.findByUuid(UUID.randomUUID().toString())
        assertNull(entity, "不存在的 UUID 应返回 null")
    }

    @Test
    @DisplayName("不同玩家的计数互不影响")
    fun countsAreIndependentPerPlayer() {
        val first = UUID.randomUUID().toString()
        val second = UUID.randomUUID().toString()
        repository.recordGreeting(first)
        repository.recordGreeting(first)
        repository.recordGreeting(second)
        assertEquals(2, repository.findByUuid(first)?.greetCount, "第一名玩家应有 2 次")
        assertEquals(1, repository.findByUuid(second)?.greetCount, "第二名玩家应有 1 次")
    }
}
