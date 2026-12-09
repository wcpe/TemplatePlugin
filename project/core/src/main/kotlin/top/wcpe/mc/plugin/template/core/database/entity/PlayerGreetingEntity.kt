package top.wcpe.mc.plugin.template.core.database.entity

import com.easy.query.core.annotation.Column
import com.easy.query.core.annotation.EntityProxy
import com.easy.query.core.annotation.Table
import com.easy.query.core.proxy.ProxyEntityAvailable
import top.wcpe.mc.plugin.template.core.database.entity.proxy.PlayerGreetingEntityProxy
import java.time.LocalDateTime

/**
 * 玩家打招呼统计实体（持久化示例）.
 *
 * 对应表 `t_player_greeting`，由 EasyQuery Code First 在启动时自动建表。
 * `@EntityProxy` 触发 KSP 在编译期生成 `PlayerGreetingEntityProxy`（在 entity/proxy 包下），
 * 仓储层用代理类做类型安全的查询。字段规范：每个持久化字段都带 `@Column`，
 * 字符串给有界长度、全部写字段注释 comment。
 */
@Table(value = "t_player_greeting", comment = "玩家打招呼次数统计")
@EntityProxy
class PlayerGreetingEntity : ProxyEntityAvailable<PlayerGreetingEntity, PlayerGreetingEntityProxy> {
    /** 玩家 UUID 字符串（36 位带连字符），主键. */
    @Column(primaryKey = true, dbType = "VARCHAR(36)", comment = "玩家 UUID")
    var playerUuid: String? = null

    /** 累计被打招呼次数. */
    @Column(dbType = "INT", comment = "累计被打招呼次数")
    var greetCount: Int? = null

    /** 最近一次被打招呼时间. */
    @Column(dbType = "DATETIME", comment = "最近一次被打招呼时间")
    var lastGreetAt: LocalDateTime? = null
}
