package dev.zakyymuh.timebox.core.icons

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PixelIconTest {
    @Test fun `every icon is 16 by 16`() = PixelIcon.entries.forEach { icon ->
        assertEquals(icon.name, PixelIcon.SIZE, icon.rows.size)
        icon.rows.forEach { assertEquals("${icon.name}: $it", PixelIcon.SIZE, it.length) }
    }

    @Test fun `every pixel is clear or a colour in the palette`() = PixelIcon.entries.forEach { icon ->
        val unknown = icon.rows.flatMap { it.toList() }.toSet() - PixelIcon.PALETTE.keys - PixelIcon.CLEAR
        assertTrue("${icon.name} uses $unknown", unknown.isEmpty())
    }

    @Test fun `the runs paint exactly the pixels drawn`() = PixelIcon.entries.forEach { icon ->
        val painted = List(PixelIcon.SIZE) { arrayOfNulls<Long>(PixelIcon.SIZE) }
        icon.runs.forEach { run -> repeat(run.length) { painted[run.y][run.x + it] = run.argb } }
        icon.rows.forEachIndexed { y, row ->
            assertEquals("${icon.name} row $y", row.map { PixelIcon.PALETTE[it] }, painted[y].toList())
        }
    }
}
