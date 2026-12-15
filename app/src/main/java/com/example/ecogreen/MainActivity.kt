package com.example.ecogreen

import android.content.Context
import android.graphics.Color
import android.os.Bundle
import android.os.Build
import android.view.ViewGroup
import android.widget.*
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import androidx.activity.viewModels
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import android.view.View
import com.example.ecogreen.model.Product
import com.example.ecogreen.model.CartLine
import com.example.ecogreen.model.LocalOrder
import com.example.ecogreen.model.LocalOrderLine
import com.example.ecogreen.model.DemoRole
import com.example.ecogreen.model.DemoPolicy
import com.example.ecogreen.model.DemoSession
import com.example.ecogreen.model.DemoCartPolicy
import com.example.ecogreen.ui.auth.DemoLoginFragment
import com.example.ecogreen.ui.guide.DemoGuideFragment
import com.google.android.material.dialog.MaterialAlertDialogBuilder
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
import com.example.ecogreen.data.EcoDatabase
import com.example.ecogreen.ui.catalog.CatalogFragment
import com.example.ecogreen.ui.catalog.CatalogViewModel
import com.example.ecogreen.databinding.ActivityMainBinding
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** EcoGreen: demo mua nông sản, dữ liệu cục bộ, không có thanh toán thật. */
class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private val prefs by lazy { getSharedPreferences("ecogreen_local", Context.MODE_PRIVATE) }
    private val store by lazy { EcoDatabase(applicationContext) }
    private val products by lazy { store.products() }
    private val catalogModel: CatalogViewModel by viewModels()
    private val cart = mutableMapOf<String, Int>()
    private val favorites = mutableSetOf<String>()
    private var current = "login"
    private companion object {
        const val KEY_SCREEN = "screen"
        const val KEY_PRODUCT = "product"
        const val KEY_QUERY = "query"
        const val KEY_MANAGE_RETURN = "manage_return"
        const val KEY_SUPPLIER_RETURN = "supplier_return"
    }
    private var demoSession: DemoSession? = null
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
        // Android 15+ enforces edge-to-edge. Avoid drawing toolbar under the status bar
        // and bottom tabs behind the gesture-navigation area on the emulator.
        if (Build.VERSION.SDK_INT >= 35) {
            ViewCompat.setOnApplyWindowInsetsListener(binding.root) { view, insets ->
                val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
                view.setPadding(bars.left, bars.top, bars.right, bars.bottom)
                insets
            }
            ViewCompat.requestApplyInsets(binding.root)
        }
        restore()
        catalogModel.setProducts(products)
        restoreDemoSession()
        catalogModel.setFavoriteIds(favorites)
        binding.homeTab.setOnClickListener { showHome() }
        binding.cartTab.setOnClickListener { showCart() }
        binding.ordersTab.setOnClickListener { showOrders() }
        binding.profileTab.setOnClickListener { showProfile() }
        if (savedInstanceState == null) {
            if (demoSession == null) showDemoLogin() else showRoleLanding()
        } else {
            // Android tự khôi phục Fragment; không thay thế màn hình khi xoay thiết bị.
            current = savedInstanceState.getString(KEY_SCREEN, "home") ?: "home"
            chosen = savedInstanceState.getString(KEY_PRODUCT, "CT01") ?: "CT01"
            lastQuery = savedInstanceState.getString(KEY_QUERY, "") ?: ""
            manageReturnTo = savedInstanceState.getString(KEY_MANAGE_RETURN, "profile") ?: "profile"
            supplierReturnTo = savedInstanceState.getString(KEY_SUPPLIER_RETURN, "roles") ?: "roles"
            val restored = supportFragmentManager.findFragmentById(R.id.catalogContainer)
            when {
                demoSession == null -> showDemoLogin()
                current == "reviews" -> showReviews(chosen) // giao diện cũ được tạo bằng Kotlin
                current == "admin" && demoSession?.role != DemoRole.ADMIN -> showRoleLanding()
                current == "manage" && demoSession?.role != DemoRole.ADMIN -> showRoleLanding()
                current == "supplier" && !DemoPolicy.canEditStock(demoSession?.role) -> showRoleLanding()
                current == "warehouse" && demoSession?.role != DemoRole.WAREHOUSE -> showRoleLanding()
                current == "delivery" && demoSession?.role != DemoRole.DELIVERY -> showRoleLanding()
                restored != null -> {
                    if (current == "favorites" && catalogModel.onlyFavorites.value != true) {
                        catalogModel.showCatalog("", "Tất cả", true)
                    } else if (current == "home" && catalogModel.onlyFavorites.value == true) {
                        catalogModel.showCatalog(lastQuery)
                    }
                    binding.legacyScroll.visibility = View.GONE
                    binding.catalogContainer.visibility = View.VISIBLE
                    binding.bottomNavigation.visibility = if (current == "login") View.GONE else View.VISIBLE
                    binding.toolbarTitle.text = titleFor(current)
                    updateCartTab()
                    highlightNav()
                }
                else -> showRoleLanding()
            }
        }
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                when (current) {
                    "login" -> {
                        if (demoSession != null) showProfile()
                        else { isEnabled = false; onBackPressedDispatcher.onBackPressed() }
                    }
                    "trace" -> showDetail(chosen)
                    "checkout" -> showCart()
                    "order_detail" -> showOrders()
                    "reviews" -> showDetail(chosen)
                    "guide" -> showProfile()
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

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putString(KEY_SCREEN, current)
        outState.putString(KEY_PRODUCT, chosen)
        outState.putString(KEY_QUERY, lastQuery)
        outState.putString(KEY_MANAGE_RETURN, manageReturnTo)
        outState.putString(KEY_SUPPLIER_RETURN, supplierReturnTo)
        super.onSaveInstanceState(outState)
    }

    private fun titleFor(page: String): String = when (page) {
        "home" -> "EcoGreen"
        "favorites" -> "Sản phẩm yêu thích"
        "detail" -> "Chi tiết nông sản"
        "trace" -> "Truy xuất nguồn gốc"
        "cart" -> "Giỏ hàng"
        "checkout" -> "Đặt hàng"
        "orders" -> "Đơn hàng của tôi"
        "order_detail" -> "Chi tiết đơn hàng"
        "profile" -> "Tài khoản"
        "roles" -> "Trung tâm vận hành"
        "supplier" -> "Nhà cung cấp"
        "admin" -> "Quản trị viên"
        "warehouse" -> "Nhân viên kho"
        "delivery" -> "Giao hàng"
        "manage" -> "Quản lý đơn"
        "login" -> "Đăng nhập"
        "guide" -> "Hướng dẫn demo"
        else -> "EcoGreen"
    }

    // Vùng Fragment mới cho trang mua sắm, chi tiết, giỏ hàng và thanh toán.
    private fun openFragment(title: String, fragment: Fragment, tag: String) {
        binding.toolbarTitle.text = title
        binding.legacyScroll.visibility = View.GONE
        binding.catalogContainer.visibility = View.VISIBLE
        binding.bottomNavigation.visibility = if (tag == "login") View.GONE else View.VISIBLE
        supportFragmentManager.beginTransaction()
            .replace(R.id.catalogContainer, fragment, tag)
            .commit()
        updateCartTab()
        if (tag != "login") highlightNav()
    }

    private fun updateCartTab() {
        val totalQuantity = cart.values.sum()
        binding.cartTab.text = if (totalQuantity == 0) "▣\nGiỏ hàng" else "▣\nGiỏ ($totalQuantity)"
    }

    private fun screen(title: String) {
        binding.catalogContainer.visibility = View.GONE
        binding.legacyScroll.visibility = View.VISIBLE
        binding.bottomNavigation.visibility = View.VISIBLE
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
            "profile", "roles", "manage", "supplier", "admin", "warehouse", "delivery", "inventory", "guide" -> binding.profileTab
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

    fun getDemoSession(): DemoSession? = demoSession

    private fun restoreDemoSession() {
        val username = prefs.getString("authenticated_user_v2",null)
        demoSession = username?.let { store.sessionFor(it) }
    }

    private fun showDemoLogin() {
        current = "login"
        openFragment("Đăng nhập", DemoLoginFragment(), "login")
    }

    fun onDemoLogin(username: String, password: CharArray, finished: (String?) -> Unit) {
        if (current != "login") return
        val context = applicationContext
        kotlin.concurrent.thread(name = "EcoGreen-login") {
            val result = runCatching {
                EcoDatabase(context).use { it.authenticate(username,password) }
            }
            password.fill(' ')
            runOnUiThread {
                if (isDestroyed || isFinishing || current != "login") return@runOnUiThread
                if (supportFragmentManager.isStateSaved) {
                    finished("Vui lòng đăng nhập lại.")
                    return@runOnUiThread
                }
                val session = result.getOrNull()
                if (session == null) {
                    finished(if (result.isFailure) "Không thể đọc tài khoản. Hãy thử lại."
                        else "Sai tên đăng nhập hoặc mật khẩu.")
                } else {
                    demoSession = session
                    prefs.edit().remove("demo_role").remove("demo_name")
                        .putString("authenticated_user_v2",session.displayName).apply()
                    finished(null)
                    showRoleLanding()
                }
            }
        }
    }

    private fun showRoleLanding() {
        when (demoSession?.role) {
            DemoRole.CUSTOMER -> showHome()
            DemoRole.SUPPLIER -> showSupplier()
            DemoRole.ADMIN -> showAdmin()
            DemoRole.WAREHOUSE -> showWarehouse()
            DemoRole.DELIVERY -> showDelivery()
            null -> showDemoLogin()
        }
    }

    private fun changeDemoRole(role: DemoRole) {
        if (demoSession?.role == role) {
            showRoleLanding()
        } else if (role == DemoRole.SUPPLIER && demoSession?.role == DemoRole.ADMIN) {
            supplierReturnTo = "admin"
            showSupplier()
        } else {
            notice("Đăng nhập tài khoản " + role.displayName)
            onProfileSwitchRole()
        }
    }

    fun onProfileSwitchRole() {
        prefs.edit().remove("authenticated_user_v2").remove("demo_name").remove("demo_role").apply()
        demoSession = null
        showDemoLogin()
    }

    fun onProfileLogout() {
        MaterialAlertDialogBuilder(this)
            .setTitle("Đăng xuất?")
            .setMessage("Giỏ hàng, đơn hàng và tồn kho vẫn được giữ trên máy này.")
            .setNegativeButton("Ở lại", null)
            .setPositiveButton("Đăng xuất") { _, _ ->
                onProfileSwitchRole()
            }
            .setCancelable(false)
            .show()
    }

    private fun requireCustomer(): Boolean {
        if (DemoPolicy.canCheckout(demoSession?.role)) return true
        notice("Đăng nhập tài khoản Khách hàng để đặt hàng demo")
        onProfileSwitchRole()
        return false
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
        supplierReturnTo = "roles"
        changeDemoRole(DemoRole.SUPPLIER)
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
        val remaining = DemoCartPolicy.remainingToAdd(stock(id), cart[id] ?: 0)
        if (remaining < quantity) {
            notice("Chỉ có thể thêm $remaining kg nữa (giới hạn ${DemoCartPolicy.MAX_KG_PER_PRODUCT} kg/sản phẩm)")
            return
        }
        cart[id] = (cart[id] ?: 0) + quantity
        saveCart()
        updateCartTab()
        notice("Đã thêm $quantity kg vào giỏ hàng")
    }

    data class Receiver(val name: String, val phone: String, val address: String)
    fun savedReceiver(): Receiver {
        val r = store.receiver()
        val fallback = demoSession?.takeIf { it.role == DemoRole.CUSTOMER }?.displayName.orEmpty()
        return Receiver(r.name.ifBlank { fallback },r.phone,r.address)
    }

    fun getCartLines(): List<CartLine> = products.mapNotNull { p ->
        val qty = cart[p.id] ?: 0
        if (qty > 0) CartLine(p, qty) else null
    }
    fun getCartTotal(): Int = getCartLines().sumOf { it.product.price * it.quantity }

    fun onCartChange(id: String, amount: Int) {
        val currentQty = cart[id] ?: return
        val next = currentQty + amount
        if (amount > 0 && !DemoCartPolicy.canAdd(stock(id), currentQty, amount)) {
            notice("Không thể vượt tồn kho hoặc ${DemoCartPolicy.MAX_KG_PER_PRODUCT} kg/sản phẩm")
            return
        }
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
    fun onCartCheckout() { if (requireCustomer()) showCheckout() }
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

    fun submitLocalOrder(name: String, phone: String, address: String, note: String) {
        if (!requireCustomer()) return
        if (cart.isEmpty()) { notice("Giỏ hàng đang trống"); showCart(); return }
        if (name.isBlank() || !phone.matches(Regex("[0-9]{10,11}")) || address.isBlank()) {
            notice("Vui lòng nhập đầy đủ thông tin nhận hàng hợp lệ")
            return
        }
        val outOfStock = cart.entries.firstOrNull { (id, qty) ->
            qty <= 0 || qty > stock(id) || qty > DemoCartPolicy.MAX_KG_PER_PRODUCT
        }
        if (outOfStock != null) {
            notice("Tồn kho không đủ cho sản phẩm ${product(outOfStock.key)?.name ?: outOfStock.key}")
            showCart()
            return
        }
        val time = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date())
        try {
            store.checkout(EcoDatabase.Receiver(name,phone,address),note,time,cart,getCartTotal())
        } catch (e: android.database.sqlite.SQLiteException) {
            notice("Không thể lưu đơn. Hãy kiểm tra tồn kho và bộ nhớ.")
            return
        } catch (e: IllegalStateException) {
            restore()
            notice("Dữ liệu đã thay đổi. Vui lòng kiểm tra lại giỏ hàng.")
            showCart()
            return
        }
        cart.clear()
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
    fun onProfileGuide() {
        current = "guide"
        openFragment("Hướng dẫn demo", DemoGuideFragment(), "guide")
    }
    fun onGuideGoShopping() {
        if (demoSession?.role != DemoRole.CUSTOMER) changeDemoRole(DemoRole.CUSTOMER)
        else showHome()
    }
    fun onGuideGoOrders() = showOrders()
    fun onGuideBack() = showProfile()
    fun onProfileManageOrders() {
        if (DemoPolicy.canManageAllOrders(demoSession?.role)) showManageOrders()
        else notice("Đăng nhập tài khoản Quản trị viên để quản lý đơn demo")
    }

    fun onProfileSave(name: String, phone: String, address: String): Boolean {
        if (phone.isNotBlank() && !phone.matches(Regex("[0-9]{10,11}"))) {
            notice("Số điện thoại phải có 10–11 chữ số")
            return false
        }
        store.saveReceiver(EcoDatabase.Receiver(name,phone,address))
        notice("Đã lưu thông tin trên thiết bị")
        return true
    }

    fun getLocalOrders(): List<LocalOrder> = store.orders()

    fun getLocalOrder(index: Int): LocalOrder? = getLocalOrders().firstOrNull { it.index == index }

    fun onOrderCancel(index: Int) {
        if (!DemoPolicy.canCheckout(demoSession?.role)) {
            notice("Đăng nhập tài khoản Khách hàng để hủy đơn demo")
            return
        }
        try {
            if (!store.cancel(index)) {
                notice("Chỉ có thể hủy đơn mới được tiếp nhận")
                showOrderDetail(index)
                return
            }
        } catch (e: android.database.sqlite.SQLiteConstraintException) {
            notice("Không thể hoàn kho vượt giới hạn 1.000.000 kg")
            return
        }
        notice("Đã hủy đơn hàng trên thiết bị")
        showOrderDetail(index)
    }

    fun onOrderReorder(index: Int) {
        if (!DemoPolicy.canCheckout(demoSession?.role)) {
            notice("Đăng nhập tài khoản Khách hàng để mua lại")
            return
        }
        val order = getLocalOrder(index) ?: return
        var count = 0
        order.items.forEach { line ->
            if (product(line.productId) != null && line.quantity > 0) {
                val allowed = DemoCartPolicy.remainingToAdd(
                    stock(line.productId), cart[line.productId] ?: 0
                ).coerceAtMost(line.quantity)
                if (allowed > 0) {
                    cart[line.productId] = (cart[line.productId] ?: 0) + allowed
                    count += allowed
                }
            }
        }
        if (count == 0) { notice("Đơn cũ không có sản phẩm để mua lại"); return }
        saveCart()
        updateCartTab()
        notice("Đã thêm $count kg vào giỏ hàng")
        showCart()
    }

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
        for (review in store.reviews(id)) {
            content.addView(text("${"★".repeat(review.stars)}  ${review.name}", true))
            content.addView(text(review.comment))
        }
        val name = field("Tên người đánh giá", store.receiver().name)
        content.addView(text("Chọn số sao"))
        val rating = Spinner(this)
        rating.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, listOf("5 sao", "4 sao", "3 sao", "2 sao", "1 sao"))
        content.addView(rating)
        val comment = field("Nhận xét của bạn")
        action("Gửi đánh giá") {
            val n = name.text.toString().trim()
            val c = comment.text.toString().trim()
            if (n.isBlank() || c.isBlank()) { notice("Vui lòng nhập tên và nhận xét"); return@action }
            store.addReview(id,EcoDatabase.Review(n,c,5 - rating.selectedItemPosition))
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

    private fun stock(id: String): Int = store.stock(id)
    private fun setStock(id: String, quantity: Int) = store.setStock(id,quantity)

    fun getSupplierProducts(): List<Product> = products
    fun onRolesSupplier() {
        supplierReturnTo = "roles"
        changeDemoRole(DemoRole.SUPPLIER)
    }
    fun onRolesAdmin() = changeDemoRole(DemoRole.ADMIN)
    fun onRolesWarehouse() = changeDemoRole(DemoRole.WAREHOUSE)
    fun onRolesDelivery() = changeDemoRole(DemoRole.DELIVERY)
    fun onRolesBack() = showProfile()

    private fun showSupplier() {
        current = "supplier"
        openFragment("Nhà cung cấp", SupplierFragment(), "supplier")
    }

    fun onSupplierSaveStock(id: String, quantity: Int): Boolean {
        if (!DemoPolicy.canEditStock(demoSession?.role)) {
            notice("Đăng nhập tài khoản Nhà cung cấp để cập nhật tồn kho demo")
            return false
        }
        if (product(id) == null || quantity !in 0..1_000_000) {
            notice("Số lượng tồn kho không hợp lệ")
            return false
        }
        setStock(id, quantity)
        notice("Đã lưu tồn kho demo")
        return true
    }

    private fun showAdmin() {
        if (demoSession?.role != DemoRole.ADMIN) { showProfile(); return }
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
        if (!DemoPolicy.canTransition(demoSession?.role, expected, next)) {
            notice("Vai trò demo hiện tại không thể xử lý bước này")
            return false
        }
        if (!store.advance(index,expected,next)) {
            notice("Đơn hàng đã thay đổi hoặc không thể chuyển trạng thái")
            return false
        }
        notice("Đã cập nhật đơn #${index + 1} (demo)")
        return true
    }

    private fun saveCart() = store.saveCart(cart)
    private fun saveFavorites() = store.saveFavorites(favorites)
    private fun restore() {
        cart.clear()
        cart.putAll(store.cart())
        favorites.clear()
        favorites.addAll(store.favorites())
    }

    override fun onDestroy() {
        super.onDestroy()
        store.close()
    }
}
