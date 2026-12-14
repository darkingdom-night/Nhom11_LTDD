package com.example.ecogreen.ui.operations

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.ecogreen.MainActivity
import com.example.ecogreen.databinding.FragmentRolesHubBinding

/** Each role is a local demo entry point, not real authentication. */
class RolesHubFragment : Fragment() {
    private var _binding: FragmentRolesHubBinding? = null
    private val b get() = requireNotNull(_binding)

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, state: Bundle?): View {
        _binding = FragmentRolesHubBinding.inflate(inflater, container, false)
        return b.root
    }

    override fun onViewCreated(view: View, state: Bundle?) {
        super.onViewCreated(view, state)
        val host = requireActivity() as MainActivity
        val orders = host.getLocalOrders()
        b.statusSummary.text = "${orders.size} đơn hàng demo • " +
            "${orders.count { it.status == \"Đã tiếp nhận (mô phỏng)\" || it.status == \"Đang chuẩn bị (mô phỏng)\" }} đơn đang chờ kho • " +
            "${orders.count { it.status == \"Đang giao (mô phỏng)\" }} đơn đang giao"
        b.supplierCard.setOnClickListener { host.onRolesSupplier() }
        b.adminCard.setOnClickListener { host.onRolesAdmin() }
        b.warehouseCard.setOnClickListener { host.onRolesWarehouse() }
        b.deliveryCard.setOnClickListener { host.onRolesDelivery() }
        b.backProfileButton.setOnClickListener { host.onRolesBack() }
    }

    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
    }
}
