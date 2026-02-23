package com.nadra.vigilance.ui.home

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
import com.nadra.vigilance.ui.adapter.DraftReportAdapter
import com.nadra.vigilance.ui.adapter.OccurrenceTypeAdapter
import com.nadra.vigilance.ui.report.ReportViewModel
import com.nadra.vigilance.utils.*

class HomeFragment : Fragment() {

    private val viewModel: ReportViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_home, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Reset wizard state for new report
        viewModel.resetWizard()

        // ─── Offline Banner ───────────────────────────────────
        val offlineBanner = view.findViewById<View>(R.id.offlineBanner)
        if (NetworkUtils.isOnline(requireContext())) {
            offlineBanner.gone()
        } else {
            offlineBanner.visible()
        }

        // ─── Draft Reports Section ────────────────────────────
        val tvDraftsTitle = view.findViewById<TextView>(R.id.tvDraftsSectionTitle)
        val rvDrafts = view.findViewById<RecyclerView>(R.id.rvDraftReports)

        viewModel.loadReports()
        viewModel.reportList.observe(viewLifecycleOwner) { reports ->
            if (reports.isNullOrEmpty()) {
                tvDraftsTitle.gone()
                rvDrafts.gone()
            } else {
                tvDraftsTitle.visible()
                rvDrafts.visible()
                // TODO: Map Report → DraftReport for display
            }
        }

        // ─── Occurrence Types List ────────────────────────────
        val rvTypes = view.findViewById<RecyclerView>(R.id.rvOccurrenceTypes)
        rvTypes.layoutManager = LinearLayoutManager(requireContext())
        rvTypes.adapter = OccurrenceTypeAdapter(
            items = OccurrenceType.values().toList(),
            onItemClick = { type ->
                viewModel.setOccurrenceType(type)
                val bundle = Bundle().apply {
                    putInt(Constants.ARG_TOTAL_STEPS, type.totalSteps)
                }
                findNavController().navigate(R.id.action_home_to_selectType, bundle)
            }
        )

        // ─── Report Occurrence Button ─────────────────────────
        val btnReport = view.findViewById<View>(R.id.btnReportOccurrence)
        btnReport.setOnClickListener {
            findNavController().navigate(R.id.action_home_to_selectType)
        }
    }
}
