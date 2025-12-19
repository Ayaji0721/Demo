package com.example.studyapp.presentation.bag

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.studyapp.data.local.entity.PaperEntity
import com.example.studyapp.databinding.ItemPaperBinding
import java.text.SimpleDateFormat
import java.util.*

class PaperAdapter(
    private val onItemClick: (PaperEntity) -> Unit,
    private val onMoreClick: ((PaperEntity) -> Unit)? = null
) : ListAdapter<PaperEntity, PaperAdapter.PaperViewHolder>(PaperDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PaperViewHolder {
        val binding = ItemPaperBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return PaperViewHolder(binding)
    }

    override fun onBindViewHolder(holder: PaperViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class PaperViewHolder(
        private val binding: ItemPaperBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(paper: PaperEntity) {
            binding.apply {
                // 名称
                tvName.text = paper.name
                
                // 图标 - 不同类型使用不同图标
                tvIcon.text = when (paper.type) {
                    PaperEntity.TYPE_WRONG_BOOK -> "📕"
                    PaperEntity.TYPE_ANSWER -> "📝"  // 答案使用不同图标
                    else -> "📄"
                }
                
                // 题目数量
                tvQuestionCount.text = "${paper.questionCount}道题"
                
                // 日期
                tvDate.text = formatDate(paper.updatedAt)

                root.setOnClickListener { onItemClick(paper) }
                btnMore.setOnClickListener { onMoreClick?.invoke(paper) }
            }
        }

        private fun formatDate(timestamp: Long): String {
            val now = System.currentTimeMillis()
            val diff = now - timestamp
            
            return when {
                diff < 60 * 1000 -> "刚刚"
                diff < 60 * 60 * 1000 -> "${diff / (60 * 1000)}分钟前"
                diff < 24 * 60 * 60 * 1000 -> "${diff / (60 * 60 * 1000)}小时前"
                diff < 7 * 24 * 60 * 60 * 1000 -> "${diff / (24 * 60 * 60 * 1000)}天前"
                else -> {
                    val sdf = SimpleDateFormat("MM/dd", Locale.getDefault())
                    sdf.format(Date(timestamp))
                }
            }
        }
    }

    private class PaperDiffCallback : DiffUtil.ItemCallback<PaperEntity>() {
        override fun areItemsTheSame(oldItem: PaperEntity, newItem: PaperEntity): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: PaperEntity, newItem: PaperEntity): Boolean {
            return oldItem == newItem
        }
    }
}
