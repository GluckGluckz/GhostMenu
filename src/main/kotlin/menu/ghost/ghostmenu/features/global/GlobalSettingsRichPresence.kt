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
package menu.ghost.ghostmenu.features.global

import com.jagrosh.discordipc.IPCClient
import com.jagrosh.discordipc.entities.ActivityType
import com.jagrosh.discordipc.entities.RichPresence
import com.jagrosh.discordipc.entities.StatusDisplayType
import com.jagrosh.discordipc.entities.pipe.PipeStatus
import com.jagrosh.discordipc.exceptions.NoDiscordClientException
import kotlinx.coroutines.Dispatchers
import menu.ghost.ghostmenu.GhostMenu
import menu.ghost.ghostmenu.GhostMenu.clientBranch
import menu.ghost.ghostmenu.GhostMenu.clientCommit
import menu.ghost.ghostmenu.GhostMenu.clientVersion
import menu.ghost.ghostmenu.config.gson.util.jsonArrayOf
import menu.ghost.ghostmenu.config.gson.util.jsonObject
import menu.ghost.ghostmenu.config.types.group.ToggleableValueGroup
import menu.ghost.ghostmenu.config.types.list.Tagged
import menu.ghost.ghostmenu.event.events.ClientShutdownEvent
import menu.ghost.ghostmenu.event.events.NotificationEvent
import menu.ghost.ghostmenu.event.handler
import menu.ghost.ghostmenu.event.tickHandler
import menu.ghost.ghostmenu.event.waitTicks
import menu.ghost.ghostmenu.features.module.ModuleManager
import menu.ghost.ghostmenu.utils.text.hideSensitiveAddress
import menu.ghost.ghostmenu.utils.client.logger
import menu.ghost.ghostmenu.utils.client.notification
import menu.ghost.ghostmenu.utils.client.protocolVersion
import net.minecraft.SharedConstants

/**
 * Discord Rich Presence
 *
 * todo: use ordered multi choose (https://github.com/GluckGluckz/GhostMenu/pull/7350), which allows
 *   custom ordering of parts.
 */
object GlobalSettingsRichPresence : ToggleableValueGroup(
    name = "RichPresence",
    enabled = true,
    aliases = listOf("DiscordPresence")
) {

    private const val IPC_APP_ID = 1509445771802447932L

    private val activityType by enumChoice("ActivityType", PresenceActivityType.COMPETING)
    private val statusDisplayType by enumChoice("StatusDisplayType", PresenceStatusDisplayType.NAME)

    private val separatorText by text("Separator", " - ")

    private val detailsParts by multiEnumChoice(
        "DetailsParts",
        RichPresencePart.CLIENT_NAME,
        RichPresencePart.CLIENT_VERSION
    )
    private val stateParts by multiEnumChoice(
        "StateParts",
        RichPresencePart.MODULES_SUMMARY,
        RichPresencePart.CLIENT_COMMIT,
    )

    private object LargeImageConfig : ToggleableValueGroup(
        parent = this,
        name = "LargeImage",
        enabled = true,
    ) {
        val asset by enumChoice("Asset", PresenceAsset.LOGO)
        val parts by multiEnumChoice(
            "Parts",
            RichPresencePart.PROTOCOL_VERSION,
        )
    }

    private object SmallImageConfig : ToggleableValueGroup(
        parent = this,
        name = "SmallImage",
        enabled = false,
    ) {
        val asset by enumChoice("Asset", PresenceAsset.LOGO)
        val parts by multiEnumChoice(
            "Parts",
            RichPresencePart.CLIENT_BRANCH,
            RichPresencePart.CLIENT_COMMIT
        )
    }

    private val largeImage = tree(LargeImageConfig)
    private val smallImage = tree(SmallImageConfig)

    private val buttons = jsonArrayOf(
        jsonObject {
            "label"("Website")
            "url"("https://ghost.menu")
        },
        jsonObject {
            "label"("Discord")
            "url"("https://ghost.menu/discord")
        },
    )

    // IPC Client
    private var ipcClient: IPCClient? = null

    @Volatile
    private var timestamp = System.currentTimeMillis()

    private var doNotTryToConnect = false

    init {
        doNotIncludeAlways()
    }

    override fun onEnabled() {
        timestamp = System.currentTimeMillis()
        doNotTryToConnect = false
    }

    private fun connectIpc() {
        if (doNotTryToConnect || ipcClient?.status == PipeStatus.CONNECTED) {
            return
        }

        runCatching {
            ipcClient = IPCClient(IPC_APP_ID).also { it.connect() }
        }.onFailure {
            if (it is NoDiscordClientException) {
                notification(
                    title = "Discord RPC",
                    message = "Please make sure you have Discord running.",
                    severity = NotificationEvent.Severity.ERROR
                )
                logger.warn("No Discord client for RichPresence.")
            } else {
                notification(
                    title = "Discord RPC",
                    message = "Failed to initialize Discord RPC.",
                    severity = NotificationEvent.Severity.ERROR
                )
                logger.error("Failed to connect to Discord RPC.", it)
            }

            doNotTryToConnect = true
        }.onSuccess {
            logger.info("Successfully connected to Discord RPC.")
        }
    }

    private fun shutdownIpc() {
        val ipcClient = ipcClient
        if (ipcClient == null || ipcClient.status != PipeStatus.CONNECTED) {
            return
        }

        runCatching {
            ipcClient.close()
        }.onFailure {
            logger.error("Failed to close Discord RPC.", it)
        }.onSuccess {
            logger.info("Successfully closed Discord RPC.")
        }
    }

    @Suppress("unused")
    private val updateCycle = tickHandler(Dispatchers.IO) {
        waitTicks(20)

        if (enabled) {
            connectIpc()
        } else {
            shutdownIpc()
        }

        val ipcClient = ipcClient
        // Check ipc client is connected and send rpc
        if (ipcClient == null || ipcClient.status != PipeStatus.CONNECTED) {
            return@tickHandler
        }

        ipcClient.sendRichPresence {
            setActivityType(activityType.activityType)
            setStatusDisplayType(statusDisplayType.statusDisplayType)
            setStartTimestamp(timestamp)

            if (largeImage.enabled) {
                largeImage.asset.assetValue?.let { assetValue ->
                    setLargeImageWithTooltip(assetValue, buildText(largeImage.parts))
                }
            }
            if (smallImage.enabled) {
                smallImage.asset.assetValue?.let { assetValue ->
                    setSmallImageWithTooltip(assetValue, buildText(smallImage.parts))
                }
            }

            setDetails(buildText(detailsParts))
            setState(buildText(stateParts))

            setButtons(buttons)
        }
    }

    @Suppress("unused")
    private val shutdownHandler = handler<ClientShutdownEvent> {
        shutdownIpc()
    }

    private fun buildText(parts: Set<RichPresencePart>): String {
        val pieces = RichPresencePart.entries
            .filter { it in parts }
            .mapNotNull { it.getText() }
            .filter { it.isNotBlank() }

        if (pieces.isEmpty()) {
            return ""
        }

        return pieces.joinToString(separatorText)
    }

    private inline fun IPCClient.sendRichPresence(builderAction: RichPresence.Builder.() -> Unit) =
        sendRichPresence(RichPresence.Builder().apply(builderAction).build())

    /**
     * Always running after initialized
     */
    override val running get() = GhostMenu.isInitialized

    private enum class RichPresencePart(override val tag: String) : Tagged {
        CLIENT_NAME("ClientName"),
        CLIENT_VERSION("ClientVersion"),
        CLIENT_AUTHOR("ClientAuthor"),
        CLIENT_BRANCH("ClientBranch"),
        CLIENT_COMMIT("ClientCommit"),
        MODULES_SUMMARY("Modules"),
        MINECRAFT_VERSION("MinecraftVersion"),
        PROTOCOL_VERSION("ProtocolVersion"),
        SERVER("Server");

        fun getText(): String? = when (this) {
            CLIENT_NAME -> GhostMenu.CLIENT_NAME
            CLIENT_VERSION -> clientVersion
            CLIENT_AUTHOR -> GhostMenu.CLIENT_AUTHOR
            MODULES_SUMMARY -> "${ModuleManager.count { it.running }}/${ModuleManager.count()} modules"
            MINECRAFT_VERSION -> SharedConstants.getCurrentVersion().name().let { "Minecraft $it" }
            PROTOCOL_VERSION -> protocolVersion.let { "Joined with Minecraft ${it.name}" }
            SERVER -> (mc.currentServer?.ip ?: "none").hideSensitiveAddress()
            CLIENT_BRANCH -> clientBranch
            CLIENT_COMMIT -> clientCommit
        }

    }

    @Suppress("unused")
    private enum class PresenceActivityType(
        override val tag: String,
        val activityType: ActivityType,
    ) : Tagged {
        PLAYING("Playing", ActivityType.Playing),
        LISTENING("Listening", ActivityType.Listening),
        WATCHING("Watching", ActivityType.Watching),
        COMPETING("Competing", ActivityType.Competing),
    }

    @Suppress("unused")
    private enum class PresenceStatusDisplayType(
        override val tag: String,
        val statusDisplayType: StatusDisplayType,
    ) : Tagged {
        NAME("Name", StatusDisplayType.Name),
        STATE("State", StatusDisplayType.State),
        DETAILS("Details", StatusDisplayType.Details),
    }

    private enum class PresenceAsset(
        override val tag: String,
        val assetValue: String?,
    ) : Tagged {
        LOGO("Logo", "ghostmenu"),
    }

}
