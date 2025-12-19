package com.example.studyapp.util

/**
 * 答案分离工具
 * 从题目文本中分离出答案和解析
 */
object AnswerSeparator {

    private val answerPatterns = listOf(
        Regex("【答案】\\s*(.+?)(?=【|$)", RegexOption.DOT_MATCHES_ALL),
        Regex("答案[：:]\\s*(.+?)(?=解析|分析|【|$)", RegexOption.DOT_MATCHES_ALL),
        Regex("Answer[：:]\\s*(.+?)(?=Analysis|【|$)", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL)),
        Regex("参考答案[：:]\\s*(.+?)(?=解析|【|$)", RegexOption.DOT_MATCHES_ALL),
        Regex("正确答案[：:]\\s*(.+?)(?=解析|【|$)", RegexOption.DOT_MATCHES_ALL)
    )

    private val analysisPatterns = listOf(
        Regex("【解析】\\s*(.+?)$", RegexOption.DOT_MATCHES_ALL),
        Regex("【分析】\\s*(.+?)$", RegexOption.DOT_MATCHES_ALL),
        Regex("解析[：:]\\s*(.+?)$", RegexOption.DOT_MATCHES_ALL),
        Regex("分析[：:]\\s*(.+?)$", RegexOption.DOT_MATCHES_ALL),
        Regex("Analysis[：:]\\s*(.+?)$", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL))
    )

    /**
     * 分离后的题目结构
     */
    data class SeparatedQuestion(
        val content: String,      // 题目内容
        val answer: String?,      // 答案
        val analysis: String?,    // 解析
        val options: List<String>? // 选项（选择题）
    )

    /**
     * 分离题目、答案和解析
     * @param text 原始文本
     * @return 分离后的结构
     */
    fun separate(text: String): SeparatedQuestion {
        var content = text.trim()
        var answer: String? = null
        var analysis: String? = null

        // 提取答案
        for (pattern in answerPatterns) {
            val match = pattern.find(content)
            if (match != null) {
                answer = match.groupValues[1].trim()
                content = content.substring(0, match.range.first).trim()
                break
            }
        }

        // 提取解析
        val textForAnalysis = if (answer != null) text else content
        for (pattern in analysisPatterns) {
            val match = pattern.find(textForAnalysis)
            if (match != null) {
                analysis = match.groupValues[1].trim()
                if (answer == null) {
                    content = textForAnalysis.substring(0, match.range.first).trim()
                }
                break
            }
        }

        // 提取选项（选择题）
        val options = extractOptions(content)

        return SeparatedQuestion(content, answer, analysis, options)
    }

    /**
     * 提取选择题选项
     */
    private fun extractOptions(text: String): List<String>? {
        val optionPattern = Regex("([A-D])\\s*[.、．]\\s*(.+?)(?=[A-D]\\s*[.、．]|$)")
        val matches = optionPattern.findAll(text)
        val options = matches.map { "${it.groupValues[1]}. ${it.groupValues[2].trim()}" }.toList()
        return if (options.size >= 2) options else null
    }

    /**
     * 清理题目内容
     * 移除题号、多余空白等
     */
    fun cleanContent(text: String): String {
        var cleaned = text.trim()

        // 移除开头的题号
        cleaned = cleaned.replace(Regex("^\\d+\\s*[.、．]\\s*"), "")
        cleaned = cleaned.replace(Regex("^[一二三四五六七八九十]+\\s*[.、．]\\s*"), "")
        cleaned = cleaned.replace(Regex("^第\\s*\\d+\\s*题\\s*[.、．：:]?\\s*"), "")

        // 移除多余空白
        cleaned = cleaned.replace(Regex("\\s+"), " ")

        return cleaned.trim()
    }
}
