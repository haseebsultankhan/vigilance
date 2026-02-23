package com.nadra.vigilance.ui.occurrence.report_details

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.nadra.vigilance.R
import com.nadra.vigilance.data.model.OccurrenceType
import com.nadra.vigilance.data.model.PolicyMediaDetails
import com.nadra.vigilance.data.model.ReportDetails
import com.nadra.vigilance.data.model.SeverityLevel
import com.nadra.vigilance.ui.report.ReportViewModel
import com.nadra.vigilance.utils.*

class ReportDetailsFragment : Fragment() {

    private val viewModel: ReportViewModel by activityViewModels()

    // View references
    private lateinit var etShortTitle: EditText
    private lateinit var etDescription: EditText

    // Media-specific fields
    private lateinit var etExternalLink: EditText
    private lateinit var etArticleTitle: EditText
    private lateinit var etAuthorName: EditText

    // Chip views
    private lateinit var chipLow: TextView
    private lateinit var chipMedium: TextView
    private lateinit var chipCritical: TextView

    // Media type chips
    private lateinit var chipPrint: TextView
    private lateinit var chipDigital: TextView
    private lateinit var chipTV: TextView
    private lateinit var chipSocialMedia: TextView

    // State
    private var selectedSeverity: SeverityLevel? = null
    private var selectedMediaType: String = ""
    private var occurrenceTypeName: String = ""
    private var totalSteps: Int = 4

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_report_details, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        occurrenceTypeName = arguments?.getString(Constants.ARG_OCCURRENCE_TYPE) ?: ""
        totalSteps = arguments?.getInt(Constants.ARG_TOTAL_STEPS, 4) ?: 4

        val occurrenceType = try {
            OccurrenceType.valueOf(occurrenceTypeName)
        } catch (e: Exception) {
            null
        }

        setupToolbar(view)
        setupOfflineBanner(view)
        setupStepInfo(view, occurrenceType)
        setupStepHeader(view)
        setupShortTitle(view)
        setupSeverityChips(view)
        setupDescription(view)
        setupMediaFields(view, occurrenceType)
        setupBottomNav(view)
        restoreData()
    }

    // ─── Toolbar ──────────────────────────────────────────────

    private fun setupToolbar(view: View) {
        view.findViewById<View>(R.id.btnToolbarBack).setOnClickListener {
            saveCurrentData()
            findNavController().popBackStack()
        }
    }

    // ─── Offline Banner ───────────────────────────────────────

    private fun setupOfflineBanner(view: View) {
        val offlineBanner = view.findViewById<View>(R.id.offlineBanner)
        if (NetworkUtils.isOnline(requireContext())) offlineBanner.gone() else offlineBanner.visible()
    }

    // ─── Step Info (e.g., "Alien Detection / Identity Fraud  3/5") ──

    private fun setupStepInfo(view: View, occurrenceType: OccurrenceType?) {
        view.findViewById<TextView>(R.id.tvOccurrenceType).text =
            occurrenceType?.displayName ?: occurrenceTypeName

        view.findViewById<TextView>(R.id.tvStepNumber).text =
            getString(R.string.step_format, 3, totalSteps)
    }

    // ─── Step Header (Report ID + Date) ───────────────────────

    private fun setupStepHeader(view: View) {
        val stepHeader = view.findViewById<View>(R.id.stepHeader)
        stepHeader.findViewById<TextView>(R.id.tvReportId)?.text =
            getString(R.string.label_report_id_value, viewModel.reportId)
        stepHeader.findViewById<TextView>(R.id.tvReportDate)?.text =
            getString(R.string.label_report_date_value, viewModel.reportDate)
    }

    // ─── Short Title Input ────────────────────────────────────

    private fun setupShortTitle(view: View) {
        val titleInput = view.findViewById<View>(R.id.inputShortTitle)
        val fields = ViewBindingHelper.bindInputField(
            titleInput,
            getString(R.string.label_short_title),
            getString(R.string.hint_enter_title)
        )
        etShortTitle = fields.input
        etShortTitle.filters = arrayOf(android.text.InputFilter.LengthFilter(Constants.MAX_TITLE_LENGTH))
    }

    // ─── Severity Chips ───────────────────────────────────────

    private fun setupSeverityChips(view: View) {
        chipLow = view.findViewById(R.id.chipLow)
        chipMedium = view.findViewById(R.id.chipMedium)
        chipCritical = view.findViewById(R.id.chipCritical)

        val severityChips = listOf(chipLow, chipMedium, chipCritical)
        val severityValues = listOf(SeverityLevel.LOW, SeverityLevel.MEDIUM, SeverityLevel.CRITICAL)

        ChipGroupHelper.setupSingleSelect(
            view.findViewById(R.id.severityContainer),
            severityChips
        ) { index ->
            selectedSeverity = severityValues.getOrNull(index)
        }
    }

    // ─── Description ──────────────────────────────────────────

    private fun setupDescription(view: View) {
        val descInput = view.findViewById<View>(R.id.inputDescription)
        etDescription = descInput.findViewById(R.id.etMultiline)
            ?: descInput.findViewById(R.id.etInput)
    }

    // ─── Media Fields (Policy/Media & Operational only) ──────

    private fun setupMediaFields(view: View, occurrenceType: OccurrenceType?) {
        val mediaContainer = view.findViewById<View>(R.id.mediaFieldsContainer)

        val showMedia = occurrenceType?.hasMediaFields == true
        if (showMedia) {
            mediaContainer.visible()

            // Media Type Chips
            chipPrint = view.findViewById(R.id.chipPrint)
            chipDigital = view.findViewById(R.id.chipDigital)
            chipTV = view.findViewById(R.id.chipTV)
            chipSocialMedia = view.findViewById(R.id.chipSocialMedia)

            val mediaChips = listOf(chipPrint, chipDigital, chipTV, chipSocialMedia)
            val mediaValues = listOf("Print", "Digital", "TV", "Social Media")

            ChipGroupHelper.setupSingleSelect(
                view.findViewById(R.id.mediaTypeContainer),
                mediaChips
            ) { index ->
                selectedMediaType = mediaValues.getOrNull(index) ?: ""
            }

            // External Link
            val linkInput = view.findViewById<View>(R.id.inputExternalLink)
            val linkFields = ViewBindingHelper.bindInputField(
                linkInput,
                getString(R.string.label_external_link),
                getString(R.string.hint_enter_link)
            )
            etExternalLink = linkFields.input

            // Article Title
            val articleInput = view.findViewById<View>(R.id.inputArticleTitle)
            val articleFields = ViewBindingHelper.bindInputField(
                articleInput,
                getString(R.string.label_article_title),
                getString(R.string.hint_article_title)
            )
            etArticleTitle = articleFields.input

            // Author Name
            val authorInput = view.findViewById<View>(R.id.inputAuthorName)
            val authorFields = ViewBindingHelper.bindInputField(
                authorInput,
                getString(R.string.label_author_name),
                getString(R.string.hint_author_name)
            )
            etAuthorName = authorFields.input
        } else {
            mediaContainer.gone()
        }
    }

    // ─── Bottom Navigation ────────────────────────────────────

    private fun setupBottomNav(view: View) {
        val bottomNav = view.findViewById<View>(R.id.bottomNav)
        val btnBack = bottomNav.findViewById<View>(R.id.btnBack)
        val btnNext = bottomNav.findViewById<View>(R.id.btnNext)

        btnBack.setOnClickListener {
            saveCurrentData()
            findNavController().popBackStack()
        }

        btnNext.setOnClickListener {
            if (!validateFields()) return@setOnClickListener

            saveCurrentData()

            val bundle = Bundle().apply {
                putString(Constants.ARG_OCCURRENCE_TYPE, occurrenceTypeName)
                putInt(Constants.ARG_TOTAL_STEPS, totalSteps)
            }

            // Alien Detection → Suspect Details; all others → Attachments
            val actionId = if (viewModel.requiresSuspectStep()) {
                R.id.action_reportDetails_to_suspectDetails
            } else {
                R.id.action_reportDetails_to_attachments
            }

            findNavController().navigate(actionId, bundle)
        }
    }

    // ─── Restore ViewModel Data ───────────────────────────────

    private fun restoreData() {
        viewModel.reportDetails.value?.let { details ->
            etShortTitle.setText(details.shortTitle)
            etDescription.setText(details.description)

            details.severityLevel?.let { severity ->
                val index = when (severity) {
                    SeverityLevel.LOW -> 0
                    SeverityLevel.MEDIUM -> 1
                    SeverityLevel.CRITICAL -> 2
                }
                val chips = listOf(chipLow, chipMedium, chipCritical)
                ChipGroupHelper.selectChip(chips, index)
                selectedSeverity = severity
            }
        }

        viewModel.policyMediaDetails.value?.let { media ->
            if (::etExternalLink.isInitialized) {
                etExternalLink.setText(media.externalLink)
                etArticleTitle.setText(media.articleTitle)
                etAuthorName.setText(media.authorName)

                val mediaChips = listOf(chipPrint, chipDigital, chipTV, chipSocialMedia)
                val mediaValues = listOf("Print", "Digital", "TV", "Social Media")
                val mediaIndex = mediaValues.indexOf(media.mediaType)
                if (mediaIndex >= 0) {
                    ChipGroupHelper.selectChip(mediaChips, mediaIndex)
                    selectedMediaType = media.mediaType
                }
            }
        }
    }

    // ─── Validation ───────────────────────────────────────────

    private fun validateFields(): Boolean {
        if (etShortTitle.text.isNullOrBlank()) {
            requireContext().showToast("Please enter a short title")
            return false
        }
        if (selectedSeverity == null) {
            requireContext().showToast("Please select severity level")
            return false
        }
        if (etDescription.text.isNullOrBlank()) {
            requireContext().showToast("Please enter a description")
            return false
        }
        return true
    }

    // ─── Save to ViewModel ────────────────────────────────────

    private fun saveCurrentData() {
        viewModel.setReportDetails(
            ReportDetails(
                reportId = viewModel.reportId,
                reportDate = viewModel.reportDate,
                shortTitle = etShortTitle.text.toString().trim(),
                severityLevel = selectedSeverity,
                description = etDescription.text.toString().trim()
            )
        )

        // Save media details if applicable
        if (::etExternalLink.isInitialized) {
            viewModel.setPolicyMediaDetails(
                PolicyMediaDetails(
                    mediaType = selectedMediaType,
                    externalLink = etExternalLink.text.toString().trim(),
                    articleTitle = etArticleTitle.text.toString().trim(),
                    authorName = etAuthorName.text.toString().trim()
                )
            )
        }
    }
}
