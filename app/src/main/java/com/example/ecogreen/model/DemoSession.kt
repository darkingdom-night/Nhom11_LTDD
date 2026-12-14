package com.example.ecogreen.model

/** A selectable local demo persona. This is NOT authentication or authorization. */
enum class DemoRole(val id: String, val displayName: String) {
    CUSTOMER("customer", "Khách hàng"),
    SUPPLIER("supplier", "Nhà cung cấp"),
    ADMIN("admin", "Quản trị viên"),
    WAREHOUSE("warehouse", "Nhân viên kho"),
    DELIVERY("delivery", "Nhân viên giao hàng");

    companion object {
        fun fromId(id: String?): DemoRole? = entries.firstOrNull { it.id == id }
    }
}

data class DemoSession(val displayName: String, val role: DemoRole)
