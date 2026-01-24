package org.scarlettshowdamage

import me.filoghost.holographicdisplays.api.HolographicDisplaysAPI
import me.filoghost.holographicdisplays.api.hologram.Hologram
import me.filoghost.holographicdisplays.api.hologram.VisibilitySettings
import org.bukkit.Location
import org.bukkit.entity.Player
import org.bukkit.plugin.Plugin
import taboolib.common.platform.function.info
import java.lang.reflect.Method

class HDHelper(private val plugin: Plugin) {
    private val isHD3x: Boolean by lazy {
        try {
            Class.forName("me.filoghost.holographicdisplays.api.HolographicDisplaysAPI")
            true
        } catch (e: ClassNotFoundException) {
            false
        }
    }

    private val hd2ApiClass: Class<*>? by lazy {
        if (!isHD3x) {
            try {
                Class.forName("com.gmail.filoghost.holographicdisplays.api.HologramsAPI")
            } catch (e: ClassNotFoundException) {
                null
            }
        } else null
    }

    private val hd2CreateHologramMethod: Method? by lazy {
        hd2ApiClass?.getMethod("createHologram", Plugin::class.java, Location::class.java)?.also {
            it.isAccessible = true
        }
    }

    private val hd2AppendTextLineMethod: Method? by lazy {
        getHD2HologramMethod("appendTextLine", String::class.java)
    }

    private val hd2InsertTextLineMethod: Method? by lazy {
        getHD2HologramMethod("insertTextLine", Int::class.java, String::class.java)
    }

    private val hd2GetVisibilityManagerMethod: Method? by lazy {
        getHD2HologramMethod("getVisibilityManager")
    }

    private val hd2DeleteMethod: Method? by lazy {
        getHD2HologramMethod("delete")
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
            setHD3xText(hologram as Hologram, text)
        } else {
            setHD2xText(hologram, text)
        }
    }

    fun setHologramVisibility(hologram: Any, player: Player) {
        if (isHD3x) {
            setHD3xVisibility(hologram as Hologram, player)
        } else {
            setHD2xVisibility(hologram)
        }
    }

    fun deleteHologram(hologram: Any) {
        try {
            if (isHD3x) {
                (hologram as Hologram).delete()
            } else {
                hd2DeleteMethod?.invoke(hologram) ?: run {
                    val deleteMethod = hologram.javaClass.getMethod("delete")
                    deleteMethod.isAccessible = true
                    deleteMethod.invoke(hologram)
                }
            }
        } catch (e: Exception) {
            info("${e.message}")
        }
    }

    private fun createHD3xHologram(location: Location): Hologram? {
        return try {
            val hd3Api = HolographicDisplaysAPI.get(plugin)
            hd3Api.createHologram(location)
        } catch (e: Exception) {
            info("${e.message} | ${e.cause?.message}")
            null
        }
    }

    private fun createHD2xHologram(location: Location): Any? {
        return try {
            hd2CreateHologramMethod?.invoke(null, plugin, location) ?: run {
                val hd2ApiClass = Class.forName("com.gmail.filoghost.holographicdisplays.api.HologramsAPI")
                val createMethod = hd2ApiClass.getMethod("createHologram", Plugin::class.java, Location::class.java)
                createMethod.isAccessible = true
                createMethod.invoke(null, plugin, location)
            }
        } catch (e: Exception) {
            info("${e.message} | ${e.cause?.message}")
            null
        }
    }

    private fun setHD3xText(hologram: Hologram, text: String) {
        try {
            hologram.lines.clear()
            hologram.lines.appendText(text)
        } catch (e: Exception) {
            info("${e.message}")
        }
    }

    private fun setHD2xText(hologram: Any, text: String) {
        try {
            hd2AppendTextLineMethod?.invoke(hologram, text) ?: run {
                val appendMethod = hologram.javaClass.getMethod("appendTextLine", String::class.java)
                appendMethod.isAccessible = true
                appendMethod.invoke(hologram, text)
            }
        } catch (e: java.lang.reflect.InvocationTargetException) {
            val rootCause = e.cause
            info("${rootCause?.message ?: e.message} | ${rootCause?.javaClass?.name}")
        } catch (e: NoSuchMethodException) {
            try {
                hd2InsertTextLineMethod?.invoke(hologram, 0, text) ?: run {
                    val insertMethod = hologram.javaClass.getMethod("insertTextLine", Int::class.java, String::class.java)
                    insertMethod.isAccessible = true
                    insertMethod.invoke(hologram, 0, text)
                }
            } catch (e2: Exception) {
                info("${e2.message} | ${e2.cause?.message}")
            }
        } catch (e: Exception) {
            info("${e.message} | ${e.cause?.message} | ${e.javaClass.name}")
        }
    }

    private fun setHD3xVisibility(hologram: Hologram, player: Player) {
        try {
            val visibilitySettings = hologram.visibilitySettings
            visibilitySettings.globalVisibility = VisibilitySettings.Visibility.HIDDEN
            visibilitySettings.setIndividualVisibility(player, VisibilitySettings.Visibility.VISIBLE)
        } catch (e: Exception) {
            info("${e.message}")
        }
    }

    private fun setHD2xVisibility(hologram: Any) {
        try {
            hd2GetVisibilityManagerMethod?.invoke(hologram) ?: run {
                val getVisManagerMethod = hologram.javaClass.getMethod("getVisibilityManager")
                getVisManagerMethod.isAccessible = true
                getVisManagerMethod.invoke(hologram)
            }
        } catch (e2: Exception) {
        }
    }

    private fun getHD2HologramMethod(methodName: String, vararg parameterTypes: Class<*>): Method? {
        return try {
            Class.forName("com.gmail.filoghost.holographicdisplays.api.Hologram")
                .getMethod(methodName, *parameterTypes)
                ?.also { it.isAccessible = true }
        } catch (e: Exception) {
            null
        }
    }
}