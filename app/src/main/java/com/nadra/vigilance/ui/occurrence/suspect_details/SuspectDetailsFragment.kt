package com.nadra.vigilance.ui.occurrence.suspect_details

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.nadra.vigilance.R
import com.nadra.vigilance.data.model.OccurrenceType
import com.nadra.vigilance.data.model.SuspectDetails
import com.nadra.vigilance.ui.report.ReportViewModel
import com.nadra.vigilance.utils.*

class SuspectDetailsFragment : Fragment() {

    private val viewModel: ReportViewModel by activityViewModels()

    // ─── Input Fields ─────────────────────────────────────────
    private lateinit var etDob: EditText
    private lateinit var etFullName: EditText
    private lateinit var etFatherName: EditText
    private lateinit var etCitizenNumber: EditText
    private lateinit var etNrc: EditText

    // ─── Dropdowns ────────────────────────────────────────────
    private lateinit var tvRegion: TextView
    private lateinit var tvZone: TextView

    // ─── Chip Views ───────────────────────────────────────────
    // Suspicion Type
    private lateinit var chipForeignNational: TextView
    private lateinit var chipFakeParentage: TextView
    private lateinit var chipDuplicateCnic: TextView

    // Source of Detection
    private lateinit var chipSystem: TextView
    private lateinit var chipMne: TextView
    private lateinit var chipPublicTip: TextView

    // NADRA Record Status
    private lateinit var chipActive: TextView
    private lateinit var chipBlocked: TextView
    private lateinit var chipSuspended: TextView

    // Previous Case History
    private lateinit var chipYes: TextView
    private lateinit var chipNo: TextView

    // ─── Selected State ───────────────────────────────────────
    private var selectedRegion = ""
    private var selectedZone = ""
    private var selectedSuspicionType = ""
    private var selectedSource = ""
    private var selectedRecordStatus = ""
    private var selectedPreviousCase: Boolean? = null

    private var occurrenceTypeName: String = ""

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_suspect_details, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        occurrenceTypeName = arguments?.getString(Constants.ARG_OCCURRENCE_TYPE) ?: ""

        setupToolbar(view)
        setupOfflineBanner(view)
        setupStepInfo(view)
        setupStepHeader(view)
        setupInputFields(view)
        setupDropdowns(view)
        setupSuspicionTypeChips(view)
        setupSourceChips(view)
        setupRecordStatusChips(view)
        setupPreviousCaseChips(view)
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

    // ─── Step Info ────────────────────────────────────────────

    private fun setupStepInfo(view: View) {
        view.findViewById<TextView>(R.id.tvOccurrenceType).text =
            getString(R.string.type_alien_detection)

        // Alien Detection is always 5-step, suspect is step 4
        view.findViewById<TextView>(R.id.tvStepNumber).text =
            getString(R.string.step_format, 4, 5)
    }

    // ─── Step Header (Report ID + Date) ───────────────────────

    private fun setupStepHeader(view: View) {
        val stepHeader = view.findViewById<View>(R.id.stepHeader)
        stepHeader.findViewById<TextView>(R.id.tvReportId)?.text =
            getString(R.string.label_report_id_value, viewModel.reportId)
        stepHeader.findViewById<TextView>(R.id.tvReportDate)?.text =
            getString(R.string.label_report_date_value, viewModel.reportDate)
    }

    // ─── Input Fields ─────────────────────────────────────────

    private fun setupInputFields(view: View) {
        // Date of Birth
        val dobInput = view.findViewById<View>(R.id.inputDob)
        val dobFields = ViewBindingHelper.bindInputField(
            dobInput,
            getString(R.string.label_dob),
            getString(R.string.hint_date)
        )
        etDob = dobFields.input
        etDob.isFocusable = false
        etDob.setOnClickListener {
            DatePickerHelper.showDatePicker(requireContext(), etDob)
        }

        // Full Name
        val nameInput = view.findViewById<View>(R.id.inputFullName)
        val nameFields = ViewBindingHelper.bindInputField(
            nameInput,
            getString(R.string.label_full_name),
            getString(R.string.hint_full_name)
        )
        etFullName = nameFields.input

        // Father Name
        val fatherInput = view.findViewById<View>(R.id.inputFatherName)
        val fatherFields = ViewBindingHelper.bindInputField(
            fatherInput,
            getString(R.string.label_father_name),
            getString(R.string.hint_father_name)
        )
        etFatherName = fatherFields.input

        // Citizen Number
        val cnicInput = view.findViewById<View>(R.id.inputCitizenNumber)
        val cnicFields = ViewBindingHelper.bindInputField(
            cnicInput,
            getString(R.string.label_citizen_number),
            getString(R.string.hint_citizen_number)
        )
        etCitizenNumber = cnicFields.input
        etCitizenNumber.inputType = android.text.InputType.TYPE_CLASS_NUMBER

        // NRC (Registration Center)
        val nrcInput = view.findViewById<View>(R.id.inputNrc)
        val nrcFields = ViewBindingHelper.bindInputField(
            nrcInput,
            getString(R.string.label_nrc),
            getString(R.string.hint_nrc)
        )
        etNrc = nrcFields.input
    }

    // ─── Dropdowns ────────────────────────────────────────────

    private fun setupDropdowns(view: View) {
        val dropRegion = view.findViewById<View>(R.id.dropdownRegion)
        ViewBindingHelper.bindDropdownField(
            dropRegion,
            getString(R.string.label_region),
            getString(R.string.hint_region)
        )
        tvRegion = dropRegion.findViewById(R.id.tvSelected)
        dropRegion.setOnClickListener {
            // TODO: Show dropdown dialog for regions
            requireContext().showToast("Select region")
        }

        val dropZone = view.findViewById<View>(R.id.dropdownZone)
        ViewBindingHelper.bindDropdownField(
            dropZone,
            getString(R.string.label_zone),
            getString(R.string.hint_zone)
        )
        tvZone = dropZone.findViewById(R.id.tvSelected)
        dropZone.setOnClickListener {
            // TODO: Show dropdown dialog for zones
            requireContext().showToast("Select zone")
        }
    }

    // ─── Suspicion Type Chips ─────────────────────────────────

    private fun setupSuspicionTypeChips(view: View) {
        chipForeignNational = view.findViewById(R.id.chipForeignNational)
        chipFakeParentage = view.findViewById(R.id.chipFakeParentage)
        chipDuplicateCnic = view.findViewById(R.id.chipDuplicateCnic)

        val chips = listOf(chipForeignNational, chipFakeParentage, chipDuplicateCnic)
        val values = listOf("Foreign National", "Fake Parentage", "Duplicate CNIC")

        ChipGroupHelper.setupSingleSelect(
            view.findViewById(R.id.suspicionTypeContainer),
            chips
        ) { index ->
            selectedSuspicionType = values.getOrNull(index) ?: ""
        }
    }

    // ─── Source of Detection Chips ────────────────────────────

    private fun setupSourceChips(view: View) {
        chipSystem = view.findViewById(R.id.chipSystem)
        chipMne = view.findViewById(R.id.chipMne)
        chipPublicTip = view.findViewById(R.id.chipPublicTip)

        val chips = listOf(chipSystem, chipMne, chipPublicTip)
        val values = listOf("System", "M&E", "Public Tip")

        ChipGroupHelper.setupSingleSelect(
            view.findViewById(R.id.sourceDetectionContainer),
            chips
        ) { index ->
            selectedSource = values.getOrNull(index) ?: ""
        }
    }

    // ─── NADRA Record Status Chips ────────────────────────────

    private fun setupRecordStatusChips(view: View) {
        chipActive = view.findViewById(R.id.chipActive)
        chipBlocked = view.findViewById(R.id.chipBlocked)
        chipSuspended = view.findViewById(R.id.chipSuspended)

        val chips = listOf(chipActive, chipBlocked, chipSuspended)
        val values = listOf("Active", "Blocked", "Suspended")

        ChipGroupHelper.setupSingleSelect(
            view.findViewById(R.id.recordStatusContainer),
            chips
        ) { index ->
            selectedRecordStatus = values.getOrNull(index) ?: ""
        }
    }

    // ─── Previous Case History Chips ──────────────────────────

    private fun setupPreviousCaseChips(view: View) {
        chipYes = view.findViewById(R.id.chipYes)
        chipNo = view.findViewById(R.id.chipNo)

        val chips = listOf(chipYes, chipNo)

        ChipGroupHelper.setupSingleSelect(
            view.findViewById(R.id.previousCaseContainer),
            chips
        ) { index ->
            selectedPreviousCase = index == 0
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
                putInt(Constants.ARG_TOTAL_STEPS, 5)
            }

            findNavController().navigate(
                R.id.action_suspectDetails_to_attachments,
                bundle
            )
        }
    }

    // ─── Restore ViewModel Data ───────────────────────────────

    private fun restoreData() {
        viewModel.suspectDetails.value?.let { details ->
            etDob.setText(details.dateOfBirth)
            etFullName.setText(details.fullName)
            etFatherName.setText(details.fatherName)
            etCitizenNumber.setText(details.citizenNumber)
            etNrc.setText(details.nrc)

            if (details.region.isNotEmpty()) {
                tvRegion.text = details.region
                selectedRegion = details.region
            }
            if (details.zone.isNotEmpty()) {
                tvZone.text = details.zone
                selectedZone = details.zone
            }

            // Restore Suspicion Type
            val suspicionValues = listOf("Foreign National", "Fake Parentage", "Duplicate CNIC")
            val suspicionIndex = suspicionValues.indexOf(details.suspicionType)
            if (suspicionIndex >= 0) {
                ChipGroupHelper.selectChip(
                    listOf(chipForeignNational, chipFakeParentage, chipDuplicateCnic),
                    suspicionIndex
                )
                selectedSuspicionType = details.suspicionType
            }

            // Restore Source of Detection
            val sourceValues = listOf("System", "M&E", "Public Tip")
            val sourceIndex = sourceValues.indexOf(details.sourceOfDetection)
            if (sourceIndex >= 0) {
                ChipGroupHelper.selectChip(
                    listOf(chipSystem, chipMne, chipPublicTip),
                    sourceIndex
                )
                selectedSource = details.sourceOfDetection
            }

            // Restore NADRA Record Status
            val statusValues = listOf("Active", "Blocked", "Suspended")
            val statusIndex = statusValues.indexOf(details.nadraRecordStatus)
            if (statusIndex >= 0) {
                ChipGroupHelper.selectChip(
                    listOf(chipActive, chipBlocked, chipSuspended),
                    statusIndex
                )
                selectedRecordStatus = details.nadraRecordStatus
            }

            // Restore Previous Case History
            details.previousCaseHistory?.let { hasPrev ->
                val caseIndex = if (hasPrev) 0 else 1
                ChipGroupHelper.selectChip(listOf(chipYes, chipNo), caseIndex)
                selectedPreviousCase = hasPrev
            }
        }
    }

    // ─── Validation ───────────────────────────────────────────

    private fun validateFields(): Boolean {
        if (etFullName.text.isNullOrBlank()) {
            requireContext().showToast("Please enter suspect's full name")
            return false
        }
        if (etFatherName.text.isNullOrBlank()) {
            requireContext().showToast("Please enter father name")
            return false
        }
        if (etCitizenNumber.text.isNullOrBlank()) {
            requireContext().showToast("Please enter citizen number")
            return false
        }
        if (etDob.text.isNullOrBlank()) {
            requireContext().showToast("Please select date of birth")
            return false
        }
        return true
    }

    // ─── Save to ViewModel ────────────────────────────────────

    private fun saveCurrentData() {
        viewModel.setSuspectDetails(
            SuspectDetails(
                dateOfBirth = etDob.text.toString().trim(),
                fullName = etFullName.text.toString().trim(),
                fatherName = etFatherName.text.toString().trim(),
                citizenNumber = etCitizenNumber.text.toString().trim(),
                region = selectedRegion,
                zone = selectedZone,
                nrc = etNrc.text.toString().trim(),
                suspicionType = selectedSuspicionType,
                sourceOfDetection = selectedSource,
                nadraRecordStatus = selectedRecordStatus,
                previousCaseHistory = selectedPreviousCase
            )
        )
    }
}
