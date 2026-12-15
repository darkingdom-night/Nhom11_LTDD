package com.example.ecogreen

import android.content.Context
import android.database.sqlite.SQLiteConstraintException
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.ecogreen.data.EcoDatabase
import org.junit.*
import org.junit.Assert.*
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class EcoDatabaseTest {
    private val app = InstrumentationRegistry.getInstrumentation().targetContext
    private val file = "test_eco.db"
    private val legacy = "test_eco_prefs"
    private val prefs = app.getSharedPreferences(legacy,Context.MODE_PRIVATE)
    private val buyer = EcoDatabase.Receiver("Demo","0000000000","A")
    private fun open() = EcoDatabase(app,file,legacy)

    @Before @After fun reset() {
        app.deleteDatabase(file)
        prefs.edit().clear().commit()
    }

    @Test fun checkoutAndCancelOnce() {
        open().use { db ->
            assertEquals(8,db.products().size)
            db.saveCart(mapOf("CT01" to 2))
            db.checkout(buyer,"","today",db.cart(),70000)
            assertEquals(28,db.stock("CT01"))
            assertTrue(db.cart().isEmpty())
        }
        open().use { db ->
            assertEquals(35000,db.orders().single().items.single().price)
            assertEquals(buyer,db.receiver())
            assertTrue(db.cancel(0))
            assertFalse(db.cancel(0))
            assertEquals(30,db.stock("CT01"))
        }
    }

    @Test fun rollbackOnShortage() {
        open().use { db ->
            db.saveCart(mapOf("CT01" to 2,"XL02" to 31))
            try {
                db.checkout(buyer,"","today",db.cart(),845000)
                fail("Expected stock constraint")
            } catch (_: SQLiteConstraintException) {
                assertEquals(30,db.stock("CT01"))
                assertEquals(2,db.cart().size)
                assertTrue(db.orders().isEmpty())
            }
        }
    }

    @Test fun migrateOnce() {
        prefs.edit().putInt("stock_CT01",28).putString("cart","""{"XL02":3}""")
            .putString("orders","""[{"status":"Đã tiếp nhận (mô phỏng)","total":70000,"stockReserved":true,"items":[{"id":"CT01","quantity":2}]}]""").commit()
        open().use { db ->
            assertEquals(28,db.stock("CT01"))
            assertEquals(mapOf("XL02" to 3),db.cart())
            assertTrue(db.cancel(0))
        }
        open().use { db ->
            assertEquals(30,db.stock("CT01"))
            assertEquals(1,db.orders().size)
            assertFalse(db.cancel(0))
        }
    }
    @Test fun loginWithSeededUsers() {
        open().use { db ->
            val roles = mapOf("customer" to "customer", "admin" to "admin",
                "warehouse" to "warehouse", "shipper" to "delivery", "supplier" to "supplier")
            for ((user,role) in roles) {
                assertEquals(role,db.authenticate(user,"Eco@123456".toCharArray())?.role?.id)
                assertNull(db.authenticate(user,"wrong".toCharArray()))
            }
            assertNull(db.authenticate("unknown","Eco@123456".toCharArray()))
        }
    }

    @Test fun upgradePreservesCart() {
        open().use { db ->
            db.saveCart(mapOf("CT01" to 2))
            db.writableDatabase.execSQL("DROP TABLE users")
            db.writableDatabase.version = 1
        }
        open().use { db ->
            assertEquals(mapOf("CT01" to 2),db.cart())
            assertEquals("admin",db.sessionFor("admin")?.role?.id)
        }
    }
}
