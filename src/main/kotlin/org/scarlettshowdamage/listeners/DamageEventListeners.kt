package org.scarlettshowdamage

import org.bukkit.entity.Player
import org.serverct.ersha.api.event.AttrEntityAttackEvent
import org.serverct.ersha.jd.event.AttrEntityCritEvent
import org.serverct.ersha.jd.event.AttrEntityDamageEvent
import taboolib.common.platform.event.SubscribeEvent

object DamageEventListeners {
    lateinit var apHelper: APHelper
    lateinit var damageDisplayHelper: DamageDisplayHelper

    fun init(apHelper: APHelper, damageDisplayHelper: DamageDisplayHelper) {
        this.apHelper = apHelper
        this.damageDisplayHelper = damageDisplayHelper
    }

    @SubscribeEvent
    fun onAttrEntityAttack(event: AttrEntityAttackEvent) {
        if (!apHelper.isAP3xAvailable) return

        val attacker = event.attackerOrKiller as? Player ?: return
        val (damage, isCrit) = apHelper.getAP3xDamageAndCrit(event, attacker)

        damageDisplayHelper.showDamageHologram(attacker, event.entity, damage, isCrit)
    }

    @SubscribeEvent
    fun onAttrEntityDamage(event: AttrEntityDamageEvent) {
        if (!apHelper.isAP2xAvailable) return

        val attacker = event.damager as? Player ?: return
        val damagedEntity = event.entity ?: return
        val damage = apHelper.getAP2xNormalDamage(event)

        damageDisplayHelper.showDamageHologram(attacker, damagedEntity, damage, isCrit = false)
    }

    @SubscribeEvent
    fun onAttrEntityCrit(event: AttrEntityCritEvent) {
        if (!apHelper.isAP2xAvailable) return

        val attacker = event.damager as? Player ?: return
        val damagedEntity = event.entity ?: return
        val critDamage = apHelper.getAP2xCritDamage(event)

        damageDisplayHelper.showDamageHologram(attacker, damagedEntity, critDamage, isCrit = true)
    }
}