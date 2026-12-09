package top.wcpe.mc.plugin.template.core.command

import taboolib.common.platform.ProxyCommandSender
import taboolib.common.platform.command.CommandBody
import taboolib.common.platform.command.CommandHeader
import taboolib.common.platform.command.subCommandExec
import taboolib.common.platform.function.submit
import taboolib.common.platform.function.submitAsync
import taboolib.module.lang.sendLang
import top.wcpe.mc.plugin.template.core.database.repository.PlayerGreetingRepository
import top.wcpe.taboolib.ioc.bean.beanOrNull

/**
 * 模板示例命令，注册后可用 `/template greet <玩家名>` 打招呼.
 *
 * `@CommandHeader` 声明命令头，`@CommandBody` 标注执行体字段，
 * 泛型参数是执行体里 `sender` 的类型，`args` 是玩家输入的参数字符串。
 * 命令层只做参数解析与线程调度，业务逻辑异步委托（见 threading.md）。
 */
@CommandHeader("template", description = "模板示例命令")
object TemplateCommand {
    private fun repository(): PlayerGreetingRepository? = beanOrNull("playerGreetingRepository")

    /**
     * 打招呼子命令，回复文案取自 lang/zh_CN.yml.
     *
     * sendLang 的参数个数决定读取哪个节点：这里传两个参数，
     * 因此实际读取 greet-command-reply-2，%1% 与 %2% 按顺序替换。
     * 命中持久化示例：主线程解析目标玩家 UUID（live handle 不离开主线程），
     * 异步线程里累计一次打招呼统计（统计失败不影响问候本身）。
     */
    @CommandBody(description = "向指定玩家打招呼")
    val greet =
        subCommandExec<ProxyCommandSender> {
            sender.sendLang("greet-command-reply", sender.name, args)
            // 主线程解析 UUID 快照；玩家不在线则跳过统计（问候已发出，不受影响）
            val targetUuid =
                org.bukkit.Bukkit
                    .getPlayerExact(args)
                    ?.uniqueId
                    ?.toString() ?: return@subCommandExec
            val repo = repository() ?: return@subCommandExec
            submitAsync {
                runCatching { repo.recordGreeting(targetUuid) }
            }
        }

    /**
     * 查询统计子命令，示范「主线程校验 → 异步查询 → 主线程回执」三段式.
     *
     * UUID 解析必须在主线程完成（Bukkit live state 边界），
     * 数据库读取必须在异步线程完成（IO 边界），回执再回到主线程。
     */
    @CommandBody(description = "查询指定玩家的被打招呼次数")
    val stats =
        subCommandExec<ProxyCommandSender> {
            val targetPlayer = org.bukkit.Bukkit.getPlayerExact(args)
            if (targetPlayer == null) {
                sender.sendLang("stats-offline", args)
                return@subCommandExec
            }
            val targetUuid = targetPlayer.uniqueId.toString()
            val targetName = targetPlayer.name
            val repo = repository()
            if (repo == null) {
                sender.sendLang("stats-unavailable")
                return@subCommandExec
            }
            submitAsync {
                val count = runCatching { repo.findByUuid(targetUuid)?.greetCount }.getOrNull()
                submit {
                    if (count == null) {
                        sender.sendLang("stats-empty", targetName)
                    } else {
                        sender.sendLang("stats-result", targetName, count)
                    }
                }
            }
        }
}
