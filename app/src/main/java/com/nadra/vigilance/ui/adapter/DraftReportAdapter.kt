package com.nadra.vigilance.ui.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.nadra.vigilance.R
import com.nadra.vigilance.data.model.DraftReport
import com.nadra.vigilance.data.model.SeverityLevel

class DraftReportAdapter(
    private val items: List<DraftReport>,
    private val onItemClick: (DraftReport) -> Unit
) : RecyclerView.Adapter<DraftReportAdapter.ViewHolder>() {

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val severityStrip: View = itemView.findViewById(R.id.severityStrip)
        val tvTypeBadge: TextView = itemView.findViewById(R.id.tvTypeBadge)
        val tvReportTitle: TextView = itemView.findViewById(R.id.tvReportTitle)
        val tvDateLocation: TextView = itemView.findViewById(R.id.tvDateLocation)
        val tvSeverityBadge: TextView = itemView.findViewById(R.id.tvSeverityBadge)
        val tvDescription: TextView = itemView.findViewById(R.id.tvDescription)
        val ivSyncStatus: ImageView = itemView.findViewById(R.id.ivSyncStatus)
        val tvSyncStatus: TextView = itemView.findViewById(R.id.tvSyncStatus)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_report_card, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val report = items[position]
        val context = holder.itemView.context

        holder.tvTypeBadge.text = report.occurrenceType
        holder.tvReportTitle.text = report.title
        holder.tvDateLocation.text = report.dateLocation
        holder.tvDescription.text = report.description

        // Severity styling
        when (report.severity) {
            SeverityLevel.LOW -> {
                holder.severityStrip.setBackgroundResource(R.drawable.bg_report_card_severity_low)
                holder.tvSeverityBadge.text = context.getString(R.string.severity_low)
                holder.tvSeverityBadge.setBackgroundResource(R.drawable.bg_severity_low)
                holder.tvSeverityBadge.setTextColor(context.getColor(R.color.severity_low))
            }
            SeverityLevel.MEDIUM -> {
                holder.severityStrip.setBackgroundResource(R.drawable.bg_report_card_severity_medium)
                holder.tvSeverityBadge.text = context.getString(R.string.severity_medium)
                holder.tvSeverityBadge.setBackgroundResource(R.drawable.bg_severity_medium)
                holder.tvSeverityBadge.setTextColor(context.getColor(R.color.severity_medium))
            }
            SeverityLevel.CRITICAL -> {
                holder.severityStrip.setBackgroundResource(R.drawable.bg_report_card_severity_critical)
                holder.tvSeverityBadge.text = context.getString(R.string.severity_critical)
                holder.tvSeverityBadge.setBackgroundResource(R.drawable.bg_severity_critical)
                holder.tvSeverityBadge.setTextColor(context.getColor(R.color.severity_critical))
            }
        }

        // Sync status
        if (report.isSynchronized) {
            holder.ivSyncStatus.setImageResource(R.drawable.ic_sync_pending) // TODO: ic_sync_done
            holder.tvSyncStatus.text = context.getString(R.string.status_synced)
        } else {
            holder.ivSyncStatus.setImageResource(R.drawable.ic_sync_pending)
            holder.tvSyncStatus.text = context.getString(R.string.status_not_synced)
        }

        holder.itemView.setOnClickListener { onItemClick(report) }
    }

    override fun getItemCount(): Int = items.size
}
