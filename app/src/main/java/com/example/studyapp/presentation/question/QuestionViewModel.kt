package com.example.studyapp.presentation.question

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studyapp.data.local.entity.FolderEntity
import com.example.studyapp.data.local.entity.PaperEntity
import com.example.studyapp.data.local.entity.QuestionEntity
import com.example.studyapp.data.repository.FolderRepository
import com.example.studyapp.data.repository.PaperRepository
import com.example.studyapp.data.repository.QuestionRepository
import com.example.studyapp.util.PaperMarkdownGenerator
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class QuestionViewModel @Inject constructor(
    private val questionRepository: QuestionRepository,
    private val folderRepository: FolderRepository,
    private val paperRepository: PaperRepository
) : ViewModel() {

    private val gson = Gson()

    val questions = questionRepository.getAllQuestions()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val folders = folderRepository.getAllFolders()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    
    // 获取书包中的试卷（用于添加题目）
    val bagPapers = paperRepository.getBagPapers()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    
    // 操作结果
    private val _operationResult = MutableSharedFlow<String>()
    val operationResult: SharedFlow<String> = _operationResult

    fun createFolder(name: String) {
        viewModelScope.launch {
            val folder = FolderEntity(
                name = name,
                type = "COLLECTION",
                questionIds = "[]"
            )
            folderRepository.insertFolder(folder)
        }
    }

    fun deleteQuestion(question: QuestionEntity) {
        viewModelScope.launch {
            questionRepository.deleteQuestion(question)
        }
    }

    fun importQuestions(questions: List<QuestionEntity>) {
        viewModelScope.launch {
            questionRepository.insertQuestions(questions)
        }
    }

    fun searchQuestions(keyword: String) {
        viewModelScope.launch {
            questionRepository.searchQuestions(keyword)
        }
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
    
    // 添加题目到试卷
    fun addQuestionToPaper(question: QuestionEntity, paper: PaperEntity) {
        viewModelScope.launch {
            try {
                // 解析现有题目
                val existingQuestions = parseQuestions(paper.questionIds)
                
                // 创建新题目
                val newQuestion = PaperMarkdownGenerator.PaperQuestion(
                    id = (existingQuestions.maxOfOrNull { it.id } ?: 0) + 1,
                    type = mapQuestionType(question.type),
                    content = question.content,
                    options = parseOptions(question.options),
                    score = 10,
                    answerSpace = 5
                )
                
                // 添加到列表
                val updatedQuestions = existingQuestions + newQuestion
                val questionsJson = gson.toJson(updatedQuestions)
                
                // 更新试卷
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
}
