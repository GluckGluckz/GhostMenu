/*
 * This file is part of Ghost Menu (https://github.com/GluckGluckz/GhostMenu)
 *
 * Copyright (c) 2015 - 2026 Ghost Menu Team
 *
 * Ghost Menu is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * Ghost Menu is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with Ghost Menu. If not, see <https://www.gnu.org/licenses/>.
 */
package menu.ghost.ghostmenu.features.module.modules.player

import net.ccbluex.fastutil.objectRBTreeSetOf
import menu.ghost.ghostmenu.config.types.group.ToggleableValueGroup
import menu.ghost.ghostmenu.event.events.PacketEvent
import menu.ghost.ghostmenu.event.handler
import menu.ghost.ghostmenu.event.tickHandler
import menu.ghost.ghostmenu.event.tickUntil
import menu.ghost.ghostmenu.event.tickConditional
import menu.ghost.ghostmenu.event.waitTicks
import menu.ghost.ghostmenu.features.module.ClientModule
import menu.ghost.ghostmenu.features.module.ModuleCategories
import menu.ghost.ghostmenu.features.module.modules.render.ModuleDebug.debugParameter
import menu.ghost.ghostmenu.utils.collection.asComparator
import menu.ghost.ghostmenu.utils.entity.useItem
import menu.ghost.ghostmenu.utils.math.sq
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.network.protocol.game.ClientboundSoundPacket
import net.minecraft.sounds.SoundEvents
import net.minecraft.world.InteractionHand
import net.minecraft.world.item.FishingRodItem

/**
 * AutoFish module
 *
 * Automatically catches fish when using a rod.
 */

object ModuleAutoFish : ClientModule("AutoFish", ModuleCategories.PLAYER) {

    private val reelDelay by intRange("ReelDelay", 5..8, 0..20, "ticks")

    private object RecastRod : ToggleableValueGroup(this, "RecastRod", true) {
        val delay by intRange("Delay", 15..20, 10..30, "ticks")
    }

    private object AutoCastRod : ToggleableValueGroup(this, "AutoCastRod", false) {
        val delay by intRange("Delay", 15..20, 0..30, "ticks")
    }

    /**
     * Usually we only require [SoundEvents.FISHING_BOBBER_SPLASH]
     * to trigger the pull, but if a server has a custom sound,
     * we might want to add it here.
     */
    private val sounds by sounds(
        "Sounds", objectRBTreeSetOf(
            BuiltInRegistries.SOUND_EVENT.asComparator(),
            SoundEvents.FISHING_BOBBER_SPLASH,
        )
    )

    /**
     * This is useful to prevent false triggers when the sound is played
     * from a different position than our fishing hook.
     */
    private object PullTriggerSoundDistance : ToggleableValueGroup(
        this,
        "SoundDistance",
        true
    ) {
        val distance by float("MaxDistance", 1.0f, 0.0f..10.0f, "blocks")
    }

    init {
        tree(PullTriggerSoundDistance)
        tree(RecastRod)
        tree(AutoCastRod)
    }

    private var caughtFish = false

    override fun onDisabled() {
        caughtFish = false
    }

    private fun findFishingRodHand() = InteractionHand.entries.find {
        player.getItemInHand(it).item is FishingRodItem
    }

    private fun activeFishingHook() = player.fishing?.takeIf { !it.isRemoved }

    private val fishHookStateField by lazy {
        net.minecraft.world.entity.projectile.FishingHook::class.java
            .getDeclaredField("currentState")
            .also { it.isAccessible = true }
    }

    private fun net.minecraft.world.entity.projectile.FishingHook.isBobbing() =
        fishHookStateField.get(this)?.toString() == "BOBBING"

    @Suppress("unused")
    private val tickHandler = tickHandler {
        val hand = findFishingRodHand() ?: return@tickHandler

        tickUntil {
            caughtFish || activeFishingHook() == null
        }

        if (caughtFish) {
            caughtFish = false

            waitTicks(reelDelay.random())
            // SilentHotbar (e.g. SmartEat) may temporarily replace the effective
            // hand slot with food. Wait up to 10 ticks for the rod to become the
            // effective item again before reeling in, otherwise we'd use food
            // instead of the rod — triggering an eating animation that keeps
            // SilentHotbar permanently refreshed and the food stuck in view.
            tickConditional(10) { findFishingRodHand() == hand }
            if (findFishingRodHand() != hand) return@tickHandler
            useItem(hand)

            if (RecastRod.enabled) {
                waitTicks(RecastRod.delay.random())
                if (findFishingRodHand() == hand) useItem(hand)
            }

            return@tickHandler
        }

        if (AutoCastRod.enabled && activeFishingHook() == null) {
            waitTicks(AutoCastRod.delay.random())
            if (findFishingRodHand() != hand) return@tickHandler
            useItem(hand)

            // Wait up to 3 seconds (60 ticks) for the bobber to land in water.
            // tickConditional returns true if the timeout was reached without the
            // condition firing, meaning the hook never reached BOBBING state.
            val neverLandedInWater = tickConditional(60) {
                activeFishingHook()?.isBobbing() == true
            }

            // Reel in a hook that's stuck flying or landed on land so the next
            // cycle starts clean instead of waiting on a hook that will never catch.
            if (neverLandedInWater) {
                if (findFishingRodHand() == hand) activeFishingHook()?.let { useItem(hand) }
            }
        }
    }

    @Suppress("unused")
    private val packetHandler = handler<PacketEvent> { event ->
        val packet = event.packet
        val fishHook = activeFishingHook() ?: return@handler

        if (packet is ClientboundSoundPacket && packet.sound.value() in sounds) {
            if (PullTriggerSoundDistance.running) {
                val hookToSoundSq = fishHook.position().distanceToSqr(packet.x, packet.y, packet.z)
                debugParameter("HookToSoundSq") { hookToSoundSq }

                // From my testing, we should see distances around 0.04 - 0.08 (Paper version 1.21.1-132)
                // so a threshold of 1.0 should be more than enough.
                if (hookToSoundSq > PullTriggerSoundDistance.distance.sq()) {
                    return@handler
                }
            }

            caughtFish = true
        }
    }

}
