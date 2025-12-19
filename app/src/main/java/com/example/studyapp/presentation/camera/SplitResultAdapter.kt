package com.example.studyapp.presentation.camera

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.studyapp.data.local.entity.QuestionEntity
import com.example.studyapp.databinding.ItemSplitResultBinding

class SplitResultAdapter(
    private val onItemClick: ((Int) -> Unit)? = null,
    private val onEditClick: ((Int) -> Unit)? = null
) : ListAdapter<CameraViewModel.SplitResult, SplitResultAdapter.ViewHolder>(DiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemSplitResultBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class ViewHolder(
        private val binding: ItemSplitResultBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        init {
            binding.checkbox.setOnClickListener {
                val position = adapterPosition
                if (position != RecyclerView.NO_POSITION) {
                    onItemClick?.invoke(position)
                }
            }
            binding.btnEdit.setOnClickListener {
                val position = adapterPosition
                if (position != RecyclerView.NO_POSITION) {
                    onEditClick?.invoke(position)
                }
            }
        }

        fun bind(result: CameraViewModel.SplitResult) {
            binding.apply {
                tvQuestionNumber.text = "题目 ${result.questionNumber}"
                tvContent.text = result.recognizedText.ifEmpty { "识别中..." }
                imageView.setImageBitmap(result.bitmap)
                checkbox.isChecked = result.isSelected

                // 显示AI检测的题型
                chipType.text = getTypeDisplayName(result.detectedType)
                
                // 显示AI检测的学科
                chipSubject.text = getSubjectDisplayName(result.detectedSubject)

                // 显示答案预览
                if (!result.answer.isNullOrEmpty()) {
                    tvAnswerPreview.visibility = View.VISIBLE
                    tvAnswerPreview.text = "答案: ${result.answer}"
                } else {
                    tvAnswerPreview.visibility = View.GONE
                }
            }
        }

        private fun getTypeDisplayName(type: String): String {
            return when (type) {
                QuestionEntity.TYPE_CHOICE -> "选择题"
                QuestionEntity.TYPE_FILL -> "填空题"
                QuestionEntity.TYPE_JUDGE -> "判断题"
                QuestionEntity.TYPE_ANSWER -> "简答题"
                QuestionEntity.TYPE_CALC -> "计算题"
                QuestionEntity.TYPE_ESSAY -> "作文题"
                QuestionEntity.TYPE_READING -> "阅读理解"
                QuestionEntity.TYPE_TRANSLATE -> "翻译题"
                else -> "其他"
            }
        }

        private fun getSubjectDisplayName(subject: String): String {
            return when (subject) {
                QuestionEntity.SUBJECT_CHINESE -> "语文"
                QuestionEntity.SUBJECT_MATH -> "数学"
                QuestionEntity.SUBJECT_ENGLISH -> "英语"
                QuestionEntity.SUBJECT_PHYSICS -> "物理"
                QuestionEntity.SUBJECT_CHEMISTRY -> "化学"
                QuestionEntity.SUBJECT_BIOLOGY -> "生物"
                QuestionEntity.SUBJECT_HISTORY -> "历史"
                QuestionEntity.SUBJECT_GEOGRAPHY -> "地理"
                QuestionEntity.SUBJECT_POLITICS -> "政治"
                else -> "其他"
            }
        }
    }

    private class DiffCallback : DiffUtil.ItemCallback<CameraViewModel.SplitResult>() {
        override fun areItemsTheSame(
            oldItem: CameraViewModel.SplitResult,
            newItem: CameraViewModel.SplitResult
        ): Boolean = oldItem.questionNumber == newItem.questionNumber

        override fun areContentsTheSame(
            oldItem: CameraViewModel.SplitResult,
            newItem: CameraViewModel.SplitResult
        ): Boolean = oldItem == newItem
    }
}
