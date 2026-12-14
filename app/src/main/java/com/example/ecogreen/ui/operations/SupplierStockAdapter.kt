package com.example.ecogreen.ui.operations

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.ecogreen.databinding.ItemSupplierStockBinding
import com.example.ecogreen.model.Product

internal data class StockRow(val product: Product, val stockKg: Int)

internal class SupplierStockAdapter(
    private val onEdit: (String) -> Unit
) : ListAdapter<StockRow, SupplierStockAdapter.Holder>(DIFF) {
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder =
        Holder(ItemSupplierStockBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val row = getItem(position)
        holder.bind(row, onEdit)
    }

    class Holder(private val b: ItemSupplierStockBinding) : RecyclerView.ViewHolder(b.root) {
        fun bind(row: StockRow, onEdit: (String) -> Unit) {
            b.emoji.text = row.product.emoji
            b.productName.text = row.product.name
            b.productOrigin.text = "${row.product.id} • ${row.product.origin}"
            b.stockValue.text = "Tồn kho demo: ${row.stockKg} kg"
            b.editStockButton.setOnClickListener { onEdit(row.product.id) }
        }
    }

    companion object {
        private val DIFF = object : DiffUtil.ItemCallback<StockRow>() {
            override fun areItemsTheSame(oldItem: StockRow, newItem: StockRow): Boolean =
                oldItem.product.id == newItem.product.id
            override fun areContentsTheSame(oldItem: StockRow, newItem: StockRow): Boolean =
                oldItem == newItem
        }
    }
}
