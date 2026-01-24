package org.scarlettshowdamage

import org.bukkit.entity.Entity
import org.bukkit.entity.Player
import org.bukkit.plugin.Plugin
import org.bukkit.scheduler.BukkitRunnable
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import java.util.Random

class DamageDisplayHelper(
    private val plugin: Plugin,
    private val hdHelper: HDHelper,
    private val numberReplaceMap: MutableMap<Char, String>,
    private val critNumberReplaceMap: MutableMap<Char, String>,
    private val config: org.bukkit.configuration.file.YamlConfiguration
) {
    private val random = Random()
    private val playerHologramCache = ConcurrentHashMap<UUID, Any>()

    private val isHeadShow: Boolean
        get() = ScarlettShowDamage.config.getBoolean("isHeadShow")
    private val isActionBar: Boolean
        get() = ScarlettShowDamage.config.getBoolean("isActionBar")
    private val offSetX: Double
        get() = ScarlettShowDamage.config.getDouble("offSetX")
    private val offSetY: Double
        get() = ScarlettShowDamage.config.getDouble("offSetY")
    private val offSetZ: Double
        get() = ScarlettShowDamage.config.getDouble("offSetZ")
    private val indentations: List<Map<String, Any>>
        get() = ScarlettShowDamage.config.getList("indentations") as? List<Map<String, Any>> ?: emptyList()

    fun replaceNumber(number: Double, isCrit: Boolean): String {
        val sortedIndentations = indentations.sortedByDescending {
            (it["num"] as? Number)?.toDouble() ?: 0.0
        }

        var replacedUnit = ""
        var finalNumber = number
        for (item in sortedIndentations) {
            val num = (item["num"] as? Number)?.toDouble() ?: 0.0
            if (num == 0.0) break

            if (number >= num) {
                finalNumber = number / num
                replacedUnit = if(!isCrit) item["damage"].toString() else item["crit"].toString()
                break
            }
        }

        val numberStr = finalNumber.toInt().toString()
        return buildString {
            numberStr.forEach { char ->
                append(
                    if (isCrit) critNumberReplaceMap.getOrDefault(char, char.toString())
                    else numberReplaceMap.getOrDefault(char, char.toString())
                )
            }
        } + replacedUnit
    }

    fun showDamageHologram(attacker: Player, damagedEntity: Entity, damage: Double, isCrit: Boolean) {
        val damageText = replaceNumber(damage, isCrit)

        if (isActionBar) sendDamageActionBar(attacker, damageText)

        if (!isHeadShow) return

        val uniqueId = damagedEntity.uniqueId
        clearHologram(uniqueId)

        val location = damagedEntity.location.add(
            random.nextDouble() * offSetX * 2 - offSetX,
            2 + random.nextDouble() * offSetY,
            random.nextDouble() * offSetZ * 2 - offSetZ
        )
        val hologram = hdHelper.createHologram(location) ?: return
        playerHologramCache[uniqueId] = hologram

        hdHelper.setHologramText(hologram, damageText)
        hdHelper.setHologramVisibility(hologram, attacker)

        scheduleHologramDelete(uniqueId, hologram)

        attacker.sendMessage("显示成功");
    }

    private fun clearHologram(entityId: UUID) {
        if (playerHologramCache.containsKey(entityId)) {
            try {
                hdHelper.deleteHologram(playerHologramCache[entityId]!!)
            } catch (e: Exception) {
            }
            playerHologramCache.remove(entityId)
        }
    }

    private fun scheduleHologramDelete(entityId: UUID, hologram: Any) {
        object : BukkitRunnable() {
            override fun run() {
                try {
                    hdHelper.deleteHologram(hologram)
                    playerHologramCache.remove(entityId)
                } catch (e: Exception) {
                }
            }
        }.runTaskLater(plugin, config.getInt("timer") * 20L)
    }

    private fun sendDamageActionBar(attacker: Player, damageText: String) {
        try {
            ActionBarHelper.sendActionBar(attacker, damageText, plugin)
        } catch (e: Exception) {
            plugin.logger.severe("发送伤害ActionBar失败: ${e.message}")
        }
    }
}