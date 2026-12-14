package com.example.ecogreen.model

/** Dòng sản phẩm trong giỏ hàng trên thiết bị. Số lượng tính bằng kg. */
data class CartLine(val product: Product, val quantity: Int)
