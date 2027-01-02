package dev.zakyymuh.timebox.core.collection

import dev.zakyymuh.timebox.core.motor.Money

/** A price split for a share image: the [big] figure people read, and the [small] end of it. */
data class PriceParts(val big: String, val small: String) {
    companion object {
        /** 39000 is 39 and .000; 1500000 is 1.500 and .000; under a thousand it is all big. */
        fun of(price: Long): PriceParts {
            val figure = Money.rupiah(price).removePrefix("Rp ")
            val cut = figure.lastIndexOf('.')
            return if (cut < 0) PriceParts(figure, "") else PriceParts(figure.take(cut), figure.drop(cut))
        }
    }
}

/**
 * Typing a price in thousands: 39 reads 39.000. An [exact] field is typed to the last rupiah,
 * for a price already kept that isn't whole thousands, so opening it never changes it.
 */
class PriceTyping(val exact: Boolean) {
    /** What the field holds for [price]. */
    fun typed(price: Long?): String = when {
        price == null -> ""
        exact -> price.toString()
        else -> (price / 1000).toString()
    }

    /** The price for what was typed, or null when empty. Never more than nine digits. */
    fun price(text: String): Long? {
        val digits = text.filter(Char::isDigit).take(if (exact) 9 else 6).toLongOrNull() ?: return null
        return if (exact) digits else digits * 1000
    }

    /** What the field shows for the [typed] digits: the dots, and the zeros nobody types. */
    fun shown(typed: String): String {
        if (typed.isEmpty()) return ""
        val all = digits(typed)
        return buildString {
            all.forEachIndexed { i, c ->
                if (dotBefore(i, all.length)) append('.')
                append(c)
            }
        }
    }

    /** Where the cursor after [offset] typed digits stands in [shown]. */
    fun toShown(typed: String, offset: Int): Int {
        val length = digits(typed).length
        return offset + (1 until offset).count { dotBefore(it, length) }
    }

    /** The typed digit a place in [shown] belongs to; anywhere in the added zeros is the end. */
    fun toTyped(typed: String, offset: Int): Int =
        shown(typed).take(offset).count(Char::isDigit).coerceAtMost(typed.length)

    private fun digits(typed: String) = if (exact) typed else typed + "000"

    private fun dotBefore(index: Int, length: Int) = index > 0 && (length - index) % 3 == 0

    companion object {
        fun of(price: Long?) = PriceTyping(exact = price != null && price % 1000 != 0L)
    }
}
