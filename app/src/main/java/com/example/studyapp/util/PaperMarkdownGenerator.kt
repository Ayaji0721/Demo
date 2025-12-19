package com.example.studyapp.util

import com.example.studyapp.data.local.entity.QuestionEntity

/**
 * 试卷Markdown生成器
 * 专门针对初三数学考卷，固定排版：选择题、填空题、解答题
 */
object PaperMarkdownGenerator {

    // 题目类型常量
    const val TYPE_CHOICE = "CHOICE"      // 选择题
    const val TYPE_FILL = "FILL"          // 填空题
    const val TYPE_ANSWER = "ANSWER"      // 解答题

    data class PaperQuestion(
        val id: Long,
        val type: String,
        val content: String,
        val options: List<String>? = null,  // 选择题选项
        val optionImages: List<String>? = null, // 选项图片URL列表
        val score: Int = 0,                  // 分值
        val answerSpace: Int = 3,            // 解答题答题区域行数
        val imageUrl: String? = null,        // 题目图片URL
        val diagramResId: Int = 0,           // 示意图资源ID（本地drawable）
        val answer: String? = null,          // 答案
        val analysis: String? = null,        // 解析
        val knowledgePoint: String? = null,  // 知识点
        val difficulty: Int = 2              // 难度：1简单 2中等 3困难
    )

    data class PaperConfig(
        val title: String = "数学试卷",
        val subtitle: String = "（初三年级）",
        val totalScore: Int = 120,
        val duration: Int = 120,  // 考试时长（分钟）
        val choiceScore: Int = 3,  // 每道选择题分值
        val fillScore: Int = 3,    // 每道填空题分值
    )

    /**
     * 生成完整的试卷Markdown
     */
    fun generatePaperMarkdown(
        config: PaperConfig,
        questions: List<PaperQuestion>
    ): String {
        val choiceQuestions = questions.filter { it.type == TYPE_CHOICE }
        val fillQuestions = questions.filter { it.type == TYPE_FILL }
        val answerQuestions = questions.filter { it.type == TYPE_ANSWER }

        val sb = StringBuilder()

        // 试卷头部
        sb.appendLine(generateHeader(config))
        sb.appendLine()

        // 一、选择题
        if (choiceQuestions.isNotEmpty()) {
            val choiceTotalScore = choiceQuestions.size * config.choiceScore
            sb.appendLine("## 一、选择题（本大题共${choiceQuestions.size}小题，每小题${config.choiceScore}分，共${choiceTotalScore}分）")
            sb.appendLine()
            choiceQuestions.forEachIndexed { index, q ->
                sb.appendLine(generateChoiceQuestion(index + 1, q))
                sb.appendLine()
            }
        }

        // 二、填空题
        if (fillQuestions.isNotEmpty()) {
            val fillTotalScore = fillQuestions.size * config.fillScore
            val startNum = choiceQuestions.size + 1
            sb.appendLine("## 二、填空题（本大题共${fillQuestions.size}小题，每小题${config.fillScore}分，共${fillTotalScore}分）")
            sb.appendLine()
            fillQuestions.forEachIndexed { index, q ->
                sb.appendLine(generateFillQuestion(startNum + index, q))
                sb.appendLine()
            }
        }

        // 三、解答题
        if (answerQuestions.isNotEmpty()) {
            val answerTotalScore = answerQuestions.sumOf { it.score }
            val startNum = choiceQuestions.size + fillQuestions.size + 1
            sb.appendLine("## 三、解答题（本大题共${answerQuestions.size}小题，共${answerTotalScore}分）")
            sb.appendLine()
            answerQuestions.forEachIndexed { index, q ->
                sb.appendLine(generateAnswerQuestion(startNum + index, q))
                sb.appendLine()
            }
        }

        return sb.toString()
    }

    /**
     * 生成试卷头部
     */
    private fun generateHeader(config: PaperConfig): String {
        return """
# ${config.title}

**${config.subtitle}**

---
        """.trimIndent()
    }

    /**
     * 生成选择题
     */
    private fun generateChoiceQuestion(num: Int, question: PaperQuestion): String {
        val sb = StringBuilder()
        sb.appendLine("**$num.** ${question.content}")
        sb.appendLine()
        question.options?.forEachIndexed { index, option ->
            val letter = ('A' + index)
            sb.appendLine("　　$letter. $option")
        }
        sb.appendLine()
        sb.appendLine("【　　】")
        return sb.toString()
    }

    /**
     * 生成填空题
     */
    private fun generateFillQuestion(num: Int, question: PaperQuestion): String {
        return "**$num.** ${question.content}"
    }

    /**
     * 生成解答题
     */
    private fun generateAnswerQuestion(num: Int, question: PaperQuestion): String {
        val sb = StringBuilder()
        sb.appendLine("**$num.** ${question.content}")
        sb.appendLine()
        // 预留答题空间（空行）
        repeat(question.answerSpace) {
            sb.appendLine()
        }
        return sb.toString()
    }

    /**
     * 从QuestionEntity列表转换为PaperQuestion列表
     */
    fun convertFromEntities(entities: List<QuestionEntity>, config: PaperConfig): List<PaperQuestion> {
        return entities.map { entity ->
            val type = when (entity.type) {
                QuestionEntity.TYPE_CHOICE -> TYPE_CHOICE
                QuestionEntity.TYPE_FILL -> TYPE_FILL
                else -> TYPE_ANSWER
            }
            
            val options = if (type == TYPE_CHOICE && !entity.options.isNullOrEmpty()) {
                try {
                    com.google.gson.Gson().fromJson(
                        entity.options,
                        object : com.google.gson.reflect.TypeToken<List<String>>() {}.type
                    )
                } catch (e: Exception) {
                    null
                }
            } else null

            val score = when (type) {
                TYPE_CHOICE -> config.choiceScore
                TYPE_FILL -> config.fillScore
                else -> 10  // 解答题默认10分
            }

            PaperQuestion(
                id = entity.id,
                type = type,
                content = entity.content,
                options = options,
                score = score,
                answerSpace = 5
            )
        }
    }
}
