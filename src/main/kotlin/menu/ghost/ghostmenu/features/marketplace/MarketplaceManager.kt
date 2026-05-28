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
package menu.ghost.ghostmenu.features.marketplace

import menu.ghost.ghostmenu.api.models.marketplace.MarketplaceItem
import menu.ghost.ghostmenu.api.models.marketplace.MarketplaceItemType
import menu.ghost.ghostmenu.config.ConfigSystem
import menu.ghost.ghostmenu.config.types.Config
import menu.ghost.ghostmenu.config.types.ValueType
import menu.ghost.ghostmenu.event.EventListener
import menu.ghost.ghostmenu.features.command.Command
import menu.ghost.ghostmenu.integration.task.type.Task
import menu.ghost.ghostmenu.lang.translation
import menu.ghost.ghostmenu.utils.client.chat
import menu.ghost.ghostmenu.utils.client.clientLogger
import menu.ghost.ghostmenu.utils.client.markAsError
import menu.ghost.ghostmenu.utils.client.regular
import menu.ghost.ghostmenu.utils.client.variable
import java.io.File

/**
 * Marketplace manager for subscribing and updating items.
 */
object MarketplaceManager : Config("marketplace"), EventListener {

    private val logger = clientLogger("MarketplaceManager")

    val subscribedItems by list("subscribed", mutableListOf<SubscribedItem>(), ValueType.SUBSCRIBED_ITEM)

    val marketplaceRoot = File(ConfigSystem.rootFolder, "marketplace").apply {
        mkdirs()
    }

    fun getSubscribedItemsOfType(itemType: MarketplaceItemType) = subscribedItems.filter { it.type == itemType }

    fun getItem(itemId: Int) = subscribedItems.find { it.id == itemId }

    fun isSubscribed(itemId: Int) = subscribedItems.any { it.id == itemId }

    suspend fun updateAll(task: Task? = null, command: Command? = null) {
         subscribedItems.toList().forEach { item ->
             update(item, task, command)
         }
    }

    suspend fun update(item: SubscribedItem, task: Task? = null, command: Command? = null) = runCatching {
        logger.info("Checking for updates for item ${item.id} (${item.type})")
        val updateRevisionId = item.checkUpdate() ?: run {
            command?.run { chat(regular(command.result("noUpdate", variable(item.id.toString())))) }
            return@runCatching
        }
        logger.info("Updating item ${item.id} (${item.type})...")
        command?.run { chat(regular(command.result("updating", variable(item.id.toString())))) }
        val subTask = task?.getOrCreateFileTask(item.id.toString())
        item.install(updateRevisionId, subTask)
        subTask?.isCompleted = true
        logger.info("Successfully updated item ${item.id} (${item.type})")
        command?.run {
            chat(
                regular(
                    command.result(
                        "success",
                        variable(item.id.toString()),
                        variable(updateRevisionId.toString())
                    )
                )
            )
        }
    }.onFailure { e ->
        logger.error("Failed to update item ${item.id}", e)
        if (command != null) {
            chat(
                markAsError(
                    (translation(
                        "ghostmenu.command.marketplace.error.updateFailed",
                        item.id,
                        e.message ?: "Unknown error"
                    ))
                )
            )
        }
    }

    suspend fun subscribe(item: MarketplaceItem) {
        if (isSubscribed(item.id)) {
            return
        }

        val item = SubscribedItem(item)
        subscribedItems.add(item)
        item.install(item.getNewestRevisionId() ?: return)
        ConfigSystem.store(this)
    }

    suspend fun unsubscribe(itemId: Int) {
        val item = subscribedItems.find { item -> item.id == itemId } ?: error("Item $itemId not found")

        check(!item.itemDir.exists() || item.itemDir.deleteRecursively()) { "Failed to delete item directory" }

        subscribedItems.remove(item)
        ConfigSystem.store(this)

        // Reload the item type's manager.
        item.type.reload()
    }

}
