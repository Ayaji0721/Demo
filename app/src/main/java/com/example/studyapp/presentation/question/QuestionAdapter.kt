package com.example.studyapp.presentation.question

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.studyapp.data.local.entity.QuestionEntity
import com.example.studyapp.databinding.ItemQuestionBinding

class QuestionAdapter(
    private val onItemClick: (QuestionEntity) -> Unit,
    private val onItemLongClick: ((QuestionEntity) -> Unit)? = null,
    private val onFavoriteClick: ((QuestionEntity) -> Unit)? = null
) : ListAdapter<QuestionEntity, QuestionAdapter.QuestionViewHolder>(QuestionDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): QuestionViewHolder {
        val binding = ItemQuestionBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return QuestionViewHolder(binding)
    }

    override fun onBindViewHolder(holder: QuestionViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class QuestionViewHolder(
        private val binding: ItemQuestionBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(question: QuestionEntity) {
            binding.apply {
                // 题目内容
                tvContent.text = question.content
                
                // 学科
                tvSubject.text = when (question.subject) {
                    QuestionEntity.SUBJECT_CHINESE -> "语文"
                    QuestionEntity.SUBJECT_MATH -> "数学"
                    QuestionEntity.SUBJECT_ENGLISH -> "英语"
                    QuestionEntity.SUBJECT_PHYSICS -> "物理"
                    QuestionEntity.SUBJECT_CHEMISTRY -> "化学"
                    QuestionEntity.SUBJECT_BIOLOGY -> "生物"
                    QuestionEntity.SUBJECT_POLITICS -> "政治"
                    QuestionEntity.SUBJECT_HISTORY -> "历史"
                    QuestionEntity.SUBJECT_GEOGRAPHY -> "地理"
                    else -> question.subject
                }
                
                // 题型
                tvType.text = when (question.type) {
                    QuestionEntity.TYPE_CHOICE -> "选择题"
                    QuestionEntity.TYPE_FILL -> "填空题"
                    QuestionEntity.TYPE_ANSWER -> "简答题"
                    QuestionEntity.TYPE_CALC -> "计算题"
                    QuestionEntity.TYPE_JUDGE -> "判断题"
                    QuestionEntity.TYPE_ESSAY -> "作文题"
                    QuestionEntity.TYPE_READING -> "阅读理解"
                    QuestionEntity.TYPE_TRANSLATE -> "翻译题"
                    else -> question.type
                }
                
                // 难度
                tvDifficulty.text = when (question.difficulty) {
                    QuestionEntity.DIFFICULTY_EASY -> "简单"
                    QuestionEntity.DIFFICULTY_MEDIUM -> "中等"
                    QuestionEntity.DIFFICULTY_HARD -> "困难"
                    QuestionEntity.DIFFICULTY_CHALLENGE -> "挑战"
                    else -> "中等"
                }
                
                // OCR标记
                tvOcrBadge.visibility = if (question.isFromOcr) {
                    android.view.View.VISIBLE
                } else {
                    android.view.View.GONE
                }
                
                // 收藏标记
                tvFavoriteBadge.text = if (question.isFavorite) "⭐" else "☆"
                
                // 答案预览
                if (!question.answer.isNullOrEmpty()) {
                    tvAnswerPreview.visibility = android.view.View.VISIBLE
                    tvAnswerPreview.text = "答案: ${question.answer}"
                } else {
                    tvAnswerPreview.visibility = android.view.View.GONE
                }

                root.setOnClickListener { onItemClick(question) }
                root.setOnLongClickListener {
                    onItemLongClick?.invoke(question)
                    true
                }
                tvFavoriteBadge.setOnClickListener {
                    onFavoriteClick?.invoke(question)
                }
            }
        }
    }

    private class QuestionDiffCallback : DiffUtil.ItemCallback<QuestionEntity>() {
        override fun areItemsTheSame(oldItem: QuestionEntity, newItem: QuestionEntity): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: QuestionEntity, newItem: QuestionEntity): Boolean {
            return oldItem == newItem
        }
    }
}
