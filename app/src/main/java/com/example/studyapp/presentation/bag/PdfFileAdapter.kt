package com.example.studyapp.presentation.bag

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.studyapp.databinding.ItemPdfFileBinding
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class PdfFile(
    val file: File,
    val name: String,
    val size: Long,
    val lastModified: Long
)

class PdfFileAdapter(
    private val onItemClick: (PdfFile) -> Unit,
    private val onMoreClick: (PdfFile) -> Unit
) : ListAdapter<PdfFile, PdfFileAdapter.PdfViewHolder>(DiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PdfViewHolder {
        val binding = ItemPdfFileBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return PdfViewHolder(binding, onItemClick, onMoreClick)
    }

    override fun onBindViewHolder(holder: PdfViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class PdfViewHolder(
        private val binding: ItemPdfFileBinding,
        private val onItemClick: (PdfFile) -> Unit,
        private val onMoreClick: (PdfFile) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {

        private val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())

        fun bind(pdfFile: PdfFile) {
            binding.tvName.text = pdfFile.name
            binding.tvDate.text = dateFormat.format(Date(pdfFile.lastModified))
            binding.tvSize.text = formatFileSize(pdfFile.size)

            binding.root.setOnClickListener { onItemClick(pdfFile) }
            binding.btnMore.setOnClickListener { onMoreClick(pdfFile) }
        }

        private fun formatFileSize(size: Long): String {
            return when {
                size < 1024 -> "$size B"
                size < 1024 * 1024 -> "${size / 1024} KB"
                else -> String.format("%.1f MB", size / (1024.0 * 1024.0))
            }
        }
    }

    class DiffCallback : DiffUtil.ItemCallback<PdfFile>() {
        override fun areItemsTheSame(oldItem: PdfFile, newItem: PdfFile) = 
            oldItem.file.absolutePath == newItem.file.absolutePath
        override fun areContentsTheSame(oldItem: PdfFile, newItem: PdfFile) = 
            oldItem == newItem
    }
}
