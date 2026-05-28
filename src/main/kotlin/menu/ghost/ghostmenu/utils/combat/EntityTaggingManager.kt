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

package menu.ghost.ghostmenu.utils.combat

import menu.ghost.ghostmenu.event.EventListener
import menu.ghost.ghostmenu.event.EventManager
import menu.ghost.ghostmenu.event.events.GameTickEvent
import menu.ghost.ghostmenu.event.events.TagEntityEvent
import menu.ghost.ghostmenu.event.handler
import menu.ghost.ghostmenu.render.engine.type.Color4b
import menu.ghost.ghostmenu.utils.kotlin.EventPriorityConvention.FIRST_PRIORITY
import net.minecraft.world.entity.Entity
import java.util.concurrent.ConcurrentHashMap

object EntityTaggingManager: EventListener {
    private val cache = ConcurrentHashMap<Entity, EntityTag>()

    @Suppress("unused")
    val tickHandler = handler<GameTickEvent>(priority = FIRST_PRIORITY) {
        cache.clear()
    }

    fun getTag(suspect: Entity): EntityTag {
        return this.cache.computeIfAbsent(suspect) {
            val targetingInfo = TagEntityEvent(it, EntityTargetingInfo.DEFAULT)

            EventManager.callEvent(targetingInfo)

            return@computeIfAbsent EntityTag(targetingInfo.targetingInfo, targetingInfo.color.value)
        }
    }

}

class EntityTag(
    val targetingInfo: EntityTargetingInfo,
    val color: Color4b?
)
