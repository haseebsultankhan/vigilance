package com.nadra.vigilance.ui.occurrence.attachments

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.nadra.vigilance.R
import com.nadra.vigilance.data.model.AttachmentFile
import com.nadra.vigilance.data.model.OccurrenceType
import com.nadra.vigilance.ui.adapter.UploadedFileAdapter
import com.nadra.vigilance.ui.report.ReportViewModel
import com.nadra.vigilance.utils.*

class AttachmentsFragment : Fragment() {

    private val viewModel: ReportViewModel by activityViewModels()

    private lateinit var rvUploadedFiles: RecyclerView
    private lateinit var tvUploadedTitle: TextView
    private lateinit var uploadArea: View

    private var fileAdapter: UploadedFileAdapter? = null
    private var occurrenceTypeName: String = ""
    private var totalSteps: Int = 4

    // ─── File Picker Launcher ─────────────────────────────────

    private val filePickerLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            result.data?.data?.let { uri ->
                handleSelectedFile(uri)
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_attachments, container, false)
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
        setupUploadArea(view)
        setupUploadedFilesList(view)
        setupBottomNav(view)
        observeAttachments()
    }

    // ─── Toolbar ──────────────────────────────────────────────

    private fun setupToolbar(view: View) {
        view.findViewById<View>(R.id.btnToolbarBack).setOnClickListener {
            findNavController().popBackStack()
        }
    }

    // ─── Offline Banner ───────────────────────────────────────

    private fun setupOfflineBanner(view: View) {
        val offlineBanner = view.findViewById<View>(R.id.offlineBanner)
        if (NetworkUtils.isOnline(requireContext())) offlineBanner.gone() else offlineBanner.visible()
    }

    // ─── Step Info ────────────────────────────────────────────

    private fun setupStepInfo(view: View, occurrenceType: OccurrenceType?) {
        view.findViewById<TextView>(R.id.tvOccurrenceType).text =
            occurrenceType?.displayName ?: occurrenceTypeName

        // Attachments is always the last step
        view.findViewById<TextView>(R.id.tvStepNumber).text =
            getString(R.string.step_format, totalSteps, totalSteps)
    }

    // ─── Step Header (Report ID + Date) ───────────────────────

    private fun setupStepHeader(view: View) {
        val stepHeader = view.findViewById<View>(R.id.stepHeader)
        stepHeader.findViewById<TextView>(R.id.tvReportId)?.text =
            getString(R.string.label_report_id_value, viewModel.reportId)
        stepHeader.findViewById<TextView>(R.id.tvReportDate)?.text =
            getString(R.string.label_report_date_value, viewModel.reportDate)
    }

    // ─── Upload Area ──────────────────────────────────────────

    private fun setupUploadArea(view: View) {
        uploadArea = view.findViewById(R.id.uploadArea)
        uploadArea.setOnClickListener {
            openFilePicker()
        }
    }

    // ─── Uploaded Files RecyclerView ──────────────────────────

    private fun setupUploadedFilesList(view: View) {
        tvUploadedTitle = view.findViewById(R.id.tvUploadedTitle)
        rvUploadedFiles = view.findViewById(R.id.rvUploadedFiles)

        fileAdapter = UploadedFileAdapter { position ->
            viewModel.removeAttachment(position)
        }

        rvUploadedFiles.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = fileAdapter
            isNestedScrollingEnabled = false
        }
    }

    // ─── Observe Attachments LiveData ─────────────────────────

    private fun observeAttachments() {
        viewModel.attachments.observe(viewLifecycleOwner) { files ->
            if (files.isNullOrEmpty()) {
                tvUploadedTitle.gone()
                rvUploadedFiles.gone()
            } else {
                tvUploadedTitle.visible()
                rvUploadedFiles.visible()
                fileAdapter?.submitList(files.toList())
            }
        }
    }

    // ─── Bottom Navigation ────────────────────────────────────

    private fun setupBottomNav(view: View) {
        val btnBack = view.findViewById<View>(R.id.btnBack)
        val btnSubmit = view.findViewById<View>(R.id.btnSubmit)

        btnBack.setOnClickListener {
            findNavController().popBackStack()
        }

        btnSubmit.setOnClickListener {
            submitReport()
        }
    }

    // ─── File Picker ──────────────────────────────────────────

    private fun openFilePicker() {
        val intent = Intent(Intent.ACTION_GET_CONTENT).apply {
            type = "image/*"
            putExtra(Intent.EXTRA_MIME_TYPES, arrayOf("image/jpeg", "image/png"))
            addCategory(Intent.CATEGORY_OPENABLE)
        }
        filePickerLauncher.launch(intent)
    }

    // ─── Handle Selected File ─────────────────────────────────

    private fun handleSelectedFile(uri: Uri) {
        val context = requireContext()

        // Get file name
        var fileName = "attachment.jpg"
        var fileSize = 0L

        context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            val sizeIndex = cursor.getColumnIndex(OpenableColumns.SIZE)
            if (cursor.moveToFirst()) {
                if (nameIndex >= 0) fileName = cursor.getString(nameIndex) ?: fileName
                if (sizeIndex >= 0) fileSize = cursor.getLong(sizeIndex)
            }
        }

        // Validate file size (300KB max)
        val fileSizeKb = fileSize / 1024
        if (fileSizeKb > Constants.MAX_FILE_SIZE_KB) {
            context.showToast("File exceeds ${Constants.MAX_FILE_SIZE_KB}KB limit")
            return
        }

        // Validate file type
        val extension = fileName.substringAfterLast(".", "").lowercase()
        if (extension !in Constants.SUPPORTED_FILE_TYPES) {
            context.showToast("Only JPG and PNG files are supported")
            return
        }

        // Add to ViewModel
        viewModel.addAttachment(
            AttachmentFile(
                fileName = fileName,
                filePath = uri.toString(),
                fileSize = fileSize,
                mimeType = context.contentResolver.getType(uri) ?: "image/*"
            )
        )

        context.showToast("$fileName added")
    }

    // ─── Submit Report ────────────────────────────────────────

    private fun submitReport() {
        // Assemble and save report via ViewModel
        viewModel.submitReport()

        requireContext().showToast("Report submitted successfully")

        // Navigate back to home (pop entire wizard stack)
        findNavController().navigate(R.id.action_attachments_to_home)
    }
}
