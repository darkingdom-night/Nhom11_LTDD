package com.example.ecogreen.model

/** Local UI workflow rules for classroom demonstration, NOT a security boundary. */
object DemoPolicy {
    private const val RECEIVED = "Đã tiếp nhận (mô phỏng)"
    private const val PREPARING = "Đang chuẩn bị (mô phỏng)"
    private const val SHIPPING = "Đang giao (mô phỏng)"
    private const val DELIVERED = "Đã giao (mô phỏng)"

    fun canCheckout(role: DemoRole?): Boolean = role == DemoRole.CUSTOMER

    fun canEditStock(role: DemoRole?): Boolean = role == DemoRole.SUPPLIER || role == DemoRole.ADMIN

    fun canManageAllOrders(role: DemoRole?): Boolean = role == DemoRole.ADMIN

    fun canTransition(role: DemoRole?, expected: String, next: String): Boolean {
        val validStep = when (expected) {
            RECEIVED -> next == PREPARING
            PREPARING -> next == SHIPPING
            SHIPPING -> next == DELIVERED
            else -> false
        }
        if (!validStep) return false
        return when (role) {
            DemoRole.ADMIN -> true
            DemoRole.WAREHOUSE -> expected == RECEIVED || expected == PREPARING
            DemoRole.DELIVERY -> expected == SHIPPING
            else -> false
        }
    }
}
