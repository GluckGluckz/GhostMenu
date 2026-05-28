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
package menu.ghost.ghostmenu.features.module

import it.unimi.dsi.fastutil.objects.ObjectRBTreeSet
import it.unimi.dsi.fastutil.objects.Reference2ObjectArrayMap
import net.ccbluex.fastutil.mapToArray
import menu.ghost.ghostmenu.config.ConfigSystem
import menu.ghost.ghostmenu.config.autoconfig.AutoConfig
import menu.ghost.ghostmenu.config.types.VALUE_NAME_ORDER
import menu.ghost.ghostmenu.event.EventListener
import menu.ghost.ghostmenu.event.events.DisconnectEvent
import menu.ghost.ghostmenu.event.events.KeyboardKeyEvent
import menu.ghost.ghostmenu.event.events.MouseButtonEvent
import menu.ghost.ghostmenu.event.events.WorldChangeEvent
import menu.ghost.ghostmenu.event.handler
import menu.ghost.ghostmenu.event.sequenceHandler
import menu.ghost.ghostmenu.event.tickUntil
import menu.ghost.ghostmenu.features.module.modules.combat.ModuleAimbot
import menu.ghost.ghostmenu.features.module.modules.combat.ModuleAutoClicker
import menu.ghost.ghostmenu.features.module.modules.world.automobheal.AutoMobHeal
import menu.ghost.ghostmenu.features.module.modules.combat.ModuleAutoLeave
import menu.ghost.ghostmenu.features.module.modules.combat.ModuleAutoRod
import menu.ghost.ghostmenu.features.module.modules.combat.ModuleAutoShoot
import menu.ghost.ghostmenu.features.module.modules.combat.ModuleAutoWeapon
import menu.ghost.ghostmenu.features.module.modules.combat.ModuleFakeLag
import menu.ghost.ghostmenu.features.module.modules.combat.ModuleHitbox
import menu.ghost.ghostmenu.features.module.modules.combat.ModuleKeepSprint
import menu.ghost.ghostmenu.features.module.modules.combat.ModuleMaceKill
import menu.ghost.ghostmenu.features.module.modules.combat.ModuleNoMissCooldown
import menu.ghost.ghostmenu.features.module.modules.combat.ModuleSuperKnockback
import menu.ghost.ghostmenu.features.module.modules.combat.ModuleSwordBlock
import menu.ghost.ghostmenu.features.module.modules.combat.ModuleTickBase
import menu.ghost.ghostmenu.features.module.modules.combat.ModuleTimerRange
import menu.ghost.ghostmenu.features.module.modules.combat.aimbot.ModuleAutoBow
import menu.ghost.ghostmenu.features.module.modules.combat.autoarmor.ModuleAutoArmor
import menu.ghost.ghostmenu.features.module.modules.combat.backtrack.ModuleBacktrack
import menu.ghost.ghostmenu.features.module.modules.combat.criticals.ModuleCriticals
import menu.ghost.ghostmenu.features.module.modules.combat.crystalaura.ModuleCrystalAura
import menu.ghost.ghostmenu.features.module.modules.combat.elytratarget.ModuleElytraTarget
import menu.ghost.ghostmenu.features.module.modules.combat.killaura.ModuleKillAura
import menu.ghost.ghostmenu.features.module.modules.combat.tpaura.ModuleTpAura
import menu.ghost.ghostmenu.features.module.modules.combat.velocity.ModuleVelocity
import menu.ghost.ghostmenu.features.module.modules.exploit.ModuleAbortBreaking
import menu.ghost.ghostmenu.features.module.modules.exploit.ModuleAntiHunger
import menu.ghost.ghostmenu.features.module.modules.exploit.ModuleAntiReducedDebugInfo
import menu.ghost.ghostmenu.features.module.modules.exploit.ModuleClickTp
import menu.ghost.ghostmenu.features.module.modules.exploit.ModuleClip
import menu.ghost.ghostmenu.features.module.modules.exploit.ModuleDamage
import menu.ghost.ghostmenu.features.module.modules.exploit.ModuleExtendedFirework
import menu.ghost.ghostmenu.features.module.modules.exploit.ModuleGhostHand
import menu.ghost.ghostmenu.features.module.modules.exploit.ModuleKick
import menu.ghost.ghostmenu.features.module.modules.exploit.ModuleMoreCarry
import menu.ghost.ghostmenu.features.module.modules.exploit.ModuleMultiActions
import menu.ghost.ghostmenu.features.module.modules.exploit.ModuleNameCollector
import menu.ghost.ghostmenu.features.module.modules.exploit.ModuleNoPitchLimit
import menu.ghost.ghostmenu.features.module.modules.exploit.ModulePingSpoof
import menu.ghost.ghostmenu.features.module.modules.exploit.ModulePlugins
import menu.ghost.ghostmenu.features.module.modules.exploit.ModulePortalMenu
import menu.ghost.ghostmenu.features.module.modules.exploit.ModuleResetVL
import menu.ghost.ghostmenu.features.module.modules.exploit.ModuleSleepWalker
import menu.ghost.ghostmenu.features.module.modules.exploit.ModuleTimeShift
import menu.ghost.ghostmenu.features.module.modules.exploit.ModuleVehicleOneHit
import menu.ghost.ghostmenu.features.module.modules.exploit.ModuleYggdrasilSignatureFix
import menu.ghost.ghostmenu.features.module.modules.exploit.disabler.ModuleDisabler
import menu.ghost.ghostmenu.features.module.modules.exploit.dupe.ModuleDupe
import menu.ghost.ghostmenu.features.module.modules.exploit.phase.ModulePhase
import menu.ghost.ghostmenu.features.module.modules.exploit.servercrasher.ModuleServerCrasher
import menu.ghost.ghostmenu.features.module.modules.`fun`.ModuleDankBobbing
import menu.ghost.ghostmenu.features.module.modules.`fun`.ModuleDerp
import menu.ghost.ghostmenu.features.module.modules.`fun`.ModuleHandDerp
import menu.ghost.ghostmenu.features.module.modules.`fun`.ModuleSkinDerp
import menu.ghost.ghostmenu.features.module.modules.`fun`.ModuleTwerk
import menu.ghost.ghostmenu.features.module.modules.`fun`.ModuleVomit
import menu.ghost.ghostmenu.features.module.modules.`fun`.notebot.ModuleNotebot
import menu.ghost.ghostmenu.features.module.modules.misc.ModuleAntiCheatDetect
import menu.ghost.ghostmenu.features.module.modules.misc.ModuleAntiStaff
import menu.ghost.ghostmenu.features.module.modules.misc.ModuleAutoAccount
import menu.ghost.ghostmenu.features.module.modules.misc.ModuleAutoChatGame
import menu.ghost.ghostmenu.features.module.modules.misc.ModuleAutoConfig
import menu.ghost.ghostmenu.features.module.modules.misc.ModuleAutoPearl
import menu.ghost.ghostmenu.features.module.modules.misc.ModuleBetterTab
import menu.ghost.ghostmenu.features.module.modules.misc.ModuleBookBot
import menu.ghost.ghostmenu.features.module.modules.misc.ModuleEasyPearl
import menu.ghost.ghostmenu.features.module.modules.misc.ModuleElytraSwap
import menu.ghost.ghostmenu.features.module.modules.misc.ModuleFlagCheck
import menu.ghost.ghostmenu.features.module.modules.misc.ModuleGUICloser
import menu.ghost.ghostmenu.features.module.modules.misc.ModuleInventoryTracker
import menu.ghost.ghostmenu.features.module.modules.misc.ModuleItemScroller
import menu.ghost.ghostmenu.features.module.modules.misc.ModuleMacros
import menu.ghost.ghostmenu.features.module.modules.misc.ModuleMiddleClickAction
import menu.ghost.ghostmenu.features.module.modules.misc.ModuleNotifier
import menu.ghost.ghostmenu.features.module.modules.misc.ModulePacketLogger
import menu.ghost.ghostmenu.features.module.modules.misc.ModuleSpammer
import menu.ghost.ghostmenu.features.module.modules.misc.ModuleTargetLock
import menu.ghost.ghostmenu.features.module.modules.misc.ModuleTeams
import menu.ghost.ghostmenu.features.module.modules.misc.ModuleTextFieldProtect
import menu.ghost.ghostmenu.features.module.modules.misc.antibot.ModuleAntiBot
import menu.ghost.ghostmenu.features.module.modules.misc.betterchat.ModuleBetterChat
import menu.ghost.ghostmenu.features.module.modules.misc.debugrecorder.ModuleDebugRecorder
import menu.ghost.ghostmenu.features.module.modules.misc.nameprotect.ModuleNameProtect
import menu.ghost.ghostmenu.features.module.modules.misc.reporthelper.ModuleReportHelper
import menu.ghost.ghostmenu.features.module.modules.movement.ModuleAirJump
import menu.ghost.ghostmenu.features.module.modules.movement.ModuleAnchor
import menu.ghost.ghostmenu.features.module.modules.movement.ModuleAntiBounce
import menu.ghost.ghostmenu.features.module.modules.movement.ModuleAntiLevitation
import menu.ghost.ghostmenu.features.module.modules.movement.ModuleAvoidHazards
import menu.ghost.ghostmenu.features.module.modules.movement.ModuleBlockBounce
import menu.ghost.ghostmenu.features.module.modules.movement.ModuleBlockWalk
import menu.ghost.ghostmenu.features.module.modules.movement.ModuleElytraRecast
import menu.ghost.ghostmenu.features.module.modules.movement.ModuleEntityControl
import menu.ghost.ghostmenu.features.module.modules.movement.ModuleFreeze
import menu.ghost.ghostmenu.features.module.modules.movement.ModuleNoClip
import menu.ghost.ghostmenu.features.module.modules.movement.ModuleNoJumpDelay
import menu.ghost.ghostmenu.features.module.modules.movement.ModuleNoPose
import menu.ghost.ghostmenu.features.module.modules.movement.ModuleNoPush
import menu.ghost.ghostmenu.features.module.modules.movement.ModuleParkour
import menu.ghost.ghostmenu.features.module.modules.movement.ModuleSafeWalk
import menu.ghost.ghostmenu.features.module.modules.movement.ModuleSneak
import menu.ghost.ghostmenu.features.module.modules.movement.ModuleSprint
import menu.ghost.ghostmenu.features.module.modules.movement.ModuleStrafe
import menu.ghost.ghostmenu.features.module.modules.movement.ModuleTargetStrafe
import menu.ghost.ghostmenu.features.module.modules.movement.ModuleTeleport
import menu.ghost.ghostmenu.features.module.modules.movement.ModuleVehicleBoost
import menu.ghost.ghostmenu.features.module.modules.movement.ModuleVehicleControl
import menu.ghost.ghostmenu.features.module.modules.movement.autododge.ModuleAutoDodge
import menu.ghost.ghostmenu.features.module.modules.movement.elytrafly.ModuleElytraFly
import menu.ghost.ghostmenu.features.module.modules.movement.fly.ModuleFly
import menu.ghost.ghostmenu.features.module.modules.movement.highjump.ModuleHighJump
import menu.ghost.ghostmenu.features.module.modules.movement.inventorymove.ModuleInventoryMove
import menu.ghost.ghostmenu.features.module.modules.movement.liquidwalk.ModuleLiquidWalk
import menu.ghost.ghostmenu.features.module.modules.movement.longjump.ModuleLongJump
import menu.ghost.ghostmenu.features.module.modules.movement.noslow.ModuleNoSlow
import menu.ghost.ghostmenu.features.module.modules.movement.noweb.ModuleNoWeb
import menu.ghost.ghostmenu.features.module.modules.movement.speed.ModuleSpeed
import menu.ghost.ghostmenu.features.module.modules.movement.spider.ModuleSpider
import menu.ghost.ghostmenu.features.module.modules.movement.step.ModuleReverseStep
import menu.ghost.ghostmenu.features.module.modules.movement.step.ModuleStep
import menu.ghost.ghostmenu.features.module.modules.movement.terrainspeed.ModuleTerrainSpeed
import menu.ghost.ghostmenu.features.module.modules.player.ModuleAntiAFK
import menu.ghost.ghostmenu.features.module.modules.player.ModuleAntiExploit
import menu.ghost.ghostmenu.features.module.modules.player.ModuleAutoBreak
import menu.ghost.ghostmenu.features.module.modules.player.ModuleAutoFish
import menu.ghost.ghostmenu.features.module.modules.player.ModuleAutoRespawn
import menu.ghost.ghostmenu.features.module.modules.player.ModuleAutoWalk
import menu.ghost.ghostmenu.features.module.modules.player.ModuleAutoWindCharge
import menu.ghost.ghostmenu.features.module.modules.player.ModuleBlink
import menu.ghost.ghostmenu.features.module.modules.player.ModuleChestCleaner
import menu.ghost.ghostmenu.features.module.modules.player.ModuleEagle
import menu.ghost.ghostmenu.features.module.modules.player.ModuleFastExp
import menu.ghost.ghostmenu.features.module.modules.player.ModuleFastUse
import menu.ghost.ghostmenu.features.module.modules.player.ModuleNoBlockInteract
import menu.ghost.ghostmenu.features.module.modules.player.ModuleNoEntityInteract
import menu.ghost.ghostmenu.features.module.modules.player.ModuleNoRotateSet
import menu.ghost.ghostmenu.features.module.modules.player.ModuleNoSlotSet
import menu.ghost.ghostmenu.features.module.modules.player.ModulePotionSpoof
import menu.ghost.ghostmenu.features.module.modules.player.ModuleReach
import menu.ghost.ghostmenu.features.module.modules.player.ModuleReplenish
import menu.ghost.ghostmenu.features.module.modules.player.ModuleSmartEat
import menu.ghost.ghostmenu.features.module.modules.player.antivoid.ModuleAntiVoid
import menu.ghost.ghostmenu.features.module.modules.player.autobuff.ModuleAutoBuff
import menu.ghost.ghostmenu.features.module.modules.player.autoqueue.ModuleAutoQueue
import menu.ghost.ghostmenu.features.module.modules.player.autoshop.ModuleAutoShop
import menu.ghost.ghostmenu.features.module.modules.player.cheststealer.ModuleChestStealer
import menu.ghost.ghostmenu.features.module.modules.player.invcleaner.ModuleInventoryCleaner
import menu.ghost.ghostmenu.features.module.modules.player.nofall.ModuleNoFall
import menu.ghost.ghostmenu.features.module.modules.player.offhand.ModuleOffhand
import menu.ghost.ghostmenu.features.module.modules.render.ModuleAnimations
import menu.ghost.ghostmenu.features.module.modules.render.ModuleAntiBlind
import menu.ghost.ghostmenu.features.module.modules.render.ModuleAspect
import menu.ghost.ghostmenu.features.module.modules.render.ModuleAutoF5
import menu.ghost.ghostmenu.features.module.modules.render.ModuleBedPlates
import menu.ghost.ghostmenu.features.module.modules.render.ModuleBetterInventory
import menu.ghost.ghostmenu.features.module.modules.render.ModuleBlockESP
import menu.ghost.ghostmenu.features.module.modules.render.ModuleBlockOutline
import menu.ghost.ghostmenu.features.module.modules.render.ModuleBreadcrumbs
import menu.ghost.ghostmenu.features.module.modules.render.ModuleChams
import menu.ghost.ghostmenu.features.module.modules.render.ModuleClickGui
import menu.ghost.ghostmenu.features.module.modules.render.ModuleCombineMobs
import menu.ghost.ghostmenu.features.module.modules.render.ModuleCrystalView
import menu.ghost.ghostmenu.features.module.modules.render.ModuleCustomAmbience
import menu.ghost.ghostmenu.features.module.modules.render.ModuleDamageParticles
import menu.ghost.ghostmenu.features.module.modules.render.ModuleDebug
import menu.ghost.ghostmenu.features.module.modules.render.ModuleFreeCam
import menu.ghost.ghostmenu.features.module.modules.render.ModuleFreeLook
import menu.ghost.ghostmenu.features.module.modules.render.ModuleFullBright
import menu.ghost.ghostmenu.features.module.modules.render.ModuleHoleESP
import menu.ghost.ghostmenu.features.module.modules.render.ModuleHud
import menu.ghost.ghostmenu.features.module.modules.render.ModuleItemChams
import menu.ghost.ghostmenu.features.module.modules.render.ModuleItemESP
import menu.ghost.ghostmenu.features.module.modules.render.ModuleItemTags
import menu.ghost.ghostmenu.features.module.modules.render.ModuleJumpEffect
import menu.ghost.ghostmenu.features.module.modules.render.ModuleLogoffSpot
import menu.ghost.ghostmenu.features.module.modules.render.ModuleMobOwners
import menu.ghost.ghostmenu.features.module.modules.render.ModuleNewChunks
import menu.ghost.ghostmenu.features.module.modules.render.ModuleNoBob
import menu.ghost.ghostmenu.features.module.modules.render.ModuleNoFov
import menu.ghost.ghostmenu.features.module.modules.render.ModuleNoHurtCam
import menu.ghost.ghostmenu.features.module.modules.render.ModuleNoSwing
import menu.ghost.ghostmenu.features.module.modules.render.ModuleParticles
import menu.ghost.ghostmenu.features.module.modules.render.ModuleProphuntESP
import menu.ghost.ghostmenu.features.module.modules.render.ModuleProtectionZones
import menu.ghost.ghostmenu.features.module.modules.render.ModuleQuickPerspectiveSwap
import menu.ghost.ghostmenu.features.module.modules.render.ModuleRadar
import menu.ghost.ghostmenu.features.module.modules.render.ModuleRotations
import menu.ghost.ghostmenu.features.module.modules.render.ModuleSilentHotbar
import menu.ghost.ghostmenu.features.module.modules.render.ModuleSkinChanger
import menu.ghost.ghostmenu.features.module.modules.render.ModuleSmoothCamera
import menu.ghost.ghostmenu.features.module.modules.render.ModuleStorageESP
import menu.ghost.ghostmenu.features.module.modules.render.ModuleTNTTimer
import menu.ghost.ghostmenu.features.module.modules.render.ModuleTracers
import menu.ghost.ghostmenu.features.module.modules.render.ModuleTrueSight
import menu.ghost.ghostmenu.features.module.modules.render.ModuleVoidESP
import menu.ghost.ghostmenu.features.module.modules.render.ModuleXRay
import menu.ghost.ghostmenu.features.module.modules.render.ModuleZoom
import menu.ghost.ghostmenu.features.module.modules.render.cameraclip.ModuleCameraClip
import menu.ghost.ghostmenu.features.module.modules.render.crosshair.ModuleCrosshair
import menu.ghost.ghostmenu.features.module.modules.render.esp.ModuleESP
import menu.ghost.ghostmenu.features.module.modules.render.hats.ModuleHats
import menu.ghost.ghostmenu.features.module.modules.render.hitfx.ModuleHitFX
import menu.ghost.ghostmenu.features.module.modules.render.murdermystery.ModuleMurderMystery
import menu.ghost.ghostmenu.features.module.modules.render.nametags.ModuleNametags
import menu.ghost.ghostmenu.features.module.modules.render.trajectories.ModuleTrajectories
import menu.ghost.ghostmenu.features.module.modules.world.ModuleAirPlace
import menu.ghost.ghostmenu.features.module.modules.world.ModuleAutoDisable
import menu.ghost.ghostmenu.features.module.modules.world.ModuleAutoTool
import menu.ghost.ghostmenu.features.module.modules.world.ModuleBedDefender
import menu.ghost.ghostmenu.features.module.modules.world.ModuleBlockIn
import menu.ghost.ghostmenu.features.module.modules.world.ModuleBlockTrap
import menu.ghost.ghostmenu.features.module.modules.world.ModuleExtinguish
import menu.ghost.ghostmenu.features.module.modules.world.ModuleFastBreak
import menu.ghost.ghostmenu.features.module.modules.world.ModuleFastPlace
import menu.ghost.ghostmenu.features.module.modules.world.ModuleHoleFiller
import menu.ghost.ghostmenu.features.module.modules.world.ModuleLiquidPlace
import menu.ghost.ghostmenu.features.module.modules.world.ModuleNoInterpolation
import menu.ghost.ghostmenu.features.module.modules.world.ModuleNoSlowBreak
import menu.ghost.ghostmenu.features.module.modules.world.ModuleProjectilePuncher
import menu.ghost.ghostmenu.features.module.modules.world.ModuleStrongholdFinder
import menu.ghost.ghostmenu.features.module.modules.world.ModuleSurround
import menu.ghost.ghostmenu.features.module.modules.world.ModuleTimer
import menu.ghost.ghostmenu.features.module.modules.world.autobuild.ModuleAutoBuild
import menu.ghost.ghostmenu.features.module.modules.world.autofarm.ModuleAutoFarm
import menu.ghost.ghostmenu.features.module.modules.world.fucker.ModuleFucker
import menu.ghost.ghostmenu.features.module.modules.world.nuker.ModuleNuker
import menu.ghost.ghostmenu.features.module.modules.world.packetmine.ModulePacketMine
import menu.ghost.ghostmenu.features.module.modules.world.scaffold.ModuleScaffold
import menu.ghost.ghostmenu.features.module.modules.world.traps.ModuleAutoTrap
import menu.ghost.ghostmenu.script.ScriptApiRequired
import menu.ghost.ghostmenu.utils.client.clientStartDurationMs
import menu.ghost.ghostmenu.utils.client.inGame
import menu.ghost.ghostmenu.utils.client.logger
import menu.ghost.ghostmenu.utils.client.mc
import menu.ghost.ghostmenu.utils.input.InputBind
import org.lwjgl.glfw.GLFW

private val modules = ObjectRBTreeSet<ClientModule>(VALUE_NAME_ORDER)

/**
 * A fairly simple module manager
 */
object ModuleManager : EventListener, Collection<ClientModule> by modules {

    val modulesConfig = ConfigSystem.root("modules", modules)

    private const val SMART_MOUSE_HOLD_THRESHOLD_MS = 200L

    private enum class SmartBindKeyboardState {
        PENDING_ENABLED, PENDING_DISABLED, HOLDING,
    }
    private class SmartBindMouseState(val pendingEnabled: Boolean, val pressTimestamp: Long)

    private val smartKeyboardStates = Reference2ObjectArrayMap<ClientModule, SmartBindKeyboardState>()
    private val smartMouseStates = Reference2ObjectArrayMap<ClientModule, SmartBindMouseState>()

    /**
     * Handles keystrokes for module binds.
     * This also runs in GUIs, so that if a GUI is opened while a key is pressed,
     * any modules that need to be disabled on key release will be properly disabled.
     */
    @Suppress("unused")
    private val keyboardKeyHandler = handler<KeyboardKeyEvent> { event ->
        when (event.action) {
            GLFW.GLFW_PRESS -> if (mc.screen == null) {
                // Usually nobody actually wants a module to activate when they press the Minecraft debug key combo.
                if (mc.options.keyDebugModifier.isDown) return@handler
                for (m in modules) {
                    if (!m.bind.matchesKeyPress(event)) {
                        continue
                    }

                    when (m.bind.action) {
                        InputBind.BindAction.TOGGLE -> m.enabled = !m.enabled
                        InputBind.BindAction.HOLD -> m.enabled = true
                        InputBind.BindAction.SMART -> {
                            smartKeyboardStates[m] = if (m.enabled) {
                                SmartBindKeyboardState.PENDING_ENABLED
                            } else {
                                SmartBindKeyboardState.PENDING_DISABLED
                            }
                            m.enabled = true
                        }
                    }
                }
            }

            GLFW.GLFW_REPEAT -> {
                for (m in modules) {
                    if (m.bind.action != InputBind.BindAction.SMART ||
                        !m.bind.matchesKey(event.keyCode, event.scanCode) ||
                        m !in smartKeyboardStates
                    ) {
                        continue
                    }

                    smartKeyboardStates[m] = SmartBindKeyboardState.HOLDING
                }
            }

            GLFW.GLFW_RELEASE -> {
                for (m in modules) {
                    if (!m.bind.matchesKeyRelease(event)) {
                        continue
                    }

                    when (m.bind.action) {
                        InputBind.BindAction.HOLD -> m.enabled = false

                        InputBind.BindAction.SMART -> {
                            val stateBeforePress = smartKeyboardStates.remove(m) ?: continue
                            m.enabled = stateBeforePress == SmartBindKeyboardState.PENDING_DISABLED
                        }

                        InputBind.BindAction.TOGGLE -> {}
                    }
                }
            }
        }
    }

    @Suppress("unused")
    private val mouseButtonHandler = handler<MouseButtonEvent> { event ->
        when (event.action) {
            GLFW.GLFW_PRESS -> if (mc.screen == null) {
                for (m in modules) {
                    if (!m.bind.matchesMousePress(event)) {
                        continue
                    }

                    when (m.bind.action) {
                        InputBind.BindAction.TOGGLE -> m.enabled = !m.enabled
                        InputBind.BindAction.HOLD -> m.enabled = true
                        InputBind.BindAction.SMART -> {
                            smartMouseStates[m] = SmartBindMouseState(m.enabled, clientStartDurationMs)
                            m.enabled = true
                        }
                    }
                }
            }

            GLFW.GLFW_RELEASE -> {
                for (m in modules) {
                    if (!m.bind.matchesMouseRelease(event)) {
                        continue
                    }

                    when (m.bind.action) {
                        InputBind.BindAction.HOLD -> m.enabled = false

                        InputBind.BindAction.SMART -> {
                            val state = smartMouseStates.remove(m) ?: continue

                            // Mouse button events do not emit GLFW_REPEAT, so SMART falls back to:
                            // - hold if the press was long enough
                            // - toggle otherwise
                            val shouldFallbackToHold =
                                clientStartDurationMs - state.pressTimestamp >= SMART_MOUSE_HOLD_THRESHOLD_MS

                            if (shouldFallbackToHold) {
                                m.enabled = false
                            } else {
                                m.enabled = !state.pendingEnabled
                            }
                        }

                        InputBind.BindAction.TOGGLE -> {}
                    }
                }
            }
        }
    }

    /**
     * Handles world change and enables modules that are not enabled yet
     */
    @Suppress("unused")
    private val handleWorldChange = sequenceHandler<WorldChangeEvent> { event ->
        // Delayed start handling
        if (event.world != null) {
            tickUntil { inGame }
            AutoConfig.withLoading {
                for (module in modules) {
                    if (!module.enabled || module.calledSinceStartup) continue

                    try {
                        module.calledSinceStartup = true
                        // inGame is false here, so use onToggle0
                        module.onToggled(true)
                    } catch (e: Exception) {
                        logger.error("Failed to enable module ${module.name}", e)
                    }
                }
            }
        }

        // Store modules configuration after world change, happens on disconnect as well
        ConfigSystem.store(modulesConfig)
    }

    /**
     * Handles disconnect and if [ClientModule.disableOnQuit] is true disables module
     */
    @Suppress("unused")
    private val handleDisconnect = handler<DisconnectEvent> {
        for (module in modules) {
            if (module.disableOnQuit) {
                try {
                    module.enabled = false
                } catch (e: Exception) {
                    logger.error("Failed to disable module ${module.name}", e)
                }
            }
        }
    }

    /**
     * Register inbuilt client modules
     */
    @Suppress("LongMethod")
    fun registerInbuilt() {
        val builtin = arrayOf(
            // Combat
            ModuleAimbot,
            ModuleAutoArmor,
            ModuleAutoBow,
            ModuleAutoClicker,
            AutoMobHeal,
            ModuleAutoLeave,
            ModuleAutoBuff,
            ModuleAutoRod,
            ModuleAutoWeapon,
            ModuleFakeLag,
            ModuleCriticals,
            ModuleHitbox,
            ModuleKillAura,
            ModuleTpAura,
            ModuleSuperKnockback,
            ModuleTimerRange,
            ModuleTickBase,
            ModuleVelocity,
            ModuleBacktrack,
            ModuleSwordBlock,
            ModuleAutoShoot,
            ModuleKeepSprint,
            ModuleMaceKill,
            ModuleNoMissCooldown,

            // Exploit
            ModuleAbortBreaking,
            ModuleAntiReducedDebugInfo,
            ModuleAntiHunger,
            ModuleClip,
            ModuleExtendedFirework,
            ModuleResetVL,
            ModuleDamage,
            ModuleDisabler,
            ModuleGhostHand,
            ModuleKick,
            ModuleMoreCarry,
            ModuleMultiActions,
            ModuleNewChunks,
            ModuleNameCollector,
            ModuleNoPitchLimit,
            ModulePingSpoof,
            ModulePlugins,
            ModulePortalMenu,
            ModuleSleepWalker,
            ModuleVehicleOneHit,
            ModuleServerCrasher,
            ModuleDupe,
            ModuleClickTp,
            ModuleTimeShift,
            ModuleTeleport,
            ModulePhase,
            ModuleYggdrasilSignatureFix,

            // Fun
            ModuleDankBobbing,
            ModuleDerp,
            ModuleNotebot,
            ModuleSkinDerp,
            ModuleHandDerp,
            ModuleTwerk,
            ModuleVomit,

            // Misc
            ModuleAutoConfig,
            ModuleGUICloser,
            ModuleBookBot,
            ModuleAntiBot,
            ModuleBetterTab,
            ModuleItemScroller,
            ModuleBetterChat,
            ModuleElytraTarget,
            ModuleMacros,
            ModuleMiddleClickAction,
            ModuleInventoryTracker,
            ModuleNameProtect,
            ModuleTextFieldProtect,
            ModuleNotifier,
            ModuleSpammer,
            ModuleAutoAccount,
            ModuleTeams,
            ModuleElytraSwap,
            ModuleAutoChatGame,
            ModuleReportHelper,
            ModuleTargetLock,
            ModuleAutoPearl,
            ModuleAntiStaff,
            ModuleFlagCheck,
            ModulePacketLogger,
            ModuleDebugRecorder,
            ModuleAntiCheatDetect,
            ModuleEasyPearl,

            // Movement
            ModuleAirJump,
            ModuleAntiBounce,
            ModuleAntiLevitation,
            ModuleAutoDodge,
            ModuleAvoidHazards,
            ModuleBlockBounce,
            ModuleBlockWalk,
            ModuleElytraRecast,
            ModuleElytraFly,
            ModuleFly,
            ModuleFreeze,
            ModuleHighJump,
            ModuleInventoryMove,
            ModuleLiquidWalk,
            ModuleLongJump,
            ModuleNoClip,
            ModuleNoJumpDelay,
            ModuleNoPose,
            ModuleNoPush,
            ModuleNoSlow,
            ModuleNoWeb,
            ModuleParkour,
            ModuleEntityControl,
            ModuleSafeWalk,
            ModuleSneak,
            ModuleSpeed,
            ModuleSprint,
            ModuleStep,
            ModuleReverseStep,
            ModuleStrafe,
            ModuleTerrainSpeed,
            ModuleVehicleBoost,
            ModuleVehicleControl,
            ModuleSpider,
            ModuleTargetStrafe,
            ModuleAnchor,

            // Player
            ModuleAntiVoid,
            ModuleAntiAFK,
            ModuleAntiExploit,
            ModuleAutoBreak,
            ModuleAutoFish,
            ModuleAutoRespawn,
            ModuleAutoWindCharge,
            ModuleOffhand,
            ModuleAutoShop,
            ModuleAutoWalk,
            ModuleBlink,
            ModuleChestCleaner,
            ModuleChestStealer,
            ModuleEagle,
            ModuleFastExp,
            ModuleFastUse,
            ModuleInventoryCleaner,
            ModuleNoBlockInteract,
            ModuleNoEntityInteract,
            ModuleNoFall,
            ModuleNoRotateSet,
            ModuleNoSlotSet,
            ModuleReach,
            ModuleAutoQueue,
            ModuleSmartEat,
            ModuleReplenish,
            ModulePotionSpoof,

            // Render
            ModuleAnimations,
            ModuleAntiBlind,
            ModuleBetterInventory,
            ModuleBlockESP,
            ModuleBlockOutline,
            ModuleBreadcrumbs,
            ModuleCameraClip,
            ModuleClickGui,
            ModuleDamageParticles,
            ModuleParticles,
            ModuleESP,
            ModuleLogoffSpot,
            ModuleFreeCam,
            ModuleSmoothCamera,
            ModuleFreeLook,
            ModuleFullBright,
            ModuleHoleESP,
            ModuleHud,
            ModuleHats,
            ModuleItemESP,
            ModuleItemTags,
            ModuleJumpEffect,
            ModuleMobOwners,
            ModuleMurderMystery,
            ModuleHitFX,
            ModuleNametags,
            ModuleCombineMobs,
            ModuleAspect,
            ModuleAutoF5,
            ModuleChams,
            ModuleBedPlates,
            ModuleNoBob,
            ModuleNoFov,
            ModuleNoHurtCam,
            ModuleNoSwing,
            ModuleCustomAmbience,
            ModuleProphuntESP,
            ModuleQuickPerspectiveSwap,
            ModuleRadar,
            ModuleRotations,
            ModuleSilentHotbar,
            ModuleStorageESP,
            ModuleTNTTimer,
            ModuleTracers,
            ModuleTrajectories,
            ModuleTrueSight,
            ModuleVoidESP,
            ModuleXRay,
            ModuleDebug,
            ModuleZoom,
            ModuleItemChams,
            ModuleCrystalView,
            ModuleSkinChanger,
            ModuleProtectionZones,
            ModuleCrosshair,

            // World
            ModuleAirPlace,
            ModuleAutoBuild,
            ModuleAutoDisable,
            ModuleAutoFarm,
            ModuleAutoTool,
            ModuleCrystalAura,
            ModuleFastBreak,
            ModuleFastPlace,
            ModuleFucker,
            ModuleAutoTrap,
            ModuleBlockTrap,
            ModuleNoSlowBreak,
            ModuleLiquidPlace,
            ModuleProjectilePuncher,
            ModuleScaffold,
            ModuleTimer,
            ModuleNuker,
            ModuleExtinguish,
            ModuleBedDefender,
            ModuleBlockIn,
            ModuleSurround,
            ModulePacketMine,
            ModuleHoleFiller,
            ModuleStrongholdFinder,
            ModuleNoInterpolation,
        )

        builtin.forEach { module ->
            addModule(module)
            module.walkKeyPath()
            module.verifyFallbackDescription()
        }
    }

    fun addModule(module: ClientModule) {
        if (!modules.add(module)) {
            error("Module '${module.name}' is already registered.")
        }
        module.walkInit()
        module.onRegistration()
    }

    fun removeModule(module: ClientModule) {
        if (!modules.remove(module)) {
            error("Module '${module.name}' is not registered.")
        }
        if (module.enabled) {
            module.enabled = false
        }
        module.unregister()
    }

    fun clear() {
        modules.clear()
    }

    /**
     * This is being used by UltralightJS for the implementation of the ClickGUI. DO NOT REMOVE!
     */
    @JvmName("getCategories")
    @ScriptApiRequired
    fun getCategories() = ModuleCategories.entries.mapToArray { it.tag }

    @JvmName("getModules")
    @ScriptApiRequired
    fun getModules(): Collection<ClientModule> = modules

    @JvmName("getModuleByName")
    @ScriptApiRequired
    fun getModuleByName(module: String) = find { it.name.equals(module, true) }

    operator fun get(moduleName: String) = modules.find { it.name.equals(moduleName, true) }

}
