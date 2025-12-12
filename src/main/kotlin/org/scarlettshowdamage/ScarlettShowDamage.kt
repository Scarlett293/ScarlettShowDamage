package org.scarlettshowdamage

import me.filoghost.holographicdisplays.api.HolographicDisplaysAPI
import me.filoghost.holographicdisplays.api.hologram.Hologram
import me.filoghost.holographicdisplays.api.hologram.VisibilitySettings
import org.bukkit.Bukkit
import org.bukkit.configuration.file.YamlConfiguration
import org.bukkit.entity.Player
import org.bukkit.scheduler.BukkitRunnable
import org.serverct.ersha.api.event.AttrEntityAttackEvent
import taboolib.common.platform.Plugin
import taboolib.common.platform.event.SubscribeEvent
import taboolib.common.platform.function.info
import taboolib.common.util.random
import java.io.File
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

object ScarlettShowDamage : Plugin() {

    private val bukkitPlugin: org.bukkit.plugin.Plugin by lazy {
        Bukkit.getPluginManager().getPlugin("ScarlettShowDamage")
            ?: error("ScarlettShowDamage 插件未能正确加载到Bukkit!")
    }
    lateinit var config: YamlConfiguration
    private val numberReplaceMap = mutableMapOf<Char, String>()
    private val critNumberReplaceMap = mutableMapOf<Char, String>()
    private val random = random()
    private val playerHologramCache = ConcurrentHashMap<UUID, Hologram>()
    override fun onEnable() {
        info("ScarlettShowDamage 插件已载入")
        initConfig()
    }

    fun initConfig() {
        val dataFolder = bukkitPlugin.dataFolder
        if (!dataFolder.exists()) dataFolder.mkdir()

        val configFile = File(dataFolder, "config.yml")
        if (!configFile.exists()) {
            bukkitPlugin.saveResource("config.yml", false)
            info("ScarlettShowDamage: 默认配置文件已生成")
        }
        config = YamlConfiguration.loadConfiguration(configFile)
        numberReplaceMap.clear()
        for (i in 0..9) {
            val key = i.toString()
            numberReplaceMap[i.toString()[0]] = config.getString("number-replace.$key", key) as String
            critNumberReplaceMap[i.toString()[0]] = config.getString("crit-number-replace.$key", key) as String
        }
        info("ScarlettShowDamage 配置已载入")
    }

    private fun replaceNumber(number: Double, isCrit: Boolean): String {
        val numberStr = number.toInt().toString()
        return buildString {
            numberStr.forEach { char ->
                append(
                    if (isCrit) critNumberReplaceMap.getOrDefault(
                        char,
                        char.toString()
                    ) else numberReplaceMap.getOrDefault(char, char.toString())
                )
            }
        }
    }

    object DamageEventListener {

        @SubscribeEvent
        fun onAttrEntityAttack(event: AttrEntityAttackEvent) {
            val attacker = event.attackerOrKiller as? Player ?: return
            val (entity, uniqueId) = event.entity to event.entity.uniqueId
            val damage = event.attributeHandle.getDamage(attacker)
            val handle = event.attributeHandle
            if (playerHologramCache.containsKey(uniqueId)) {
                try {
                    playerHologramCache[uniqueId]?.delete()
                } catch (e: Exception) {
                }
                playerHologramCache.remove(uniqueId)
            }
            val hologram = HolographicDisplaysAPI
                .get(bukkitPlugin)
                .createHologram(entity.getLocation().add(0.0, 2 + random.nextDouble(), 0.0))
            playerHologramCache[uniqueId] = hologram
            hologram.lines.appendText(replaceNumber(damage, handle.isAttrTrigger("crit")))
            val visibilityManager = hologram.visibilitySettings
            visibilityManager.globalVisibility = VisibilitySettings.Visibility.HIDDEN
            visibilityManager.setIndividualVisibility(attacker, VisibilitySettings.Visibility.VISIBLE)
            object : BukkitRunnable() {
                override fun run() {
                    hologram.delete()
                    playerHologramCache.remove(uniqueId)
                }
            }.runTaskLater(bukkitPlugin, config.getInt("timer") * 20L)
        }

    }
}