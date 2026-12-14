package com.example.ecogreen.ui.catalog

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.ecogreen.R
import com.example.ecogreen.databinding.ItemProductBinding
import java.text.NumberFormat
import java.util.Locale

class ProductAdapter(
    private val open: (String) -> Unit,
    private val add: (String) -> Unit,
    private val toggleFavorite: (String) -> Unit
) : ListAdapter<CatalogViewModel.ProductCard, ProductAdapter.Holder>(Diff) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
        val binding = ItemProductBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return Holder(binding)
    }

    override fun onBindViewHolder(holder: Holder, position: Int) = holder.bind(getItem(position))

    inner class Holder(private val binding: ItemProductBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(card: CatalogViewModel.ProductCard) {
            val p = card.product
            binding.productName.text = p.name
            binding.productOrigin.text = "Nông trại EcoGreen · ${p.origin}"
            binding.productPrice.text = NumberFormat.getNumberInstance(Locale("vi", "VN")).format(p.price) + "đ"
            binding.productEmoji.text = p.emoji
            binding.favoriteButton.text = if (card.favorite) "♥" else "♡"
            val photo = when (p.id) {
                "CT01" -> R.drawable.sample_tomato
                "XL02" -> R.drawable.sample_lettuce
                "CR03" -> R.drawable.sample_carrot
                else -> 0
            }
            if (photo != 0) {
                binding.productImage.setImageResource(photo)
                binding.productImage.visibility = View.VISIBLE
                binding.productEmoji.visibility = View.GONE
            } else {
                binding.productImage.setImageDrawable(null)
                binding.productImage.visibility = View.GONE
                binding.productEmoji.visibility = View.VISIBLE
            }
            binding.root.setOnClickListener { open(p.id) }
            binding.productImage.setOnClickListener { open(p.id) }
            binding.addButton.setOnClickListener { add(p.id) }
            binding.favoriteButton.setOnClickListener { toggleFavorite(p.id) }
        }
    }

    private object Diff : DiffUtil.ItemCallback<CatalogViewModel.ProductCard>() {
        override fun areItemsTheSame(oldItem: CatalogViewModel.ProductCard, newItem: CatalogViewModel.ProductCard) =
            oldItem.product.id == newItem.product.id
        override fun areContentsTheSame(oldItem: CatalogViewModel.ProductCard, newItem: CatalogViewModel.ProductCard) =
            oldItem == newItem
    }
}
