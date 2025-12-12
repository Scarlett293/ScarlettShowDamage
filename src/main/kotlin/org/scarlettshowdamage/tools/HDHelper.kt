package org.scarlettshowdamage

import org.bukkit.Location
import org.bukkit.entity.Player
import org.bukkit.plugin.Plugin
import taboolib.common.platform.function.info
import java.lang.reflect.InvocationTargetException

class HDHelper(private val plugin: Plugin) {
    private val isHD3x: Boolean by lazy {
        try {
            Class.forName("me.filoghost.holographicdisplays.api.HolographicDisplaysAPI")
            true
        } catch (e: ClassNotFoundException) {
            false
        }
    }

    fun createHologram(location: Location): Any? {
        return if (isHD3x) {
            createHD3xHologram(location)
        } else {
            createHD2xHologram(location)
        }
    }

    fun setHologramText(hologram: Any, text: String) {
        if (isHD3x) {
            setHD3xText(hologram, text)
        } else {
            setHD2xText(hologram, text)
        }
    }

    fun setHologramVisibility(hologram: Any, player: Player) {
        if (isHD3x) {
            setHD3xVisibility(hologram, player)
        } else {
            setHD2xVisibility(hologram)
        }
    }

    fun deleteHologram(hologram: Any) {
        try {
            hologram.javaClass.getMethod("delete").invoke(hologram)
        } catch (e: Exception) {
            info("HD删除失败: ${e.message}")
        }
    }

    private fun createHD3xHologram(location: Location): Any? {
        return try {
            val hd3Api = me.filoghost.holographicdisplays.api.HolographicDisplaysAPI.get(plugin)
            hd3Api.createHologram(location)
        } catch (e: Exception) {
            info("HD3.x创建失败: ${e.message} | 根异常: ${e.cause?.message}")
            null
        }
    }

    private fun createHD2xHologram(location: Location): Any? {
        return try {
            val hd2ApiClass = Class.forName("com.gmail.filoghost.holographicdisplays.api.HologramsAPI")
            val createMethod = hd2ApiClass.getMethod("createHologram", Plugin::class.java, Location::class.java)
            createMethod.invoke(null, plugin, location)
        } catch (e: Exception) {
            info("HD2.x创建失败: ${e.message} | 根异常: ${e.cause?.message}")
            null
        }
    }

    private fun setHD3xText(hologram: Any, text: String) {
        try {
            hologram.javaClass.getMethod("getLines").invoke(hologram)
                .javaClass.getMethod("appendText", String::class.java)
                .invoke(hologram.javaClass.getMethod("getLines").invoke(hologram), text)
        } catch (e: Exception) {
            info("HD3.x文本设置失败: ${e.message}")
        }
    }

    private fun setHD2xText(hologram: Any, text: String) {
        try {
            hologram.javaClass.getMethod("appendTextLine", String::class.java).invoke(hologram, text)
        } catch (e: InvocationTargetException) {
            val rootCause = e.cause
            info("HD2.x文本设置失败: ${rootCause?.message ?: "未知"} | 根异常: ${rootCause?.javaClass?.name}")
        } catch (e: NoSuchMethodException) {
            try {
                hologram.javaClass.getMethod("insertTextLine", Int::class.java, String::class.java)
                    .invoke(hologram, 0, text)
            } catch (e2: Exception) {
                info("HD2.x文本设置失败: ${e2.message} | 根异常: ${e2.cause?.message}")
            }
        } catch (e: Exception) {
            info("HD2.x文本设置失败: ${e.message} | 根异常: ${e.cause?.message} | 类型: ${e.javaClass.name}")
        }
    }

    private fun setHD3xVisibility(hologram: Any, player: Player) {
        try {
            val visibilityManager = hologram.javaClass.getMethod("getVisibilitySettings").invoke(hologram)
            val visibilityEnumClass =
                Class.forName("me.filoghost.holographicdisplays.api.hologram.VisibilitySettings\$Visibility")
            val hiddenEnum = visibilityEnumClass.getMethod("valueOf", String::class.java).invoke(null, "HIDDEN")
            val visibleEnum = visibilityEnumClass.getMethod("valueOf", String::class.java).invoke(null, "VISIBLE")
            visibilityManager.javaClass.getMethod("setGlobalVisibility", visibilityEnumClass)
                .invoke(visibilityManager, hiddenEnum)
            visibilityManager.javaClass.getMethod("setIndividualVisibility", Player::class.java, visibilityEnumClass)
                .invoke(visibilityManager, player, visibleEnum)
        } catch (e: Exception) {
            info("HD3.x可见性设置失败: ${e.message}")
        }
    }

    private fun setHD2xVisibility(hologram: Any) {
        try {
            hologram.javaClass.getMethod("getVisibilityManager").invoke(hologram)
        } catch (e2: Exception) {
            // 静默忽略，无日志输出
        }
    }
}