package com.nadra.vigilance.ui.report

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.nadra.vigilance.data.model.*
import com.nadra.vigilance.data.repository.ReportRepository
import com.nadra.vigilance.utils.DateTimeUtils
import com.nadra.vigilance.utils.ReportIdGenerator

/**
 * Shared ViewModel across all wizard fragments.
 * Scoped to the Activity so all fragments share the same state.
 */
class ReportViewModel : ViewModel() {

    private val repository = ReportRepository()

    // ─── Current Report Being Created ─────────────────────────

    private val _currentReport = MutableLiveData<Report>()
    val currentReport: LiveData<Report> get() = _currentReport

    // ─── Step 1: Occurrence Type ──────────────────────────────

    private val _selectedOccurrenceType = MutableLiveData<OccurrenceType?>()
    val selectedOccurrenceType: LiveData<OccurrenceType?> get() = _selectedOccurrenceType

    // ─── Step 2: Officer Details ──────────────────────────────

    private val _officerDetails = MutableLiveData<OfficerDetails>()
    val officerDetails: LiveData<OfficerDetails> get() = _officerDetails

    // ─── Step 3: Report Details ──────────────────────────────

    private val _reportDetails = MutableLiveData<ReportDetails>()
    val reportDetails: LiveData<ReportDetails> get() = _reportDetails

    // ─── Step 3 (Policy & Media): Policy Media Details ───────

    private val _policyMediaDetails = MutableLiveData<PolicyMediaDetails>()
    val policyMediaDetails: LiveData<PolicyMediaDetails> get() = _policyMediaDetails

    // ─── Step 4 (Alien Detection): Suspect Details ───────────

    private val _suspectDetails = MutableLiveData<SuspectDetails>()
    val suspectDetails: LiveData<SuspectDetails> get() = _suspectDetails

    // ─── Step 5: Attachments ─────────────────────────────────

    private val _attachments = MutableLiveData<MutableList<AttachmentFile>>(mutableListOf())
    val attachments: LiveData<MutableList<AttachmentFile>> get() = _attachments

    // ─── Report list for Home ────────────────────────────────

    private val _reportList = MutableLiveData<List<Report>>()
    val reportList: LiveData<List<Report>> get() = _reportList

    // ─── Auto-generated metadata ─────────────────────────────

    val reportId: String = ReportIdGenerator.generate()
    val reportDate: String = DateTimeUtils.getCurrentDateTimeFormatted()

    // ─── Setters ──────────────────────────────────────────────

    fun setOccurrenceType(type: OccurrenceType) {
        _selectedOccurrenceType.value = type
    }

    fun setOfficerDetails(details: OfficerDetails) {
        _officerDetails.value = details
    }

    fun setReportDetails(details: ReportDetails) {
        _reportDetails.value = details
    }

    fun setPolicyMediaDetails(details: PolicyMediaDetails) {
        _policyMediaDetails.value = details
    }

    fun setSuspectDetails(details: SuspectDetails) {
        _suspectDetails.value = details
    }

    fun addAttachment(file: AttachmentFile) {
        val list = _attachments.value ?: mutableListOf()
        list.add(file)
        _attachments.value = list
    }

    fun removeAttachment(position: Int) {
        val list = _attachments.value ?: return
        if (position in list.indices) {
            list.removeAt(position)
            _attachments.value = list
        }
    }

    // ─── Report Assembly & Submission ─────────────────────────

    fun assembleReport(): Report {
        return Report(
            id = reportId,
            occurrenceType = _selectedOccurrenceType.value,
            officerDetails = _officerDetails.value,
            reportDetails = _reportDetails.value?.copy(
                reportId = reportId,
                reportDate = reportDate
            ),
            suspectDetails = _suspectDetails.value,
            policyMediaDetails = _policyMediaDetails.value,
            attachments = _attachments.value?.toList() ?: emptyList(),
            status = SyncStatus.DRAFT,
            createdAt = System.currentTimeMillis()
        )
    }

    fun submitReport() {
        val report = assembleReport()
        repository.saveReport(report)
        _currentReport.value = report
        loadReports()
    }

    fun loadReports() {
        _reportList.value = repository.getAllReports()
    }

    // ─── Reset for new report ─────────────────────────────────

    fun resetWizard() {
        _selectedOccurrenceType.value = null
        _officerDetails.value = null
        _reportDetails.value = null
        _policyMediaDetails.value = null
        _suspectDetails.value = null
        _attachments.value = mutableListOf()
    }

    // ─── Navigation Helpers ───────────────────────────────────

    fun requiresSuspectStep(): Boolean {
        return _selectedOccurrenceType.value == OccurrenceType.ALIEN_DETECTION
    }

    fun requiresPolicyMediaStep(): Boolean {
        return _selectedOccurrenceType.value == OccurrenceType.POLICY_MEDIA
    }

    fun getTotalSteps(): Int {
        return _selectedOccurrenceType.value?.totalSteps ?: 4
    }
}
