package com.example.studyapp.data.remote.api

import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST

/**
 * AI API服务接口
 * 用于调用AI生成答案
 */
interface AiApiService {

    @POST("openai-compatible/v1/chat/completions")
    suspend fun chatCompletion(
        @Header("Authorization") authorization: String,
        @Body request: ChatCompletionRequest
    ): ChatCompletionResponse
}

/**
 * 聊天请求
 */
data class ChatCompletionRequest(
    val model: String = "qwen-plus-latest",
    val messages: List<ChatMessage>
)

data class ChatMessage(
    val role: String,
    val content: String
)

/**
 * 聊天响应
 */
data class ChatCompletionResponse(
    val id: String?,
    val `object`: String?,
    val created: Long?,
    val model: String?,
    val choices: List<Choice>?,
    val usage: Usage?
)

data class Choice(
    val index: Int?,
    val message: ResponseMessage?,
    val finish_reason: String?
)

data class ResponseMessage(
    val role: String?,
    val content: String?
)

data class Usage(
    val prompt_tokens: Int?,
    val completion_tokens: Int?,
    val total_tokens: Int?
)
