package com.nadra.vigilance.ui.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.nadra.vigilance.R
import com.nadra.vigilance.data.model.OccurrenceType

class OccurrenceTypeAdapter(
    private val items: List<OccurrenceType>,
    private val selectedType: OccurrenceType? = null,
    private val onItemClick: (OccurrenceType) -> Unit
) : RecyclerView.Adapter<OccurrenceTypeAdapter.ViewHolder>() {

    private var currentSelected: OccurrenceType? = selectedType

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvTypeName: TextView = itemView.findViewById(R.id.tvOccurrenceTypeName)
        val ivChevron: ImageView = itemView.findViewById(R.id.ivChevron)
        val container: View = itemView.findViewById(R.id.typeContainer)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_occurrence_type, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val type = items[position]
        holder.tvTypeName.text = type.displayName

        // Highlight selected item
        val isSelected = type == currentSelected
        holder.container.setBackgroundResource(
            if (isSelected) R.drawable.bg_chip_selected else android.R.color.transparent
        )
        holder.tvTypeName.setTextColor(
            holder.itemView.context.getColor(
                if (isSelected) R.color.white else R.color.text_primary
            )
        )
        holder.ivChevron.setColorFilter(
            holder.itemView.context.getColor(
                if (isSelected) R.color.white else R.color.text_hint
            )
        )

        holder.itemView.setOnClickListener {
            val previousSelected = currentSelected
            currentSelected = type
            notifyItemChanged(items.indexOf(previousSelected))
            notifyItemChanged(position)
            onItemClick(type)
        }
    }

    override fun getItemCount(): Int = items.size
}
