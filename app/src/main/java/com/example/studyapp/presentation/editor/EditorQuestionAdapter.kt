package com.example.studyapp.presentation.editor

import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.studyapp.data.local.entity.QuestionEntity
import com.example.studyapp.databinding.ItemEditorQuestionBinding
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class EditorQuestionAdapter(
    private val onDeleteClick: (QuestionEntity) -> Unit,
    private val onDragStart: ((RecyclerView.ViewHolder) -> Unit)? = null,
    private val isWrongBook: Boolean = false
) : ListAdapter<QuestionEntity, EditorQuestionAdapter.ViewHolder>(DiffCallback()) {

    private val gson = Gson()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemEditorQuestionBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position), position + 1)
    }

    inner class ViewHolder(
        private val binding: ItemEditorQuestionBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        init {
            // 拖动手柄触摸监听
            binding.dragHandle.setOnTouchListener { _, event ->
                if (event.actionMasked == MotionEvent.ACTION_DOWN) {
                    onDragStart?.invoke(this)
                }
                false
            }
        }

        fun bind(question: QuestionEntity, number: Int) {
            binding.apply {
                tvNumber.text = "第 $number 题"
                tvContent.text = question.content
                tvType.text = getTypeDisplayName(question.type)
                
                btnDelete.setOnClickListener {
                    onDeleteClick(question)
                }

                // 显示选项（选择题）
                if (question.type == QuestionEntity.TYPE_CHOICE && !question.options.isNullOrEmpty()) {
                    optionsContainer.isVisible = true
                    try {
                        val options: List<String> = gson.fromJson(
                            question.options,
                            object : TypeToken<List<String>>() {}.type
                        )
                        tvOptionA.text = if (options.size > 0) options[0] else ""
                        tvOptionB.text = if (options.size > 1) options[1] else ""
                        tvOptionC.text = if (options.size > 2) options[2] else ""
                        tvOptionD.text = if (options.size > 3) options[3] else ""
                        
                        tvOptionA.isVisible = options.size > 0
                        tvOptionB.isVisible = options.size > 1
                        tvOptionC.isVisible = options.size > 2
                        tvOptionD.isVisible = options.size > 3
                    } catch (e: Exception) {
                        optionsContainer.isVisible = false
                    }
                } else {
                    optionsContainer.isVisible = false
                }

                // 错题本显示答案和解析
                if (isWrongBook) {
                    if (!question.answer.isNullOrEmpty()) {
                        answerContainer.isVisible = true
                        tvAnswer.text = question.answer
                    } else {
                        answerContainer.isVisible = false
                    }

                    if (!question.analysis.isNullOrEmpty()) {
                        analysisContainer.isVisible = true
                        tvAnalysis.text = question.analysis
                    } else {
                        analysisContainer.isVisible = false
                    }
                } else {
                    answerContainer.isVisible = false
                    analysisContainer.isVisible = false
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
    }

    private class DiffCallback : DiffUtil.ItemCallback<QuestionEntity>() {
        override fun areItemsTheSame(oldItem: QuestionEntity, newItem: QuestionEntity): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: QuestionEntity, newItem: QuestionEntity): Boolean {
            return oldItem == newItem
        }
    }
}
