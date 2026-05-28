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
package menu.ghost.ghostmenu.features.command.commands.client

import kotlinx.coroutines.async
import menu.ghost.ghostmenu.api.core.ioScope
import menu.ghost.ghostmenu.api.models.client.AutoSettings
import menu.ghost.ghostmenu.config.ConfigSystem
import menu.ghost.ghostmenu.config.autoconfig.AutoConfig
import menu.ghost.ghostmenu.config.autoconfig.AutoConfig.serializeAutoConfig
import menu.ghost.ghostmenu.config.autoconfig.AutoConfigMetadata
import menu.ghost.ghostmenu.config.autoconfig.IncludeConfiguration
import menu.ghost.ghostmenu.config.gson.publicGson
import menu.ghost.ghostmenu.features.command.Command
import menu.ghost.ghostmenu.features.command.CommandException
import menu.ghost.ghostmenu.features.command.CommandManager
import menu.ghost.ghostmenu.features.command.builder.CommandBuilder
import menu.ghost.ghostmenu.features.command.builder.ParameterBuilder
import menu.ghost.ghostmenu.features.command.builder.boolean
import menu.ghost.ghostmenu.features.command.builder.modules
import menu.ghost.ghostmenu.features.command.preset.pagedQuery
import menu.ghost.ghostmenu.features.module.ClientModule
import menu.ghost.ghostmenu.utils.text.asPlainText
import menu.ghost.ghostmenu.utils.client.chat
import menu.ghost.ghostmenu.utils.client.clickablePath
import menu.ghost.ghostmenu.utils.client.highlight
import menu.ghost.ghostmenu.utils.client.logger
import menu.ghost.ghostmenu.utils.client.markAsError
import menu.ghost.ghostmenu.utils.client.onClick
import menu.ghost.ghostmenu.utils.client.onHover
import menu.ghost.ghostmenu.utils.text.plus
import menu.ghost.ghostmenu.utils.client.regular
import menu.ghost.ghostmenu.utils.text.textOf
import menu.ghost.ghostmenu.utils.client.variable
import menu.ghost.ghostmenu.utils.kotlin.unmodifiable
import menu.ghost.ghostmenu.utils.text.AsyncLoadingText
import menu.ghost.ghostmenu.utils.text.PlainText
import net.minecraft.ChatFormatting
import net.minecraft.SharedConstants
import net.minecraft.network.chat.ClickEvent
import net.minecraft.network.chat.HoverEvent
import net.minecraft.network.chat.Style
import net.minecraft.util.Util
import java.io.File
import java.time.Instant
import java.time.ZoneId

/**
 * LocalConfig Command
 *
 * Allows you to load, list, and create local configurations.
 */
object CommandLocalConfig : Command.Factory {

    override fun createCommand(): Command {
        return CommandBuilder
            .begin("localconfig")
            .hub()
            .subcommand(loadSubcommand())
            .subcommand(listSubcommand())
            .subcommand(browseSubcommand())
            .subcommand(saveSubcommand())
            .build()
    }

    private fun hoverText(file: File, settingName: String) =
        textOf(
            "Click to load ".asPlainText(ChatFormatting.GRAY),
            settingName.asPlainText(Style.EMPTY + ChatFormatting.AQUA + ChatFormatting.BOLD),
            PlainText.NEW_LINE,
            AsyncLoadingText(
                ioScope.async {
                    file.bufferedReader().use { r ->
                        publicGson.fromJson(r, AutoConfigMetadata::class.java)
                    }.asText()
                }
            )
        )

    private fun saveSubcommand() = CommandBuilder
        .begin("save")
        .alias("create")
        .parameter(
            ParameterBuilder.begin<String>("name")
                .verifiedBy(ParameterBuilder.STRING_VALIDATOR)
                .autocompletedFrom {
                    ConfigSystem.userConfigsFolder.listFiles()?.map { it.nameWithoutExtension }
                }
                .required()
                .build()
        )
        .parameter(
            ParameterBuilder.boolean("overwrite")
                .optional()
                .build()
        )
        .parameter(
            ParameterBuilder.begin<String>("include")
                .verifiedBy(ParameterBuilder.STRING_VALIDATOR)
                .autocompletedFrom { listOf("binds", "hidden") }
                .vararg()
                .optional()
                .build()
        )
        .handler {
            val name = args[0] as String

            if (name.isBlank() || name.indexOfAny(SharedConstants.ILLEGAL_FILE_CHARACTERS) != -1) {
                throw CommandException(command.result("invalidFileName", variable(name)))
            }

            val overwrite = args.getOrNull(1) as Boolean? ?: false
            @Suppress("UNCHECKED_CAST")
            val include = args.getOrNull(2) as Array<*>? ?: emptyArray<String>()

            val includeConfiguration = IncludeConfiguration(
                includeBinds = include.contains("binds"),
                includeHidden = include.contains("hidden"),
            )

            val file = ConfigSystem.userConfigsFolder.resolve("$name.json")
            try {
                if (file.exists()) {
                    if (overwrite) {
                        file.delete()
                    } else {
                        chat(markAsError(command.result("alreadyExists", variable(name))))
                        return@handler
                    }
                }

                file.createNewFile()
                serializeAutoConfig(file.bufferedWriter(), includeConfiguration)
                chat(regular(command.result("created", variable(name))))
            } catch (e: Exception) {
                chat(regular(command.result("failedToCreate", variable(name))))
                logger.error("Failed to create local config '$name'", e)
            }
        }
        .build()

    private fun browseSubcommand() = CommandBuilder.begin("browse").handler {
        Util.getPlatform().openFile(ConfigSystem.userConfigsFolder)
        chat(regular(command.result("browse", clickablePath(ConfigSystem.userConfigsFolder))))
    }.build()

    private fun listSubcommand() = CommandBuilder
        .begin("list")
        .pagedQuery(
            pageSize = 8,
            header = {
                highlight("Local Configs:")
            },
            items = {
                ConfigSystem.userConfigsFolder.listFiles { _, name ->
                    name.endsWith(".json", ignoreCase = true)
                }.unmodifiable()
            },
            eachRow = { _, file ->
                val settingName = file.name.removeSuffix(".json")

                val lastModified = Instant.ofEpochMilli(file.lastModified())
                    .atZone(ZoneId.systemDefault())
                    .toLocalDateTime()
                    .format(AutoSettings.FORMATTER)

                textOf(
                    "\u2B25 ".asPlainText(ChatFormatting.BLUE),
                    variable(file.name)
                        .onClick(
                            ClickEvent.SuggestCommand(
                                CommandManager.GlobalSettings.prefix + "localconfig load $settingName"
                            )
                        )
                        .onHover(HoverEvent.ShowText(hoverText(file, settingName))),
                    regular(" ($lastModified)"),
                )
            }
        )

    private fun loadSubcommand() = CommandBuilder
        .begin("load")
        .parameter(
            ParameterBuilder
                .begin<String>("name")
                .verifiedBy(ParameterBuilder.STRING_VALIDATOR)
                .autocompletedFrom {
                    ConfigSystem.userConfigsFolder.listFiles()?.map { it.nameWithoutExtension }
                }
                .required()
                .build()
        )
        .parameter(
            ParameterBuilder.modules()
                .optional()
                .build()
        )
        .handler {
            val name = args[0] as String
            val modules = args.getOrNull(1) as Set<ClientModule>? ?: emptySet()

            ConfigSystem.userConfigsFolder.resolve("$name.json").runCatching {
                if (!exists()) {
                    chat(regular(command.result("notFound", variable(name))))
                    return@handler
                }

                bufferedReader().use { r ->
                    AutoConfig.withLoading {
                        AutoConfig.loadAutoConfig(r, modules)
                    }
                }
            }.onFailure { error ->
                logger.error("Failed to load config $name", error)
                chat(markAsError(command.result("failedToLoad", variable(name))))
            }.onSuccess {
                chat(regular(command.result("loaded", variable(name))))
            }
        }
        .build()

}
