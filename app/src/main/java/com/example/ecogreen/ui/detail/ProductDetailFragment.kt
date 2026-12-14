package com.example.ecogreen.ui.detail

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.ecogreen.MainActivity
import com.example.ecogreen.model.DemoCartPolicy
import com.example.ecogreen.R
import com.example.ecogreen.databinding.FragmentProductDetailBinding
import java.text.NumberFormat
import java.util.Locale

/** Trang chi tiết sản phẩm theo thiết kế Figma; không tạo View động trong Activity. */
class ProductDetailFragment : Fragment() {
    private var _binding: FragmentProductDetailBinding? = null
    private val binding get() = requireNotNull(_binding)
    private var quantity = 1

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, state: Bundle?): View {
        _binding = FragmentProductDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, state: Bundle?) {
        super.onViewCreated(view, state)
        quantity = (state?.getInt("selected_kg", 1) ?: 1)
            .coerceIn(1, DemoCartPolicy.MAX_KG_PER_PRODUCT)
        val host = requireActivity() as MainActivity
        val id = requireArguments().getString(ARG_ID) ?: return
        val product = host.getProductById(id) ?: return
        val vn = NumberFormat.getNumberInstance(Locale("vi", "VN"))
        fun displayMoney(amount: Int) = "${vn.format(amount)} đ"

        binding.productName.text = product.name
        binding.productPrice.text = "${displayMoney(product.price)} / kg"
        binding.productOrigin.text = "📍 Vùng trồng: ${product.origin}"
        binding.productCategory.text = "Danh mục: ${product.category} · Mã: ${product.id}"
        binding.productDescription.text = product.description
        binding.stockText.text = "Tồn kho minh họa: ${host.getProductStock(id)} kg"
        binding.productEmoji.text = product.emoji
        val photo = when (id) {
            "CT01" -> R.drawable.sample_tomato
            "XL02" -> R.drawable.sample_lettuce
            "CR03" -> R.drawable.sample_carrot
            else -> 0
        }
        if (photo == 0) {
            binding.productEmoji.visibility = View.VISIBLE
            binding.productImage.visibility = View.GONE
        } else {
            binding.productImage.setImageResource(photo)
            binding.productImage.visibility = View.VISIBLE
            binding.productEmoji.visibility = View.GONE
        }
        fun updateFavorite() {
            binding.favoriteButton.text = if (host.isFavorite(id)) "♥" else "♡"
        }
        fun updateQuantity() {
            binding.quantityText.text = quantity.toString()
            binding.addButton.text = "Thêm vào giỏ · ${displayMoney(product.price * quantity)}"
            binding.decreaseButton.alpha = if (quantity <= 1) 0.5f else 1f
        }
        updateFavorite()
        updateQuantity()
        binding.backButton.setOnClickListener { host.onDetailBack() }
        binding.favoriteButton.setOnClickListener { host.onDetailToggleFavorite(id); updateFavorite() }
        binding.decreaseButton.setOnClickListener { if (quantity > 1) { quantity--; updateQuantity() } }
        binding.increaseButton.setOnClickListener { if (quantity < DemoCartPolicy.MAX_KG_PER_PRODUCT) { quantity++; updateQuantity() } }
        binding.addButton.setOnClickListener { host.onDetailAddToCart(id, quantity) }
        binding.openCartButton.setOnClickListener { host.onDetailOpenCart() }
        binding.traceButton.setOnClickListener { host.onDetailTrace(id) }
        binding.reviewsButton.setOnClickListener { host.onDetailReviews(id) }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putInt("selected_kg", quantity)
        super.onSaveInstanceState(outState)
    }

    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
    }

    companion object {
        private const val ARG_ID = "product_id"
        fun newInstance(id: String): ProductDetailFragment = ProductDetailFragment().apply {
            arguments = Bundle().apply { putString(ARG_ID, id) }
        }
    }
}
