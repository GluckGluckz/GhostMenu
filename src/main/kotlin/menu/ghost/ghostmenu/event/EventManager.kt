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
package menu.ghost.ghostmenu.event

import it.unimi.dsi.fastutil.objects.Reference2ObjectOpenHashMap
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import menu.ghost.ghostmenu.event.events.AccountManagerAdditionResultEvent
import menu.ghost.ghostmenu.event.events.AccountManagerLoginResultEvent
import menu.ghost.ghostmenu.event.events.AccountManagerMessageEvent
import menu.ghost.ghostmenu.event.events.AccountManagerRemovalResultEvent
import menu.ghost.ghostmenu.event.events.AllowAutoJumpEvent
import menu.ghost.ghostmenu.event.events.AttackEntityEvent
import menu.ghost.ghostmenu.event.events.BedStateChangeEvent
import menu.ghost.ghostmenu.event.events.BlinkPacketEvent
import menu.ghost.ghostmenu.event.events.BlockAttackEvent
import menu.ghost.ghostmenu.event.events.BlockBreakingProgressEvent
import menu.ghost.ghostmenu.event.events.BlockChangeEvent
import menu.ghost.ghostmenu.event.events.BlockCountChangeEvent
import menu.ghost.ghostmenu.event.events.BlockShapeEvent
import menu.ghost.ghostmenu.event.events.BlockSlipperinessMultiplierEvent
import menu.ghost.ghostmenu.event.events.BlockVelocityMultiplierEvent
import menu.ghost.ghostmenu.event.events.BrowserReadyEvent
import menu.ghost.ghostmenu.event.events.BrowserUrlChangeEvent
import menu.ghost.ghostmenu.event.events.CancelBlockBreakingEvent
import menu.ghost.ghostmenu.event.events.ChatReceiveEvent
import menu.ghost.ghostmenu.event.events.ChatSendEvent
import menu.ghost.ghostmenu.event.events.ChunkDeltaUpdateEvent
import menu.ghost.ghostmenu.event.events.ChunkLoadEvent
import menu.ghost.ghostmenu.event.events.ChunkUnloadEvent
import menu.ghost.ghostmenu.event.events.ClickGuiScaleChangeEvent
import menu.ghost.ghostmenu.event.events.ClickGuiValueChangeEvent
import menu.ghost.ghostmenu.event.events.ClientChatErrorEvent
import menu.ghost.ghostmenu.event.events.ClientChatJwtTokenEvent
import menu.ghost.ghostmenu.event.events.ClientChatMessageEvent
import menu.ghost.ghostmenu.event.events.ClientChatStateChange
import menu.ghost.ghostmenu.event.events.ClientLanguageChangedEvent
import menu.ghost.ghostmenu.event.events.ClientPlayerDataEvent
import menu.ghost.ghostmenu.event.events.ClientPlayerEffectEvent
import menu.ghost.ghostmenu.event.events.ClientPlayerInventoryEvent
import menu.ghost.ghostmenu.event.events.ClientShutdownEvent
import menu.ghost.ghostmenu.event.events.ClientStartEvent
import menu.ghost.ghostmenu.event.events.ComponentsUpdateEvent
import menu.ghost.ghostmenu.event.events.DeathEvent
import menu.ghost.ghostmenu.event.events.DisconnectEvent
import menu.ghost.ghostmenu.event.events.DrawOutlinesEvent
import menu.ghost.ghostmenu.event.events.EntityEquipmentChangeEvent
import menu.ghost.ghostmenu.event.events.EntityHealthUpdateEvent
import menu.ghost.ghostmenu.event.events.EntityMarginEvent
import menu.ghost.ghostmenu.event.events.FluidPushEvent
import menu.ghost.ghostmenu.event.events.FpsChangeEvent
import menu.ghost.ghostmenu.event.events.FpsLimitEvent
import menu.ghost.ghostmenu.event.events.FramebufferResizeEvent
import menu.ghost.ghostmenu.event.events.GameModeChangeEvent
import menu.ghost.ghostmenu.event.events.GameRenderEvent
import menu.ghost.ghostmenu.event.events.GameRenderTaskQueueEvent
import menu.ghost.ghostmenu.event.events.GameTickEvent
import menu.ghost.ghostmenu.event.events.HealthUpdateEvent
import menu.ghost.ghostmenu.event.events.InputHandleEvent
import menu.ghost.ghostmenu.event.events.ItemLoreQueryEvent
import menu.ghost.ghostmenu.event.events.KeyEvent
import menu.ghost.ghostmenu.event.events.KeybindChangeEvent
import menu.ghost.ghostmenu.event.events.KeybindIsPressedEvent
import menu.ghost.ghostmenu.event.events.KeyboardCharEvent
import menu.ghost.ghostmenu.event.events.KeyboardKeyEvent
import menu.ghost.ghostmenu.event.events.ModuleActivationEvent
import menu.ghost.ghostmenu.event.events.ModuleToggleEvent
import menu.ghost.ghostmenu.event.events.MouseButtonEvent
import menu.ghost.ghostmenu.event.events.MouseCursorEvent
import menu.ghost.ghostmenu.event.events.MouseRotationEvent
import menu.ghost.ghostmenu.event.events.MouseScrollEvent
import menu.ghost.ghostmenu.event.events.MouseScrollInHotbarEvent
import menu.ghost.ghostmenu.event.events.MovementInputEvent
import menu.ghost.ghostmenu.event.events.NotificationEvent
import menu.ghost.ghostmenu.event.events.OverlayMessageEvent
import menu.ghost.ghostmenu.event.events.OverlayRenderEvent
import menu.ghost.ghostmenu.event.events.PacketEvent
import menu.ghost.ghostmenu.event.events.PerspectiveEvent
import menu.ghost.ghostmenu.event.events.PipelineEvent
import menu.ghost.ghostmenu.event.events.PlayerAfterJumpEvent
import menu.ghost.ghostmenu.event.events.PlayerFluidCollisionCheckEvent
import menu.ghost.ghostmenu.event.events.PlayerInteractItemEvent
import menu.ghost.ghostmenu.event.events.PlayerInteractedItemEvent
import menu.ghost.ghostmenu.event.events.PlayerJumpEvent
import menu.ghost.ghostmenu.event.events.PlayerMoveEvent
import menu.ghost.ghostmenu.event.events.PlayerMovementTickEvent
import menu.ghost.ghostmenu.event.events.PlayerNetworkMovementTickEvent
import menu.ghost.ghostmenu.event.events.PlayerPostTickEvent
import menu.ghost.ghostmenu.event.events.PlayerPushOutEvent
import menu.ghost.ghostmenu.event.events.PlayerSafeWalkEvent
import menu.ghost.ghostmenu.event.events.PlayerSneakMultiplier
import menu.ghost.ghostmenu.event.events.PlayerStepEvent
import menu.ghost.ghostmenu.event.events.PlayerStepSuccessEvent
import menu.ghost.ghostmenu.event.events.PlayerStrideEvent
import menu.ghost.ghostmenu.event.events.PlayerTickEvent
import menu.ghost.ghostmenu.event.events.PlayerUseMultiplier
import menu.ghost.ghostmenu.event.events.PlayerVelocityStrafe
import menu.ghost.ghostmenu.event.events.ProxyCheckResultEvent
import menu.ghost.ghostmenu.event.events.RefreshArrayListEvent
import menu.ghost.ghostmenu.event.events.ResourceReloadEvent
import menu.ghost.ghostmenu.event.events.RotationUpdateEvent
import menu.ghost.ghostmenu.event.events.ScaleFactorChangeEvent
import menu.ghost.ghostmenu.event.events.ScheduleInventoryActionEvent
import menu.ghost.ghostmenu.event.events.ScreenEvent
import menu.ghost.ghostmenu.event.events.ScreenRenderEvent
import menu.ghost.ghostmenu.event.events.SelectHotbarSlotSilentlyEvent
import menu.ghost.ghostmenu.event.events.ServerConnectEvent
import menu.ghost.ghostmenu.event.events.ServerPingedEvent
import menu.ghost.ghostmenu.event.events.SessionEvent
import menu.ghost.ghostmenu.event.events.SpaceSeperatedNamesChangeEvent
import menu.ghost.ghostmenu.event.events.SprintEvent
import menu.ghost.ghostmenu.event.events.TagEntityEvent
import menu.ghost.ghostmenu.event.events.TargetChangeEvent
import menu.ghost.ghostmenu.event.events.ThemeColorChangeEvent
import menu.ghost.ghostmenu.event.events.TickPacketProcessEvent
import menu.ghost.ghostmenu.event.events.TitleEvent
import menu.ghost.ghostmenu.event.events.UseCooldownEvent
import menu.ghost.ghostmenu.event.events.UserLoggedInEvent
import menu.ghost.ghostmenu.event.events.UserLoggedOutEvent
import menu.ghost.ghostmenu.event.events.ValueChangedEvent
import menu.ghost.ghostmenu.event.events.VirtualScreenEvent
import menu.ghost.ghostmenu.event.events.WindowResizeEvent
import menu.ghost.ghostmenu.event.events.WorldChangeEvent
import menu.ghost.ghostmenu.event.events.WorldEntityRemoveEvent
import menu.ghost.ghostmenu.event.events.WorldRenderEvent
import menu.ghost.ghostmenu.features.misc.HideAppearance.isDestructed
import menu.ghost.ghostmenu.utils.client.error.ErrorHandler
import menu.ghost.ghostmenu.utils.client.logger
import net.minecraft.ReportedException

/**
 * Contains all classes of events. Used to create lookup tables ahead of time
 */
@JvmField
internal val ALL_EVENT_CLASSES: Array<Class<out Event>> = arrayOf(
    GameTickEvent::class.java,
    GameRenderTaskQueueEvent::class.java,
    TickPacketProcessEvent::class.java,
    BlockChangeEvent::class.java,
    ChunkLoadEvent::class.java,
    ChunkDeltaUpdateEvent::class.java,
    ChunkUnloadEvent::class.java,
    DisconnectEvent::class.java,
    GameRenderEvent::class.java,
    WorldRenderEvent::class.java,
    OverlayRenderEvent::class.java,
    ScreenRenderEvent::class.java,
    WindowResizeEvent::class.java,
    FramebufferResizeEvent::class.java,
    MouseButtonEvent::class.java,
    MouseScrollEvent::class.java,
    MouseCursorEvent::class.java,
    KeyboardKeyEvent::class.java,
    KeyboardCharEvent::class.java,
    InputHandleEvent::class.java,
    MovementInputEvent::class.java,
    SprintEvent::class.java,
    KeyEvent::class.java,
    MouseRotationEvent::class.java,
    KeybindChangeEvent::class.java,
    KeybindIsPressedEvent::class.java,
    AttackEntityEvent::class.java,
    SessionEvent::class.java,
    ScreenEvent::class.java,
    ChatSendEvent::class.java,
    ChatReceiveEvent::class.java,
    UseCooldownEvent::class.java,
    BlockShapeEvent::class.java,
    BlockBreakingProgressEvent::class.java,
    BlockVelocityMultiplierEvent::class.java,
    BlockSlipperinessMultiplierEvent::class.java,
    EntityMarginEvent::class.java,
    EntityHealthUpdateEvent::class.java,
    HealthUpdateEvent::class.java,
    DeathEvent::class.java,
    PlayerTickEvent::class.java,
    PlayerPostTickEvent::class.java,
    PlayerMovementTickEvent::class.java,
    PlayerNetworkMovementTickEvent::class.java,
    PlayerPushOutEvent::class.java,
    PlayerMoveEvent::class.java,
    PlayerJumpEvent::class.java,
    PlayerAfterJumpEvent::class.java,
    PlayerUseMultiplier::class.java,
    PlayerInteractItemEvent::class.java,
    PlayerInteractedItemEvent::class.java,
    ClientPlayerInventoryEvent::class.java,
    PlayerVelocityStrafe::class.java,
    PlayerStrideEvent::class.java,
    PlayerSafeWalkEvent::class.java,
    CancelBlockBreakingEvent::class.java,
    PlayerStepEvent::class.java,
    PlayerStepSuccessEvent::class.java,
    FluidPushEvent::class.java,
    PipelineEvent::class.java,
    PacketEvent::class.java,
    ClientStartEvent::class.java,
    ClientShutdownEvent::class.java,
    ClientLanguageChangedEvent::class.java,
    ValueChangedEvent::class.java,
    ModuleActivationEvent::class.java,
    ModuleToggleEvent::class.java,
    NotificationEvent::class.java,
    ClientChatStateChange::class.java,
    ClientChatMessageEvent::class.java,
    ClientChatErrorEvent::class.java,
    ClientChatJwtTokenEvent::class.java,
    WorldChangeEvent::class.java,
    AccountManagerMessageEvent::class.java,
    AccountManagerAdditionResultEvent::class.java,
    AccountManagerRemovalResultEvent::class.java,
    AccountManagerLoginResultEvent::class.java,
    VirtualScreenEvent::class.java,
    FpsChangeEvent::class.java,
    FpsLimitEvent::class.java,
    ClientPlayerDataEvent::class.java,
    ClientPlayerEffectEvent::class.java,
    RotationUpdateEvent::class.java,
    RefreshArrayListEvent::class.java,
    BrowserReadyEvent::class.java,
    ServerConnectEvent::class.java,
    ServerPingedEvent::class.java,
    TargetChangeEvent::class.java,
    BlockCountChangeEvent::class.java,
    BedStateChangeEvent::class.java,
    GameModeChangeEvent::class.java,
    ComponentsUpdateEvent::class.java,
    ResourceReloadEvent::class.java,
    ProxyCheckResultEvent::class.java,
    ScaleFactorChangeEvent::class.java,
    DrawOutlinesEvent::class.java,
    OverlayMessageEvent::class.java,
    ScheduleInventoryActionEvent::class.java,
    SelectHotbarSlotSilentlyEvent::class.java,
    SpaceSeperatedNamesChangeEvent::class.java,
    ClickGuiScaleChangeEvent::class.java,
    ThemeColorChangeEvent::class.java,
    BrowserUrlChangeEvent::class.java,
    TagEntityEvent::class.java,
    MouseScrollInHotbarEvent::class.java,
    PlayerFluidCollisionCheckEvent::class.java,
    PlayerSneakMultiplier::class.java,
    PerspectiveEvent::class.java,
    ItemLoreQueryEvent::class.java,
    EntityEquipmentChangeEvent::class.java,
    ClickGuiValueChangeEvent::class.java,
    BlockAttackEvent::class.java,
    BlinkPacketEvent::class.java,
    AllowAutoJumpEvent::class.java,
    WorldEntityRemoveEvent::class.java,
    TitleEvent.Title::class.java,
    TitleEvent.Subtitle::class.java,
    TitleEvent.Fade::class.java,
    TitleEvent.Clear::class.java,
    UserLoggedInEvent::class.java,
    UserLoggedOutEvent::class.java,
)

inline fun <reified E : Event> eventFlow(): SharedFlow<E> =
    EventManager.eventFlow(E::class.java)

/**
 * A modern and fast event handler using lambda handlers
 */
object EventManager {

    private val registry: Map<Class<out Event>, EventHookRegistry<in Event>> =
        ALL_EVENT_CLASSES.associateWithTo(
            Reference2ObjectOpenHashMap(ALL_EVENT_CLASSES.size)
        ) { EventHookRegistry() }

    private val flows: Map<Class<out Event>, MutableSharedFlow<Event>> =
        ALL_EVENT_CLASSES.associateWithTo(
            Reference2ObjectOpenHashMap(ALL_EVENT_CLASSES.size)
        ) { MutableSharedFlow(replay = 0, extraBufferCapacity = 0) }

    /**
     * Used by handler methods
     */
    fun <T : Event> registerEventHook(eventClass: Class<out Event>, eventHook: EventHook<T>): EventHook<T> {
        val handlers = registry[eventClass]
            ?: error("The event '${eventClass.name}' is not registered in Events.kt::ALL_EVENT_CLASSES.")

        @Suppress("UNCHECKED_CAST")
        val hook = eventHook as EventHook<in Event>

        handlers.addIfAbsent(hook)

        return eventHook
    }

    /**
     * Unregisters a handler.
     */
    fun <T : Event> unregisterEventHook(eventClass: Class<out Event>, eventHook: EventHook<T>) {
        @Suppress("UNCHECKED_CAST")
        registry[eventClass]?.remove(eventHook as EventHook<in Event>)
    }

    fun unregisterEventHandler(eventListener: EventListener) {
        registry.values.forEach {
            it.remove(eventListener)
        }
    }

    fun unregisterAll() {
        registry.values.forEach {
            it.clear()
        }
    }

    /**
     * Call event to listeners
     *
     * @param event to call
     */
    fun <T : Event> callEvent(event: T): T {
        if (isDestructed) {
            return event
        }

        val eventType = event.javaClass
        val target = registry[eventType] ?: return event

        event.isCompleted = false
        for (eventHook in target.snapshot) {
            @Suppress("UNCHECKED_CAST")
            eventHook as EventHook<T>
            if (!eventHook.handlerClass.running) {
                continue
            }

            try {
                eventHook.handler.accept(event)
            } catch (e: ReportedException) {
                ErrorHandler.fatal(
                    error = e,
                    needToReport = true,
                    additionalMessage = "Event (${eventType.simpleName}) handler of ${eventHook.handlerClass}"
                )
            } catch (e: Throwable) {
                logger.error(
                    "Exception while executing event handler of {}, event={}",
                    eventHook.handlerClass.javaClass.simpleName,
                    event,
                    e,
                )
            }
        }
        event.isCompleted = true

        @Suppress("UNCHECKED_CAST")
        (flows[event.javaClass] as MutableSharedFlow<T>).tryEmit(event)

        return event
    }

    /**
     * Gets a [SharedFlow] for the given event class.
     * The flow receives the event instances after all [EventHook]s are executed.
     * So the [Event.isCompleted] will be true when the event is emitted.
     */
    fun <T : Event> eventFlow(eventClass: Class<T>): SharedFlow<T> {
        @Suppress("UNCHECKED_CAST")
        return flows[eventClass] as SharedFlow<T>
    }
}
