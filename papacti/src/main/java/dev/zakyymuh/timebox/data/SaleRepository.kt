package dev.zakyymuh.timebox.data

import androidx.room.withTransaction
import dev.zakyymuh.timebox.core.collection.DexEntry
import dev.zakyymuh.timebox.core.collection.Sale
import dev.zakyymuh.timebox.core.collection.SaleForm
import dev.zakyymuh.timebox.core.collection.SaleKind
import dev.zakyymuh.timebox.core.collection.Sales
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import dev.zakyymuh.timebox.core.collection.DexForm
import dev.zakyymuh.timebox.core.collection.Listing
import dev.zakyymuh.timebox.core.collection.Offer
import dev.zakyymuh.timebox.core.collection.SaleEvent
import dev.zakyymuh.timebox.core.collection.SaleType
import java.time.Instant
import java.time.ZoneId
import java.time.Clock
import java.time.LocalDate

/**
 * Selling off the collection. A sale of the whole plant marks it sold ([DexEntity.soldOn],
 * the sale's date) and takes it off sale; the plant row, its photos and its family tree all
 * stay. Every write re-derives that from whether a whole-plant sale exists, so editing or
 * deleting one puts the plant back.
 */
class SaleRepository(private val db: TimeboxDatabase, private val clock: Clock) {
    private val sales = db.saleDao()
    private val dex = db.dexDao()

    fun salesFlow(): Flow<List<Sale>> = sales.salesFlow().map { it.map(SaleEntity::toModel) }

    fun forSaleFlow(): Flow<List<DexEntry>> = dex.forSaleFlow().map { it.map(DexEntity::toModel) }

    fun todayDate(): LocalDate = LocalDate.now(clock)

    fun now(): Instant = clock.instant()

    val zone: ZoneId get() = clock.zone

    /** Seasonal sales running or still to come. */
    fun eventsFlow(): Flow<List<SaleEvent>> = sales.eventsFlow(todayDate()).map { it.map(SaleEventEntity::toModel) }

    /** Every plant's photo, by plant, for the Sold cards: a sold plant keeps its row. */
    fun photosFlow(): Flow<Map<Long, String>> =
        dex.entriesFlow().map { all -> all.mapNotNull { e -> e.photo?.let { e.id to it } }.toMap() }

    /** The card's price. A plant for sale can't lose its price, and a sold or dead one keeps what it had. */
    suspend fun setPrice(dexId: Long, price: Long?) {
        db.withTransaction {
            val plant = dex.entry(dexId)?.takeIf { it.toModel().inCollection } ?: return@withTransaction
            val kept = price?.takeIf { it in 1..DexForm.MAX_PRICE }
            if (kept == null && (price != null || plant.forSale)) return@withTransaction
            dex.update(plant.copy(askingPrice = kept))
        }
    }

    /**
     * Puts plants on the Sale page under one [offer], or moves ones already there to it. [percents]
     * is each plant's discount. Returns how many went: a wish, a plant with no price and one
     * that is booked, sold or dead are left alone.
     */
    suspend fun list(percents: Map<Long, Int>, offer: Offer): Int {
        val now = clock.instant()
        if (!offer.isValid(now, zone)) return 0
        return db.withTransaction {
            val plants = percents.keys.mapNotNull { dex.entry(it) }.filter { it.toModel().canList }
            if (plants.isEmpty()) return@withTransaction 0
            if (offer is Offer.Seasonal && offer.event.id == 0L) {
                val e = offer.event
                sales.insertEvent(SaleEventEntity(name = e.name.trim(), firstDay = e.firstDay, lastDay = e.lastDay, percent = e.percent))
            }
            plants.forEach { dex.update(it.listed(offer.listing(percents.getValue(it.id), now, zone), todayDate())) }
            plants.size
        }
    }

    /** Off the Sale page and back in the collection, at the card's price. */
    suspend fun unlist(ids: Collection<Long>) {
        db.withTransaction { ids.forEach { id -> dex.entry(id)?.takeIf { it.forSale }?.let { dex.update(it.unlisted()) } } }
    }

    /** Held for [buyer] at [price], or at today's price without one. False when it can't be. */
    suspend fun book(dexId: Long, buyer: String, price: Long?): Boolean = db.withTransaction {
        val plant = dex.entry(dexId) ?: return@withTransaction false
        val entry = plant.toModel()
        val agreed = price ?: entry.salePrice
        if (buyer.isBlank() || entry.listing == null || !entry.canList || agreed == null || agreed !in 1..DexForm.MAX_PRICE) {
            return@withTransaction false
        }
        dex.update(plant.copy(bookedBy = buyer.trim().take(MAX_BUYER), bookedPrice = agreed))
        true
    }

    /** The buyer backed out: a Basic listing again, at the card's price. */
    suspend fun release(dexId: Long) {
        db.withTransaction {
            val plant = dex.entry(dexId)?.takeIf { it.forSale && it.bookedBy != null } ?: return@withTransaction
            dex.update(plant.listed(Listing(SaleType.BASIC), todayDate()))
        }
    }

    /** Sends home every plant whose flash deal or seasonal sale is over. Returns how many. */
    suspend fun sweep(): Int {
        val now = clock.instant()
        return db.withTransaction {
            val over = dex.entries().filter { it.toModel().listing?.goesHome(now) == true }
            over.forEach { dex.update(it.unlisted()) }
            over.size
        }
    }

    /**
     * Sold: the whole plant, today, at the [negotiated] price or else what it is selling for. A
     * booked plant's buyer goes in the note. The new sale's id, or null with no price to record
     * (or a plant that can't be sold).
     */
    suspend fun sold(dexId: Long, negotiated: Long?): Long? {
        val plant = dex.entry(dexId)?.toModel() ?: return null
        val form = Sales.soldToday(negotiated, plant.salePrice, todayDate()) ?: return null
        return record(dexId, form.copy(note = plant.listing?.bookedBy.orEmpty()))
    }

    /** The new sale's id, or null when refused: an invalid form, a wish, or a plant already sold. */
    suspend fun record(dexId: Long, form: SaleForm): Long? {
        val sale = Sales.normalise(form).takeIf { it.isValid } ?: return null
        return db.withTransaction {
            val plant = dex.entry(dexId)?.takeIf { it.owned && it.soldOn == null } ?: return@withTransaction null
            val id = sales.insert(
                SaleEntity(
                    dexId = plant.id,
                    plantName = plant.name,
                    kind = sale.kind.name,
                    quantity = sale.quantity,
                    price = sale.price!!,
                    soldOn = sale.soldOn,
                    note = sale.note.trim(),
                    createdAt = clock.instant(),
                ),
            )
            settle(plant.id)
            id
        }
    }

    /** Changes a sale. Turning another plant's only piece-sale into a second whole sale is refused. */
    suspend fun edit(saleId: Long, form: SaleForm) {
        val sale = Sales.normalise(form).takeIf { it.isValid } ?: return
        db.withTransaction {
            val existing = sales.sale(saleId) ?: return@withTransaction
            val plantId = existing.dexId
            if (sale.kind == SaleKind.WHOLE && existing.kind != SaleKind.WHOLE.name && plantId != null) {
                if (sales.wholeSaleFor(plantId) != null) return@withTransaction
            }
            sales.update(
                existing.copy(
                    kind = sale.kind.name,
                    quantity = sale.quantity,
                    price = sale.price!!,
                    soldOn = sale.soldOn,
                    note = sale.note.trim(),
                ),
            )
            plantId?.let { settle(it) }
        }
    }

    suspend fun delete(saleId: Long) {
        db.withTransaction {
            val existing = sales.sale(saleId) ?: return@withTransaction
            sales.delete(saleId)
            existing.dexId?.let { settle(it) }
        }
    }

    /** Sold on the whole-plant sale's date and off sale, or back in the collection without one. */
    private suspend fun settle(dexId: Long) {
        val plant = dex.entry(dexId) ?: return
        val whole = sales.wholeSaleFor(dexId)
        val settled = if (whole != null) plant.unlisted().copy(soldOn = whole.soldOn) else plant.copy(soldOn = null)
        if (settled != plant) dex.update(settled)
    }

    companion object {
        const val MAX_BUYER = 60
    }
}
