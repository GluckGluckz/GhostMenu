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

package menu.ghost.ghostmenu.features.command.dsl

import menu.ghost.ghostmenu.features.command.Command
import menu.ghost.ghostmenu.features.command.Parameter
import menu.ghost.ghostmenu.features.command.builder.CommandBuilder
import menu.ghost.ghostmenu.utils.kotlin.unmodifiable

@DslMarker
annotation class CommandBuilderDsl

inline fun buildCommand(name: String, block: CommandBuilder.() -> Unit): Command {
    return CommandBuilder.begin(name).apply(block).build()
}

inline fun commandFactory(
    name: String,
    crossinline block: CommandBuilder.() -> Unit,
): Command.Factory {
    return Command.Factory { buildCommand(name, block) }
}

context(context: Command.Handler.Context)
fun <T : Any> Parameter<T>.cast(): T {
    requireOwner(context.command)
    @Suppress("UNCHECKED_CAST")
    return context.args.getOrNull(index) as T?
        ?: requireNotNull(this.default) { "Parameter '$name' has no default value." }
}

context(context: Command.Handler.Context)
fun <T : Any> Parameter<T>.castVararg(): List<T> {
    requireOwner(context.command)
    @Suppress("UNCHECKED_CAST")
    return (context.args[index] as Array<out Any?>).unmodifiable() as List<T>
}

context(context: Command.Handler.Context)
fun <T : Any> Parameter<T>.castVarargNotRequired(): List<T>? {
    requireOwner(context.command)
    @Suppress("UNCHECKED_CAST")
    return (context.args.getOrNull(index) as Array<out Any?>?)?.asList() as List<T>?
}

context(context: Command.Handler.Context)
fun <T : Any> Parameter<T>.castNotRequired(): T? {
    requireOwner(context.command)
    @Suppress("UNCHECKED_CAST")
    return context.args.getOrNull(index) as T?
}

private fun Parameter<*>.requireOwner(command: Command) {
    require(command.parameters[index] === this && command === this.command) {
        "Parameter is not part of command '${command.name}'"
    }
}
