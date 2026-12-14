package com.example.ecogreen.ui.guide

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.ecogreen.MainActivity
import com.example.ecogreen.databinding.FragmentDemoGuideBinding

/** Instructions for demonstrating the whole app on ONE Android emulator. */
class DemoGuideFragment : Fragment() {
    private var _binding: FragmentDemoGuideBinding? = null
    private val binding get() = requireNotNull(_binding)

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentDemoGuideBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val host = requireActivity() as MainActivity
        binding.startDemoButton.setOnClickListener { host.onGuideGoShopping() }
        binding.openOrdersButton.setOnClickListener { host.onGuideGoOrders() }
        binding.backProfileButton.setOnClickListener { host.onGuideBack() }
        binding.versionText.text = "EcoGreen 1.10-demo · Dữ liệu lưu trên thiết bị"
    }

    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
    }
}
