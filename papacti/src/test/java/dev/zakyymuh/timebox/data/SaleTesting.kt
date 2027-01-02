package dev.zakyymuh.timebox.data

import dev.zakyymuh.timebox.core.collection.Offer

/** Prices a plant and puts it up as Basic, or takes it off sale. */
suspend fun SaleRepository.setForSale(id: Long, forSale: Boolean, askingPrice: Long?) {
    if (forSale) {
        setPrice(id, askingPrice)
        list(mapOf(id to 0), Offer.Basic)
    } else {
        unlist(listOf(id))
    }
}
