package com.example.studyapp.presentation.bag

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studyapp.data.local.entity.PaperEntity
import com.example.studyapp.data.repository.AiAnswerRepository
import com.example.studyapp.data.repository.PaperRepository
import com.example.studyapp.data.repository.QuestionRepository
import com.example.studyapp.util.PaperMarkdownGenerator
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class BagViewModel @Inject constructor(
    private val paperRepository: PaperRepository,
    private val questionRepository: QuestionRepository,
    private val aiAnswerRepository: AiAnswerRepository
) : ViewModel() {

    private val gson = Gson()

    // 操作结果
    private val _operationResult = MutableSharedFlow<String>()
    val operationResult: SharedFlow<String> = _operationResult

    // 生成进度
    private val _generatingProgress = MutableStateFlow<String?>(null)
    val generatingProgress: StateFlow<String?> = _generatingProgress

    // 只获取书包中的试卷
    val papers = paperRepository.getBagPapers()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun createPaper(type: String, name: String = "") {
        viewModelScope.launch {
            val paperName = name.ifBlank {
                if (type == PaperEntity.TYPE_EXAM) "新试卷" else "新错题本"
            }
            val paper = PaperEntity(
                name = paperName,
                type = type,
                questionIds = "[]"
            )
            paperRepository.insertPaper(paper)
        }
    }

    fun deletePaper(paper: PaperEntity) {
        viewModelScope.launch {
            paperRepository.deletePaper(paper)
        }
    }

    fun renamePaper(paper: PaperEntity, newName: String) {
        viewModelScope.launch {
            val updatedPaper = paper.copy(
                name = newName,
                updatedAt = System.currentTimeMillis()
            )
            paperRepository.updatePaper(updatedPaper)
        }
    }

    /**
     * 生成答案 - 智能版本，只对没有答案的题目调用AI
     */
    fun generateAnswerSheet(paper: PaperEntity) {
        viewModelScope.launch {
            try {
                _generatingProgress.value = "正在分析题目..."

                // 解析试卷中的题目
                val questions = parseQuestions(paper.questionIds)
                if (questions.isEmpty()) {
                    _operationResult.emit("试卷中没有题目，无法生成答案")
                    _generatingProgress.value = null
                    return@launch
                }

                // 找出需要生成答案的题目（answer为空的）
                val questionsNeedAnswer = questions.filter { it.answer.isNullOrBlank() }
                val questionsWithAnswer = questions.filter { !it.answer.isNullOrBlank() }

                if (questionsNeedAnswer.isEmpty()) {
                    _operationResult.emit("所有题目已有答案")
                    // 直接生成答案试卷
                    createOrUpdateAnswerPaper(paper, questions)
                    _generatingProgress.value = null
                    return@launch
                }

                _generatingProgress.value = "需要生成 ${questionsNeedAnswer.size} 道题的答案..."

                // 对没有答案的题目调用AI生成
                val updatedQuestions = mutableListOf<PaperMarkdownGenerator.PaperQuestion>()
                var generatedCount = 0

                for (q in questions) {
                    if (q.answer.isNullOrBlank()) {
                        generatedCount++
                        _generatingProgress.value = "正在生成第 $generatedCount/${questionsNeedAnswer.size} 题..."

                        try {
                            val aiResult = aiAnswerRepository.generateAnswer(q, generatedCount)
                            
                            // 更新题目的答案和解析
                            val updatedQuestion = q.copy(
                                answer = aiResult.answer,
                                analysis = aiResult.analysis
                            )
                            updatedQuestions.add(updatedQuestion)

                            // 同时更新数据库中的题目（如果存在）
                            if (q.id > 0) {
                                questionRepository.updateAnswer(q.id, aiResult.answer, aiResult.analysis)
                            }
                        } catch (e: Exception) {
                            // 单题生成失败，使用默认答案
                            updatedQuestions.add(q.copy(
                                answer = "答案生成失败",
                                analysis = "请稍后重试"
                            ))
                        }
                    } else {
                        updatedQuestions.add(q)
                    }
                }

                // 更新原试卷的题目数据（包含答案）
                val updatedQuestionsJson = gson.toJson(updatedQuestions)
                val updatedPaper = paper.copy(
                    questionIds = updatedQuestionsJson,
                    updatedAt = System.currentTimeMillis()
                )
                paperRepository.updatePaper(updatedPaper)

                // 创建或更新答案试卷
                createOrUpdateAnswerPaper(paper, updatedQuestions)

                _operationResult.emit("答案生成完成，共生成 ${questionsNeedAnswer.size} 道题")
                _generatingProgress.value = null

            } catch (e: Exception) {
                _operationResult.emit("生成答案失败: ${e.message}")
                _generatingProgress.value = null
            }
        }
    }

    /**
     * 创建或更新答案试卷
     */
    private suspend fun createOrUpdateAnswerPaper(
        paper: PaperEntity,
        questions: List<PaperMarkdownGenerator.PaperQuestion>
    ) {
        // 生成答案试卷的题目（包含答案和解析在content中）
        val answerQuestions = questions.map { q ->
            val contentWithAnswer = buildString {
                append(q.content)
                if (!q.answer.isNullOrBlank()) {
                    append("\n\n【答案】")
                    if (q.type == PaperMarkdownGenerator.TYPE_ANSWER) {
                        append("\n")
                    }
                    append(q.answer)
                }
                if (!q.analysis.isNullOrBlank()) {
                    append("\n\n【解析】${q.analysis}")
                }
            }
            q.copy(
                content = contentWithAnswer,
                answerSpace = 0  // 答案试卷不需要答题空间
            )
        }

        val answerQuestionsJson = gson.toJson(answerQuestions)

        // 检查是否已有答案试卷
        val existingAnswer = paperRepository.getAnswerPaperByOriginalId(paper.id)

        if (existingAnswer != null) {
            // 更新现有答案试卷
            val updatedAnswer = existingAnswer.copy(
                questionIds = answerQuestionsJson,
                questionCount = answerQuestions.size,
                updatedAt = System.currentTimeMillis()
            )
            paperRepository.updatePaper(updatedAnswer)
        } else {
            // 创建新的答案试卷
            val answerPaper = PaperEntity(
                name = "${paper.name}-答案",
                type = PaperEntity.TYPE_ANSWER,
                description = paper.description,
                questionIds = answerQuestionsJson,
                questionCount = answerQuestions.size,
                totalScore = paper.totalScore,
                subject = paper.subject,
                grade = paper.grade,
                duration = paper.duration,
                isInBag = true,
                originalPaperId = paper.id
            )
            paperRepository.insertPaper(answerPaper)
        }
    }

    // 获取试卷对应的答案试卷ID
    suspend fun getAnswerPaperId(paper: PaperEntity): Long? {
        val answerPaper = paperRepository.getAnswerPaperByOriginalId(paper.id)
        return answerPaper?.id
    }

    private fun parseQuestions(json: String): List<PaperMarkdownGenerator.PaperQuestion> {
        return try {
            val type = object : TypeToken<List<PaperMarkdownGenerator.PaperQuestion>>() {}.type
            gson.fromJson(json, type) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }
}
