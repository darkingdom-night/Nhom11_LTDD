package com.example.ecogreen

import android.content.Context
import android.graphics.Color
import android.os.Bundle
import android.view.ViewGroup
import android.widget.*
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import com.example.ecogreen.databinding.ActivityMainBinding
import org.json.JSONArray
import org.json.JSONObject
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** EcoGreen: demo mua nông sản, dữ liệu cục bộ, không có thanh toán thật. */
class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private val prefs by lazy { getSharedPreferences("ecogreen_local", Context.MODE_PRIVATE) }
    private val products = listOf(
        Product("CT01", "🍅", "Cà chua Đà Lạt", 35000, "Rau củ", "Đà Lạt, Lâm Đồng", "Cà chua tươi, canh tác theo quy trình an toàn."),
        Product("XL02", "🥬", "Xà lách búp", 25000, "Rau lá", "Đà Lạt, Lâm Đồng", "Xà lách xanh, thu hoạch trong ngày."),
        Product("CR03", "🥕", "Cà rốt hữu cơ", 29000, "Rau củ", "Đơn Dương, Lâm Đồng", "Cà rốt giòn ngọt, có thông tin vùng trồng."),
        Product("BR04", "🎃", "Bí đỏ", 32000, "Rau củ", "Gia Lai", "Bí đỏ tuyển chọn từ nông hộ địa phương."),
        Product("DL05", "🍓", "Dâu tây", 89000, "Trái cây", "Đà Lạt, Lâm Đồng", "Dâu tây tươi, đóng hộp theo lô."),
        Product("BC06", "🥦", "Bông cải xanh", 42000, "Rau lá", "Đơn Dương, Lâm Đồng", "Bông cải xanh chọn lọc."),
        Product("CH07", "🍊", "Cam sành", 39000, "Trái cây", "Vĩnh Long", "Cam sành theo mùa, vị chua ngọt."),
        Product("KT08", "🥔", "Khoai tây", 31000, "Rau củ", "Đà Lạt, Lâm Đồng", "Khoai tây tươi, phù hợp nhiều món ăn.")
    )
    private val cart = mutableMapOf<String, Int>()
    private val favorites = mutableSetOf<String>()
    private var current = "home"
    private var chosen = "CT01"
    private var lastQuery = ""
    private fun money(n: Int) = NumberFormat.getNumberInstance(Locale("vi", "VN")).format(n) + " đ"
    private val content get() = binding.content

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        restore()
        showHome()
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                when (current) {
                    "trace" -> showDetail(chosen)
                    "checkout" -> showCart()
                    "order_detail" -> showOrders()
                    "reviews" -> showDetail(chosen)
                    "manage", "roles", "supplier", "admin", "warehouse", "delivery", "inventory" -> showProfile()
                    "detail", "cart", "orders", "profile", "favorites" -> showHome(lastQuery)
                    else -> { isEnabled = false; onBackPressedDispatcher.onBackPressed() }
                }
            }
        })
    }

    private fun screen(title: String) {
        content.removeAllViews()
        binding.toolbarTitle.text = title
        binding.homeTab.setOnClickListener { showHome() }
        binding.cartTab.setOnClickListener { showCart() }
        binding.ordersTab.setOnClickListener { showOrders() }
        binding.profileTab.setOnClickListener { showProfile() }
    }

    private fun text(s: String, big: Boolean = false): TextView = TextView(this).apply {
        text = s
        textSize = if (big) 20f else 15f
        setTextColor(Color.rgb(28, 64, 43))
        setPadding(10, 12, 10, 12)
        if (big) setTypeface(null, android.graphics.Typeface.BOLD)
    }
    private fun action(label: String, click: () -> Unit) {
        content.addView(Button(this).apply {
            text = label; isAllCaps = false
            setTextColor(Color.WHITE)
            backgroundTintList = android.content.res.ColorStateList.valueOf(Color.rgb(38, 123, 69))
            setOnClickListener { click() }
        })
    }
    private fun field(hintText: String, value: String = ""): EditText = EditText(this).apply {
        hint = hintText; setText(value); setSingleLine(true)
        textSize = 15f
        setPadding(16, 14, 16, 14)
        content.addView(this)
    }
    private fun notice(message: String) = Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    private fun product(id: String) = products.firstOrNull { it.id == id }

    private fun item(p: Product) {
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(14, 12, 14, 12)
            setBackgroundColor(Color.WHITE)
            val lp = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            lp.bottomMargin = 14
            layoutParams = lp
            elevation = 3f
        }
        card.addView(text("${p.emoji}  ${p.name}", true).apply { setOnClickListener { showDetail(p.id) } })
        card.addView(text("${money(p.price)}/kg  ·  ${p.category}"))
        card.addView(text("📍 ${p.origin}"))
        val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        val detail = Button(this).apply { text = "Chi tiết"; isAllCaps = false; setOnClickListener { showDetail(p.id) } }
        val add = Button(this).apply { text = "+ Giỏ"; isAllCaps = false; setOnClickListener { addCart(p.id) } }
        row.addView(detail, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        row.addView(add, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        card.addView(row)
        content.addView(card)
    }

    private fun showHome(query: String = "", category: String = "Tất cả") {
        current = "home"; lastQuery = query
        screen("🌿 EcoGreen")
        content.addView(text("Tươi sạch từ nông trại đến bàn ăn", true))
        content.addView(text("Nông sản địa phương · Thông tin vùng trồng · Đặt hàng dễ dàng"))
        val search = field("Tìm nông sản, vùng trồng...", query)
        action("🔎 Tìm kiếm") { showHome(search.text.toString().trim(), category) }
        val categories = listOf("Tất cả", "Rau lá", "Rau củ", "Trái cây")
        val spinner = Spinner(this)
        spinner.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, categories)
        spinner.setSelection(categories.indexOf(category).coerceAtLeast(0))
        content.addView(text("Danh mục", true)); content.addView(spinner)
        action("Áp dụng bộ lọc") { showHome(search.text.toString().trim(), spinner.selectedItem.toString()) }
        action("♡ Sản phẩm yêu thích (${favorites.size})") { showFavorites() }
        val filtered = products.filter { (category == "Tất cả" || it.category == category) &&
            (it.name.contains(query, true) || it.origin.contains(query, true)) }
        content.addView(text("Nông sản (${filtered.size})", true))
        if (filtered.isEmpty()) content.addView(text("Không tìm thấy sản phẩm phù hợp."))
        filtered.forEach(::item)
    }

    private fun showDetail(id: String) {
        val p = product(id) ?: return
        chosen = id; current = "detail"; screen("Chi tiết nông sản")
        content.addView(text("${p.emoji}  ${p.name}", true))
        content.addView(text("Giá bán: ${money(p.price)}/kg"))
        content.addView(text("Danh mục: ${p.category}"))
        content.addView(text("Xuất xứ: ${p.origin}"))
        content.addView(text(p.description))
        action(if (id in favorites) "♥ Bỏ yêu thích" else "♡ Thêm yêu thích") {
            if (!favorites.add(id)) favorites.remove(id)
            saveFavorites(); showDetail(id)
        }
        action("🌱 Truy xuất nguồn gốc") { showTrace() }
        action("+ Thêm 1 kg vào giỏ") { addCart(id) }
        action("⭐ Xem / viết đánh giá (mô phỏng)") { showReviews(id) }
        action("🛒 Xem giỏ hàng") { showCart() }
        action("← Quay lại mua sắm") { showHome(lastQuery) }
    }

    private fun showTrace() {
        current = "trace"; screen("Truy xuất nguồn gốc")
        val p = product(chosen) ?: return
        content.addView(text("${p.emoji} ${p.name}", true))
        content.addView(text("Mã lô minh họa: EG-${p.id}-2026"))
        content.addView(text("Vùng trồng: ${p.origin}"))
        content.addView(text("Lưu ý: Đây là dữ liệu minh họa, không phải chứng nhận kiểm định thật."))
        listOf("🌱 Gieo trồng", "💧 Chăm sóc", "🧺 Thu hoạch & sơ chế", "📦 Đóng gói & vận chuyển").forEachIndexed { index, stage ->
            content.addView(text("${index + 1}. $stage", true))
            content.addView(text("Quy trình mẫu phục vụ bài tập EcoGreen; thời gian và chứng từ chưa được xác thực."))
        }
        action("← Về sản phẩm") { showDetail(chosen) }
    }

    private fun showFavorites() {
        current = "favorites"; screen("Sản phẩm yêu thích")
        val list = products.filter { it.id in favorites }
        if (list.isEmpty()) content.addView(text("Bạn chưa lưu sản phẩm nào."))
        list.forEach(::item)
    }

    private fun addCart(id: String) {
        cart[id] = (cart[id] ?: 0) + 1
        saveCart(); notice("Đã thêm vào giỏ hàng")
    }
    private fun cartTotal(): Int = cart.entries.sumOf { (id, count) -> (product(id)?.price ?: 0) * count }
    private fun showCart() {
        current = "cart"; screen("🛒 Giỏ hàng")
        if (cart.isEmpty()) { content.addView(text("Giỏ hàng đang trống.")); action("Mua sắm ngay") { showHome() }; return }
        cart.toMap().forEach { (id, quantity) ->
            val p = product(id) ?: return@forEach
            content.addView(text("${p.emoji} ${p.name}", true))
            content.addView(text("$quantity kg × ${money(p.price)} = ${money(quantity * p.price)}"))
            action("− Bớt 1 kg") {
                if (quantity <= 1) cart.remove(id) else cart[id] = quantity - 1
                saveCart(); showCart()
            }
            action("+ Thêm 1 kg") { addCart(id); showCart() }
        }
        content.addView(text("Tạm tính: ${money(cartTotal())}", true))
        action("Tiến hành đặt hàng") { showCheckout() }
    }

    private fun showCheckout() {
        if (cart.isEmpty()) { showCart(); return }
        current = "checkout"; screen("Thông tin nhận hàng")
        content.addView(text("Đơn hàng: ${money(cartTotal())}", true))
        val name = field("Họ và tên người nhận", prefs.getString("buyer_name", "") ?: "")
        val phone = field("Số điện thoại", prefs.getString("buyer_phone", "") ?: "")
        val address = field("Địa chỉ giao hàng", prefs.getString("buyer_address", "") ?: "")
        val note = field("Ghi chú (không bắt buộc)")
        content.addView(text("Phương thức thanh toán: Tiền mặt khi nhận hàng (mô phỏng)"))
        action("Xác nhận đặt hàng") {
            val n = name.text.toString().trim(); val ph = phone.text.toString().trim(); val ad = address.text.toString().trim()
            if (n.isBlank() || !ph.matches(Regex("[0-9]{10,11}")) || ad.isBlank()) {
                notice("Nhập tên, số điện thoại 10–11 số và địa chỉ.")
                return@action
            }
            prefs.edit().putString("buyer_name", n).putString("buyer_phone", ph).putString("buyer_address", ad).apply()
            val orders = JSONArray(prefs.getString("orders", "[]") ?: "[]")
            val items = JSONArray()
            cart.forEach { (id, quantity) -> items.put(JSONObject().put("id", id).put("quantity", quantity)) }
            val order = JSONObject().put("time", SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date()))
                .put("total", cartTotal()).put("status", "Đã tiếp nhận (mô phỏng)")
                .put("name", n).put("phone", ph).put("address", ad).put("note", note.text.toString()).put("items", items)
            orders.put(order)
            prefs.edit().putString("orders", orders.toString()).apply()
            cart.clear(); saveCart(); notice("Đặt hàng mô phỏng thành công!"); showOrders()
        }
    }

    private fun showOrders() {
        current = "orders"; screen("📦 Đơn hàng của tôi")
        val orders = JSONArray(prefs.getString("orders", "[]") ?: "[]")
        if (orders.length() == 0) { content.addView(text("Bạn chưa có đơn hàng.")); return }
        for (i in orders.length() - 1 downTo 0) {
            val o = orders.optJSONObject(i) ?: continue
            content.addView(text("Đơn #${i + 1} · ${o.optString("time")}", true))
            content.addView(text("${money(o.optInt("total"))} · ${o.optString("status")}"))
            if (o.has("address")) content.addView(text("Giao đến: ${o.optString("address")}"))
            action("Xem chi tiết đơn #${i + 1}") { showOrderDetail(i) }
            val items = o.optJSONArray("items")
            if (items != null) for (j in 0 until items.length()) {
                val entry = items.optJSONObject(j) ?: continue
                val p = product(entry.optString("id"))
                content.addView(text("• ${p?.name ?: entry.optString("id")} × ${entry.optInt("quantity")} kg"))
            }
        }
    }

    private fun showProfile() {
        current = "profile"; screen("👤 Tài khoản")
        content.addView(text("Thông tin người mua", true))
        val name = field("Họ tên", prefs.getString("buyer_name", "") ?: "")
        val phone = field("Số điện thoại", prefs.getString("buyer_phone", "") ?: "")
        val address = field("Địa chỉ nhận hàng", prefs.getString("buyer_address", "") ?: "")
        action("Lưu thông tin") {
            prefs.edit().putString("buyer_name", name.text.toString().trim())
                .putString("buyer_phone", phone.text.toString().trim())
                .putString("buyer_address", address.text.toString().trim()).apply()
            notice("Đã lưu thông tin trên thiết bị")
        }
        action("♡ Sản phẩm yêu thích") { showFavorites() }
        action("📦 Lịch sử đơn hàng") { showOrders() }
        action("🧑‍🌾 Trung tâm vận hành (demo)") { showRoles() }
        action("📦 Quản lý đơn hàng (demo cũ)") { showManageOrders() }
        content.addView(text("Dữ liệu chỉ được lưu trên thiết bị này. Không có đăng nhập, thanh toán hay vận chuyển thật."))
    }


    // GIAI ĐOẠN 3: XEM ĐƠN, HỦY ĐƠN, MUA LẠI VÀ ĐÁNH GIÁ CỤC BỘ
    private fun readOrders(): JSONArray = JSONArray(prefs.getString("orders", "[]") ?: "[]")

    private fun showOrderDetail(index: Int) {
        val orders = readOrders()
        val order = orders.optJSONObject(index) ?: run { showOrders(); return }
        current = "order_detail"
        screen("Đơn hàng #${index + 1}")
        content.addView(text("Ngày đặt: ${order.optString("time")}", true))
        content.addView(text("Trạng thái: ${order.optString("status")}"))
        content.addView(text("Người nhận: ${order.optString("name", "Chưa có")}"))
        content.addView(text("Điện thoại: ${order.optString("phone", "Chưa có")}"))
        content.addView(text("Địa chỉ: ${order.optString("address", "Chưa có")}"))
        content.addView(text("Ghi chú: ${order.optString("note", "")}"))
        val items = order.optJSONArray("items") ?: JSONArray()
        for (j in 0 until items.length()) {
            val entry = items.optJSONObject(j) ?: continue
            val p = product(entry.optString("id"))
            content.addView(text("${p?.emoji ?: "🌿"} ${p?.name ?: entry.optString("id")} × ${entry.optInt("quantity")} kg"))
        }
        content.addView(text("Tổng tiền: ${money(order.optInt("total"))}", true))
        if (order.optString("status") == "Đã tiếp nhận (mô phỏng)") {
            action("Hủy đơn hàng") {
                android.app.AlertDialog.Builder(this)
                    .setTitle("Xác nhận hủy đơn")
                    .setMessage("Bạn có muốn hủy đơn #${index + 1} không?")
                    .setNegativeButton("Không", null)
                    .setPositiveButton("Hủy đơn") { _, _ ->
                        order.put("status", "Đã hủy (mô phỏng)")
                        prefs.edit().putString("orders", orders.toString()).apply()
                        notice("Đã hủy đơn")
                        showOrderDetail(index)
                    }.show()
            }
        }
        if (items.length() > 0) action("Mua lại các sản phẩm") {
            for (j in 0 until items.length()) {
                val entry = items.optJSONObject(j) ?: continue
                val id = entry.optString("id")
                if (product(id) != null) cart[id] = (cart[id] ?: 0) + entry.optInt("quantity", 0)
            }
            saveCart()
            showCart()
        }
        action("← Danh sách đơn hàng") { showOrders() }
    }

    private fun showReviews(id: String) {
        val p = product(id) ?: return
        chosen = id
        current = "reviews"
        screen("Đánh giá ${p.name}")
        content.addView(text("⭐ Đánh giá từ người dùng trên thiết bị này", true))
        content.addView(text("Đánh giá là dữ liệu minh họa cục bộ, không được xác minh mua hàng."))
        val reviews = JSONArray(prefs.getString("reviews_$id", "[]") ?: "[]")
        for (i in reviews.length() - 1 downTo 0) {
            val review = reviews.optJSONObject(i) ?: continue
            content.addView(text("${"★".repeat(review.optInt("stars", 5).coerceIn(1, 5))}  ${review.optString("name", "Khách hàng")}", true))
            content.addView(text(review.optString("comment")))
        }
        val name = field("Tên người đánh giá", prefs.getString("buyer_name", "") ?: "")
        content.addView(text("Chọn số sao"))
        val rating = Spinner(this)
        rating.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, listOf("5 sao", "4 sao", "3 sao", "2 sao", "1 sao"))
        content.addView(rating)
        val comment = field("Nhận xét của bạn")
        action("Gửi đánh giá") {
            val n = name.text.toString().trim()
            val c = comment.text.toString().trim()
            if (n.isBlank() || c.isBlank()) { notice("Vui lòng nhập tên và nhận xét"); return@action }
            reviews.put(JSONObject().put("name", n).put("comment", c).put("stars", 5 - rating.selectedItemPosition))
            prefs.edit().putString("reviews_$id", reviews.toString()).apply()
            showReviews(id)
        }
        action("← Về sản phẩm") { showDetail(id) }
    }

    // Vai trò quản lý chỉ mô phỏng quy trình trên cùng thiết bị, không có xác thực tài khoản.
    private fun showManageOrders() {
        current = "manage"
        screen("Quản lý đơn (demo)")
        content.addView(text("Dành cho trình diễn quy trình xử lý đơn hàng", true))
        content.addView(text("Không có phân quyền hay đồng bộ nhiều thiết bị."))
        val orders = readOrders()
        if (orders.length() == 0) content.addView(text("Chưa có đơn hàng để xử lý."))
        for (i in orders.length() - 1 downTo 0) {
            val order = orders.optJSONObject(i) ?: continue
            content.addView(text("Đơn #${i + 1} · ${money(order.optInt("total"))}", true))
            content.addView(text("${order.optString("name")} · ${order.optString("status")}"))
            val status = order.optString("status")
            val next = when (status) {
                "Đã tiếp nhận (mô phỏng)" -> "Đang chuẩn bị (mô phỏng)"
                "Đang chuẩn bị (mô phỏng)" -> "Đang giao (mô phỏng)"
                "Đang giao (mô phỏng)" -> "Đã giao (mô phỏng)"
                else -> null
            }
            if (next != null) action("Chuyển sang: $next") {
                order.put("status", next)
                prefs.edit().putString("orders", orders.toString()).apply()
                showManageOrders()
            }
        }
        action("← Về tài khoản") { showProfile() }
    }


    // GIAI ĐOẠN 4: CÁC VAI TRÒ MÔ PHỎNG TRÊN CÙNG THIẾT BỊ
    private fun showRoles() {
        current = "roles"; screen("Trung tâm vận hành")
        content.addView(text("Các vai trò được mô phỏng để trình diễn, không có phân quyền thật.", true))
        action("🧑‍🌾 Nhà cung cấp") { showSupplier() }
        action("🛡️ Quản trị viên") { showAdmin() }
        action("🏬 Nhân viên kho") { showWarehouse() }
        action("🚚 Nhân viên giao hàng") { showDelivery() }
        action("← Tài khoản") { showProfile() }
    }

    private fun stock(id: String): Int = prefs.getInt("stock_$id", 30)
    private fun setStock(id: String, quantity: Int) {
        prefs.edit().putInt("stock_$id", quantity.coerceAtLeast(0)).apply()
    }

    private fun showSupplier() {
        current = "supplier"; screen("Nhà cung cấp (demo)")
        content.addView(text("Danh sách nông sản và tồn kho minh họa", true))
        content.addView(text("Số lượng được lưu cục bộ, chưa đồng bộ với hệ thống bán hàng."))
        for (p in products) {
            content.addView(text("${p.emoji} ${p.name} · ${money(p.price)}/kg", true))
            content.addView(text("Tồn kho: ${stock(p.id)} kg · ${p.origin}"))
            action("Cập nhật tồn kho: ${p.name}") { showInventoryEditor(p.id) }
        }
        action("← Trung tâm vận hành") { showRoles() }
    }

    private fun showInventoryEditor(id: String) {
        val p = product(id) ?: return
        current = "inventory"; screen("Tồn kho: ${p.name}")
        content.addView(text("Số lượng hiện tại: ${stock(id)} kg", true))
        val input = field("Số kg mới", stock(id).toString())
        input.inputType = android.text.InputType.TYPE_CLASS_NUMBER
        action("Lưu số lượng") {
            val quantity = input.text.toString().toIntOrNull()
            if (quantity == null || quantity < 0 || quantity > 1000000) {
                notice("Nhập số kg từ 0 đến 1.000.000")
                return@action
            }
            setStock(id, quantity)
            notice("Đã lưu tồn kho mô phỏng")
            showSupplier()
        }
        action("← Danh sách nông sản") { showSupplier() }
    }

    private fun showAdmin() {
        current = "admin"; screen("Quản trị viên (demo)")
        val orders = readOrders()
        var revenue = 0
        var completed = 0
        var cancelled = 0
        for (i in 0 until orders.length()) {
            val o = orders.optJSONObject(i) ?: continue
            when (o.optString("status")) {
                "Đã giao (mô phỏng)" -> { completed++; revenue += o.optInt("total") }
                "Đã hủy (mô phỏng)" -> cancelled++
            }
        }
        content.addView(text("Tổng số đơn: ${orders.length()}", true))
        content.addView(text("Đã giao: $completed · Đã hủy: $cancelled"))
        content.addView(text("Doanh thu đơn đã giao (mô phỏng): ${money(revenue)}"))
        content.addView(text("Sản phẩm đang quản lý: ${products.size}"))
        action("Xem tất cả đơn hàng") { showManageOrders() }
        action("Xem danh mục và tồn kho") { showSupplier() }
        action("← Trung tâm vận hành") { showRoles() }
    }

    private fun updateOrderStatus(index: Int, expected: String, next: String, returnTo: () -> Unit) {
        val orders = readOrders()
        val order = orders.optJSONObject(index) ?: return
        if (order.optString("status") != expected) {
            notice("Trạng thái đơn đã thay đổi")
            returnTo()
            return
        }
        order.put("status", next)
        prefs.edit().putString("orders", orders.toString()).apply()
        notice("Đã cập nhật đơn #${index + 1}")
        returnTo()
    }

    private fun showWarehouse() {
        current = "warehouse"; screen("Nhân viên kho (demo)")
        content.addView(text("Xác nhận chuẩn bị và bàn giao đơn", true))
        val orders = readOrders()
        var found = false
        for (i in orders.length() - 1 downTo 0) {
            val o = orders.optJSONObject(i) ?: continue
            val status = o.optString("status")
            if (status != "Đã tiếp nhận (mô phỏng)" && status != "Đang chuẩn bị (mô phỏng)") continue
            found = true
            content.addView(text("Đơn #${i + 1} · ${money(o.optInt("total"))}", true))
            content.addView(text("${o.optString("name")} · $status"))
            val items = o.optJSONArray("items") ?: JSONArray()
            for (j in 0 until items.length()) {
                val item = items.optJSONObject(j) ?: continue
                content.addView(text("• ${product(item.optString("id"))?.name ?: item.optString("id")} × ${item.optInt("quantity")} kg"))
            }
            if (status == "Đã tiếp nhận (mô phỏng)") {
                action("Bắt đầu chuẩn bị đơn #${i + 1}") {
                    updateOrderStatus(i, status, "Đang chuẩn bị (mô phỏng)") { showWarehouse() }
                }
            } else {
                action("Bàn giao đơn #${i + 1} cho giao hàng") {
                    updateOrderStatus(i, status, "Đang giao (mô phỏng)") { showWarehouse() }
                }
            }
        }
        if (!found) content.addView(text("Không có đơn đang chờ kho xử lý."))
        action("← Trung tâm vận hành") { showRoles() }
    }

    private fun showDelivery() {
        current = "delivery"; screen("Giao hàng (demo)")
        content.addView(text("Đơn đang vận chuyển", true))
        content.addView(text("Đây là thao tác xác nhận mô phỏng, không có định vị hay giao hàng thật."))
        val orders = readOrders()
        var found = false
        for (i in orders.length() - 1 downTo 0) {
            val o = orders.optJSONObject(i) ?: continue
            if (o.optString("status") != "Đang giao (mô phỏng)") continue
            found = true
            content.addView(text("Đơn #${i + 1} · ${money(o.optInt("total"))}", true))
            content.addView(text("Người nhận: ${o.optString("name")}"))
            content.addView(text("SĐT: ${o.optString("phone")}"))
            content.addView(text("Địa chỉ: ${o.optString("address")}"))
            action("Xác nhận đã giao đơn #${i + 1}") {
                android.app.AlertDialog.Builder(this)
                    .setTitle("Xác nhận giao hàng")
                    .setMessage("Đánh dấu đơn #${i + 1} đã giao (mô phỏng)?")
                    .setNegativeButton("Quay lại", null)
                    .setPositiveButton("Xác nhận") { _, _ ->
                        updateOrderStatus(i, "Đang giao (mô phỏng)", "Đã giao (mô phỏng)") { showDelivery() }
                    }.show()
            }
        }
        if (!found) content.addView(text("Chưa có đơn đang giao."))
        action("← Trung tâm vận hành") { showRoles() }
    }

    private fun saveCart() {
        val json = JSONObject(); cart.forEach { (id, qty) -> json.put(id, qty) }
        prefs.edit().putString("cart", json.toString()).apply()
    }
    private fun saveFavorites() { prefs.edit().putString("favorites", JSONArray(favorites.toList()).toString()).apply() }
    private fun restore() {
        val json = JSONObject(prefs.getString("cart", "{}") ?: "{}")
        val keys = json.keys()
        while (keys.hasNext()) { val id = keys.next(); cart[id] = json.optInt(id) }
        val fav = JSONArray(prefs.getString("favorites", "[]") ?: "[]")
        for (i in 0 until fav.length()) favorites.add(fav.optString(i))
    }
    data class Product(val id: String, val emoji: String, val name: String, val price: Int,
                       val category: String, val origin: String, val description: String)
}
