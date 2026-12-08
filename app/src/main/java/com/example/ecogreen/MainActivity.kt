package com.example.ecogreen

import android.os.Bundle
import android.content.Context
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import org.json.JSONArray
import org.json.JSONObject

/** EcoGreen – bản demo cuối kỳ. Dữ liệu lưu cục bộ bằng SharedPreferences. */
class MainActivity : AppCompatActivity() {
    private val products = listOf(
        Product("CT01", "Cà chua Đà Lạt", 35000, "Đà Lạt, Lâm Đồng", "Cà chua tươi, canh tác theo quy trình an toàn."),
        Product("XL02", "Xà lách búp", 25000, "Đà Lạt, Lâm Đồng", "Xà lách xanh tươi, thu hoạch trong ngày."),
        Product("CR03", "Cà rốt hữu cơ", 29000, "Đơn Dương, Lâm Đồng", "Cà rốt giòn ngọt, truy xuất nguồn gốc rõ ràng."),
        Product("BR04", "Bí đỏ", 32000, "Gia Lai", "Bí đỏ tuyển chọn từ nông hộ địa phương.")
    )
    private lateinit var content: LinearLayout
    private val cart = mutableMapOf<String, Int>()
    private var current = "home"
    private var chosen = "CT01"
    private val prefs by lazy { getSharedPreferences("ecogreen_local", Context.MODE_PRIVATE) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        content = findViewById(R.id.content)
        restoreCart()
        showHome()
    }
    private fun screen(title: String) {
        content.removeAllViews()
        findViewById<TextView>(R.id.toolbarTitle).text = title
        findViewById<Button>(R.id.homeTab).setOnClickListener { showHome() }
        findViewById<Button>(R.id.cartTab).setOnClickListener { showCart() }
        findViewById<Button>(R.id.ordersTab).setOnClickListener { showOrders() }
    }
    private fun text(s: String, large: Boolean = false): TextView = TextView(this).apply {
        text = s; textSize = if (large) 19f else 15f
        setTextColor(android.graphics.Color.rgb(32, 67, 43))
        setPadding(12, 12, 12, 12)
    }
    private fun action(label: String, click: () -> Unit) {
        content.addView(Button(this).apply { text = label; isAllCaps = false; setOnClickListener { click() } })
    }
    private fun item(p: Product) {
        content.addView(text("${p.name}   •   ${p.price} đ/kg", true).apply { setOnClickListener { showDetail(p.id) } })
        content.addView(text(p.origin))
        action("Xem chi tiết ${p.name}") { showDetail(p.id) }
        action("+ Thêm vào giỏ") { addCart(p.id) }
    }
    private fun showHome(query: String = "") {
        current = "home"; screen("EcoGreen • Nông sản sạch")
        content.addView(text("Tươi sạch từ nông trại đến bàn ăn", true))
        val search = EditText(this).apply { hint = "Tìm kiếm nông sản"; setSingleLine(true); setText(query) }
        content.addView(search)
        action("Tìm kiếm") { showHome(search.text.toString().trim()) }
        val filtered = products.filter { it.name.contains(query, true) || it.origin.contains(query, true) }
        if (filtered.isEmpty()) content.addView(text("Không tìm thấy sản phẩm phù hợp"))
        filtered.forEach { item(it) }
    }
    private fun showDetail(id: String) {
        chosen = id; current = "detail"; screen("Chi tiết nông sản")
        val p = products.first { it.id == id }
        content.addView(text(p.name, true)); content.addView(text("Giá: ${p.price} đ/kg"))
        content.addView(text("Xuất xứ: ${p.origin}")); content.addView(text(p.description))
        action("🌱 Xem nguồn gốc & quy trình sản xuất") { showTrace() }
        action("+ Thêm vào giỏ hàng") { addCart(id) }
        action("← Quay về danh sách") { showHome() }
    }
    private fun showTrace() {
        current = "trace"; screen("Truy xuất nguồn gốc")
        val p = products.first { it.id == chosen }
        content.addView(text("Nông sản: ${p.name}", true))
        content.addView(text("Vùng trồng: ${p.origin}"))
        listOf("1. Gieo trồng", "2. Chăm sóc", "3. Thu hoạch & sơ chế", "4. Đóng gói & vận chuyển").forEach { stage ->
            action(stage) { content.addView(text("$stage — Dữ liệu minh họa phục vụ báo cáo cuối kỳ.")) }
        }
        action("← Về chi tiết nông sản") { showDetail(chosen) }
    }
    private fun addCart(id: String) {
        cart[id] = (cart[id] ?: 0) + 1; saveCart()
        Toast.makeText(this, "Đã thêm vào giỏ hàng", Toast.LENGTH_SHORT).show()
    }
    private fun showCart() {
        current = "cart"; screen("Giỏ hàng")
        if (cart.isEmpty()) { content.addView(text("Giỏ hàng đang trống")); return }
        var total = 0
        cart.toMap().forEach { (id, quantity) ->
            val p = products.firstOrNull { it.id == id } ?: return@forEach
            total += p.price * quantity
            content.addView(text("${p.name} • $quantity kg • ${p.price * quantity} đ", true))
            action("− Bớt 1") { if (quantity <= 1) cart.remove(id) else cart[id] = quantity - 1; saveCart(); showCart() }
            action("+ Thêm 1") { addCart(id); showCart() }
        }
        content.addView(text("Tổng cộng: $total đ", true))
        action("Đặt hàng (mô phỏng)") {
            val orders = JSONArray(prefs.getString("orders", "[]"))
            orders.put(JSONObject().put("time", java.text.SimpleDateFormat("dd/MM/yyyy HH:mm", java.util.Locale.getDefault()).format(java.util.Date())).put("total", total).put("status", "Đã tiếp nhận (mô phỏng)"))
            prefs.edit().putString("orders", orders.toString()).apply()
            cart.clear(); saveCart(); showOrders()
            Toast.makeText(this, "Đặt hàng thành công (mô phỏng)", Toast.LENGTH_LONG).show()
        }
    }
    private fun showOrders() {
        current = "orders"; screen("Đơn hàng của tôi")
        val orders = JSONArray(prefs.getString("orders", "[]"))
        if (orders.length() == 0) content.addView(text("Chưa có đơn hàng"))
        for (i in orders.length() - 1 downTo 0) {
            val o = orders.getJSONObject(i)
            content.addView(text("Đơn #${i + 1} • ${o.optString("time")}", true))
            content.addView(text("${o.optInt("total")} đ • ${o.optString("status")}"))
        }
    }
    private fun saveCart() { prefs.edit().putString("cart", JSONObject(cart as Map<*, *>).toString()).apply() }
    private fun restoreCart() {
        val json = JSONObject(prefs.getString("cart", "{}"))
        json.keys().forEach { id -> cart[id] = json.optInt(id) }
    }
    override fun onBackPressed() {
        when (current) { "trace" -> showDetail(chosen); "detail", "cart", "orders" -> showHome(); else -> super.onBackPressed() }
    }
    data class Product(val id: String, val name: String, val price: Int, val origin: String, val description: String)
}
