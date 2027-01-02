package dev.zakyymuh.timebox.core.collection

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PriceTextTest {
    private val thousands = PriceTyping.of(null)

    @Test fun `a share image sets only the figure before the last dot big`() {
        assertEquals(PriceParts("39", ".000"), PriceParts.of(39_000))
        assertEquals(PriceParts("1.500", ".000"), PriceParts.of(1_500_000))
        assertEquals(PriceParts("12", ".500"), PriceParts.of(12_500))
        assertEquals(PriceParts("900", ""), PriceParts.of(900))
    }

    @Test fun `typing 39 is thirty-nine thousand`() {
        assertEquals(39_000L, thousands.price("39"))
        assertEquals("39.000", thousands.shown("39"))
        assertEquals("1.500.000", thousands.shown("1500"))
        assertEquals("39", thousands.typed(39_000))
        assertNull(thousands.price(""))
        assertEquals("", thousands.shown(""))
        assertEquals(999_999_000L, thousands.price("99999999"))
    }

    @Test fun `a kept price that isn't whole thousands stays exact`() {
        val exact = PriceTyping.of(12_500)
        assertEquals("12500", exact.typed(12_500))
        assertEquals("12.500", exact.shown("12500"))
        assertEquals(12_500L, exact.price("12500"))
    }

    @Test fun `the cursor stays by the digit it was at, and never in the added zeros`() {
        assertEquals(listOf(0, 1, 2), (0..2).map { thousands.toShown("39", it) })
        assertEquals(listOf(0, 1, 2, 2, 2, 2, 2), (0..6).map { thousands.toTyped("39", it) })
        assertEquals(listOf(0, 1, 3, 4, 5), (0..4).map { thousands.toShown("1500", it) })
        for (typing in listOf(thousands, PriceTyping(exact = true))) {
            for (text in listOf("", "1", "39", "150", "1500", "150000")) {
                (0..text.length).forEach { assertEquals(it, typing.toTyped(text, typing.toShown(text, it))) }
            }
        }
    }
}
