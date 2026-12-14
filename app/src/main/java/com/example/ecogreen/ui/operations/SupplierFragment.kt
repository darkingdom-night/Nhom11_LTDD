package com.example.ecogreen.ui.operations

import android.os.Bundle
import android.text.InputType
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.ecogreen.MainActivity
import com.example.ecogreen.databinding.FragmentSupplierBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class SupplierFragment : Fragment() {
    private var _binding: FragmentSupplierBinding? = null
    private val b get() = requireNotNull(_binding)
    private lateinit var adapter: SupplierStockAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, state: Bundle?): View {
        _binding = FragmentSupplierBinding.inflate(inflater, container, false)
        return b.root
    }

    override fun onViewCreated(view: View, state: Bundle?) {
        super.onViewCreated(view, state)
        val host = requireActivity() as MainActivity
        adapter = SupplierStockAdapter(::editStock)
        b.stockRecycler.layoutManager = LinearLayoutManager(requireContext())
        b.stockRecycler.adapter = adapter
        b.backRolesButton.setOnClickListener { host.onOperatorBack() }
        render()
    }

    private fun render() {
        val host = requireActivity() as MainActivity
        val rows = host.getSupplierProducts().map { StockRow(it, host.getProductStock(it.id)) }
        adapter.submitList(rows)
        b.summaryText.text = "${rows.size} sản phẩm • ${rows.sumOf { it.stockKg }} kg tồn kho minh họa"
    }

    private fun editStock(id: String) {
        val host = requireActivity() as MainActivity
        val product = host.getProductById(id) ?: return
        val entry = EditText(requireContext()).apply {
            inputType = InputType.TYPE_CLASS_NUMBER
            setSingleLine(true)
            setText(host.getProductStock(id).toString())
            setSelectAllOnFocus(true)
            setPadding(40, 22, 40, 22)
        }
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Tồn kho: ${product.name}")
            .setMessage("Nhập số kg mới (0–1.000.000). Dữ liệu chỉ lưu trên thiết bị.")
            .setView(entry)
            .setNegativeButton("Hủy", null)
            .setPositiveButton("Lưu") { _, _ ->
                val amount = entry.text.toString().trim().toIntOrNull()
                if (amount == null || amount !in 0..1_000_000) {
                    Toast.makeText(requireContext(), "Số kg không hợp lệ", Toast.LENGTH_SHORT).show()
                } else if (host.onSupplierSaveStock(id, amount)) {
                    render()
                }
            }
            .show()
    }

    override fun onDestroyView() {
        b.stockRecycler.adapter = null
        _binding = null
        super.onDestroyView()
    }
}
