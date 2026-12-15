package com.example.ecogreen.data

import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.example.ecogreen.model.*
import org.json.JSONArray
import org.json.JSONObject

class EcoDatabase(private val app: Context, file: String = "ecogreen.db",
                  private val legacy: String = "ecogreen_local") :
    SQLiteOpenHelper(app, file, null, 2) {

    override fun onConfigure(db: SQLiteDatabase) {
        db.setForeignKeyConstraintsEnabled(true)
    }

    override fun onCreate(db: SQLiteDatabase) {
        val script = app.assets.open("ecogreen.sql").bufferedReader().use { it.readText() }
        // Split between statements only, preserving trigger bodies.
        script.split("-- statement").map { it.trim() }
            .filter { it.isNotEmpty() && !it.startsWith("PRAGMA") }
            .forEach { db.execSQL(it) }
        importLegacy(db)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        check(oldVersion == 1 && newVersion == 2)
        val sql = app.assets.open("ecogreen.sql").bufferedReader().use { it.readText() }
        val statements = sql.split("-- statement").map { it.trim() }
            .filter { it.startsWith("CREATE TABLE users") || it.startsWith("INSERT INTO users") }
        check(statements.size == 6)
        statements.forEach { db.execSQL(it) }
    }

    fun sessionFor(username: String): DemoSession? =
        rows("SELECT username,role FROM users WHERE username=?",username) {
            DemoSession(getString(0),requireNotNull(DemoRole.fromId(getString(1))))
        }.singleOrNull()

    // ASCII demo passwords, PBKDF2-HMAC-SHA1 for Android API 24+.
    fun authenticate(username: String, password: CharArray): DemoSession? {
        val record = rows("SELECT salt,password_hash FROM users WHERE username=?",username) {
            getString(0) to getString(1)
        }.singleOrNull() ?: return null
        val salt = android.util.Base64.decode(record.first,android.util.Base64.DEFAULT)
        val expected = android.util.Base64.decode(record.second,android.util.Base64.DEFAULT)
        val spec = javax.crypto.spec.PBEKeySpec(password,salt,240000,160)
        return try {
            val actual = javax.crypto.SecretKeyFactory.getInstance("PBKDF2WithHmacSHA1")
                .generateSecret(spec).encoded
            if (java.security.MessageDigest.isEqual(actual,expected)) sessionFor(username) else null
        } finally {
            spec.clearPassword()
        }
    }

    private fun transaction(block: (SQLiteDatabase) -> Unit) {
        val db = writableDatabase
        db.beginTransaction()
        try {
            block(db)
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    private fun <T> rows(sql: String, vararg args: String, read: Cursor.() -> T): List<T> =
        readableDatabase.rawQuery(sql, arrayOf(*args)).use { c ->
            buildList { while (c.moveToNext()) add(c.read()) }
        }

    fun products() = rows("SELECT id,emoji,name,price,category,origin,description FROM products ORDER BY rowid") {
        Product(getString(0),getString(1),getString(2),getInt(3),getString(4),getString(5),getString(6))
    }
    fun stock(id: String) = rows("SELECT stock FROM products WHERE id=?",id) { getInt(0) }.firstOrNull() ?: 0

    fun setStock(id: String, kg: Int) {
        writableDatabase.execSQL("UPDATE products SET stock=? WHERE id=?", arrayOf(kg,id))
    }

    data class Receiver(val name: String, val phone: String, val address: String)
    fun receiver() = rows("SELECT name,phone,address FROM receiver WHERE id=1") {
        Receiver(getString(0),getString(1),getString(2))
    }.firstOrNull() ?: Receiver("","","")

    fun saveReceiver(r: Receiver, db: SQLiteDatabase = writableDatabase) {
        db.execSQL("INSERT OR REPLACE INTO receiver VALUES(1,?,?,?)", arrayOf(r.name,r.phone,r.address))
    }

    fun cart() = rows("SELECT product_id,quantity FROM cart") { getString(0) to getInt(1) }.toMap()
    fun favorites() = rows("SELECT product_id FROM favorites") { getString(0) }.toSet()

    fun saveCart(items: Map<String,Int>) = transaction { db ->
        db.delete("cart",null,null)
        items.forEach { (id,kg) -> db.execSQL("INSERT INTO cart VALUES(?,?)",arrayOf(id,kg)) }
    }

    fun saveFavorites(ids: Set<String>) = transaction { db ->
        db.delete("favorites",null,null)
        ids.forEach { db.execSQL("INSERT INTO favorites VALUES(?)",arrayOf(it)) }
    }

    data class Review(val name: String, val comment: String, val stars: Int)
    fun reviews(id: String) = rows("SELECT name,comment,stars FROM reviews WHERE product_id=? ORDER BY id DESC",id) {
        Review(getString(0),getString(1),getInt(2))
    }
    fun addReview(id: String, r: Review, db: SQLiteDatabase = writableDatabase) {
        db.execSQL("INSERT INTO reviews(product_id,name,comment,stars) VALUES(?,?,?,?)",
            arrayOf(id,r.name,r.comment,r.stars))
    }

    fun checkout(r: Receiver, note: String, time: String, expected: Map<String,Int>, total: Int) =
        transaction { db ->
            check(expected.isNotEmpty() && cart() == expected)
            val actual = rows("SELECT sum(price*quantity) FROM products JOIN cart ON id=product_id") { getLong(0) }.single()
            check(actual == total.toLong())
            saveReceiver(r,db)
            val orderId = db.compileStatement(
                "INSERT INTO orders(created_at,status,total,name,phone,address,note,stock_reserved) VALUES(?,'Đã tiếp nhận (mô phỏng)',?,?,?,?,?,1)"
            ).use { s ->
                s.bindString(1,time)
                s.bindLong(2,actual)
                s.bindString(3,r.name)
                s.bindString(4,r.phone)
                s.bindString(5,r.address)
                s.bindString(6,note)
                s.executeInsert()
            }
            db.execSQL("""INSERT INTO order_items(order_id,product_id,product_name,quantity,unit_price)
                SELECT ?,p.id,p.name,c.quantity,p.price FROM cart c JOIN products p ON p.id=c.product_id""",
                arrayOf(orderId))
            db.delete("cart",null,null)
        }

    fun orders(): List<LocalOrder> {
        val lines = rows("""SELECT i.order_id,i.product_id,i.product_name,p.emoji,i.quantity,i.unit_price
            FROM order_items i JOIN products p ON i.product_id=p.id ORDER BY i.rowid""") {
            getInt(0) to LocalOrderLine(getString(1),getString(2),getString(3),getInt(4),getInt(5))
        }.groupBy({ it.first }, { it.second })
        return rows("SELECT id,created_at,status,total,name,phone,address,note FROM orders ORDER BY id") {
            LocalOrder(getInt(0)-1,getString(1),getString(2),getInt(3),getString(4),
                getString(5),getString(6),getString(7),lines[getInt(0)].orEmpty())
        }
    }

    fun cancel(index: Int): Boolean = writableDatabase.compileStatement(
        "UPDATE orders SET status='Đã hủy (mô phỏng)',stock_reserved=0 WHERE id=? AND status='Đã tiếp nhận (mô phỏng)'"
    ).use { it.bindLong(1,index.toLong()+1); it.executeUpdateDelete()==1 }

    fun advance(index: Int, expected: String, next: String): Boolean =
        writableDatabase.compileStatement("UPDATE orders SET status=? WHERE id=? AND status=?").use {
            it.bindString(1,next)
            it.bindLong(2,index.toLong()+1)
            it.bindString(3,expected)
            it.executeUpdateDelete()==1
        }

    // Only on first creation. Imported stock already reflects prior reservations.
    private fun importLegacy(db: SQLiteDatabase) {
        val prefs = app.getSharedPreferences(legacy,Context.MODE_PRIVATE)
        fun value(key: String, fallback: String = "") = prefs.getString(key,fallback) ?: fallback
        fun list(key: String) = runCatching { JSONArray(value(key,"[]")) }.getOrDefault(JSONArray())
        val cart = runCatching { JSONObject(value("cart","{}")) }.getOrDefault(JSONObject())
        val fav = list("favorites")
        val ids = (0 until fav.length()).map { fav.optString(it) }.toSet()
        saveReceiver(Receiver(value("buyer_name"),value("buyer_phone"),value("buyer_address")),db)
        val products = db.rawQuery("SELECT id FROM products",null).use { c ->
            buildSet<String> { while (c.moveToNext()) add(c.getString(0)) }
        }
        for (id in products) {
            val stock = prefs.getInt("stock_$id",30).coerceIn(0,1_000_000)
            db.execSQL("UPDATE products SET stock=? WHERE id=?",arrayOf(stock,id))
            val kg = cart.optInt(id,0).coerceAtMost(DemoCartPolicy.MAX_KG_PER_PRODUCT)
            if (kg>0) db.execSQL("INSERT INTO cart VALUES(?,?)",arrayOf(id,kg))
            if (id in ids) db.execSQL("INSERT INTO favorites VALUES(?)",arrayOf(id))
            val reviews = list("reviews_$id")
            for (j in 0 until reviews.length()) {
                val v = reviews.optJSONObject(j) ?: continue
                addReview(id,Review(v.optString("name"),v.optString("comment"),v.optInt("stars",5).coerceIn(1,5)),db)
            }
        }
        val old = list("orders")
        for (i in 0 until old.length()) {
            val o = old.optJSONObject(i) ?: continue
            val key = i+1
            db.execSQL("INSERT INTO orders(id,created_at,status,total,name,phone,address,note,stock_reserved) VALUES(?,?,?,?,?,?,?,?,0)",
                arrayOf(key,o.optString("time"),o.optString("status"),o.optInt("total").coerceAtLeast(0),
                    o.optString("name"),o.optString("phone"),o.optString("address"),o.optString("note")))
            val items = o.optJSONArray("items") ?: JSONArray()
            for (j in 0 until items.length()) {
                val line = items.optJSONObject(j) ?: continue
                val kg = line.optInt("quantity")
                if (kg>0) db.execSQL("INSERT OR IGNORE INTO order_items SELECT ?,id,name,?,price FROM products WHERE id=?",
                    arrayOf(key,kg,line.optString("id")))
            }
            if (o.optBoolean("stockReserved",false)) {
                db.execSQL("UPDATE orders SET stock_reserved=1 WHERE id=?",arrayOf(key))
            }
        }
    }
}
