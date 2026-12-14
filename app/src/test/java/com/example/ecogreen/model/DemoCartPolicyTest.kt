package com.example.ecogreen.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DemoCartPolicyTest {
    @Test fun cannotAddBeyondAvailableStock() {
        assertEquals(2, DemoCartPolicy.remainingToAdd(5, 3))
        assertTrue(DemoCartPolicy.canAdd(5, 3, 2))
        assertFalse(DemoCartPolicy.canAdd(5, 3, 3))
    }

    @Test fun capsQuantitiesAtSafeDemoLimit() {
        assertEquals(1, DemoCartPolicy.remainingToAdd(1000000, 99))
        assertFalse(DemoCartPolicy.canAdd(1000000, 100, 1))
        assertFalse(DemoCartPolicy.canAdd(5, 0, 0))
    }

    @Test fun handlesInvalidOrEmptyStock() {
        assertEquals(0, DemoCartPolicy.remainingToAdd(-10, 0))
        assertEquals(0, DemoCartPolicy.remainingToAdd(0, 0))
        assertFalse(DemoCartPolicy.canAdd(-1, 0, 1))
    }
}
