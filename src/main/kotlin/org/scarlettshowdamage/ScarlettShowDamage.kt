package org.scarlettshowdamage

import org.bukkit.Bukkit
import org.bukkit.configuration.file.YamlConfiguration
import taboolib.common.platform.Plugin
import taboolib.common.platform.function.info
import java.io.File

object ScarlettShowDamage : Plugin() {
    private val bukkitPlugin by lazy {
        Bukkit.getPluginManager().getPlugin("ScarlettShowDamage") ?: error("ScarlettShowDamage加载失败")
    }

    lateinit var config: YamlConfiguration
    private val numberReplaceMap = mutableMapOf<Char, String>()
    private val critNumberReplaceMap = mutableMapOf<Char, String>()

    override fun onEnable() {
        info("ScarlettShowDamage 插件已载入")
        initConfig()
        initHelpers()
        printAPVersionInfo()
    }

    fun initConfig() {
        val dataFolder = bukkitPlugin.dataFolder
        if (!dataFolder.exists()) dataFolder.mkdir()

        val configFile = File(dataFolder, "config.yml")
        if (!configFile.exists()) {
            bukkitPlugin.saveResource("config.yml", false)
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

    private fun initHelpers() {
        val hdHelper = HDHelper(bukkitPlugin)
        val apHelper = APHelper()
        val damageDisplayHelper = DamageDisplayHelper(
            plugin = bukkitPlugin,
            hdHelper = hdHelper,
            numberReplaceMap = numberReplaceMap,
            critNumberReplaceMap = critNumberReplaceMap,
            config = config
        )
        DamageEventListeners.init(apHelper, damageDisplayHelper)
    }

    private fun printAPVersionInfo() {
        val apHelper = APHelper()
        if (apHelper.isAP3xAvailable) info("检测到AP3.x，旧版伤害事件监听已启用")
        if (apHelper.isAP2xAvailable) info("检测到AP2.x，新版伤害事件监听已启用")
        if (!apHelper.isAP3xAvailable && !apHelper.isAP2xAvailable) info("未检测到任何版本的AttributePlus，伤害事件监听禁用")
    }
}