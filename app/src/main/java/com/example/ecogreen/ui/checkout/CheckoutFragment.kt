package com.example.ecogreen.ui.checkout

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.example.ecogreen.MainActivity
import com.example.ecogreen.databinding.FragmentCheckoutBinding
import java.text.NumberFormat
import java.util.Locale

/** Thu tiền COD chỉ là nhãn mô phỏng; không gọi cổng thanh toán thật. */
class CheckoutFragment : Fragment() {
    private var _binding: FragmentCheckoutBinding? = null
    private val binding get() = requireNotNull(_binding)

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, state: Bundle?): View {
        _binding = FragmentCheckoutBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, state: Bundle?) {
        super.onViewCreated(view, state)
        val host = requireActivity() as MainActivity
        val receiver = host.savedReceiver()
        binding.nameInput.setText(receiver.name)
        binding.phoneInput.setText(receiver.phone)
        binding.addressInput.setText(receiver.address)
        val money = NumberFormat.getNumberInstance(Locale("vi", "VN"))
        binding.itemsSummary.text = host.getCartLines().joinToString("\n") { line ->
            "• ${line.product.name} × ${line.quantity} kg — ${money.format(line.quantity * line.product.price)} đ"
        }
        binding.orderTotal.text = "${money.format(host.getCartTotal())} đ"
        binding.backButton.setOnClickListener { host.onCheckoutBack() }
        binding.confirmButton.setOnClickListener {
            val name = binding.nameInput.text.toString().trim()
            val phone = binding.phoneInput.text.toString().trim()
            val address = binding.addressInput.text.toString().trim()
            val note = binding.noteInput.text.toString().trim()
            var valid = true
            if (name.isBlank()) {
                binding.nameInput.error = "Vui lòng nhập tên người nhận"
                valid = false
            }
            if (!phone.matches(Regex("[0-9]{10,11}"))) {
                binding.phoneInput.error = "Số điện thoại phải có 10–11 chữ số"
                valid = false
            }
            if (address.isBlank()) {
                binding.addressInput.error = "Vui lòng nhập địa chỉ nhận hàng"
                valid = false
            }
            if (valid) {
                // Confirm before writing an order to local storage or reserving demo inventory.
                MaterialAlertDialogBuilder(requireContext())
                    .setTitle("Xác nhận đơn hàng")
                    .setMessage("Người nhận: $name\nĐiện thoại: $phone\nĐịa chỉ: $address\nTổng tiền mô phỏng: ${binding.orderTotal.text}\n\nĐây là đơn demo offline, không thanh toán thật.")
                    .setNegativeButton("Kiểm tra lại", null)
                    .setPositiveButton("Xác nhận đặt hàng") { _, _ ->
                        host.submitLocalOrder(name, phone, address, note)
                    }
                    .setCancelable(false)
                    .show()
            }
        }
    }

    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
    }
}
