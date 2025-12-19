package com.example.studyapp.util

import com.example.studyapp.data.repository.AiAnswerRepository
import com.example.studyapp.data.repository.AnswerResult
import com.example.studyapp.util.PaperMarkdownGenerator.PaperQuestion

/**
 * 答案生成器 - 生成试卷答案和解析
 * 生成的答案是和试卷一样格式的PaperQuestion列表，但包含答案和解析
 */
object AnswerSheetGenerator {

    /**
     * 带答案的题目
     */
    data class AnswerQuestion(
        val id: Long,
        val type: String,
        val content: String,           // 题目内容
        val options: List<String>? = null,
        val answer: String,            // 答案
        val analysis: String,          // 解析
        val score: Int = 0,
        val answerSpace: Int = 3
    )

    data class QuestionAnswer(
        val questionId: Long,
        val questionNum: Int,
        val type: String,
        val content: String,           // 题目内容（简略）
        val answer: String,            // 答案
        val analysis: String           // 解析
    )

    data class AnswerSheet(
        val paperName: String,
        val answers: List<QuestionAnswer>,
        val generatedAt: Long = System.currentTimeMillis()
    )

    /**
     * 为试卷生成答案（示例数据，之后会用AI生成）
     */
    fun generateAnswers(paperName: String, questions: List<PaperQuestion>): AnswerSheet {
        val choiceQuestions = questions.filter { it.type == PaperMarkdownGenerator.TYPE_CHOICE }
        val fillQuestions = questions.filter { it.type == PaperMarkdownGenerator.TYPE_FILL }
        val answerQuestions = questions.filter { it.type == PaperMarkdownGenerator.TYPE_ANSWER }

        val answers = mutableListOf<QuestionAnswer>()
        var questionNum = 1

        // 选择题答案
        choiceQuestions.forEach { q ->
            answers.add(
                QuestionAnswer(
                    questionId = q.id,
                    questionNum = questionNum,
                    type = "选择题",
                    content = q.content.take(50) + if (q.content.length > 50) "..." else "",
                    answer = generateSampleChoiceAnswer(questionNum),
                    analysis = generateSampleChoiceAnalysis(questionNum, q)
                )
            )
            questionNum++
        }

        // 填空题答案
        fillQuestions.forEach { q ->
            answers.add(
                QuestionAnswer(
                    questionId = q.id,
                    questionNum = questionNum,
                    type = "填空题",
                    content = q.content.take(50) + if (q.content.length > 50) "..." else "",
                    answer = generateSampleFillAnswer(questionNum),
                    analysis = generateSampleFillAnalysis(questionNum, q)
                )
            )
            questionNum++
        }

        // 解答题答案
        answerQuestions.forEach { q ->
            answers.add(
                QuestionAnswer(
                    questionId = q.id,
                    questionNum = questionNum,
                    type = "解答题",
                    content = q.content.take(50) + if (q.content.length > 50) "..." else "",
                    answer = generateSampleAnswerAnswer(questionNum, q),
                    analysis = generateSampleAnswerAnalysis(questionNum, q)
                )
            )
            questionNum++
        }

        return AnswerSheet(
            paperName = paperName,
            answers = answers
        )
    }

    /**
     * 使用AI生成带答案的题目列表
     */
    suspend fun generateAnswerQuestionsWithAi(
        questions: List<PaperQuestion>,
        aiAnswerRepository: AiAnswerRepository
    ): List<PaperQuestion> {
        val choiceQuestions = questions.filter { it.type == PaperMarkdownGenerator.TYPE_CHOICE }
        val fillQuestions = questions.filter { it.type == PaperMarkdownGenerator.TYPE_FILL }
        val answerQuestions = questions.filter { it.type == PaperMarkdownGenerator.TYPE_ANSWER }

        val result = mutableListOf<PaperQuestion>()
        var questionNum = 1

        // 选择题答案
        for (q in choiceQuestions) {
            val aiResult = aiAnswerRepository.generateAnswer(q, questionNum)
            val contentWithAnswer = buildString {
                append(q.content)
                append("\n\n【答案】${aiResult.answer}")
                append("\n\n【解析】${aiResult.analysis}")
            }
            result.add(q.copy(content = contentWithAnswer))
            questionNum++
        }

        // 填空题答案
        for (q in fillQuestions) {
            val aiResult = aiAnswerRepository.generateAnswer(q, questionNum)
            val contentWithAnswer = buildString {
                append(q.content)
                append("\n\n【答案】${aiResult.answer}")
                append("\n\n【解析】${aiResult.analysis}")
            }
            result.add(q.copy(content = contentWithAnswer))
            questionNum++
        }

        // 解答题答案
        for (q in answerQuestions) {
            val aiResult = aiAnswerRepository.generateAnswer(q, questionNum)
            val contentWithAnswer = buildString {
                append(q.content)
                append("\n\n【答案】\n${aiResult.answer}")
                append("\n\n【解析】${aiResult.analysis}")
            }
            result.add(q.copy(content = contentWithAnswer, answerSpace = 0))
            questionNum++
        }

        return result
    }

    /**
     * 生成带答案的题目列表（用于创建答案试卷）- 使用本地示例
     * 返回的是PaperQuestion列表，题目内容包含答案和解析
     */
    fun generateAnswerQuestions(questions: List<PaperQuestion>): List<PaperQuestion> {
        val choiceQuestions = questions.filter { it.type == PaperMarkdownGenerator.TYPE_CHOICE }
        val fillQuestions = questions.filter { it.type == PaperMarkdownGenerator.TYPE_FILL }
        val answerQuestions = questions.filter { it.type == PaperMarkdownGenerator.TYPE_ANSWER }

        val result = mutableListOf<PaperQuestion>()
        var questionNum = 1

        // 选择题答案
        choiceQuestions.forEach { q ->
            val answer = generateSampleChoiceAnswer(questionNum)
            val analysis = generateSampleChoiceAnalysis(questionNum, q)
            val contentWithAnswer = buildString {
                append(q.content)
                append("\n\n【答案】${answer}")
                append("\n\n【解析】${analysis}")
            }
            result.add(
                q.copy(
                    content = contentWithAnswer
                )
            )
            questionNum++
        }

        // 填空题答案
        fillQuestions.forEach { q ->
            val answer = generateSampleFillAnswer(questionNum)
            val analysis = generateSampleFillAnalysis(questionNum, q)
            val contentWithAnswer = buildString {
                append(q.content)
                append("\n\n【答案】${answer}")
                append("\n\n【解析】${analysis}")
            }
            result.add(
                q.copy(
                    content = contentWithAnswer
                )
            )
            questionNum++
        }

        // 解答题答案
        answerQuestions.forEach { q ->
            val answer = generateSampleAnswerAnswer(questionNum, q)
            val analysis = generateSampleAnswerAnalysis(questionNum, q)
            val contentWithAnswer = buildString {
                append(q.content)
                append("\n\n【答案】\n${answer}")
                append("\n\n【解析】${analysis}")
            }
            result.add(
                q.copy(
                    content = contentWithAnswer,
                    answerSpace = 0  // 答案不需要答题空间
                )
            )
            questionNum++
        }

        return result
    }

    /**
     * 生成答案的Markdown格式文本
     */
    fun generateAnswerMarkdown(answerSheet: AnswerSheet): String {
        val sb = StringBuilder()

        sb.appendLine("# ${answerSheet.paperName} - 答案")
        sb.appendLine()
        sb.appendLine("---")
        sb.appendLine()

        val choiceAnswers = answerSheet.answers.filter { it.type == "选择题" }
        val fillAnswers = answerSheet.answers.filter { it.type == "填空题" }
        val answerAnswers = answerSheet.answers.filter { it.type == "解答题" }

        // 一、选择题答案
        if (choiceAnswers.isNotEmpty()) {
            sb.appendLine("## 一、选择题答案")
            sb.appendLine()
            
            // 简洁答案表格
            sb.appendLine("| 题号 | 答案 |")
            sb.appendLine("|:----:|:----:|")
            choiceAnswers.forEach { a ->
                sb.appendLine("| ${a.questionNum} | ${a.answer} |")
            }
            sb.appendLine()
            
            // 详细解析
            sb.appendLine("### 详细解析")
            sb.appendLine()
            choiceAnswers.forEach { a ->
                sb.appendLine("**第${a.questionNum}题** 答案：${a.answer}")
                sb.appendLine()
                sb.appendLine("${a.analysis}")
                sb.appendLine()
            }
        }

        // 二、填空题答案
        if (fillAnswers.isNotEmpty()) {
            sb.appendLine("## 二、填空题答案")
            sb.appendLine()
            
            fillAnswers.forEach { a ->
                sb.appendLine("**第${a.questionNum}题** 答案：${a.answer}")
                sb.appendLine()
                sb.appendLine("解析：${a.analysis}")
                sb.appendLine()
            }
        }

        // 三、解答题答案
        if (answerAnswers.isNotEmpty()) {
            sb.appendLine("## 三、解答题答案")
            sb.appendLine()
            
            answerAnswers.forEach { a ->
                sb.appendLine("### 第${a.questionNum}题")
                sb.appendLine()
                sb.appendLine("**答案：**")
                sb.appendLine()
                sb.appendLine(a.answer)
                sb.appendLine()
                sb.appendLine("**解析：**")
                sb.appendLine()
                sb.appendLine(a.analysis)
                sb.appendLine()
                sb.appendLine("---")
                sb.appendLine()
            }
        }

        return sb.toString()
    }

    // 示例答案生成（之后会用AI替换）
    private fun generateSampleChoiceAnswer(num: Int): String {
        val answers = listOf("A", "B", "C", "D")
        return answers[(num - 1) % 4]
    }

    private fun generateSampleChoiceAnalysis(num: Int, q: PaperQuestion): String {
        return when {
            q.content.contains("无理数") -> "无理数是无限不循环小数。√2 是无理数，0、1/3、-5 都是有理数。"
            q.content.contains("方程") -> "将方程因式分解或使用求根公式求解，注意检验根的合理性。"
            q.content.contains("抛物线") || q.content.contains("二次函数") -> "二次函数 y=ax²+bx+c 的顶点坐标为 (-b/2a, (4ac-b²)/4a)，通过配方法可得顶点式。"
            q.content.contains("三角形") -> "利用三角形的性质和定理进行分析，注意全等或相似的判定条件。"
            else -> "根据题目条件，逐一分析各选项，排除错误选项，选择正确答案。"
        }
    }

    private fun generateSampleFillAnswer(num: Int): String {
        val answers = listOf("3√2", "(x+2)(x-2)", "13", "5", "±3", "2", "-1", "90°")
        return answers[(num - 1) % answers.size]
    }

    private fun generateSampleFillAnalysis(num: Int, q: PaperQuestion): String {
        return when {
            q.content.contains("√") || q.content.contains("根") -> "利用二次根式的性质进行化简，合并同类二次根式。"
            q.content.contains("因式分解") -> "运用公式法（平方差、完全平方）或十字相乘法进行因式分解。"
            q.content.contains("直角三角形") || q.content.contains("勾股") -> "利用勾股定理：直角三角形中，斜边的平方等于两直角边的平方和。"
            else -> "根据已知条件，运用相关公式或定理进行计算。"
        }
    }

    private fun generateSampleAnswerAnswer(num: Int, q: PaperQuestion): String {
        return when {
            q.content.contains("方程") -> """
解：将方程整理得标准形式
    
设方程为 ax² + bx + c = 0

方法一：因式分解法
将左边因式分解，令每个因式等于0，求得 x 的值。

方法二：求根公式
x = (-b ± √(b²-4ac)) / 2a

经计算得：x₁ = 2, x₂ = 3
            """.trimIndent()
            
            q.content.contains("二次函数") || q.content.contains("抛物线") -> """
解：
(1) 将二次函数化为顶点式
    y = a(x-h)² + k
    通过配方得顶点坐标为 (h, k)

(2) 求与x轴交点
    令 y = 0，解方程得 x 的值
    交点坐标为 (x₁, 0) 和 (x₂, 0)

(3) 根据开口方向和顶点位置画出图象
            """.trimIndent()
            
            q.content.contains("证明") || q.content.contains("求证") -> """
证明：
∵ 已知条件成立
∴ 由定理可得中间结论

在△ABC和△DEF中
    AB = DE（已知）
    ∠A = ∠D（已知）
    AC = DF（已知）
∴ △ABC ≌ △DEF（SAS）

∴ 结论成立
            """.trimIndent()
            
            else -> """
解：
根据题目条件，设未知数为 x

建立方程：
（根据题意列出等量关系）

解方程得：
x = ...

答：（根据题目要求作答）
            """.trimIndent()
        }
    }

    private fun generateSampleAnswerAnalysis(num: Int, q: PaperQuestion): String {
        return when {
            q.content.contains("方程") -> "解一元二次方程的常用方法有：直接开平方法、因式分解法、配方法、公式法。选择合适的方法可以简化计算。"
            q.content.contains("二次函数") -> "二次函数的图象是抛物线，掌握顶点式 y=a(x-h)²+k 可以快速确定顶点坐标和对称轴。"
            q.content.contains("证明") -> "几何证明题要注意：1.分析已知条件；2.明确证明目标；3.寻找中间结论；4.书写规范的证明过程。"
            else -> "解答题要注意书写规范，步骤完整，结论明确。"
        }
    }
}
