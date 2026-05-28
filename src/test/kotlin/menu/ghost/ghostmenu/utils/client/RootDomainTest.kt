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
package menu.ghost.ghostmenu.utils.client

import menu.ghost.ghostmenu.utils.text.dropPort
import menu.ghost.ghostmenu.utils.text.rootDomain
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class RootDomainTest {

    @Test
    fun testRootDomain() {
        val domain = "ghost.menu"
        assertEquals("ghost.menu", domain.rootDomain())
    }

    @Test
    fun testRootDomainWithSubdomain() {
        val domain = "api.ghost.menu"
        assertEquals("ghost.menu", domain.rootDomain())
    }

    @Test
    fun testRootDomainWithDot() {
        val domain = "ghost.menu."
        assertEquals("ghost.menu", domain.rootDomain())
    }

    @Test
    fun testRootDomainWithSubdomainAndDot() {
        val domain = "api.ghost.menu."
        assertEquals("ghost.menu", domain.rootDomain())
    }

    @Test
    fun testRootDomainWithIp() {
        val domain = "127.0.0.1"

        assertEquals(domain, domain.rootDomain())
    }

    @Test
    fun testRootDomainWithIpAndPort() {
        val domain = "127.0.0.1:25565"

        assertEquals("127.0.0.1", domain.dropPort().rootDomain())
    }

}
