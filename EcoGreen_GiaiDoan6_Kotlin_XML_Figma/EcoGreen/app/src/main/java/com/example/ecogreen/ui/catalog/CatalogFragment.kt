package com.example.ecogreen.ui.catalog

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.GridLayoutManager
import com.example.ecogreen.MainActivity
import com.example.ecogreen.R
import com.example.ecogreen.databinding.FragmentCatalogBinding

/** Customer storefront. Uses ViewBinding + RecyclerView + a lifecycle-aware ViewModel. */
class CatalogFragment : Fragment() {
    private var _binding: FragmentCatalogBinding? = null
    private val binding get() = requireNotNull(_binding)
    private val model: CatalogViewModel by activityViewModels()
    private lateinit var adapter: ProductAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, state: Bundle?): View {
        _binding = FragmentCatalogBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, state: Bundle?) {
        super.onViewCreated(view, state)
        val host = requireActivity() as MainActivity
        adapter = ProductAdapter(host::onCatalogProductClick, host::onCatalogAdd, host::onCatalogToggleFavorite)
        binding.productsRecycler.layoutManager = GridLayoutManager(requireContext(), 2)
        binding.productsRecycler.adapter = adapter
        binding.productsRecycler.isNestedScrollingEnabled = false
        binding.productsRecycler.setHasFixedSize(false)
        binding.bannerImage.setImageResource(R.drawable.sample_banner)
        binding.deliveryAddress.setOnClickListener { host.onCatalogProfile() }
        binding.farmLink.setOnClickListener { host.onCatalogSupplier() }
        binding.favoritesLink.setOnClickListener { host.onCatalogFavorites() }
        binding.clearSearch.setOnClickListener { binding.searchInput.setText("") }

        val choices = mapOf(
            binding.categoryAll to "Tất cả",
            binding.categoryLeaves to "Rau lá",
            binding.categoryRoots to "Rau củ",
            binding.categoryFruit to "Trái cây"
        )
        choices.forEach { (button, value) -> button.setOnClickListener { model.updateCategory(value) } }
        binding.searchInput.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                model.updateQuery(s?.toString().orEmpty())
            }
            override fun afterTextChanged(s: Editable?) = Unit
        })
        model.items.observe(viewLifecycleOwner) { cards ->
            adapter.submitList(cards)
            binding.emptyState.visibility = if (cards.isEmpty()) View.VISIBLE else View.GONE
            binding.resultCount.text = "Gợi ý cho bạn · ${cards.size} sản phẩm"
        }
        model.query.observe(viewLifecycleOwner) { current ->
            if (binding.searchInput.text.toString() != current) binding.searchInput.setText(current)
            binding.clearSearch.visibility = if (current.isBlank()) View.GONE else View.VISIBLE
        }
        model.category.observe(viewLifecycleOwner) { current ->
            choices.forEach { (button, value) ->
                button.isSelected = value == current
                button.setTextColor(resources.getColor(if (value == current) R.color.eco_white else R.color.eco_ink, null))
            }
        }
        model.onlyFavorites.observe(viewLifecycleOwner) { onlySaved ->
            binding.bannerSection.visibility = if (onlySaved) View.GONE else View.VISIBLE
            binding.categorySection.visibility = if (onlySaved) View.GONE else View.VISIBLE
            binding.farmLink.visibility = if (onlySaved) View.GONE else View.VISIBLE
            binding.favoritesLink.visibility = if (onlySaved) View.GONE else View.VISIBLE
            binding.sectionTitle.text = if (onlySaved) "Sản phẩm yêu thích" else "Khám phá nông sản"
            binding.resultCount.text = if (onlySaved) "Danh sách đã lưu" else "Gợi ý cho bạn"
        }
    }

    override fun onDestroyView() {
        binding.productsRecycler.adapter = null
        _binding = null
        super.onDestroyView()
    }
}
