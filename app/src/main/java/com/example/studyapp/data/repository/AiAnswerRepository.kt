package com.example.studyapp.data.repository

import com.example.studyapp.data.remote.api.AiApiService
import com.example.studyapp.data.remote.api.ChatCompletionRequest
import com.example.studyapp.data.remote.api.ChatMessage
import com.example.studyapp.util.PaperMarkdownGenerator.PaperQuestion
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AiAnswerRepository @Inject constructor(
    private val aiApiService: AiApiService
) {

    companion object {
        private const val APP_ID = "300000691"
        private const val APP_KEY = "26d090b74e77087c64f188ee0b44dbdc"
    }

    // 系统提示词：简洁、专业、无人称、LaTeX公式
    private fun getSystemPrompt(): String {
        return "你是数学题解答助手。要求：\n" +
                "1. 直接给出答案和解析，不要出现\"我\"、\"我们\"、\"让我们\"等人称\n" +
                "2. 不要出现思考过程描述，如\"首先分析\"、\"接下来考虑\"\n" +
                "3. 解析言简意赅，只写关键步骤\n" +
                "4. 数学公式必须使用LaTeX格式：行内公式用\$包裹如\$x^2\$，独立公式用\$\$包裹\n" +
                "5. 常用LaTeX：分数\\frac{a}{b}，根号\\sqrt{x}，上标x^2，下标x_1，乘号\\times，除号\\div\n" +
                "6. 严格按照【答案】【解析】格式输出"
    }

    /**
     * 使用AI生成单道题目的答案和解析
     */
    suspend fun generateAnswer(question: PaperQuestion, questionNum: Int): AnswerResult {
        val typeStr = when (question.type) {
            "CHOICE" -> "选择题"
            "FILL" -> "填空题"
            else -> "解答题"
        }

        val optionsStr = if (!question.options.isNullOrEmpty()) {
            "\n选项：" + question.options.mapIndexed { index, opt ->
                "${('A' + index)}.$opt"
            }.joinToString("  ")
        } else ""

        val prompt = buildString {
            append("题型：$typeStr\n")
            append("题目：${question.content}")
            append(optionsStr)
            append("\n\n")
            when (question.type) {
                "CHOICE" -> {
                    append("【答案】(只写字母)\n【解析】(一句话说明)")
                }
                "FILL" -> {
                    append("【答案】(填空答案)\n【解析】(简要说明)")
                }
                else -> {
                    append("【答案】\n(解题步骤)\n\n【解析】(方法总结)")
                }
            }
        }

        return try {
            val response = aiApiService.chatCompletion(
                authorization = "Bearer $APP_ID:$APP_KEY",
                request = ChatCompletionRequest(
                    model = "qwen-plus-latest",
                    messages = listOf(
                        ChatMessage(
                            role = "system",
                            content = getSystemPrompt()
                        ),
                        ChatMessage(
                            role = "user",
                            content = prompt
                        )
                    )
                )
            )

            val content = response.choices?.firstOrNull()?.message?.content ?: ""
            parseAnswerResponse(content)
        } catch (e: Exception) {
            // 如果AI调用失败，返回默认答案
            AnswerResult(
                answer = "答案生成失败",
                analysis = "请检查网络连接后重试。错误：${e.message}"
            )
        }
    }

    /**
     * 批量生成答案
     */
    suspend fun generateAnswers(questions: List<PaperQuestion>): List<AnswerResult> {
        val results = mutableListOf<AnswerResult>()
        var questionNum = 1

        for (question in questions) {
            val result = generateAnswer(question, questionNum)
            results.add(result)
            questionNum++
        }

        return results
    }

    private fun parseAnswerResponse(content: String): AnswerResult {
        // 解析AI返回的答案格式
        val answerPattern = "【答案】([\\s\\S]*?)(?=【解析】|$)".toRegex()
        val analysisPattern = "【解析】([\\s\\S]*)".toRegex()

        val answerMatch = answerPattern.find(content)
        val analysisMatch = analysisPattern.find(content)

        val answer = answerMatch?.groupValues?.getOrNull(1)?.trim() ?: content.trim()
        val analysis = analysisMatch?.groupValues?.getOrNull(1)?.trim() ?: ""

        return AnswerResult(answer, analysis)
    }
}

data class AnswerResult(
    val answer: String,
    val analysis: String
)
