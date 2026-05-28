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

package menu.ghost.ghostmenu.utils.text

import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.Test

class TextExtensionsKtTest {
    @Test
    fun testHideSensitiveAddress() {
        // Should redact subdomains
        Assertions.assertEquals("<redacted>.ghost.menu", "test.ghost.menu".hideSensitiveAddress())
        Assertions.assertEquals(
            "<redacted>.ghost.menu:12345",
            "test.ghost.menu:12345".hideSensitiveAddress()
        )
        Assertions.assertEquals("<redacted>.ghost.menu", "another.test.ghost.menu".hideSensitiveAddress())
        Assertions.assertEquals(
            "<redacted>.ghost.menu:54321",
            "another.test.ghost.menu:54321".hideSensitiveAddress()
        )
        Assertions.assertEquals("<redacted>.liquidproxy.net", "test.liquidproxy.net".hideSensitiveAddress())
        Assertions.assertEquals("<redacted>.liquidproxy.net:12345", "test.liquidproxy.net:12345".hideSensitiveAddress())

        // Should not change other addresses
        Assertions.assertEquals("example.com", "example.com".hideSensitiveAddress())
        Assertions.assertEquals("example.com:12345", "example.com:12345".hideSensitiveAddress())
        Assertions.assertEquals("localhost", "localhost".hideSensitiveAddress())
        Assertions.assertEquals("localhost:25565", "localhost:25565".hideSensitiveAddress())
        Assertions.assertEquals("ghost.menu", "ghost.menu".hideSensitiveAddress())
        Assertions.assertEquals("liquidproxy.net", "liquidproxy.net".hideSensitiveAddress())

        // Edge cases
        Assertions.assertEquals("<redacted>.ghost.menu", ".ghost.menu".hideSensitiveAddress())
        Assertions.assertEquals("<redacted>.liquidproxy.net", ".liquidproxy.net".hideSensitiveAddress())
        Assertions.assertEquals("", "".hideSensitiveAddress())
        Assertions.assertEquals(":12345", ":12345".hideSensitiveAddress())
        Assertions.assertEquals("<redacted>.ghost.menu:", "test.ghost.menu:".hideSensitiveAddress())
    }
}
