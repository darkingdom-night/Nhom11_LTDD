package com.example.ecogreen.ui.operations

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.ecogreen.databinding.ItemOperationalOrderBinding
import com.example.ecogreen.model.LocalOrder
import java.text.NumberFormat
import java.util.Locale

internal data class OperationalRow(val order: LocalOrder, val nextStatus: String?, val actionLabel: String?)

internal class OperationalOrderAdapter(private val onAction: (OperationalRow) -> Unit) :
    ListAdapter<OperationalRow, OperationalOrderAdapter.Holder>(DIFF) {
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder =
        Holder(ItemOperationalOrderBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: Holder, position: Int) = holder.bind(getItem(position), onAction)

    class Holder(private val b: ItemOperationalOrderBinding) : RecyclerView.ViewHolder(b.root) {
        fun bind(row: OperationalRow, onAction: (OperationalRow) -> Unit) {
            val o = row.order
            b.orderTitle.text = "Đơn #${o.index + 1}  •  ${o.time}"
            b.orderStatus.text = o.status
            b.orderBuyer.text = "Người nhận: ${o.name.ifBlank { "Chưa có tên" }}" +
                if (o.address.isBlank()) "" else "\nĐịa chỉ: ${o.address}"
            b.orderItems.text = if (o.items.isEmpty()) "Đơn cũ chưa lưu chi tiết sản phẩm" else
                o.items.joinToString("\n") { "• ${it.productName} × ${it.quantity} kg" }
            b.orderAmount.text = NumberFormat.getNumberInstance(Locale("vi", "VN"))
                .format(o.total) + " đ"
            b.nextAction.visibility = if (row.nextStatus == null) View.GONE else View.VISIBLE
            b.nextAction.text = row.actionLabel ?: "Chuyển bước"
            b.nextAction.setOnClickListener { onAction(row) }
        }
    }

    companion object {
        private val DIFF = object : DiffUtil.ItemCallback<OperationalRow>() {
            override fun areItemsTheSame(oldItem: OperationalRow, newItem: OperationalRow): Boolean =
                oldItem.order.index == newItem.order.index
            override fun areContentsTheSame(oldItem: OperationalRow, newItem: OperationalRow): Boolean =
                oldItem == newItem
        }
    }
}
