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

import menu.ghost.ghostmenu.api.thirdparty.translator.TranslateLanguage
import menu.ghost.ghostmenu.api.thirdparty.translator.TranslationResult
import menu.ghost.ghostmenu.api.thirdparty.translator.TranslatorApi
import menu.ghost.ghostmenu.api.thirdparty.translator.providers.GoogleTranslateApi
import menu.ghost.ghostmenu.config.types.group.ValueGroup
import menu.ghost.ghostmenu.event.EventListener

object GlobalSettingsAutoTranslate : ValueGroup(name = "AutoTranslate"), TranslatorApi, EventListener {

    private val providers = modes(this, "Provider", 0) {
        arrayOf(
            GoogleTranslateApi(it)
        )
    }

    override suspend fun translateInternal(
        sourceLanguage: TranslateLanguage,
        targetLanguage: TranslateLanguage,
        text: String
    ): TranslationResult {
        return providers.activeMode.translateInternal(
            sourceLanguage,
            targetLanguage,
            text
        )
    }
}
