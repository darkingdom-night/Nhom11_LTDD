package com.example.ecogreen.ui.profile

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.ecogreen.MainActivity
import com.example.ecogreen.model.DemoPolicy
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
        val session = host.getDemoSession()
        b.demoRoleLabel.text = "${session?.displayName ?: "Chưa chọn tên"} • ${session?.role?.displayName ?: "Chưa chọn vai trò"}"
        b.manageOrdersButton.visibility = if (DemoPolicy.canManageAllOrders(session?.role)) View.VISIBLE else View.GONE
        b.changeRoleButton.setOnClickListener { host.onProfileSwitchRole() }
        b.logoutButton.setOnClickListener { host.onProfileLogout() }
        b.nameInput.setText(saved.name)
        b.phoneInput.setText(saved.phone)
        b.addressInput.setText(saved.address)
        b.profileTitle.text = session?.displayName ?: saved.name.ifBlank { "Khách hàng EcoGreen" }
        b.profileSubtitle.text = if (saved.address.isBlank()) "Chưa thêm địa chỉ nhận hàng" else saved.address
        b.saveButton.setOnClickListener {
            val name = b.nameInput.text.toString().trim()
            val phone = b.phoneInput.text.toString().trim()
            val address = b.addressInput.text.toString().trim()
            if (phone.isNotBlank() && !phone.matches(Regex("[0-9]{10,11}"))) {
                b.phoneInput.error = "Số điện thoại gồm 10–11 chữ số"
            } else if (host.onProfileSave(name, phone, address)) {
                b.profileTitle.text = session?.displayName ?: name.ifBlank { "Khách hàng EcoGreen" }
                b.profileSubtitle.text = address.ifBlank { "Chưa thêm địa chỉ nhận hàng" }
            }
        }
        b.favoritesButton.setOnClickListener { host.onProfileFavorites() }
        b.ordersButton.setOnClickListener { host.onProfileOrders() }
        b.rolesButton.setOnClickListener { host.onProfileRoles() }
        b.demoGuideButton.setOnClickListener { host.onProfileGuide() }
        b.manageOrdersButton.setOnClickListener { host.onProfileManageOrders() }
    }

    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
    }
}
