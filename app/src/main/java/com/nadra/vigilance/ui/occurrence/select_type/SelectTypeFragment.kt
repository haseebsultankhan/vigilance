package com.nadra.vigilance.ui.occurrence.select_type

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.nadra.vigilance.R
import com.nadra.vigilance.data.model.OccurrenceType
import com.nadra.vigilance.ui.adapter.OccurrenceTypeAdapter
import com.nadra.vigilance.ui.report.ReportViewModel
import com.nadra.vigilance.utils.*

class SelectTypeFragment : Fragment() {

    private val viewModel: ReportViewModel by activityViewModels()
    private var selectedType: OccurrenceType? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_select_type, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val totalSteps = arguments?.getInt(Constants.ARG_TOTAL_STEPS, 4) ?: 4

        // ─── Toolbar ──────────────────────────────────────────
        view.findViewById<View>(R.id.btnToolbarBack).setOnClickListener {
            findNavController().popBackStack()
        }

        // ─── Offline Banner ───────────────────────────────────
        val offlineBanner = view.findViewById<View>(R.id.offlineBanner)
        if (NetworkUtils.isOnline(requireContext())) offlineBanner.gone() else offlineBanner.visible()

        // ─── Step Info ────────────────────────────────────────
        view.findViewById<TextView>(R.id.tvStepNumber).text =
            getString(R.string.step_format, 1, totalSteps)

        // ─── Occurrence Types RecyclerView ────────────────────
        val rvTypes = view.findViewById<RecyclerView>(R.id.rvOccurrenceTypes)
        rvTypes.layoutManager = LinearLayoutManager(requireContext())

        // Restore previous selection if any
        selectedType = viewModel.selectedOccurrenceType.value

        rvTypes.adapter = OccurrenceTypeAdapter(
            items = OccurrenceType.values().toList(),
            selectedType = selectedType,
            onItemClick = { type ->
                selectedType = type
                viewModel.setOccurrenceType(type)
            }
        )

        // ─── Bottom Navigation ────────────────────────────────
        val bottomNav = view.findViewById<View>(R.id.bottomNav)
        val btnBack = bottomNav.findViewById<View>(R.id.btnBack)
        val btnNext = bottomNav.findViewById<View>(R.id.btnNext)

        btnBack.setOnClickListener {
            findNavController().popBackStack()
        }

        btnNext.setOnClickListener {
            val type = selectedType
            if (type == null) {
                requireContext().showToast(getString(R.string.error_select_occurrence_type))
                return@setOnClickListener
            }

            viewModel.setOccurrenceType(type)

            val bundle = Bundle().apply {
                putString(Constants.ARG_OCCURRENCE_TYPE, type.name)
                putInt(Constants.ARG_TOTAL_STEPS, type.totalSteps)
            }
            findNavController().navigate(R.id.action_selectType_to_officerDetails, bundle)
        }
    }
}
