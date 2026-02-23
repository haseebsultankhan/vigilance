package com.nadra.vigilance.ui.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.nadra.vigilance.R
import com.nadra.vigilance.data.model.AttachmentFile

class UploadedFileAdapter(
    private val files: MutableList<AttachmentFile>,
    private val onDeleteClick: (Int) -> Unit
) : RecyclerView.Adapter<UploadedFileAdapter.ViewHolder>() {

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val ivFileIcon: ImageView = itemView.findViewById(R.id.ivFileIcon)
        val tvFileName: TextView = itemView.findViewById(R.id.tvFileName)
        val btnDelete: ImageView = itemView.findViewById(R.id.btnDelete)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_uploaded_file, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val file = files[position]
        holder.tvFileName.text = file.fileName
        holder.btnDelete.setOnClickListener {
            onDeleteClick(holder.adapterPosition)
        }
    }

    override fun getItemCount(): Int = files.size

    fun addFile(file: AttachmentFile) {
        files.add(file)
        notifyItemInserted(files.size - 1)
    }

    fun removeFile(position: Int) {
        if (position in files.indices) {
            files.removeAt(position)
            notifyItemRemoved(position)
            notifyItemRangeChanged(position, files.size)
        }
    }
}
