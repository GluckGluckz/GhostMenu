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
package menu.ghost.ghostmenu.features.module.modules.combat.killaura.features

import com.google.gson.JsonObject
import menu.ghost.ghostmenu.GhostMenu.logger
import menu.ghost.ghostmenu.config.ConfigSystem
import menu.ghost.ghostmenu.config.types.Value
import menu.ghost.ghostmenu.config.types.ValueType
import menu.ghost.ghostmenu.features.module.MinecraftShortcuts
import menu.ghost.ghostmenu.utils.kotlin.random
import menu.ghost.ghostmenu.utils.range.RangeValueGroup
import kotlin.math.max

/**
 * Allows adjusting your attack range and scan range.
 */
object KillAuraRange : RangeValueGroup("Range", 1f, 3f), MinecraftShortcuts {

    internal val scanRange
        get() = maxOf(interactionRange, interactionThroughWallsRange) + currentScanRangeAddition

    private var scanRangeIncrease by floatRange(
        "ScanRangeIncrease",
        2.0f..3.0f,
        0.0f..7.0f,
        "blocks"
    ).onChanged { range ->
        currentScanRangeAddition = range.random()
    }
    private var currentScanRangeAddition: Float = scanRangeIncrease.random()

    fun update() {
        currentScanRangeAddition = scanRangeIncrease.random()
    }

    /**
     * Migrates the old values from the config.
     *
     * todo: remove this when no one uses the format anymore
     */
    fun migrateFromValues(map: Map<String, JsonObject>) {
        if (!map.containsKey("WallRange") || !map.containsKey("ScanExtraRange")) {
            // This cannot be an old format.
            return
        }

        this.maxRangeIncrease = max(0f, withDummy("Range", map["Range"]!!, 4.2f) - 3f)
        this.throughWallsRange = withDummy("WallRange", map["WallRange"]!!, 3f)
        this.scanRangeIncrease = withDummy("ScanExtraRange", map["ScanExtraRange"]!!, 2f..3f)
        logger.info("KillAura Range Config migrated from old format.")
    }

    private fun <T : Any> withDummy(name: String, jsonObject: JsonObject, value: T): T {
        val dummy = Value(name, defaultValue = value, valueType = ValueType.INVALID)
        ConfigSystem.deserializeValue(dummy, jsonObject)
        return dummy.get()
    }

}
