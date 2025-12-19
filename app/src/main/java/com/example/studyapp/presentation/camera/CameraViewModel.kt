package com.example.studyapp.presentation.camera

import android.graphics.Bitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studyapp.data.local.entity.QuestionEntity
import com.example.studyapp.data.repository.QuestionRepository
import com.example.studyapp.util.AnswerSeparator
import com.example.studyapp.util.ImageSplitter
import com.example.studyapp.util.OcrHelper
import com.example.studyapp.util.QuestionTypeDetector
import com.example.studyapp.util.SubjectDetector
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CameraViewModel @Inject constructor(
    private val questionRepository: QuestionRepository,
    private val ocrHelper: OcrHelper
) : ViewModel() {

    private val imageSplitter = ImageSplitter()

    private val _splitResults = MutableStateFlow<List<SplitResult>>(emptyList())
    val splitResults: StateFlow<List<SplitResult>> = _splitResults

    private val _isProcessing = MutableStateFlow(false)
    val isProcessing: StateFlow<Boolean> = _isProcessing

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    data class SplitResult(
        val bitmap: Bitmap,
        val questionNumber: Int,
        val recognizedText: String = "",
        val detectedType: String = QuestionEntity.TYPE_ANSWER,
        val detectedSubject: String = QuestionEntity.SUBJECT_CHINESE,
        val answer: String? = null,
        val analysis: String? = null,
        val isSelected: Boolean = true
    )

    fun processImage(bitmap: Bitmap) {
        viewModelScope.launch {
            try {
                _isProcessing.value = true
                _error.value = null

                // 1. 预处理图像
                val preprocessed = imageSplitter.preprocessImage(bitmap)

                // 2. 检测题目边界
                val boundaries = imageSplitter.detectQuestionBoundaries(preprocessed)

                // 3. 切分图片
                val splitImages = imageSplitter.splitImage(preprocessed, boundaries)

                // 4. OCR识别每道题 + AI智能分析
                val results = splitImages.mapIndexed { index, img ->
                    val text = ocrHelper.recognizeText(img)
                    
                    // AI分析：分离答案和解析
                    val separated = AnswerSeparator.separate(text)
                    
                    // AI分析：识别题型
                    val detectedType = QuestionTypeDetector.detect(separated.content)
                    
                    // AI分析：识别学科
                    val detectedSubject = SubjectDetector.detect(separated.content)
                    
                    SplitResult(
                        bitmap = img,
                        questionNumber = index + 1,
                        recognizedText = separated.content,
                        detectedType = detectedType,
                        detectedSubject = detectedSubject,
                        answer = separated.answer,
                        analysis = separated.analysis,
                        isSelected = true
                    )
                }

                _splitResults.value = results
                _isProcessing.value = false
            } catch (e: Exception) {
                _error.value = "处理失败: ${e.message}"
                _isProcessing.value = false
            }
        }
    }

    fun toggleSelection(index: Int) {
        val currentList = _splitResults.value.toMutableList()
        if (index in currentList.indices) {
            currentList[index] = currentList[index].copy(
                isSelected = !currentList[index].isSelected
            )
            _splitResults.value = currentList
        }
    }

    fun selectAll() {
        _splitResults.value = _splitResults.value.map { it.copy(isSelected = true) }
    }

    fun deselectAll() {
        _splitResults.value = _splitResults.value.map { it.copy(isSelected = false) }
    }

    fun importSelectedQuestions() {
        viewModelScope.launch {
            val selectedResults = _splitResults.value.filter { it.isSelected }
            val questions = selectedResults.map { result ->
                QuestionEntity(
                    content = result.recognizedText,
                    type = result.detectedType,
                    subject = result.detectedSubject,
                    grade = 0,
                    difficulty = QuestionEntity.DIFFICULTY_MEDIUM,
                    answer = result.answer,
                    analysis = result.analysis,
                    options = null, // 拍照导入的题目暂不解析选项
                    knowledgePoints = "[]",
                    images = "[]",
                    source = "OCR",
                    sourceDetail = "拍照导入",
                    isFromOcr = true
                )
            }
            questionRepository.insertQuestions(questions)
            
            // 清空结果
            _splitResults.value = emptyList()
        }
    }

    fun clearError() {
        _error.value = null
    }

    override fun onCleared() {
        super.onCleared()
        ocrHelper.close()
    }
}
