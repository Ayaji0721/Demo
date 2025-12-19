package com.example.studyapp.presentation.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studyapp.data.repository.PaperRepository
import com.example.studyapp.data.repository.QuestionRepository
import com.example.studyapp.util.DemoDataGenerator
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val paperRepository: PaperRepository,
    private val questionRepository: QuestionRepository
) : ViewModel() {

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message

    fun loadDemoData() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                // 加载书包中的试卷
                val bagPapers = DemoDataGenerator.generateDemoPapers()
                bagPapers.forEach { paperRepository.insertPaper(it) }
                
                // 加载试卷库中的试卷
                val libraryPapers = DemoDataGenerator.generateLibraryPapers()
                libraryPapers.forEach { paperRepository.insertPaper(it) }
                
                // 加载演示题目
                val questions = DemoDataGenerator.generateDemoQuestions()
                questionRepository.insertQuestions(questions)
                
                val totalPapers = bagPapers.size + libraryPapers.size
                _message.value = "已加载${totalPapers}份试卷（书包${bagPapers.size}份，试卷库${libraryPapers.size}份）和${questions.size}道题目"
            } catch (e: Exception) {
                _message.value = "加载失败: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun clearAndReloadData() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                // 清空所有数据
                paperRepository.deleteAllPapers()
                questionRepository.deleteAllQuestions()
                
                // 重新加载示例数据
                val bagPapers = DemoDataGenerator.generateDemoPapers()
                bagPapers.forEach { paperRepository.insertPaper(it) }
                
                val libraryPapers = DemoDataGenerator.generateLibraryPapers()
                libraryPapers.forEach { paperRepository.insertPaper(it) }
                
                val questions = DemoDataGenerator.generateDemoQuestions()
                questionRepository.insertQuestions(questions)
                
                val totalPapers = bagPapers.size + libraryPapers.size
                _message.value = "数据已重置，加载了${totalPapers}份试卷和${questions.size}道题目"
            } catch (e: Exception) {
                _message.value = "操作失败: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun clearMessage() {
        _message.value = null
    }
}
