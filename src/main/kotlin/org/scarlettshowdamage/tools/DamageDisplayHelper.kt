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

    fun replaceNumber(number: Double, isCrit: Boolean): String {
        val numberStr = number.toInt().toString()
        return buildString {
            numberStr.forEach { char ->
                append(
                    if (isCrit) critNumberReplaceMap.getOrDefault(char, char.toString())
                    else numberReplaceMap.getOrDefault(char, char.toString())
                )
            }
        }
    }

    fun showDamageHologram(attacker: Player, damagedEntity: Entity, damage: Double, isCrit: Boolean) {
        val uniqueId = damagedEntity.uniqueId
        clearHologram(uniqueId)

        val location = damagedEntity.location.add(0.0, 2 + random.nextDouble(), 0.0)
        val hologram = hdHelper.createHologram(location) ?: return
        playerHologramCache[uniqueId] = hologram

        val damageText = replaceNumber(damage, isCrit)
        hdHelper.setHologramText(hologram, damageText)
        hdHelper.setHologramVisibility(hologram, attacker)

        scheduleHologramDelete(uniqueId, hologram)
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
}