package com.example.ecogreen.ui.trace

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.ecogreen.MainActivity
import com.example.ecogreen.databinding.FragmentTraceBinding

/** Farm-to-table timeline: only illustrative information, never verified provenance. */
class TraceFragment : Fragment() {
    private var _binding: FragmentTraceBinding? = null
    private val b get() = requireNotNull(_binding)

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, state: Bundle?): View {
        _binding = FragmentTraceBinding.inflate(inflater, container, false)
        return b.root
    }

    override fun onViewCreated(view: View, state: Bundle?) {
        super.onViewCreated(view, state)
        val host = requireActivity() as MainActivity
        val id = requireArguments().getString(ARG_ID) ?: return
        val p = host.getProductById(id) ?: return
        b.backButton.setOnClickListener { host.onTraceBack() }
        b.backDetailButton.setOnClickListener { host.onTraceBack() }
        b.productEmoji.text = p.emoji
        b.productName.text = p.name
        b.productLocation.text = "Vùng trồng minh họa: ${p.origin}"
        b.lotCode.text = "Mã lô demo: EG-${p.id}-2026"
        b.traceSummary.text = "Quy trình tham khảo của ${p.name}. Các mốc thời gian, chứng từ và chứng nhận chưa được xác minh."
    }

    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
    }

    companion object {
        private const val ARG_ID = "product_id"
        fun newInstance(id: String) = TraceFragment().apply {
            arguments = Bundle().apply { putString(ARG_ID, id) }
        }
    }
}
