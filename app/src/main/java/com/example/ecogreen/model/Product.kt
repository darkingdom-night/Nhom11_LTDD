package com.example.ecogreen.model

data class Product(
    val id: String,
    val emoji: String,
    val name: String,
    val price: Int,
    val category: String,
    val origin: String,
    val description: String
)
