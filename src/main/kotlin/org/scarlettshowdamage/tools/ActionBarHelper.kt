import org.bukkit.entity.Player
import org.bukkit.plugin.Plugin
import taboolib.platform.util.sendActionBar

class ActionBarHelper {
    companion object {
        fun sendActionBar(player: Player, text: String, plugin: Plugin) {
            player.sendActionBar(text)
        }
    }
}