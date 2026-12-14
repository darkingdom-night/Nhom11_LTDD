package com.example.ecogreen.ui.cart

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.ecogreen.R
import com.example.ecogreen.databinding.ItemCartBinding
import com.example.ecogreen.model.CartLine
import java.text.NumberFormat
import java.util.Locale

class CartAdapter(
    private val changeQuantity: (String, Int) -> Unit,
    private val remove: (String) -> Unit
) : ListAdapter<CartLine, CartAdapter.Holder>(Diff) {
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder = Holder(
        ItemCartBinding.inflate(LayoutInflater.from(parent.context), parent, false)
    )
    override fun onBindViewHolder(holder: Holder, position: Int) = holder.bind(getItem(position))

    inner class Holder(private val binding: ItemCartBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(line: CartLine) {
            val p = line.product
            val currency = NumberFormat.getNumberInstance(Locale("vi", "VN"))
            binding.productName.text = p.name
            binding.productOrigin.text = "${p.origin} · ${p.category}"
            binding.productPrice.text = "${currency.format(p.price * line.quantity)} đ  •  ${currency.format(p.price)} đ/kg"
            binding.quantityText.text = "${line.quantity} kg"
            binding.productEmoji.text = p.emoji
            val resId = when (p.id) {
                "CT01" -> R.drawable.sample_tomato
                "XL02" -> R.drawable.sample_lettuce
                "CR03" -> R.drawable.sample_carrot
                else -> 0
            }
            if (resId == 0) {
                binding.productImage.visibility = View.GONE
                binding.productEmoji.visibility = View.VISIBLE
            } else {
                binding.productImage.setImageResource(resId)
                binding.productImage.visibility = View.VISIBLE
                binding.productEmoji.visibility = View.GONE
            }
            binding.decreaseButton.setOnClickListener { changeQuantity(p.id, -1) }
            binding.increaseButton.setOnClickListener { changeQuantity(p.id, 1) }
            binding.removeButton.setOnClickListener { remove(p.id) }
        }
    }

    private object Diff : DiffUtil.ItemCallback<CartLine>() {
        override fun areItemsTheSame(old: CartLine, new: CartLine): Boolean =
            old.product.id == new.product.id
        override fun areContentsTheSame(old: CartLine, new: CartLine): Boolean = old == new
    }
}
