package com.nadra.vigilance.ui.occurrence.officer_details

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
import com.nadra.vigilance.data.model.OfficerDetails
import com.nadra.vigilance.ui.report.ReportViewModel
import com.nadra.vigilance.utils.*

class OfficerDetailsFragment : Fragment() {

    private val viewModel: ReportViewModel by activityViewModels()

    // View references for form fields
    private lateinit var etOfficerName: EditText
    private lateinit var tvDesignation: TextView
    private lateinit var tvZone: TextView
    private lateinit var tvRegion: TextView
    private lateinit var etIncidentDate: EditText
    private lateinit var etIncidentTime: EditText
    private lateinit var etLocation: EditText

    private var selectedDesignation = ""
    private var selectedZone = ""
    private var selectedRegion = ""

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_officer_details, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val occurrenceTypeName = arguments?.getString(Constants.ARG_OCCURRENCE_TYPE) ?: ""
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
            getString(R.string.step_format, 2, totalSteps)

        // ─── Bind Officer Fields ──────────────────────────────
        val nameInput = view.findViewById<View>(R.id.inputOfficerName)
        val nameFields = ViewBindingHelper.bindInputField(
            nameInput,
            getString(R.string.label_officer_name),
            getString(R.string.hint_officer_name)
        )
        etOfficerName = nameFields.input

        val dropDesignation = view.findViewById<View>(R.id.dropdownDesignation)
        ViewBindingHelper.bindDropdownField(
            dropDesignation,
            getString(R.string.label_designation),
            getString(R.string.hint_designation)
        )
        tvDesignation = dropDesignation.findViewById(R.id.tvSelected)
        dropDesignation.setOnClickListener {
            // TODO: Show dropdown dialog for designations
            requireContext().showToast("Select designation")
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

        // ─── Incident Details Fields ──────────────────────────
        val dateInput = view.findViewById<View>(R.id.inputIncidentDate)
        val dateFields = ViewBindingHelper.bindInputField(
            dateInput,
            getString(R.string.label_incident_date),
            getString(R.string.hint_date)
        )
        etIncidentDate = dateFields.input
        etIncidentDate.isFocusable = false
        etIncidentDate.setOnClickListener {
            DatePickerHelper.showDatePicker(requireContext(), etIncidentDate)
        }

        val timeInput = view.findViewById<View>(R.id.inputIncidentTime)
        val timeFields = ViewBindingHelper.bindInputField(
            timeInput,
            getString(R.string.label_incident_time),
            getString(R.string.hint_time)
        )
        etIncidentTime = timeFields.input
        etIncidentTime.isFocusable = false
        etIncidentTime.setOnClickListener {
            DatePickerHelper.showTimePicker(requireContext(), etIncidentTime)
        }

        val locationInput = view.findViewById<View>(R.id.inputLocation)
        val locationFields = ViewBindingHelper.bindInputField(
            locationInput,
            getString(R.string.label_location),
            getString(R.string.hint_location)
        )
        etLocation = locationFields.input

        // ─── Restore previously entered data ──────────────────
        viewModel.officerDetails.value?.let { details ->
            etOfficerName.setText(details.officerName)
            tvDesignation.text = details.designation.ifEmpty { getString(R.string.hint_designation) }
            tvZone.text = details.zone.ifEmpty { getString(R.string.hint_zone) }
            tvRegion.text = details.region.ifEmpty { getString(R.string.hint_region) }
            etIncidentDate.setText(details.incidentDate)
            etIncidentTime.setText(details.incidentTime)
            etLocation.setText(details.location)
            selectedDesignation = details.designation
            selectedZone = details.zone
            selectedRegion = details.region
        }

        // ─── Bottom Navigation ────────────────────────────────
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
            findNavController().navigate(R.id.action_officerDetails_to_reportDetails, bundle)
        }
    }

    private fun validateFields(): Boolean {
        if (etOfficerName.text.isNullOrBlank()) {
            requireContext().showToast(getString(R.string.error_field_required))
            return false
        }
        if (etIncidentDate.text.isNullOrBlank()) {
            requireContext().showToast("Please select incident date")
            return false
        }
        return true
    }

    private fun saveCurrentData() {
        viewModel.setOfficerDetails(
            OfficerDetails(
                officerName = etOfficerName.text.toString().trim(),
                designation = selectedDesignation,
                zone = selectedZone,
                region = selectedRegion,
                incidentDate = etIncidentDate.text.toString().trim(),
                incidentTime = etIncidentTime.text.toString().trim(),
                location = etLocation.text.toString().trim()
            )
        )
    }
}
