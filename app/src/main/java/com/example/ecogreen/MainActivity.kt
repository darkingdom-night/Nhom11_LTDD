package com.example.ecogreen

import android.content.Context
import android.graphics.Color
import android.os.Bundle
import android.view.ViewGroup
import android.widget.*
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import androidx.activity.viewModels
import android.view.View
import com.example.ecogreen.model.Product
import com.example.ecogreen.model.CartLine
import com.example.ecogreen.model.LocalOrder
import com.example.ecogreen.model.LocalOrderLine
import com.example.ecogreen.ui.orders.OrdersFragment
import com.example.ecogreen.ui.orders.OrderDetailFragment
import com.example.ecogreen.ui.profile.ProfileFragment
import com.example.ecogreen.ui.trace.TraceFragment
import com.example.ecogreen.ui.operations.RolesHubFragment
import com.example.ecogreen.ui.operations.SupplierFragment
import com.example.ecogreen.ui.operations.AdminDashboardFragment
import com.example.ecogreen.ui.operations.OperationsFragment
import com.example.ecogreen.ui.detail.ProductDetailFragment
import com.example.ecogreen.ui.cart.CartFragment
import com.example.ecogreen.ui.checkout.CheckoutFragment
import androidx.fragment.app.Fragment
import com.example.ecogreen.model.SampleCatalog
import com.example.ecogreen.ui.catalog.CatalogFragment
import com.example.ecogreen.ui.catalog.CatalogViewModel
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
    private val products = SampleCatalog.products
    private val catalogModel: CatalogViewModel by viewModels()
    private val cart = mutableMapOf<String, Int>()
    private val favorites = mutableSetOf<String>()
    private var current = "home"
    private var chosen = "CT01"
    private var lastQuery = ""
    private var manageReturnTo = "profile"
    private var supplierReturnTo = "roles"
    private fun money(n: Int) = NumberFormat.getNumberInstance(Locale("vi", "VN")).format(n) + " đ"
    private val content get() = binding.content

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        restore()
        catalogModel.setFavoriteIds(favorites)
        binding.homeTab.setOnClickListener { showHome() }
        binding.cartTab.setOnClickListener { showCart() }
        binding.ordersTab.setOnClickListener { showOrders() }
        binding.profileTab.setOnClickListener { showProfile() }
        showHome()
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                when (current) {
                    "trace" -> showDetail(chosen)
                    "checkout" -> showCart()
                    "order_detail" -> showOrders()
                    "reviews" -> showDetail(chosen)
                    "roles" -> showProfile()
                    "supplier" -> onOperatorBack()
                    "admin", "warehouse", "delivery" -> showRoles()
                    "manage" -> onOperatorBack()
                    "detail", "cart", "orders", "profile", "favorites" -> showHome(lastQuery)
                    else -> { isEnabled = false; onBackPressedDispatcher.onBackPressed() }
                }
            }
        })
    }

    // Vùng Fragment mới cho trang mua sắm, chi tiết, giỏ hàng và thanh toán.
    private fun openFragment(title: String, fragment: Fragment, tag: String) {
        binding.toolbarTitle.text = title
        binding.legacyScroll.visibility = View.GONE
        binding.catalogContainer.visibility = View.VISIBLE
        supportFragmentManager.beginTransaction()
            .replace(R.id.catalogContainer, fragment, tag)
            .commit()
        updateCartTab()
        highlightNav()
    }

    private fun updateCartTab() {
        val totalQuantity = cart.values.sum()
        binding.cartTab.text = if (totalQuantity == 0) "▣\nGiỏ hàng" else "▣\nGiỏ ($totalQuantity)"
    }

    private fun screen(title: String) {
        binding.catalogContainer.visibility = View.GONE
        binding.legacyScroll.visibility = View.VISIBLE
        content.removeAllViews()
        binding.toolbarTitle.text = title
        binding.homeTab.setOnClickListener { showHome() }
        binding.cartTab.setOnClickListener { showCart() }
        binding.ordersTab.setOnClickListener { showOrders() }
        binding.profileTab.setOnClickListener { showProfile() }
        updateCartTab()
        highlightNav()
    }

    private fun highlightNav() {
        val selected = when (current) {
            "cart", "checkout" -> binding.cartTab
            "orders", "order_detail" -> binding.ordersTab
            "profile", "roles", "manage", "supplier", "admin", "warehouse", "delivery", "inventory" -> binding.profileTab
            else -> binding.homeTab
        }
        listOf(binding.homeTab, binding.cartTab, binding.ordersTab, binding.profileTab).forEach { tab ->
            tab.setTextColor(resources.getColor(if (tab == selected) R.color.eco_green else R.color.eco_muted, null))
            tab.alpha = if (tab == selected) 1f else .8f
        }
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
        current = "home"
        lastQuery = query
        catalogModel.showCatalog(query, category, false)
        openFragment("EcoGreen", CatalogFragment(), "catalog")
    }

    fun onCatalogProductClick(id: String) = showDetail(id)
    fun onCatalogAdd(id: String) = addCart(id)
    fun onCatalogFavorites() = showFavorites()
    fun onCatalogProfile() = showProfile()
    fun onCatalogSupplier() {
        supplierReturnTo = "home"
        showSupplier()
    }
    fun onCatalogToggleFavorite(id: String) { toggleFavorite(id) }

    private fun toggleFavorite(id: String): Boolean {
        if (!favorites.add(id)) favorites.remove(id)
        saveFavorites()
        catalogModel.setFavoriteIds(favorites)
        return id in favorites
    }

    fun getProductById(id: String): Product? = product(id)
    fun isFavorite(id: String): Boolean = id in favorites
    fun getProductStock(id: String): Int = stock(id)
    fun onDetailToggleFavorite(id: String): Boolean = toggleFavorite(id)
    fun onDetailAddToCart(id: String, quantity: Int) = addCart(id, quantity)
    fun onDetailTrace(id: String) { chosen = id; showTrace() }
    fun onDetailReviews(id: String) = showReviews(id)
    fun onDetailOpenCart() = showCart()
    fun onDetailBack() = showHome(lastQuery)

    private fun showDetail(id: String) {
        if (product(id) == null) return
        chosen = id
        current = "detail"
        openFragment("Chi tiết nông sản", ProductDetailFragment.newInstance(id), "detail")
    }

    private fun showTrace() {
        current = "trace"
        openFragment("Truy xuất nguồn gốc", TraceFragment.newInstance(chosen), "trace")
    }

    fun onTraceBack() = showDetail(chosen)

    private fun showFavorites() {
        current = "favorites"
        catalogModel.showCatalog("", "Tất cả", true)
        openFragment("Sản phẩm yêu thích", CatalogFragment(), "favorites")
    }

    private fun addCart(id: String, quantity: Int = 1) {
        if (product(id) == null || quantity <= 0) return
        cart[id] = (cart[id] ?: 0) + quantity
        saveCart()
        updateCartTab()
        notice("Đã thêm $quantity kg vào giỏ hàng")
    }

    data class Receiver(val name: String, val phone: String, val address: String)
    fun savedReceiver(): Receiver = Receiver(
        prefs.getString("buyer_name", "").orEmpty(),
        prefs.getString("buyer_phone", "").orEmpty(),
        prefs.getString("buyer_address", "").orEmpty()
    )

    fun getCartLines(): List<CartLine> = products.mapNotNull { p ->
        val qty = cart[p.id] ?: 0
        if (qty > 0) CartLine(p, qty) else null
    }
    fun getCartTotal(): Int = getCartLines().sumOf { it.product.price * it.quantity }

    fun onCartChange(id: String, amount: Int) {
        val currentQty = cart[id] ?: return
        val next = currentQty + amount
        if (next <= 0) cart.remove(id) else cart[id] = next
        saveCart()
        updateCartTab()
    }
    fun onCartRemove(id: String) {
        cart.remove(id)
        saveCart()
        updateCartTab()
    }
    fun onCartShop() = showHome()
    fun onCartCheckout() = showCheckout()
    fun onCheckoutBack() = showCart()

    private fun showCart() {
        current = "cart"
        openFragment("Giỏ hàng", CartFragment(), "cart")
    }

    private fun showCheckout() {
        if (cart.isEmpty()) { showCart(); return }
        current = "checkout"
        openFragment("Đặt hàng", CheckoutFragment(), "checkout")
    }

    // Vẫn giữ cấu trúc JSON/SharedPreferences từ giai đoạn 4 để không mất đơn cũ.
    fun submitLocalOrder(name: String, phone: String, address: String, note: String) {
        if (cart.isEmpty()) { notice("Giỏ hàng đang trống"); showCart(); return }
        prefs.edit().putString("buyer_name", name)
            .putString("buyer_phone", phone).putString("buyer_address", address).apply()
        val orders = readOrders()
        val items = JSONArray()
        cart.forEach { (id, quantity) ->
            items.put(JSONObject().put("id", id).put("quantity", quantity))
        }
        val order = JSONObject()
            .put("time", SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date()))
            .put("total", getCartTotal())
            .put("status", "Đã tiếp nhận (mô phỏng)")
            .put("name", name).put("phone", phone)
            .put("address", address).put("note", note).put("items", items)
        orders.put(order)
        prefs.edit().putString("orders", orders.toString()).apply()
        cart.clear()
        saveCart()
        updateCartTab()
        notice("Đặt hàng mô phỏng thành công!")
        showOrders()
    }

    private fun showOrders() {
        current = "orders"
        openFragment("Đơn hàng của tôi", OrdersFragment(), "orders")
    }

    private fun showProfile() {
        current = "profile"
        openFragment("Tài khoản", ProfileFragment(), "profile")
    }

    // Public callbacks: XML Fragments -> MainActivity -> existing local data.
    fun onOrdersShop() = showHome()
    fun onOrderOpen(index: Int) = showOrderDetail(index)
    fun onOrderDetailBack() = showOrders()
    fun onProfileFavorites() = showFavorites()
    fun onProfileOrders() = showOrders()
    fun onProfileRoles() = showRoles()
    fun onProfileManageOrders() = showManageOrders()

    fun onProfileSave(name: String, phone: String, address: String): Boolean {
        if (phone.isNotBlank() && !phone.matches(Regex("[0-9]{10,11}"))) {
            notice("Số điện thoại phải có 10–11 chữ số")
            return false
        }
        prefs.edit().putString("buyer_name", name)
            .putString("buyer_phone", phone)
            .putString("buyer_address", address).apply()
        notice("Đã lưu thông tin trên thiết bị")
        return true
    }

    fun getLocalOrders(): List<LocalOrder> {
        val orders = readOrders()
        return (0 until orders.length()).mapNotNull { index ->
            val o = orders.optJSONObject(index) ?: return@mapNotNull null
            val rawItems = o.optJSONArray("items") ?: JSONArray()
            val items = (0 until rawItems.length()).mapNotNull item@{ j ->
                val entry = rawItems.optJSONObject(j) ?: return@item null
                val id = entry.optString("id")
                val p = product(id)
                LocalOrderLine(id, p?.name ?: id, p?.emoji ?: "🌿",
                    entry.optInt("quantity", 0), p?.price ?: 0)
            }
            LocalOrder(
                index = index, time = o.optString("time"), status = o.optString("status"),
                total = o.optInt("total"), name = o.optString("name"),
                phone = o.optString("phone"), address = o.optString("address"),
                note = o.optString("note"), items = items
            )
        }
    }

    fun getLocalOrder(index: Int): LocalOrder? = getLocalOrders().firstOrNull { it.index == index }

    fun onOrderCancel(index: Int) {
        val orders = readOrders()
        val order = orders.optJSONObject(index) ?: return
        if (order.optString("status") != "Đã tiếp nhận (mô phỏng)") {
            notice("Chỉ có thể hủy đơn mới được tiếp nhận")
            showOrderDetail(index)
            return
        }
        order.put("status", "Đã hủy (mô phỏng)")
        prefs.edit().putString("orders", orders.toString()).apply()
        notice("Đã hủy đơn hàng trên thiết bị")
        showOrderDetail(index)
    }

    fun onOrderReorder(index: Int) {
        val order = getLocalOrder(index) ?: return
        var count = 0
        order.items.forEach { line ->
            if (product(line.productId) != null && line.quantity > 0) {
                cart[line.productId] = (cart[line.productId] ?: 0) + line.quantity
                count += line.quantity
            }
        }
        if (count == 0) { notice("Đơn cũ không có sản phẩm để mua lại"); return }
        saveCart()
        updateCartTab()
        notice("Đã thêm $count kg vào giỏ hàng")
        showCart()
    }

    // GIAI ĐOẠN 3: XEM ĐƠN, HỦY ĐƠN, MUA LẠI VÀ ĐÁNH GIÁ CỤC BỘ
    private fun readOrders(): JSONArray = JSONArray(prefs.getString("orders", "[]") ?: "[]")

    private fun showOrderDetail(index: Int) {
        if (getLocalOrder(index) == null) { showOrders(); return }
        current = "order_detail"
        openFragment("Chi tiết đơn hàng", OrderDetailFragment.newInstance(index), "order_detail")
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

    // GIAI ĐOẠN 8: các màn hình vận hành dùng Fragment/XML + RecyclerView.
    private fun showManageOrders() {
        manageReturnTo = if (current == "admin") "admin" else "profile"
        current = "manage"
        openFragment("Quản lý đơn", OperationsFragment.newInstance("manage"), "manage")
    }

    private fun showRoles() {
        current = "roles"
        openFragment("Trung tâm vận hành", RolesHubFragment(), "roles")
    }

    private fun stock(id: String): Int = prefs.getInt("stock_$id", 30)
    private fun setStock(id: String, quantity: Int) {
        prefs.edit().putInt("stock_$id", quantity.coerceAtLeast(0)).apply()
    }

    fun getSupplierProducts(): List<Product> = products
    fun onRolesSupplier() {
        supplierReturnTo = if (current == "admin") "admin" else "roles"
        showSupplier()
    }
    fun onRolesAdmin() = showAdmin()
    fun onRolesWarehouse() = showWarehouse()
    fun onRolesDelivery() = showDelivery()
    fun onRolesBack() = showProfile()

    private fun showSupplier() {
        current = "supplier"
        openFragment("Nhà cung cấp", SupplierFragment(), "supplier")
    }

    fun onSupplierSaveStock(id: String, quantity: Int): Boolean {
        if (product(id) == null || quantity !in 0..1_000_000) {
            notice("Số lượng tồn kho không hợp lệ")
            return false
        }
        setStock(id, quantity)
        notice("Đã lưu tồn kho demo")
        return true
    }

    private fun showAdmin() {
        current = "admin"
        openFragment("Quản trị viên", AdminDashboardFragment(), "admin")
    }

    private fun showWarehouse() {
        current = "warehouse"
        openFragment("Nhân viên kho", OperationsFragment.newInstance("warehouse"), "warehouse")
    }

    private fun showDelivery() {
        current = "delivery"
        openFragment("Giao hàng", OperationsFragment.newInstance("delivery"), "delivery")
    }

    fun onOperatorBack() {
        when (current) {
            "manage" -> if (manageReturnTo == "admin") showAdmin() else showProfile()
            "supplier" -> when (supplierReturnTo) {
                "home" -> showHome(lastQuery)
                "admin" -> showAdmin()
                else -> showRoles()
            }
            else -> showRoles()
        }
    }

    /** Atomic-style validation for the demo workflow: never skip a step or resurrect cancelled orders. */
    fun onOperatorUpdateStatus(index: Int, expected: String, next: String): Boolean {
        val transitions = mapOf(
            "Đã tiếp nhận (mô phỏng)" to "Đang chuẩn bị (mô phỏng)",
            "Đang chuẩn bị (mô phỏng)" to "Đang giao (mô phỏng)",
            "Đang giao (mô phỏng)" to "Đã giao (mô phỏng)"
        )
        val orders = readOrders()
        val order = orders.optJSONObject(index)
        if (order == null || order.optString("status") != expected || transitions[expected] != next) {
            notice("Đơn hàng đã thay đổi hoặc không thể chuyển trạng thái")
            return false
        }
        order.put("status", next)
        prefs.edit().putString("orders", orders.toString()).apply()
        notice("Đã cập nhật đơn #${index + 1} (demo)")
        return true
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
}
