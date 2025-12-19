package com.example.studyapp.util

import com.example.studyapp.data.local.entity.QuestionEntity

/**
 * 题型自动识别工具
 * 根据题目内容自动判断题型
 */
object QuestionTypeDetector {

    /**
     * 检测题目类型
     * @param text 题目文本
     * @return 题型常量
     */
    fun detect(text: String): String {
        val lowerText = text.lowercase()

        // 选择题特征: A. B. C. D. 或 A、B、C、D
        if (hasChoicePattern(text)) {
            return QuestionEntity.TYPE_CHOICE
        }

        // 填空题特征: 下划线或括号
        if (hasFillPattern(text)) {
            return QuestionEntity.TYPE_FILL
        }

        // 判断题特征
        if (hasJudgePattern(lowerText)) {
            return QuestionEntity.TYPE_JUDGE
        }

        // 计算题特征
        if (hasCalcPattern(lowerText)) {
            return QuestionEntity.TYPE_CALC
        }

        // 翻译题特征
        if (hasTranslatePattern(lowerText)) {
            return QuestionEntity.TYPE_TRANSLATE
        }

        // 阅读理解特征
        if (hasReadingPattern(lowerText)) {
            return QuestionEntity.TYPE_READING
        }

        // 作文题特征
        if (hasEssayPattern(lowerText)) {
            return QuestionEntity.TYPE_ESSAY
        }

        // 默认简答题
        return QuestionEntity.TYPE_ANSWER
    }

    private fun hasChoicePattern(text: String): Boolean {
        // A. B. C. D. 或 A、B、C、D 或 A B C D
        return text.contains(Regex("[A-D]\\s*[.、．]")) ||
                text.contains(Regex("\\([A-D]\\)")) ||
                text.contains(Regex("（[A-D]）"))
    }

    private fun hasFillPattern(text: String): Boolean {
        // 下划线或括号
        return text.contains(Regex("_{3,}")) ||
                text.contains(Regex("（\\s*）")) ||
                text.contains(Regex("\\(\\s*\\)")) ||
                text.contains("填空")
    }

    private fun hasJudgePattern(text: String): Boolean {
        return text.contains("判断") ||
                text.contains("对错") ||
                (text.contains("正确") && text.contains("错误")) ||
                text.contains("√") ||
                text.contains("×")
    }

    private fun hasCalcPattern(text: String): Boolean {
        return text.contains("计算") ||
                text.contains("求值") ||
                text.contains("解方程") ||
                text.contains(Regex("=\\s*\\?")) ||
                text.contains(Regex("[+\\-×÷].*="))
    }

    private fun hasTranslatePattern(text: String): Boolean {
        return text.contains("翻译") ||
                text.contains("translate") ||
                text.contains("英译中") ||
                text.contains("中译英") ||
                text.contains("译成")
    }

    private fun hasReadingPattern(text: String): Boolean {
        return text.contains("阅读") ||
                text.contains("短文") ||
                text.contains("文章") ||
                text.contains("reading")
    }

    private fun hasEssayPattern(text: String): Boolean {
        return text.contains("作文") ||
                text.contains("写作") ||
                text.contains("essay") ||
                text.contains("字以上")
    }

    /**
     * 获取题型的中文名称
     */
    fun getTypeName(type: String): String {
        return when (type) {
            QuestionEntity.TYPE_CHOICE -> "选择题"
            QuestionEntity.TYPE_FILL -> "填空题"
            QuestionEntity.TYPE_ANSWER -> "简答题"
            QuestionEntity.TYPE_CALC -> "计算题"
            QuestionEntity.TYPE_JUDGE -> "判断题"
            QuestionEntity.TYPE_ESSAY -> "作文题"
            QuestionEntity.TYPE_READING -> "阅读理解"
            QuestionEntity.TYPE_TRANSLATE -> "翻译题"
            else -> "其他"
        }
    }
}
