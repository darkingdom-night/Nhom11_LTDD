package com.example.ecogreen.ui.orders

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.ecogreen.MainActivity
import com.example.ecogreen.R
import com.example.ecogreen.databinding.FragmentOrdersBinding
import com.example.ecogreen.model.LocalOrder

class OrdersFragment : Fragment() {
    private var _binding: FragmentOrdersBinding? = null
    private val b get() = requireNotNull(_binding)
    private lateinit var adapter: OrderAdapter
    private var filter = "Tất cả"

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, state: Bundle?): View {
        _binding = FragmentOrdersBinding.inflate(inflater, container, false)
        return b.root
    }

    override fun onViewCreated(view: View, state: Bundle?) {
        super.onViewCreated(view, state)
        val host = requireActivity() as MainActivity
        adapter = OrderAdapter(host::onOrderOpen)
        b.ordersRecycler.layoutManager = LinearLayoutManager(requireContext())
        b.ordersRecycler.adapter = adapter
        val filters = mapOf(
            b.filterAll to "Tất cả", b.filterProcessing to "Đang xử lý",
            b.filterDelivery to "Đang giao", b.filterDone to "Hoàn tất", b.filterCancelled to "Đã hủy"
        )
        filters.forEach { (button, value) -> button.setOnClickListener { filter = value; render() } }
        b.startShopping.setOnClickListener { host.onOrdersShop() }
        render()
    }

    private fun render() {
        val all = (requireActivity() as MainActivity).getLocalOrders().asReversed()
        val filtered = all.filter { order -> matches(order) }
        adapter.submitList(filtered)
        b.orderCount.text = "${all.size} đơn hàng · Dữ liệu lưu trên thiết bị"
        b.ordersRecycler.visibility = if (filtered.isEmpty()) View.GONE else View.VISIBLE
        b.emptyState.visibility = if (filtered.isEmpty()) View.VISIBLE else View.GONE
        val buttons = mapOf(
            b.filterAll to "Tất cả", b.filterProcessing to "Đang xử lý",
            b.filterDelivery to "Đang giao", b.filterDone to "Hoàn tất", b.filterCancelled to "Đã hủy"
        )
        buttons.forEach { (chip, value) ->
            chip.setBackgroundResource(if (value == filter) R.drawable.bg_chip_active else R.drawable.bg_chip_idle)
            chip.setTextColor(resources.getColor(if (value == filter) R.color.eco_white else R.color.eco_dark, null))
        }
    }

    private fun matches(order: LocalOrder): Boolean = when (filter) {
        "Đang xử lý" -> order.status.contains("tiếp nhận", true) || order.status.contains("chuẩn bị", true)
        "Đang giao" -> order.status.contains("Đang giao", true)
        "Hoàn tất" -> order.status.contains("Đã giao", true)
        "Đã hủy" -> order.status.contains("hủy", true)
        else -> true
    }

    override fun onDestroyView() {
        b.ordersRecycler.adapter = null
        _binding = null
        super.onDestroyView()
    }
}
