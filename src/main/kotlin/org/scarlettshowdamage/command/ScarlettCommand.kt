package org.scarlettshowdamage.command

import org.bukkit.command.CommandSender
import org.scarlettshowdamage.ScarlettShowDamage
import taboolib.common.platform.command.CommandBody
import taboolib.common.platform.command.CommandHeader
import taboolib.common.platform.command.subCommand

@CommandHeader("ScarlettShowDamage", ["ssd"], permission = "ScarlettShowDamage.command")
object ScarlettCommand {
    @CommandBody
    val reload = subCommand {
        execute<CommandSender> { sender, context, argument ->
            ScarlettShowDamage.initConfig()
            val reloadStr = ScarlettShowDamage.config.getString("reload-message")
            sender.sendMessage(reloadStr)
        }
    }
}