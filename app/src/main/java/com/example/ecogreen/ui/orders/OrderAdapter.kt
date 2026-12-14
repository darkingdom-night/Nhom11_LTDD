package com.example.ecogreen.ui.orders

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.ecogreen.databinding.ItemLocalOrderBinding
import com.example.ecogreen.model.LocalOrder
import java.text.NumberFormat
import java.util.Locale

class OrderAdapter(private val open: (Int) -> Unit) :
    ListAdapter<LocalOrder, OrderAdapter.OrderHolder>(DIFF) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OrderHolder = OrderHolder(
        ItemLocalOrderBinding.inflate(LayoutInflater.from(parent.context), parent, false)
    )

    override fun onBindViewHolder(holder: OrderHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class OrderHolder(private val b: ItemLocalOrderBinding) : RecyclerView.ViewHolder(b.root) {
        fun bind(item: LocalOrder) {
            b.orderId.text = "#EG${(item.index + 1).toString().padStart(5, '0')}"
            b.orderDate.text = item.time.ifBlank { "Đơn hàng đã lưu" }
            b.orderStatus.text = item.status.removeSuffix(" (mô phỏng)")
            b.orderPreview.text = if (item.items.isEmpty()) "Đơn cũ chưa lưu danh sách nông sản" else
                item.items.joinToString(" · ", limit = 2, truncated = "…") { "${it.productName} ×${it.quantity}" }
            b.orderTotal.text = "${NumberFormat.getNumberInstance(Locale("vi", "VN")).format(item.total)} đ"
            b.orderStatus.setTextColor(android.graphics.Color.parseColor(when {
                item.status.contains("hủy", true) -> "#A44743"
                item.status.contains("giao", true) && item.status.contains("Đã", true) -> "#237851"
                item.status.contains("Đang giao", true) -> "#235E91"
                else -> "#A77514"
            }))
            b.root.setOnClickListener { open(item.index) }
            b.detailsButton.setOnClickListener { open(item.index) }
        }
    }

    companion object {
        private val DIFF = object : DiffUtil.ItemCallback<LocalOrder>() {
            override fun areItemsTheSame(oldItem: LocalOrder, newItem: LocalOrder) = oldItem.index == newItem.index
            override fun areContentsTheSame(oldItem: LocalOrder, newItem: LocalOrder) = oldItem == newItem
        }
    }
}
