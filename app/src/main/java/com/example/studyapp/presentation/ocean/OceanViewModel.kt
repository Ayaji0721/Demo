package com.example.studyapp.presentation.ocean

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studyapp.data.local.entity.PaperEntity
import com.example.studyapp.data.local.entity.QuestionEntity
import com.example.studyapp.data.repository.PaperRepository
import com.example.studyapp.data.repository.QuestionRepository
import com.example.studyapp.util.PaperMarkdownGenerator
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class OceanViewModel @Inject constructor(
    private val questionRepository: QuestionRepository,
    private val paperRepository: PaperRepository
) : ViewModel() {
    
    private val gson = Gson()

    // 筛选条件
    private val _selectedGrade = MutableStateFlow<Int?>(null)
    val selectedGrade: StateFlow<Int?> = _selectedGrade

    private val _selectedSubject = MutableStateFlow<String?>(null)
    val selectedSubject: StateFlow<String?> = _selectedSubject

    private val _selectedDifficulty = MutableStateFlow<Int?>(null)
    val selectedDifficulty: StateFlow<Int?> = _selectedDifficulty

    private val _selectedType = MutableStateFlow<String?>(null)
    val selectedType: StateFlow<String?> = _selectedType

    // 搜索关键词
    private val _searchKeyword = MutableStateFlow("")
    val searchKeyword: StateFlow<String> = _searchKeyword

    // 题目列表
    @OptIn(ExperimentalCoroutinesApi::class)
    val questions: StateFlow<List<QuestionEntity>> = combine(
        _selectedSubject,
        _selectedGrade,
        _selectedDifficulty,
        _selectedType,
        _searchKeyword
    ) { subject, grade, difficulty, type, keyword ->
        FilterParams(subject, grade, difficulty, type, keyword)
    }.flatMapLatest { params ->
        if (params.keyword.isNotEmpty()) {
            questionRepository.searchQuestions(params.keyword)
        } else {
            questionRepository.getQuestionsFiltered(
                params.subject,
                params.grade,
                params.difficulty,
                params.type
            )
        }
    }.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    private data class FilterParams(
        val subject: String?,
        val grade: Int?,
        val difficulty: Int?,
        val type: String?,
        val keyword: String
    )

    fun setGrade(grade: Int?) {
        _selectedGrade.value = grade
    }

    fun setSubject(subject: String?) {
        _selectedSubject.value = subject
    }

    fun setDifficulty(difficulty: Int?) {
        _selectedDifficulty.value = difficulty
    }

    fun setType(type: String?) {
        _selectedType.value = type
    }

    fun search(keyword: String) {
        _searchKeyword.value = keyword
    }

    fun clearFilters() {
        _selectedGrade.value = null
        _selectedSubject.value = null
        _selectedDifficulty.value = null
        _selectedType.value = null
        _searchKeyword.value = ""
    }

    fun toggleFavorite(question: QuestionEntity) {
        viewModelScope.launch {
            questionRepository.updateQuestion(
                question.copy(
                    isFavorite = !question.isFavorite,
                    updatedAt = System.currentTimeMillis()
                )
            )
        }
    }
    
    // 获取书包中的试卷（用于添加题目）
    val bagPapers = paperRepository.getBagPapers()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    
    // 操作结果
    private val _operationResult = MutableSharedFlow<String>()
    val operationResult: SharedFlow<String> = _operationResult
    
    // 添加题目到试卷
    fun addQuestionToPaper(question: QuestionEntity, paper: PaperEntity) {
        viewModelScope.launch {
            try {
                val existingQuestions = parseQuestions(paper.questionIds)
                
                val newQuestion = PaperMarkdownGenerator.PaperQuestion(
                    id = (existingQuestions.maxOfOrNull { it.id } ?: 0) + 1,
                    type = mapQuestionType(question.type),
                    content = question.content,
                    options = parseOptions(question.options),
                    score = 10,
                    answerSpace = 5
                )
                
                val updatedQuestions = existingQuestions + newQuestion
                val questionsJson = gson.toJson(updatedQuestions)
                
                val updatedPaper = paper.copy(
                    questionIds = questionsJson,
                    questionCount = updatedQuestions.size,
                    updatedAt = System.currentTimeMillis()
                )
                paperRepository.updatePaper(updatedPaper)
                
                _operationResult.emit("已添加到「${paper.name}」")
            } catch (e: Exception) {
                _operationResult.emit("添加失败: ${e.message}")
            }
        }
    }
    
    private fun parseQuestions(json: String): List<PaperMarkdownGenerator.PaperQuestion> {
        return try {
            val type = object : TypeToken<List<PaperMarkdownGenerator.PaperQuestion>>() {}.type
            gson.fromJson(json, type) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }
    
    private fun parseOptions(optionsJson: String?): List<String>? {
        if (optionsJson.isNullOrBlank()) return null
        return try {
            val type = object : TypeToken<List<String>>() {}.type
            gson.fromJson(optionsJson, type)
        } catch (e: Exception) {
            null
        }
    }
    
    private fun mapQuestionType(type: String): String {
        return when (type) {
            QuestionEntity.TYPE_CHOICE -> PaperMarkdownGenerator.TYPE_CHOICE
            QuestionEntity.TYPE_FILL -> PaperMarkdownGenerator.TYPE_FILL
            else -> PaperMarkdownGenerator.TYPE_ANSWER
        }
    }

    companion object {
        val GRADES = listOf(
            null to "全部",
            1 to "一年级", 2 to "二年级", 3 to "三年级",
            4 to "四年级", 5 to "五年级", 6 to "六年级",
            7 to "初一", 8 to "初二", 9 to "初三",
            10 to "高一", 11 to "高二", 12 to "高三"
        )

        val SUBJECTS = listOf(
            null to "全部",
            QuestionEntity.SUBJECT_CHINESE to "语文",
            QuestionEntity.SUBJECT_MATH to "数学",
            QuestionEntity.SUBJECT_ENGLISH to "英语",
            QuestionEntity.SUBJECT_PHYSICS to "物理",
            QuestionEntity.SUBJECT_CHEMISTRY to "化学",
            QuestionEntity.SUBJECT_BIOLOGY to "生物",
            QuestionEntity.SUBJECT_HISTORY to "历史",
            QuestionEntity.SUBJECT_GEOGRAPHY to "地理",
            QuestionEntity.SUBJECT_POLITICS to "政治"
        )

        val DIFFICULTIES = listOf(
            null to "全部",
            QuestionEntity.DIFFICULTY_EASY to "简单",
            QuestionEntity.DIFFICULTY_MEDIUM to "中等",
            QuestionEntity.DIFFICULTY_HARD to "困难",
            QuestionEntity.DIFFICULTY_CHALLENGE to "挑战"
        )
    }
}
