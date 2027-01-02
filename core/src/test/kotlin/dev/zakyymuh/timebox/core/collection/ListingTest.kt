package dev.zakyymuh.timebox.core.collection

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

class ListingTest {
    private val zone = ZoneId.of("Asia/Jakarta")
    private val now = Instant.parse("2027-01-02T03:00:00Z") // 10:00 in Jakarta
    private fun inHours(h: Long) = now.plusSeconds(h * 3600)
    private val lebaran = SaleEvent(0, "Lebaran Sale", LocalDate.of(2027, 3, 1), LocalDate.of(2027, 3, 14), 20)

    private fun plant(number: Int, listing: Listing?) =
        DexEntry(number.toLong(), number, "P$number", "", true, null, null, "", forSale = listing != null, askingPrice = 500_000, listing = listing)

    @Test fun `prices come off the card's price`() {
        assertEquals(500_000, Listings.price(500_000, 0))
        assertEquals(400_000, Listings.price(500_000, 20))
        assertEquals(450_000, Listings.price(500_000, 10))
    }

    @Test fun `a worked-out price is rounded to the nearest thousand`() {
        assertEquals(140_000, Listings.price(155_000, 10)) // 139.500
        assertEquals(68_000, Listings.price(75_000, 10)) // 67.500
    }

    @Test fun `a tiny price never rounds to nothing or above the card`() {
        assertEquals(540, Listings.price(600, 10))
        assertEquals(360, Listings.price(400, 10))
    }

    @Test fun `each next bid adds twenty thousand`() = assertEquals(470_000, Listings.nextBid(450_000))

    @Test fun `discounts stay inside what each type allows`() {
        fun off(offer: Offer, percent: Int) = offer.listing(percent, now, zone).percent
        assertEquals(50, off(Offer.Seasonal(lebaran), 80))
        assertEquals(10, off(Offer.Seasonal(lebaran), 0))
        assertEquals(30, off(Offer.Flash(24), 50))
        assertEquals(10, off(Offer.Auction(inHours(5)), 40))
        assertEquals(0, off(Offer.Basic, 40))
    }

    @Test fun `a flash deal is one of the four lengths, two days at most`() {
        assertTrue(Offer.Flash(48).isValid(now, zone))
        assertFalse(Offer.Flash(72).isValid(now, zone))
        assertEquals(inHours(6), Offer.Flash(6).listing(10, now, zone).endsAt)
    }

    @Test fun `a seasonal sale runs through the whole of its last day`() {
        val l = Offer.Seasonal(lebaran).listing(20, now, zone)
        assertTrue(l.upcoming(now))
        assertFalse(l.ended(LocalDate.of(2027, 3, 14).atTime(23, 59).atZone(zone).toInstant()))
        assertTrue(l.ended(LocalDate.of(2027, 3, 15).atStartOfDay(zone).toInstant()))
    }

    @Test fun `an event needs a name and a last day that is not over or before the first`() {
        val today = LocalDate.of(2027, 1, 2)
        assertTrue(lebaran.isValid(today))
        assertFalse(lebaran.copy(name = " ").isValid(today))
        assertFalse(lebaran.copy(lastDay = LocalDate.of(2027, 2, 1)).isValid(today))
        assertFalse(lebaran.isValid(LocalDate.of(2027, 3, 15)))
    }

    @Test fun `an auction cannot end in the past`() = assertFalse(Offer.Auction(now).isValid(now, zone))

    @Test fun `over and unsold goes home, but an auction waits and a booked plant stays`() {
        val over = inHours(-1)
        assertTrue(Listing(SaleType.FLASH, 10, endsAt = over).goesHome(now))
        assertTrue(Listing(SaleType.SEASONAL, 10, endsAt = over).goesHome(now))
        assertFalse(Listing(SaleType.AUCTION, 10, endsAt = over).goesHome(now))
        assertFalse(Listing(SaleType.FLASH, 10, endsAt = over, bookedBy = "Rina").goesHome(now))
        assertFalse(Listing(SaleType.BASIC).goesHome(now))
    }

    @Test fun `time labels`() {
        fun label(l: Listing) = Listings.timeLabel(l, now, zone)
        assertNull(label(Listing(SaleType.BASIC)))
        assertEquals("5h left", label(Listing(SaleType.FLASH, endsAt = inHours(5))))
        assertEquals("47h left", label(Listing(SaleType.FLASH, endsAt = inHours(47))))
        assertEquals("3d left", label(Listing(SaleType.AUCTION, endsAt = inHours(72))))
        assertEquals("1m left", label(Listing(SaleType.FLASH, endsAt = now.plusSeconds(20))))
        assertEquals("Ended", label(Listing(SaleType.AUCTION, endsAt = now)))
        assertEquals("Starts 1 Mar", label(Offer.Seasonal(lebaran).listing(20, now, zone)))
        assertEquals("Booked", label(Listing(SaleType.FLASH, endsAt = inHours(-5), bookedBy = "Rina")))
    }

    @Test fun `a listing in a line`() {
        fun line(l: Listing?) = Listings.summary(plant(1, l), now, zone)
        assertNull(line(null))
        assertEquals("Basic, Rp 500.000", line(Listing(SaleType.BASIC)))
        assertEquals("Lebaran Sale, Rp 400.000, Starts 1 Mar", line(Offer.Seasonal(lebaran).listing(20, now, zone)))
        assertEquals("Auction, OB Rp 450.000, MB Rp 470.000, 5h left", line(Listing(SaleType.AUCTION, 10, endsAt = inHours(5))))
        assertEquals("Booked for Rina at Rp 450.000", line(Listing(SaleType.FLASH, 10, endsAt = inHours(5), bookedBy = "Rina", bookedPrice = 450_000)))
    }

    @Test fun `the shelf shows the soonest to end first, then booked, then basic`() {
        val all = listOf(
            plant(1, Listing(SaleType.BASIC)),
            plant(2, Listing(SaleType.AUCTION, endsAt = inHours(30))),
            plant(3, Listing(SaleType.FLASH, endsAt = inHours(1), bookedBy = "Rina")),
            plant(4, Listing(SaleType.FLASH, endsAt = inHours(5))),
            plant(5, null),
        )
        assertEquals(listOf(4, 2, 3, 1), Listings.shelf(all, null).map { it.number })
        assertEquals(listOf(4, 3), Listings.shelf(all, SaleType.FLASH).map { it.number })
    }

    @Test fun `a plant sells at its booked price, else its offer, else the card's`() {
        assertEquals(500_000L, plant(1, null).salePrice)
        assertEquals(450_000L, plant(1, Listing(SaleType.FLASH, 10, endsAt = now)).salePrice)
        assertEquals(610_000L, plant(1, Listing(SaleType.AUCTION, 10, endsAt = now, bookedBy = "Rina", bookedPrice = 610_000)).salePrice)
    }

    @Test fun `only a plant in the collection with a price can go on sale`() {
        assertTrue(plant(1, null).canList)
        assertFalse(plant(1, null).copy(askingPrice = null).canList)
        assertFalse(plant(1, null).copy(askingPrice = 0).canList)
        assertFalse(plant(1, null).copy(owned = false).canList)
        assertFalse(plant(1, Listing(SaleType.BASIC, bookedBy = "Rina")).canList)
    }
}
