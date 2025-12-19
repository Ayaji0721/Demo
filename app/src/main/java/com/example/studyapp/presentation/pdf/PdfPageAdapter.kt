package com.example.studyapp.presentation.pdf

import android.graphics.Bitmap
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.studyapp.databinding.ItemPdfPageBinding

class PdfPageAdapter : ListAdapter<Bitmap, PdfPageAdapter.PageViewHolder>(DiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PageViewHolder {
        val binding = ItemPdfPageBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return PageViewHolder(binding)
    }

    override fun onBindViewHolder(holder: PageViewHolder, position: Int) {
        holder.bind(getItem(position), position + 1)
    }

    class PageViewHolder(private val binding: ItemPdfPageBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(bitmap: Bitmap, pageNum: Int) {
            binding.ivPage.setImageBitmap(bitmap)
            binding.tvPageNum.text = "第 $pageNum 页"
        }
    }

    class DiffCallback : DiffUtil.ItemCallback<Bitmap>() {
        override fun areItemsTheSame(oldItem: Bitmap, newItem: Bitmap) = oldItem === newItem
        override fun areContentsTheSame(oldItem: Bitmap, newItem: Bitmap) = oldItem.sameAs(newItem)
    }
}
