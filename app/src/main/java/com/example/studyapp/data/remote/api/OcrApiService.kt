package com.example.studyapp.data.remote.api

import okhttp3.MultipartBody
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part

/**
 * OCR API服务接口
 * 用于集成云端OCR服务（如百度OCR、阿里云OCR等）
 */
interface OcrApiService {

    /**
     * 通用文字识别
     * @param image 图片文件
     * @return 识别结果
     */
    @Multipart
    @POST("ocr/general")
    suspend fun recognizeText(
        @Part image: MultipartBody.Part
    ): OcrResponse

    /**
     * 题目检测和切分
     * @param image 图片文件
     * @return 题目边界列表
     */
    @Multipart
    @POST("ocr/detect_questions")
    suspend fun detectQuestions(
        @Part image: MultipartBody.Part
    ): QuestionDetectionResponse
}

/**
 * OCR识别响应
 */
data class OcrResponse(
    val code: Int,
    val message: String,
    val data: OcrData
)

data class OcrData(
    val text: String,
    val confidence: Float,
    val words: List<Word>
)

data class Word(
    val text: String,
    val location: Location,
    val confidence: Float
)

data class Location(
    val left: Int,
    val top: Int,
    val width: Int,
    val height: Int
)

/**
 * 题目检测响应
 */
data class QuestionDetectionResponse(
    val code: Int,
    val message: String,
    val data: QuestionDetectionData
)

data class QuestionDetectionData(
    val questionCount: Int,
    val questions: List<DetectedQuestion>
)

data class DetectedQuestion(
    val questionNumber: Int,
    val boundary: Boundary,
    val confidence: Float,
    val text: String? = null
)

data class Boundary(
    val left: Int,
    val top: Int,
    val right: Int,
    val bottom: Int
)
