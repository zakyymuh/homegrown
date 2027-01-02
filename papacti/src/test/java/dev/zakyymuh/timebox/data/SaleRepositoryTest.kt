package dev.zakyymuh.timebox.data

import java.time.Duration
import dev.zakyymuh.timebox.core.collection.SaleType
import dev.zakyymuh.timebox.core.collection.SaleEvent
import dev.zakyymuh.timebox.core.collection.Offer
import dev.zakyymuh.timebox.core.collection.Listing
import androidx.room.Room
import dev.zakyymuh.timebox.core.collection.SaleForm
import dev.zakyymuh.timebox.core.collection.SaleKind
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class SaleRepositoryTest {

    private val today = LocalDate.of(2026, 11, 15)
    private val clock = Clock.fixed(Instant.parse("2026-11-15T03:00:00Z"), ZoneId.of("Asia/Jakarta"))
    private lateinit var db: TimeboxDatabase
    private lateinit var repo: SaleRepository

    @Before
    fun setUp() {
        db = Room.inMemoryDatabaseBuilder(RuntimeEnvironment.getApplication(), TimeboxDatabase::class.java)
            .allowMainThreadQueries().build()
        repo = SaleRepository(db, clock)
    }

    @After
    fun tearDown() = db.close()

    private suspend fun plant(owned: Boolean = true, number: Int = 1): Long = db.dexDao().insert(
        DexEntity(number = number, name = "Astro", species = "", owned = owned, photo = null, acquired = today, note = "", createdAt = Instant.EPOCH),
    )

    private fun form(kind: SaleKind, quantity: Int = 1, price: Long? = 50_000, on: LocalDate = today) =
        SaleForm(kind = kind, quantity = quantity, price = price, soldOn = on)

    @Test
    fun `setting for sale stores the asking price`() = runTest {
        val id = plant()
        repo.setForSale(id, forSale = true, askingPrice = 150_000)
        val e = db.dexDao().entry(id)!!
        assertTrue(e.forSale)
        assertEquals(150_000L, e.askingPrice)
        assertEquals(listOf(id), repo.forSaleFlow().first().map { it.id })
    }

    @Test
    fun `a wish cannot be put up for sale`() = runTest {
        val id = plant(owned = false)
        repo.setForSale(id, forSale = true, askingPrice = 150_000)
        assertFalse(db.dexDao().entry(id)!!.forSale)
    }

    @Test
    fun `selling a pup keeps the plant in the collection and for sale`() = runTest {
        val id = plant()
        repo.setForSale(id, true, 25_000)
        assertNotNull(repo.record(id, form(SaleKind.PUP, quantity = 2)))
        val e = db.dexDao().entry(id)!!
        assertNull(e.soldOn)
        assertTrue(e.forSale)
        assertEquals(2, repo.salesFlow().first().single().quantity)
    }

    @Test
    fun `selling the whole plant marks it sold on the sale date and takes it off for sale`() = runTest {
        val id = plant()
        repo.setForSale(id, true, 150_000)
        val on = LocalDate.of(2026, 11, 10)
        assertNotNull(repo.record(id, form(SaleKind.WHOLE, quantity = 3, on = on)))
        val e = db.dexDao().entry(id)!!
        assertEquals(on, e.soldOn)
        assertFalse(e.forSale)
        assertTrue(repo.forSaleFlow().first().isEmpty())
        assertEquals(1, repo.salesFlow().first().single().quantity)
    }

    @Test
    fun `a sold plant cannot be sold whole again`() = runTest {
        val id = plant()
        repo.record(id, form(SaleKind.WHOLE))
        assertNull(repo.record(id, form(SaleKind.WHOLE)))
        assertEquals(1, repo.salesFlow().first().size)
    }

    @Test
    fun `a sold plant cannot be put back up for sale`() = runTest {
        val id = plant()
        repo.record(id, form(SaleKind.WHOLE))
        repo.setForSale(id, true, 1)
        assertFalse(db.dexDao().entry(id)!!.forSale)
    }

    @Test
    fun `deleting the whole sale brings the plant back`() = runTest {
        val id = plant()
        val sale = repo.record(id, form(SaleKind.WHOLE))!!
        repo.delete(sale)
        assertNull(db.dexDao().entry(id)!!.soldOn)
        assertTrue(repo.salesFlow().first().isEmpty())
    }

    @Test
    fun `editing a whole sale into a cutting brings the plant back`() = runTest {
        val id = plant()
        val sale = repo.record(id, form(SaleKind.WHOLE))!!
        repo.edit(sale, form(SaleKind.CUTTING, quantity = 2))
        assertNull(db.dexDao().entry(id)!!.soldOn)
        assertEquals(SaleKind.CUTTING, repo.salesFlow().first().single().kind)
    }

    @Test
    fun `editing a pup into the whole plant marks it sold`() = runTest {
        val id = plant()
        val sale = repo.record(id, form(SaleKind.PUP))!!
        repo.edit(sale, form(SaleKind.WHOLE))
        assertEquals(today, db.dexDao().entry(id)!!.soldOn)
    }

    @Test
    fun `deleting the plant keeps its sales by name`() = runTest {
        val id = plant()
        repo.record(id, form(SaleKind.PUP))
        db.dexDao().delete(id)
        val sale = repo.salesFlow().first().single()
        assertNull(sale.dexId)
        assertEquals("Astro", sale.plantName)
    }

    @Test
    fun `record refuses an invalid form`() = runTest {
        val id = plant()
        assertNull(repo.record(id, form(SaleKind.PUP, quantity = 0)))
        assertNull(repo.record(id, form(SaleKind.PUP, price = null)))
        assertTrue(repo.salesFlow().first().isEmpty())
    }

    @Test
    fun `a wish cannot be sold`() = runTest {
        val id = plant(owned = false)
        assertNull(repo.record(id, form(SaleKind.PUP)))
    }

    @Test
    fun `putting a plant up for sale remembers the day`() = runTest {
        val id = plant()
        repo.setForSale(id, true, 150_000)
        assertEquals(today, db.dexDao().entry(id)!!.forSaleSince)
    }

    @Test
    fun `changing the asking price keeps the for-sale day`() = runTest {
        val id = plant()
        val earlier = LocalDate.of(2026, 11, 1)
        db.dexDao().update(db.dexDao().entry(id)!!.copy(forSale = true, askingPrice = 150_000, forSaleSince = earlier))
        repo.setForSale(id, true, 120_000)
        val e = db.dexDao().entry(id)!!
        assertEquals(120_000L, e.askingPrice)
        assertEquals(earlier, e.forSaleSince)
    }

    @Test
    fun `cancelling the sale clears the day and keeps the price`() = runTest {
        val id = plant()
        repo.setForSale(id, true, 150_000)
        repo.setForSale(id, false, 150_000)
        val e = db.dexDao().entry(id)!!
        assertFalse(e.forSale)
        assertNull(e.forSaleSince)
        assertEquals(150_000L, e.askingPrice)
    }

    @Test
    fun `sold with a negotiated price records one whole sale at that price today`() = runTest {
        val id = plant()
        repo.setForSale(id, true, 150_000)
        assertNotNull(repo.sold(id, negotiated = 120_000))
        val sale = repo.salesFlow().first().single()
        assertEquals(SaleKind.WHOLE, sale.kind)
        assertEquals(1, sale.quantity)
        assertEquals(120_000L, sale.price)
        assertEquals(today, sale.soldOn)
        assertEquals("", sale.note)
        val e = db.dexDao().entry(id)!!
        assertEquals(today, e.soldOn)
        assertFalse(e.forSale)
        assertNull(e.forSaleSince)
    }

    @Test
    fun `sold with no negotiated price records the asking price`() = runTest {
        val id = plant()
        repo.setForSale(id, true, 150_000)
        repo.sold(id, negotiated = null)
        assertEquals(150_000L, repo.salesFlow().first().single().price)
    }

    @Test
    fun `a plant with no price can be neither put up for sale nor sold`() = runTest {
        val id = plant()
        assertEquals(0, repo.list(mapOf(id to 0), Offer.Basic))
        assertNull(repo.sold(id, negotiated = null))
        assertTrue(repo.salesFlow().first().isEmpty())
        assertFalse(db.dexDao().entry(id)!!.forSale)
    }

    private fun later(hours: Long) = SaleRepository(db, Clock.fixed(clock.instant().plus(Duration.ofHours(hours)), clock.zone))

    private suspend fun priced(price: Long = 500_000, number: Int = 1): Long = plant(number = number).also { repo.setPrice(it, price) }

    private suspend fun entry(id: Long) = db.dexDao().entry(id)!!.toModel()

    @Test
    fun `a flash deal can take a different percent per plant and skips unpriced ones`() = runTest {
        val a = priced(number = 1)
        val b = priced(number = 2)
        val bare = plant(number = 3)
        assertEquals(2, repo.list(mapOf(a to 10, b to 30, bare to 10), Offer.Flash(24)))
        assertEquals(450_000L, entry(a).salePrice)
        assertEquals(350_000L, entry(b).salePrice)
        assertEquals(clock.instant().plus(Duration.ofHours(24)), entry(a).listing!!.endsAt)
        assertNull(entry(bare).listing)
    }

    @Test
    fun `a flash deal that ends goes back to the collection at the card's price`() = runTest {
        val id = priced()
        repo.list(mapOf(id to 10), Offer.Flash(6))
        assertEquals(0, later(5).sweep())
        assertEquals(1, later(6).sweep())
        val e = entry(id)
        assertTrue(e.inGrid)
        assertNull(e.listing)
        assertEquals(500_000L, e.askingPrice)
    }

    @Test
    fun `an auction that ends waits for its result`() = runTest {
        val id = priced()
        repo.list(mapOf(id to 10), Offer.Auction(clock.instant().plus(Duration.ofHours(3))))
        assertEquals(0, later(4).sweep())
        assertEquals(450_000L, entry(id).salePrice)
        assertTrue(later(4).book(id, "Rina", 610_000))
        assertEquals(610_000L, entry(id).salePrice)
    }

    @Test
    fun `a new seasonal sale is kept and can be used again`() = runTest {
        val a = priced(number = 1)
        val b = priced(number = 2)
        repo.list(mapOf(a to 20), Offer.Seasonal(SaleEvent(0, "Year End", today.plusDays(1), today.plusDays(5), 20)))
        val event = repo.eventsFlow().first().single()
        assertEquals("Year End", event.name)
        repo.list(mapOf(b to 20), Offer.Seasonal(event))
        assertEquals(1, repo.eventsFlow().first().size)
        assertEquals("Year End", entry(b).listing!!.event)
        assertEquals(0, repo.list(mapOf(a to 20), Offer.Seasonal(event.copy(firstDay = today.minusDays(3), lastDay = today.minusDays(1)))))
    }

    @Test
    fun `booking stops the timer and holds the type, and selling notes the buyer`() = runTest {
        val id = priced()
        repo.list(mapOf(id to 10), Offer.Flash(6))
        assertFalse(repo.book(id, " ", null))
        assertTrue(repo.book(id, "Rina", null))
        assertEquals(0, later(48).sweep())
        assertEquals(0, repo.list(mapOf(id to 0), Offer.Basic))
        assertNotNull(repo.sold(id, negotiated = null))
        val sale = repo.salesFlow().first().single()
        assertEquals(450_000L, sale.price)
        assertEquals("Rina", sale.note)
        assertNull(entry(id).listing)
    }

    @Test
    fun `releasing a booking makes it Basic at the card's price`() = runTest {
        val id = priced()
        repo.list(mapOf(id to 10), Offer.Flash(6))
        repo.book(id, "Rina", 400_000)
        repo.release(id)
        assertEquals(Listing(SaleType.BASIC), entry(id).listing)
        assertEquals(500_000L, entry(id).salePrice)
    }

    @Test
    fun `a plant for sale cannot lose its price`() = runTest {
        val id = priced()
        repo.list(mapOf(id to 0), Offer.Basic)
        repo.setPrice(id, null)
        assertEquals(500_000L, entry(id).askingPrice)
        repo.unlist(listOf(id))
        repo.setPrice(id, null)
        assertNull(entry(id).askingPrice)
    }
}
