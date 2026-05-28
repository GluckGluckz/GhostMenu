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
package menu.ghost.ghostmenu.integration.interop.protocol.event

import com.google.gson.stream.JsonWriter
import it.unimi.dsi.fastutil.objects.Reference2ObjectOpenHashMap
import menu.ghost.ghostmenu.event.ALL_EVENT_CLASSES
import menu.ghost.ghostmenu.event.Event
import menu.ghost.ghostmenu.event.EventHook
import menu.ghost.ghostmenu.event.EventListener
import menu.ghost.ghostmenu.event.EventManager
import menu.ghost.ghostmenu.event.eventName
import menu.ghost.ghostmenu.event.newEventHook
import menu.ghost.ghostmenu.integration.interop.ClientInteropServer.httpServer
import menu.ghost.ghostmenu.utils.client.logger
import net.minecraft.util.Util
import org.apache.commons.io.output.StringBuilderWriter
import java.util.Collections

internal object SocketEventListener : EventListener {

    private val events = ALL_EVENT_CLASSES
        .filter { WebSocketEvent::class.java.isAssignableFrom(it) }
        .associateBy { it.eventName }

    /**
     * Contains all events that are registered in the current context
     */
    private val registeredEvents = Reference2ObjectOpenHashMap<Class<out Event>, EventHook<in Event>>()

    private val writeBuffer = ThreadLocal.withInitial { StringBuilderWriter(DEFAULT_BUFFER_SIZE) }

    // Tracks event classes that have already logged a serialization failure so we
    // don't spam ERROR for every single event invocation (e.g. PlayerSprite codec gap).
    private val suppressedSerializationErrors = Collections.newSetFromMap(
        java.util.concurrent.ConcurrentHashMap<Class<*>, Boolean>()
    )

    fun registerAll() {
        events.keys.forEach { register(it) }
    }

    fun register(name: String) {
        val eventClass = events[name] ?:
            throw IllegalArgumentException("Unknown event: $name")

        if (registeredEvents.containsKey(eventClass)) {
            error("Event $name is already registered")
        }

        val eventHook = newEventHook(
            priority = Short.MIN_VALUE, // Make sure to read final state
            handler = ::writeToSockets,
        )

        registeredEvents[eventClass] = eventHook
        EventManager.registerEventHook(eventClass, eventHook)
    }

    fun unregister(name: String) {
        val eventClass = events[name] ?:
            throw IllegalArgumentException("Unknown event: $name")
        val eventHook = registeredEvents[eventClass] ?:
            throw IllegalArgumentException("No EventHook for event: $eventClass")

        EventManager.unregisterEventHook(eventClass, eventHook)
    }

    private fun writeToSockets(event: Event) {
        if ((event as WebSocketEvent).serializeAsync) {
            Util.backgroundExecutor().execute { serializeAndBroadcast(event) }
        } else {
            serializeAndBroadcast(event)
        }
    }

    private fun serializeAndBroadcast(event: Event) {
        val json = try {
            val writer = writeBuffer.get()
            JsonWriter(writer).use { writer ->
                writer.beginObject()
                writer.name("name").value(event.javaClass.eventName)
                writer.name("event")
                (event as WebSocketEvent).serializer.toJson(event, event.javaClass, writer)
                writer.endObject()
            }
            writer.toString().also { writer.builder.clear() }
        } catch (e: Exception) {
            if (suppressedSerializationErrors.add(event.javaClass)) {
                logger.error("Failed to serialize event ${event.javaClass.eventName} (further errors suppressed)", e)
            }
            return
        }

        httpServer.webSocketController!!.broadcast(json) { _, t ->
            logger.error("WebSocket event broadcast failed, event: ${event.javaClass.eventName}", t)
        }
    }

}
