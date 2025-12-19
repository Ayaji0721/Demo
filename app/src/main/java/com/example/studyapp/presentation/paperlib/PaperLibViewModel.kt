package com.example.studyapp.presentation.paperlib

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studyapp.data.local.entity.PaperEntity
import com.example.studyapp.data.local.entity.QuestionEntity
import com.example.studyapp.data.repository.PaperRepository
import com.example.studyapp.data.repository.QuestionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PaperLibViewModel @Inject constructor(
    private val paperRepository: PaperRepository,
    private val questionRepository: QuestionRepository
) : ViewModel() {

    // 筛选条件
    private val _selectedGrade = MutableStateFlow<Int?>(null)
    val selectedGrade: StateFlow<Int?> = _selectedGrade

    private val _selectedSubject = MutableStateFlow<String?>(null)
    val selectedSubject: StateFlow<String?> = _selectedSubject

    private val _selectedType = MutableStateFlow<String?>(null)
    val selectedType: StateFlow<String?> = _selectedType

    // 搜索关键词
    private val _searchKeyword = MutableStateFlow("")
    val searchKeyword: StateFlow<String> = _searchKeyword
    
    // 操作结果
    private val _operationResult = MutableSharedFlow<String>()
    val operationResult: SharedFlow<String> = _operationResult

    // 试卷列表 - 只获取试卷库中的试卷
    @OptIn(ExperimentalCoroutinesApi::class)
    val papers: StateFlow<List<PaperEntity>> = combine(
        _selectedSubject,
        _selectedGrade,
        _selectedType,
        _searchKeyword
    ) { subject, grade, type, keyword ->
        FilterParams(subject, grade, type, keyword)
    }.flatMapLatest { params ->
        if (params.keyword.isNotEmpty()) {
            paperRepository.searchLibraryPapers(params.keyword)
        } else {
            paperRepository.getLibraryPapersFiltered(
                params.subject,
                params.grade,
                params.type
            )
        }
    }.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    
    // 保存试卷到书包
    fun saveToBag(paper: PaperEntity) {
        viewModelScope.launch {
            val newPaper = paper.copy(
                id = 0, // 新ID
                isInBag = true,
                originalPaperId = paper.id,
                source = PaperEntity.SOURCE_LIBRARY,
                createdAt = System.currentTimeMillis(),
                updatedAt = System.currentTimeMillis()
            )
            paperRepository.insertPaper(newPaper)
            _operationResult.emit("已保存到书包")
        }
    }
    
    // 添加题目到题库
    fun addQuestionToBank(question: QuestionEntity) {
        viewModelScope.launch {
            val newQuestion = question.copy(
                id = 0,
                createdAt = System.currentTimeMillis(),
                updatedAt = System.currentTimeMillis()
            )
            questionRepository.insertQuestion(newQuestion)
            _operationResult.emit("已添加到题库")
        }
    }
    
    // 获取书包中的试卷（用于添加题目）
    val bagPapers = paperRepository.getBagPapers()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    
    // 添加试卷中的题目到其他试卷
    fun addPaperQuestionToPaper(
        paperQuestion: com.example.studyapp.util.PaperMarkdownGenerator.PaperQuestion,
        targetPaper: PaperEntity
    ) {
        viewModelScope.launch {
            try {
                val existingQuestions = parseQuestions(targetPaper.questionIds)
                
                val newQuestion = paperQuestion.copy(
                    id = (existingQuestions.maxOfOrNull { it.id } ?: 0) + 1
                )
                
                val updatedQuestions = existingQuestions + newQuestion
                val questionsJson = com.google.gson.Gson().toJson(updatedQuestions)
                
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
    
    // 将试卷中的题目添加到题库
    fun addPaperQuestionToBank(paperQuestion: com.example.studyapp.util.PaperMarkdownGenerator.PaperQuestion) {
        viewModelScope.launch {
            try {
                val questionEntity = QuestionEntity(
                    content = paperQuestion.content,
                    type = when (paperQuestion.type) {
                        com.example.studyapp.util.PaperMarkdownGenerator.TYPE_CHOICE -> QuestionEntity.TYPE_CHOICE
                        com.example.studyapp.util.PaperMarkdownGenerator.TYPE_FILL -> QuestionEntity.TYPE_FILL
                        else -> QuestionEntity.TYPE_ANSWER
                    },
                    subject = QuestionEntity.SUBJECT_MATH,
                    grade = 9,
                    difficulty = QuestionEntity.DIFFICULTY_MEDIUM,
                    answer = null,
                    analysis = null,
                    options = paperQuestion.options?.let { com.google.gson.Gson().toJson(it) },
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
    
    private fun parseQuestions(json: String): List<com.example.studyapp.util.PaperMarkdownGenerator.PaperQuestion> {
        return try {
            val type = object : com.google.gson.reflect.TypeToken<List<com.example.studyapp.util.PaperMarkdownGenerator.PaperQuestion>>() {}.type
            com.google.gson.Gson().fromJson(json, type) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }

    private data class FilterParams(
        val subject: String?,
        val grade: Int?,
        val type: String?,
        val keyword: String
    )

    fun setGrade(grade: Int?) {
        _selectedGrade.value = grade
    }

    fun setSubject(subject: String?) {
        _selectedSubject.value = subject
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
        _selectedType.value = null
        _searchKeyword.value = ""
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

        val TYPES = listOf(
            null to "全部",
            PaperEntity.TYPE_EXAM to "试卷",
            PaperEntity.TYPE_WRONG_BOOK to "错题本",
            PaperEntity.TYPE_PRACTICE to "练习",
            PaperEntity.TYPE_HOMEWORK to "作业",
            PaperEntity.TYPE_TEST to "测验"
        )
    }
}
