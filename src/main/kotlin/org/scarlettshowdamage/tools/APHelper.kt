package org.scarlettshowdamage

import org.bukkit.entity.Player
import org.serverct.ersha.api.event.AttrEntityAttackEvent
import org.serverct.ersha.jd.event.AttrEntityCritEvent
import org.serverct.ersha.jd.event.AttrEntityDamageEvent

class APHelper {
    val isAP3xAvailable: Boolean by lazy {
        try {
            Class.forName("org.serverct.ersha.api.event.AttrEntityAttackEvent")
            true
        } catch (e: ClassNotFoundException) {
            false
        }
    }

    val isAP2xAvailable: Boolean by lazy {
        try {
            Class.forName("org.serverct.ersha.jd.event.AttrEntityDamageEvent")
            true
        } catch (e: ClassNotFoundException) {
            false
        }
    }

    fun getAP3xDamageAndCrit(event: AttrEntityAttackEvent, attacker: Player): Pair<Double, Boolean> {
        val damage = event.attributeHandle.getDamage(attacker)
        val isCrit = event.attributeHandle.isAttrTrigger("crit")
        return Pair(damage, isCrit)
    }

    fun getAP2xNormalDamage(event: AttrEntityDamageEvent): Double {
        return event.damage
    }

    fun getAP2xCritDamage(event: AttrEntityCritEvent): Double {
        return event.damage + event.critDamage
    }
}