package com.example.ecogreen.ui.operations

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.ecogreen.MainActivity
import com.example.ecogreen.databinding.FragmentAdminDashboardBinding
import java.text.NumberFormat
import java.util.Locale

class AdminDashboardFragment : Fragment() {
    private var _binding: FragmentAdminDashboardBinding? = null
    private val b get() = requireNotNull(_binding)

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, state: Bundle?): View {
        _binding = FragmentAdminDashboardBinding.inflate(inflater, container, false)
        return b.root
    }

    override fun onViewCreated(view: View, state: Bundle?) {
        super.onViewCreated(view, state)
        val host = requireActivity() as MainActivity
        val orders = host.getLocalOrders()
        val delivered = orders.filter { it.status == "Đã giao (mô phỏng)" }
        val cancelled = orders.count { it.status == "Đã hủy (mô phỏng)" }
        val processing = orders.count { it.status != "Đã giao (mô phỏng)" && it.status != "Đã hủy (mô phỏng)" }
        b.revenueValue.text = NumberFormat.getNumberInstance(Locale("vi", "VN"))
            .format(delivered.sumOf { it.total.toLong() }) + " đ"
        b.revenueNote.text = "Chỉ cộng đơn đã giao trong dữ liệu offline"
        b.allOrdersValue.text = orders.size.toString()
        b.processingValue.text = processing.toString()
        b.deliveredValue.text = delivered.size.toString()
        b.cancelledValue.text = cancelled.toString()
        b.productsValue.text = "🌾  ${host.getSupplierProducts().size} sản phẩm trong danh mục minh họa"
        b.manageOrdersButton.setOnClickListener { host.onProfileManageOrders() }
        b.supplierButton.setOnClickListener { host.onRolesSupplier() }
        b.backRolesButton.setOnClickListener { host.onOperatorBack() }
    }

    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
    }
}
