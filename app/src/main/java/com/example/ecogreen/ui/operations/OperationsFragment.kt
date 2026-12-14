package com.example.ecogreen.ui.operations

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.ecogreen.MainActivity
import com.example.ecogreen.databinding.FragmentOperationsBinding
import com.example.ecogreen.model.LocalOrder
import com.google.android.material.dialog.MaterialAlertDialogBuilder

/** Warehouse, shipping and admin process the same local order records. */
class OperationsFragment : Fragment() {
    private var _binding: FragmentOperationsBinding? = null
    private val b get() = requireNotNull(_binding)
    private lateinit var adapter: OperationalOrderAdapter
    private val mode get() = requireArguments().getString(ARG_MODE, "warehouse") ?: "warehouse"

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, state: Bundle?): View {
        _binding = FragmentOperationsBinding.inflate(inflater, container, false)
        return b.root
    }

    override fun onViewCreated(view: View, state: Bundle?) {
        super.onViewCreated(view, state)
        val host = requireActivity() as MainActivity
        b.pageTitle.text = when (mode) {
            "delivery" -> "Giao hàng"
            "manage" -> "Quản lý đơn hàng"
            else -> "Nhân viên kho"
        }
        b.pageDescription.text = when (mode) {
            "delivery" -> "Xác nhận giao đơn. Không sử dụng định vị hay vận chuyển thật."
            "manage" -> "Theo dõi mọi đơn và chuyển trạng thái trong bản demo offline."
            else -> "Chuẩn bị nông sản và bàn giao cho khâu giao hàng mô phỏng."
        }
        adapter = OperationalOrderAdapter(::confirmAction)
        b.operationsRecycler.layoutManager = LinearLayoutManager(requireContext())
        b.operationsRecycler.adapter = adapter
        b.backRolesButton.setOnClickListener { host.onOperatorBack() }
        render()
    }

    private fun render() {
        val host = requireActivity() as MainActivity
        val rows = host.getLocalOrders().asReversed()
            .filter { order -> when (mode) {
                "delivery" -> order.status == SHIPPING
                "warehouse" -> order.status == RECEIVED || order.status == PREPARING
                else -> true
            } }
            .map { order ->
                val next = nextStatus(order)
                val label = when (next) {
                    PREPARING -> "Bắt đầu chuẩn bị"
                    SHIPPING -> "Bàn giao cho giao hàng"
                    DELIVERED -> "Xác nhận đã giao"
                    else -> null
                }
                OperationalRow(order, next, label)
            }
        adapter.submitList(rows)
        b.orderCount.text = "${rows.size} đơn hàng • Các thao tác chỉ thay đổi dữ liệu trên máy này"
        b.operationsRecycler.visibility = if (rows.isEmpty()) View.GONE else View.VISIBLE
        b.emptyState.visibility = if (rows.isEmpty()) View.VISIBLE else View.GONE
    }

    private fun nextStatus(order: LocalOrder): String? = when (order.status) {
        RECEIVED -> if (mode == "warehouse" || mode == "manage") PREPARING else null
        PREPARING -> if (mode == "warehouse" || mode == "manage") SHIPPING else null
        SHIPPING -> if (mode == "delivery" || mode == "manage") DELIVERED else null
        else -> null
    }

    private fun confirmAction(row: OperationalRow) {
        val next = row.nextStatus ?: return
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Cập nhật đơn #${row.order.index + 1}")
            .setMessage("Chuyển sang “$next”? Thao tác chỉ để demo, không giao hàng thật.")
            .setNegativeButton("Kiểm tra lại", null)
            .setPositiveButton("Xác nhận") { _, _ ->
                (requireActivity() as MainActivity).onOperatorUpdateStatus(
                    row.order.index, row.order.status, next
                )
                render()
            }
            .show()
    }

    override fun onDestroyView() {
        b.operationsRecycler.adapter = null
        _binding = null
        super.onDestroyView()
    }

    companion object {
        private const val ARG_MODE = "mode"
        private const val RECEIVED = "Đã tiếp nhận (mô phỏng)"
        private const val PREPARING = "Đang chuẩn bị (mô phỏng)"
        private const val SHIPPING = "Đang giao (mô phỏng)"
        private const val DELIVERED = "Đã giao (mô phỏng)"
        fun newInstance(mode: String) = OperationsFragment().apply {
            arguments = Bundle().apply { putString(ARG_MODE, mode) }
        }
    }
}
