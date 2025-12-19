package com.example.studyapp.presentation.editor

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studyapp.data.local.entity.PaperEntity
import com.example.studyapp.data.local.entity.QuestionEntity
import com.example.studyapp.data.repository.PaperRepository
import com.example.studyapp.data.repository.QuestionRepository
import com.example.studyapp.util.PaperMarkdownGenerator
import com.example.studyapp.util.PaperMarkdownGenerator.PaperConfig
import com.example.studyapp.util.PaperMarkdownGenerator.PaperQuestion
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class EditorViewModel @Inject constructor(
    private val paperRepository: PaperRepository,
    private val questionRepository: QuestionRepository
) : ViewModel() {
    
    // 操作结果
    private val _operationResult = MutableSharedFlow<String>()
    val operationResult: SharedFlow<String> = _operationResult

    private val _paper = MutableStateFlow<PaperEntity?>(null)
    val paper: StateFlow<PaperEntity?> = _paper

    private val _questions = MutableStateFlow<List<PaperQuestion>>(emptyList())
    val questions: StateFlow<List<PaperQuestion>> = _questions

    private val _config = MutableStateFlow(PaperConfig())
    val config: StateFlow<PaperConfig> = _config

    private val _markdownContent = MutableStateFlow("")
    val markdownContent: StateFlow<String> = _markdownContent

    private val gson = Gson()
    private var questionIdCounter = 1L

    fun loadPaper(paperId: Long) {
        viewModelScope.launch {
            val paper = paperRepository.getPaperById(paperId)
            _paper.value = paper

            paper?.let {
                // 加载配置
                _config.value = PaperConfig(
                    title = it.name,
                    subtitle = it.description ?: "（初三年级）",
                    totalScore = it.totalScore ?: 120,
                    duration = it.duration ?: 120
                )

                // 加载题目
                val savedQuestions = parseQuestions(it.questionIds)
                _questions.value = savedQuestions
                questionIdCounter = (savedQuestions.maxOfOrNull { q -> q.id } ?: 0) + 1

                // 生成Markdown
                regenerateMarkdown()
            }
        }
    }

    fun updateConfig(newConfig: PaperConfig) {
        _config.value = newConfig
        _paper.value = _paper.value?.copy(
            name = newConfig.title,
            description = newConfig.subtitle,
            totalScore = newConfig.totalScore,
            duration = newConfig.duration
        )
        regenerateMarkdown()
    }

    fun addQuestion(
        type: String, 
        content: String, 
        options: List<String>? = null, 
        optionImages: List<String>? = null,
        score: Int = 10, 
        answerSpace: Int = 5,
        imageUrl: String? = null
    ) {
        viewModelScope.launch {
            // 先保存到题库数据库
            val questionEntity = QuestionEntity(
                content = content,
                type = when (type) {
                    PaperMarkdownGenerator.TYPE_CHOICE -> QuestionEntity.TYPE_CHOICE
                    PaperMarkdownGenerator.TYPE_FILL -> QuestionEntity.TYPE_FILL
                    else -> QuestionEntity.TYPE_ANSWER
                },
                subject = QuestionEntity.SUBJECT_MATH,
                grade = 9,
                difficulty = QuestionEntity.DIFFICULTY_MEDIUM,
                answer = null,  // 答案稍后由AI生成
                analysis = null,
                options = options?.let { gson.toJson(it) },
                knowledgePoints = "[]",
                images = if (imageUrl != null) gson.toJson(listOf(imageUrl)) else "[]",
                source = "MANUAL"
            )
            val dbId = questionRepository.insertQuestion(questionEntity)
            
            // 使用数据库生成的ID
            val newQuestion = PaperQuestion(
                id = dbId,
                type = type,
                content = content,
                options = options,
                optionImages = optionImages,
                score = score,
                answerSpace = answerSpace,
                imageUrl = imageUrl,
                answer = null,
                analysis = null
            )

            val currentList = _questions.value.toMutableList()
            
            // 根据类型插入到对应位置
            val insertIndex = when (type) {
                PaperMarkdownGenerator.TYPE_CHOICE -> {
                    currentList.indexOfLast { it.type == PaperMarkdownGenerator.TYPE_CHOICE } + 1
                }
                PaperMarkdownGenerator.TYPE_FILL -> {
                    val lastFillIndex = currentList.indexOfLast { it.type == PaperMarkdownGenerator.TYPE_FILL }
                    if (lastFillIndex >= 0) {
                        lastFillIndex + 1
                    } else {
                        currentList.indexOfLast { it.type == PaperMarkdownGenerator.TYPE_CHOICE } + 1
                    }
                }
                else -> {
                    currentList.size
                }
            }

            currentList.add(insertIndex.coerceAtLeast(0), newQuestion)
            _questions.value = currentList
            regenerateMarkdown()
        }
    }

    fun removeQuestion(questionId: Long) {
        _questions.value = _questions.value.filter { it.id != questionId }
        regenerateMarkdown()
    }

    fun moveQuestion(fromPosition: Int, toPosition: Int) {
        val list = _questions.value.toMutableList()
        if (fromPosition in list.indices && toPosition in list.indices) {
            val item = list.removeAt(fromPosition)
            list.add(toPosition, item)
            _questions.value = list
            regenerateMarkdown()
        }
    }

    fun updateQuestionAnswerSpace(questionId: Long, answerSpace: Int) {
        _questions.value = _questions.value.map { q ->
            if (q.id == questionId) q.copy(answerSpace = answerSpace) else q
        }
        regenerateMarkdown()
    }

    fun updateQuestion(
        questionId: Long,
        content: String,
        options: List<String>?,
        score: Int,
        answerSpace: Int
    ) {
        _questions.value = _questions.value.map { q ->
            if (q.id == questionId) {
                q.copy(
                    content = content,
                    options = options,
                    score = score,
                    answerSpace = answerSpace
                )
            } else q
        }
        regenerateMarkdown()
    }

    fun moveQuestionUp(questionId: Long) {
        val list = _questions.value.toMutableList()
        val index = list.indexOfFirst { it.id == questionId }
        if (index > 0) {
            // 只能在同类型内移动
            val question = list[index]
            val prevIndex = (0 until index).lastOrNull { list[it].type == question.type }
            if (prevIndex != null) {
                list.removeAt(index)
                list.add(prevIndex, question)
                _questions.value = list
                regenerateMarkdown()
            }
        }
    }

    fun moveQuestionDown(questionId: Long) {
        val list = _questions.value.toMutableList()
        val index = list.indexOfFirst { it.id == questionId }
        if (index >= 0 && index < list.size - 1) {
            // 只能在同类型内移动
            val question = list[index]
            val nextIndex = ((index + 1) until list.size).firstOrNull { list[it].type == question.type }
            if (nextIndex != null) {
                list.removeAt(index)
                list.add(nextIndex, question)
                _questions.value = list
                regenerateMarkdown()
            }
        }
    }

    private fun regenerateMarkdown() {
        _markdownContent.value = PaperMarkdownGenerator.generatePaperMarkdown(
            _config.value,
            _questions.value
        )
    }

    fun savePaper() {
        viewModelScope.launch {
            val paper = _paper.value ?: return@launch
            
            // 如果是答案试卷，不自动更新
            if (paper.type == PaperEntity.TYPE_ANSWER) {
                return@launch
            }
            
            val questionsJson = gson.toJson(_questions.value)
            
            val updatedPaper = paper.copy(
                questionIds = questionsJson,
                questionCount = _questions.value.size,
                updatedAt = System.currentTimeMillis()
            )
            paperRepository.updatePaper(updatedPaper)
            
            // 不再自动生成答案，由用户手动点击"生成答案"触发
        }
    }

    fun getMarkdownContent(): String = _markdownContent.value

    fun loadSampleQuestions() {
        val sampleQuestions = com.example.studyapp.util.SampleQuestionGenerator.generateMathPaper()
        _questions.value = sampleQuestions
        questionIdCounter = (sampleQuestions.maxOfOrNull { it.id } ?: 0) + 1
        regenerateMarkdown()
    }

    private fun parseQuestions(json: String): List<PaperQuestion> {
        return try {
            val type = object : TypeToken<List<PaperQuestion>>() {}.type
            gson.fromJson(json, type) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }
    
    // 获取书包中的试卷
    suspend fun getBagPapers(): List<PaperEntity> {
        return paperRepository.getBagPapers().first()
    }
    
    // 添加题目到题库
    fun addQuestionToBank(question: PaperQuestion) {
        viewModelScope.launch {
            try {
                val questionEntity = QuestionEntity(
                    content = question.content,
                    type = when (question.type) {
                        PaperMarkdownGenerator.TYPE_CHOICE -> QuestionEntity.TYPE_CHOICE
                        PaperMarkdownGenerator.TYPE_FILL -> QuestionEntity.TYPE_FILL
                        else -> QuestionEntity.TYPE_ANSWER
                    },
                    subject = QuestionEntity.SUBJECT_MATH,
                    grade = 9,
                    difficulty = QuestionEntity.DIFFICULTY_MEDIUM,
                    answer = null,
                    analysis = null,
                    options = question.options?.let { gson.toJson(it) },
                    knowledgePoints = "[]",
                    images = "[]",
                    source = "IMPORT"
                )
                questionRepository.insertQuestion(questionEntity)
                _operationResult.emit("已添加到题库")
            } catch (e: Exception) {
                _operationResult.emit("添加失败: ${e.message}")
            }
        }
    }
    
    // 添加题目到其他试卷
    fun addQuestionToPaper(question: PaperQuestion, targetPaper: PaperEntity) {
        viewModelScope.launch {
            try {
                val existingQuestions = parseQuestions(targetPaper.questionIds)
                
                val newQuestion = question.copy(
                    id = (existingQuestions.maxOfOrNull { it.id } ?: 0) + 1
                )
                
                val updatedQuestions = existingQuestions + newQuestion
                val questionsJson = gson.toJson(updatedQuestions)
                
                val updatedPaper = targetPaper.copy(
                    questionIds = questionsJson,
                    questionCount = updatedQuestions.size,
                    updatedAt = System.currentTimeMillis()
                )
                paperRepository.updatePaper(updatedPaper)
                
                _operationResult.emit("已添加到「${targetPaper.name}」")
            } catch (e: Exception) {
                _operationResult.emit("添加失败: ${e.message}")
            }
        }
    }
}
