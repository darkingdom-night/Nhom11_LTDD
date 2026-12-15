package com.example.ecogreen.ui.catalog

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.ecogreen.model.Product


/** State for the customer catalog. Local sample data; no network access. */
class CatalogViewModel : ViewModel() {
    data class ProductCard(val product: Product, val favorite: Boolean)
    private val _items = MutableLiveData<List<ProductCard>>(emptyList())
    val items: LiveData<List<ProductCard>> = _items

    private val _mode = MutableLiveData(false)
    val onlyFavorites: LiveData<Boolean> = _mode
    private val _category = MutableLiveData("Tất cả")
    val category: LiveData<String> = _category
    private val _query = MutableLiveData("")
    val query: LiveData<String> = _query

    private var savedFavorites: Set<String> = emptySet()

    private var products = emptyList<Product>()
    fun setProducts(items: List<Product>) {
        products = items
        refresh()
    }

    fun showCatalog(query: String = "", category: String = "Tất cả", favoritesOnly: Boolean = false) {
        _mode.value = favoritesOnly
        _query.value = query
        _category.value = category
        refresh()
    }

    fun updateQuery(value: String) {
        if (_query.value == value) return
        _query.value = value
        refresh()
    }

    fun updateCategory(value: String) {
        if (_category.value == value) return
        _category.value = value
        refresh()
    }

    fun setFavoriteIds(ids: Set<String>) {
        savedFavorites = ids.toSet()
        refresh()
    }

    private fun refresh() {
        val queryValue = _query.value.orEmpty().trim()
        val categoryValue = _category.value ?: "Tất cả"
        val onlySaved = _mode.value == true
        _items.value = products
            .asSequence()
            .filter { !onlySaved || it.id in savedFavorites }
            .filter { categoryValue == "Tất cả" || it.category == categoryValue }
            .filter {
                queryValue.isEmpty() || it.name.contains(queryValue, ignoreCase = true) ||
                    it.origin.contains(queryValue, ignoreCase = true)
            }
            .map { ProductCard(it, it.id in savedFavorites) }
            .toList()
    }
}
