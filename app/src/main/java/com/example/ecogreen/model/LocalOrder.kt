package com.example.ecogreen.model

/** Snapshot of an order stored locally, using SQLite order id minus one for UI compatibility. */
data class LocalOrder(
    val index: Int,
    val time: String,
    val status: String,
    val total: Int,
    val name: String,
    val phone: String,
    val address: String,
    val note: String,
    val items: List<LocalOrderLine>
)

data class LocalOrderLine(
    val productId: String,
    val productName: String,
    val emoji: String,
    val quantity: Int,
    val price: Int
)
