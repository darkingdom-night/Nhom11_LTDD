package com.example.ecogreen.model

/** Pure rules for the offline classroom demo. Units are whole kg (not fractional). */
object DemoCartPolicy {
    // Bounds demo totals and prevents excessive quantities from accidentally overflowing Int money.
    const val MAX_KG_PER_PRODUCT = 100

    fun remainingToAdd(stockKg: Int, quantityAlreadyInCart: Int): Int =
        (minOf(stockKg.coerceAtLeast(0), MAX_KG_PER_PRODUCT) -
            quantityAlreadyInCart.coerceAtLeast(0)).coerceAtLeast(0)

    fun canAdd(stockKg: Int, alreadyInCart: Int, addKg: Int): Boolean =
        addKg > 0 && addKg <= remainingToAdd(stockKg, alreadyInCart)
}
