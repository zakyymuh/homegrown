package dev.zakyymuh.timebox.core.collection

import dev.zakyymuh.timebox.core.icons.PixelIcon
import dev.zakyymuh.timebox.core.motor.Money
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

/** How a plant is sold: exactly one at a time. [percents] is the discount it may have. */
enum class SaleType(val label: String, val icon: PixelIcon, val percents: IntRange) {
    BASIC("Basic", PixelIcon.BASIC, 0..0),
    SEASONAL("Sale", PixelIcon.SEASONAL, 10..50),
    FLASH("Flash deal", PixelIcon.FLASH, 10..30),
    /** The open bid is always 10% under the card's price. */
    AUCTION("Auction", PixelIcon.AUCTION, 10..10),
}

/**
 * A plant on the Sale page. [startsAt] is set for a seasonal sale; [endsAt] is null for Basic.
 * [bookedBy] holds it for a buyer, which stops its timer; [bookedPrice] is what they agreed to.
 */
data class Listing(
    val type: SaleType,
    val percent: Int = 0,
    val startsAt: Instant? = null,
    val endsAt: Instant? = null,
    /** The seasonal sale's name. */
    val event: String? = null,
    val bookedBy: String? = null,
    val bookedPrice: Long? = null,
) {
    val booked: Boolean get() = bookedBy != null

    fun ended(now: Instant): Boolean = !booked && endsAt != null && endsAt <= now

    fun upcoming(now: Instant): Boolean = !booked && startsAt != null && startsAt > now

    /** Over and unsold, so it goes back to the collection. An auction waits for its result instead. */
    fun goesHome(now: Instant): Boolean = type != SaleType.AUCTION && ended(now)
}

/** A seasonal sale, e.g. "Lebaran Sale", on from [firstDay] through [lastDay]. */
data class SaleEvent(val id: Long, val name: String, val firstDay: LocalDate, val lastDay: LocalDate, val percent: Int) {
    fun isValid(today: LocalDate): Boolean =
        name.isNotBlank() && name.length <= MAX_NAME && lastDay >= firstDay && lastDay >= today && percent in SaleType.SEASONAL.percents

    fun startsAt(zone: ZoneId): Instant = firstDay.atStartOfDay(zone).toInstant()

    /** The end of its last day. */
    fun endsAt(zone: ZoneId): Instant = lastDay.plusDays(1).atStartOfDay(zone).toInstant()

    companion object {
        const val MAX_NAME = 40
    }
}

/** What the sale menu asks for: the type and the settings its plants share. */
sealed interface Offer {
    val type: SaleType

    data object Basic : Offer {
        override val type = SaleType.BASIC
    }

    /** [event] with id 0 is a new one. */
    data class Seasonal(val event: SaleEvent) : Offer {
        override val type = SaleType.SEASONAL
    }

    data class Flash(val hours: Int) : Offer {
        override val type = SaleType.FLASH
    }

    data class Auction(val endsAt: Instant) : Offer {
        override val type = SaleType.AUCTION
    }

    fun isValid(now: Instant, zone: ZoneId): Boolean = when (this) {
        Basic -> true
        is Seasonal -> event.isValid(now.atZone(zone).toLocalDate())
        is Flash -> hours in Listings.FLASH_HOURS
        is Auction -> endsAt > now
    }

    /** One plant's listing under this offer; a [percent] outside what the type allows is pulled inside. */
    fun listing(percent: Int, now: Instant, zone: ZoneId): Listing {
        val off = percent.coerceIn(type.percents)
        return when (this) {
            Basic -> Listing(type)
            is Seasonal -> Listing(type, off, event.startsAt(zone), event.endsAt(zone), event.name.trim())
            is Flash -> Listing(type, off, endsAt = now.plus(Duration.ofHours(hours.toLong())))
            is Auction -> Listing(type, off, endsAt = endsAt)
        }
    }
}

object Listings {
    /** A flash deal is never longer than two days. */
    val FLASH_HOURS = listOf(6, 12, 24, 48)
    const val DEFAULT_FLASH_HOURS = 24
    const val PERCENT_STEP = 5

    /** What each next bid adds (MB). */
    const val BID_STEP = 20_000L

    private val day = DateTimeFormatter.ofPattern("d MMM", Locale.ENGLISH)

    /** [card] less [percent], to the nearest Rp 1.000; a price too small to round stays exact. */
    fun price(card: Long, percent: Int): Long {
        if (percent <= 0) return card
        val exact = card * (100 - percent) / 100
        val rounded = (exact + 500) / 1000 * 1000
        return if (rounded in 1 until card) rounded else exact
    }

    fun nextBid(bid: Long): Long = bid + BID_STEP

    /** "Booked", "Starts 1 Mar", "Ended", "3d left", "5h left", "12m left"; null for Basic. */
    fun timeLabel(listing: Listing, now: Instant, zone: ZoneId): String? {
        if (listing.booked) return "Booked"
        if (listing.upcoming(now)) return "Starts ${listing.startsAt!!.atZone(zone).format(day)}"
        val end = listing.endsAt ?: return null
        if (listing.ended(now)) return "Ended"
        val left = Duration.between(now, end)
        return when {
            left.toHours() >= 48 -> "${left.toDays()}d left"
            left.toHours() >= 1 -> "${left.toHours()}h left"
            else -> "${left.toMinutes().coerceAtLeast(1)}m left"
        }
    }

    /** All of it in a line: "Flash deal, Rp 450.000, 5h left"; null when it isn't for sale. */
    fun summary(entry: DexEntry, now: Instant, zone: ZoneId): String? {
        val listing = entry.listing ?: return null
        val price = entry.salePrice ?: return null
        if (listing.booked) return "Booked for ${listing.bookedBy} at ${Money.rupiah(price)}"
        val name = listing.event ?: listing.type.label
        val money = if (listing.type == SaleType.AUCTION) "OB ${Money.rupiah(price)}, MB ${Money.rupiah(nextBid(price))}" else Money.rupiah(price)
        return listOfNotNull(name, money, timeLabel(listing, now, zone)).joinToString(", ")
    }

    /** The Sale page's order: soonest to end first, then booked, then Basic; [type] null shows all. */
    fun shelf(entries: List<DexEntry>, type: SaleType?): List<DexEntry> =
        entries.filter { it.listing != null && (type == null || it.listing.type == type) }
            .sortedWith(
                compareBy<DexEntry> { if (it.listing!!.booked) 1 else if (it.listing.endsAt == null) 2 else 0 }
                    .thenBy { it.listing!!.endsAt ?: Instant.MAX }
                    .thenBy { it.number },
            )
}
