package com.example.ecogreen.ui.auth

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.ecogreen.MainActivity
import com.example.ecogreen.databinding.FragmentDemoLoginBinding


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
        b.enterDemoButton.setOnClickListener {
            val name = b.nameInput.text.toString().trim()
            val password = b.passwordInput.text.toString().toCharArray()
            if (name.isEmpty() || password.isEmpty()) {
                b.passwordInput.error = "Nhập đủ tên đăng nhập và mật khẩu."
                return@setOnClickListener
            }
            b.enterDemoButton.isEnabled = false
            b.enterDemoButton.text = "Đang kiểm tra…"
            host.onDemoLogin(name,password) { error ->
                _binding?.let { form ->
                    form.enterDemoButton.isEnabled = true
                    form.enterDemoButton.text = "Đăng nhập"
                    form.passwordInput.text.clear()
                    form.passwordInput.error = error
                }
            }
        }
    }

    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
    }
}
