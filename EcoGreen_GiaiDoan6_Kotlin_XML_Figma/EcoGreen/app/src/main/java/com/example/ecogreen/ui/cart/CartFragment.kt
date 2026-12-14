package com.example.ecogreen.ui.cart

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.ecogreen.MainActivity
import com.example.ecogreen.databinding.FragmentCartBinding
import java.text.NumberFormat
import java.util.Locale

class CartFragment : Fragment() {
    private var _binding: FragmentCartBinding? = null
    private val binding get() = requireNotNull(_binding)
    private lateinit var adapter: CartAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, state: Bundle?): View {
        _binding = FragmentCartBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, state: Bundle?) {
        super.onViewCreated(view, state)
        val host = requireActivity() as MainActivity
        adapter = CartAdapter(
            changeQuantity = { id, amount -> host.onCartChange(id, amount); render() },
            remove = { id -> host.onCartRemove(id); render() }
        )
        binding.cartRecycler.layoutManager = LinearLayoutManager(requireContext())
        binding.cartRecycler.adapter = adapter
        binding.checkoutButton.setOnClickListener { host.onCartCheckout() }
        binding.shopNowButton.setOnClickListener { host.onCartShop() }
        render()
    }

    private fun render() {
        val host = requireActivity() as MainActivity
        val lines = host.getCartLines()
        val isEmpty = lines.isEmpty()
        adapter.submitList(lines)
        binding.itemCount.text = if (isEmpty) "Chọn sản phẩm yêu thích để mua sắm" else
            "${lines.sumOf { it.quantity }} kg · ${lines.size} loại nông sản"
        binding.cartRecycler.visibility = if (isEmpty) View.GONE else View.VISIBLE
        binding.emptyState.visibility = if (isEmpty) View.VISIBLE else View.GONE
        binding.cartSummary.visibility = if (isEmpty) View.GONE else View.VISIBLE
        binding.subtotalText.text = "${NumberFormat.getNumberInstance(Locale("vi", "VN")).format(host.getCartTotal())} đ"
    }

    override fun onDestroyView() {
        binding.cartRecycler.adapter = null
        _binding = null
        super.onDestroyView()
    }
}
