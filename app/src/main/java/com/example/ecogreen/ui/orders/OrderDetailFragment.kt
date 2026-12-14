package com.example.ecogreen.ui.orders

import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.example.ecogreen.MainActivity
import com.example.ecogreen.model.DemoRole
import com.example.ecogreen.R
import com.example.ecogreen.databinding.FragmentOrderDetailBinding
import com.example.ecogreen.databinding.ItemOrderLineBinding
import java.text.NumberFormat
import java.util.Locale

class OrderDetailFragment : Fragment() {
    private var _binding: FragmentOrderDetailBinding? = null
    private val b get() = requireNotNull(_binding)
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, state: Bundle?): View {
        _binding = FragmentOrderDetailBinding.inflate(inflater, container, false)
        return b.root
    }

    override fun onViewCreated(view: View, state: Bundle?) {
        super.onViewCreated(view, state)
        val host = requireActivity() as MainActivity
        val index = requireArguments().getInt(ARG_INDEX, -1)
        val order = host.getLocalOrder(index) ?: run { host.onOrderDetailBack(); return }
        fun cash(n: Int) = "${NumberFormat.getNumberInstance(Locale("vi", "VN")).format(n)} đ"
        b.backButton.setOnClickListener { host.onOrderDetailBack() }
        b.orderNumber.text = "#EG${(index + 1).toString().padStart(5, '0')}"
        b.orderDate.text = "Ngày đặt: ${order.time}"
        b.statusTitle.text = order.status.removeSuffix(" (mô phỏng)")
        b.statusCaption.text = when {
            order.status.contains("hủy", true) -> "Đơn hàng này đã được hủy trên thiết bị."
            order.status.contains("Đã giao", true) -> "Đơn hàng đã hoàn tất trong quy trình mô phỏng."
            order.status.contains("Đang giao", true) -> "Đơn hàng đang ở bước giao hàng mô phỏng."
            order.status.contains("chuẩn bị", true) -> "Nhân viên kho đang chuẩn bị đơn mô phỏng."
            else -> "Đơn hàng đã được ghi nhận trên thiết bị."
        }
        b.receiverName.text = order.name.ifBlank { "Chưa cung cấp tên" }
        b.receiverPhone.text = order.phone.ifBlank { "Chưa có số điện thoại" }
        b.receiverAddress.text = order.address.ifBlank { "Chưa có địa chỉ" }
        b.orderNote.text = if (order.note.isBlank()) "Không có ghi chú" else order.note
        b.orderTotal.text = cash(order.total)
        b.itemsContainer.removeAllViews()
        if (order.items.isEmpty()) {
            b.itemsContainer.addView(TextView(requireContext()).apply {
                text = "Đơn hàng phiên bản cũ không có chi tiết sản phẩm."; textSize = 14f
                setTextColor(resources.getColor(R.color.eco_muted, null))
            })
        } else order.items.forEach { line ->
            val item = ItemOrderLineBinding.inflate(layoutInflater, b.itemsContainer, false)
            item.itemName.text = "${line.emoji}  ${line.productName}"
            item.itemInfo.text = "${line.quantity} kg × ${cash(line.price)}"
            item.itemAmount.text = cash(line.quantity * line.price)
            b.itemsContainer.addView(item.root)
        }
        val canceled = order.status.contains("hủy", true)
        val progress = when {
            canceled -> 0
            order.status.contains("Đã giao", true) -> 4
            order.status.contains("Đang giao", true) -> 3
            order.status.contains("chuẩn bị", true) -> 2
            else -> 1
        }
        listOf(b.stepOne, b.stepTwo, b.stepThree, b.stepFour).forEachIndexed { pos, label ->
            label.setTextColor(resources.getColor(if (pos < progress) R.color.eco_green else R.color.eco_muted, null))
            label.alpha = if (pos < progress) 1f else .75f
        }
        b.timelineHint.text = if (canceled) "Đơn đã hủy · quy trình dừng lại" else "Các bước được cập nhật thủ công trong bản demo"
        val isCustomer = host.getDemoSession()?.role == DemoRole.CUSTOMER
        b.cancelButton.visibility = if (isCustomer && order.status == "Đã tiếp nhận (mô phỏng)") View.VISIBLE else View.GONE
        b.cancelButton.setOnClickListener {
            AlertDialog.Builder(requireContext())
                .setTitle("Xác nhận hủy đơn")
                .setMessage("Bạn muốn hủy đơn ${b.orderNumber.text}? Thao tác chỉ ảnh hưởng dữ liệu cục bộ.")
                .setNegativeButton("Quay lại", null)
                .setPositiveButton("Hủy đơn") { _, _ -> host.onOrderCancel(index) }
                .show()
        }
        b.reorderButton.isEnabled = isCustomer && order.items.isNotEmpty()
        b.reorderButton.alpha = if (b.reorderButton.isEnabled) 1f else .5f
        b.reorderButton.setOnClickListener { host.onOrderReorder(index) }
    }

    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
    }

    companion object {
        private const val ARG_INDEX = "order_index"
        fun newInstance(index: Int) = OrderDetailFragment().apply {
            arguments = Bundle().apply { putInt(ARG_INDEX, index) }
        }
    }
}
