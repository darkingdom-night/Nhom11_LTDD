package com.example.ecogreen.model

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assert.assertEquals
import org.junit.Test

class DemoPolicyTest {
    @Test fun demoRoleParsing() {
        assertEquals(DemoRole.CUSTOMER, DemoRole.fromId("customer"))
        assertEquals(null, DemoRole.fromId("unknown"))
    }

    @Test fun customerCanCheckoutButSupplierCannot() {
        assertTrue(DemoPolicy.canCheckout(DemoRole.CUSTOMER))
        assertFalse(DemoPolicy.canCheckout(DemoRole.SUPPLIER))
    }

    @Test fun supplierCanEditStockButCustomerCannot() {
        assertTrue(DemoPolicy.canEditStock(DemoRole.SUPPLIER))
        assertTrue(DemoPolicy.canEditStock(DemoRole.ADMIN))
        assertFalse(DemoPolicy.canEditStock(DemoRole.CUSTOMER))
    }

    @Test fun warehouseAndDeliveryCannotSkipStates() {
        assertTrue(DemoPolicy.canTransition(DemoRole.WAREHOUSE,
            "Đã tiếp nhận (mô phỏng)", "Đang chuẩn bị (mô phỏng)"))
        assertFalse(DemoPolicy.canTransition(DemoRole.WAREHOUSE,
            "Đã tiếp nhận (mô phỏng)", "Đã giao (mô phỏng)"))
        assertTrue(DemoPolicy.canTransition(DemoRole.DELIVERY,
            "Đang giao (mô phỏng)", "Đã giao (mô phỏng)"))
        assertFalse(DemoPolicy.canTransition(DemoRole.DELIVERY,
            "Đã tiếp nhận (mô phỏng)", "Đang chuẩn bị (mô phỏng)"))
        assertFalse(DemoPolicy.canTransition(DemoRole.ADMIN,
            "Đã hủy (mô phỏng)", "Đã giao (mô phỏng)"))
    }
}
