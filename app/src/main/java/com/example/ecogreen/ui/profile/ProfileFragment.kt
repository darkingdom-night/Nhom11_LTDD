package com.example.ecogreen.ui.profile

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.ecogreen.MainActivity
import com.example.ecogreen.databinding.FragmentProfileBinding

/** Profile is local only; this is not a logged-in identity. */
class ProfileFragment : Fragment() {
    private var _binding: FragmentProfileBinding? = null
    private val b get() = requireNotNull(_binding)

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, state: Bundle?): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return b.root
    }

    override fun onViewCreated(view: View, state: Bundle?) {
        super.onViewCreated(view, state)
        val host = requireActivity() as MainActivity
        val saved = host.savedReceiver()
        b.nameInput.setText(saved.name)
        b.phoneInput.setText(saved.phone)
        b.addressInput.setText(saved.address)
        b.profileTitle.text = saved.name.ifBlank { "Khách hàng EcoGreen" }
        b.profileSubtitle.text = if (saved.address.isBlank()) "Chưa thêm địa chỉ nhận hàng" else saved.address
        b.saveButton.setOnClickListener {
            val name = b.nameInput.text.toString().trim()
            val phone = b.phoneInput.text.toString().trim()
            val address = b.addressInput.text.toString().trim()
            if (phone.isNotBlank() && !phone.matches(Regex("[0-9]{10,11}"))) {
                b.phoneInput.error = "Số điện thoại gồm 10–11 chữ số"
            } else if (host.onProfileSave(name, phone, address)) {
                b.profileTitle.text = name.ifBlank { "Khách hàng EcoGreen" }
                b.profileSubtitle.text = address.ifBlank { "Chưa thêm địa chỉ nhận hàng" }
            }
        }
        b.favoritesButton.setOnClickListener { host.onProfileFavorites() }
        b.ordersButton.setOnClickListener { host.onProfileOrders() }
        b.rolesButton.setOnClickListener { host.onProfileRoles() }
        b.manageOrdersButton.setOnClickListener { host.onProfileManageOrders() }
    }

    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
    }
}
