package com.example.ecogreen.ui.auth

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import androidx.fragment.app.Fragment
import com.example.ecogreen.MainActivity
import com.example.ecogreen.databinding.FragmentDemoLoginBinding
import com.example.ecogreen.model.DemoRole

/** Role selection for an OFFLINE classroom demo; no passwords or security claims. */
class DemoLoginFragment : Fragment() {
    private var _binding: FragmentDemoLoginBinding? = null
    private val b get() = requireNotNull(_binding)

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDemoLoginBinding.inflate(inflater, container, false)
        return b.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val host = requireActivity() as MainActivity
        val session = host.getDemoSession()
        b.nameInput.setText(session?.displayName ?: host.savedReceiver().name)
        val roles = DemoRole.entries.toList()
        val adapter = ArrayAdapter(
            requireContext(), android.R.layout.simple_spinner_item, roles.map { it.displayName }
        ).also { it.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item) }
        b.roleSpinner.adapter = adapter
        b.roleSpinner.setSelection(roles.indexOf(session?.role ?: DemoRole.CUSTOMER))
        b.enterDemoButton.setOnClickListener {
            val name = b.nameInput.text.toString().trim()
            if (name.length !in 2..60) {
                b.nameInput.error = "Vui lòng nhập tên hiển thị (2–60 ký tự)"
                b.nameInput.requestFocus()
            } else {
                host.onDemoLogin(name, roles[b.roleSpinner.selectedItemPosition])
            }
        }
        b.quickCustomerButton.setOnClickListener {
            host.onDemoLogin("Khách hàng demo", DemoRole.CUSTOMER)
        }
    }

    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
    }
}
