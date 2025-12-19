package com.example.studyapp.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "questions")
data class QuestionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    
    // 基本信息
    val content: String,                    // 题目内容
    val type: String,                       // 题型：CHOICE(选择), FILL(填空), ANSWER(简答), CALC(计算), JUDGE(判断)
    val subject: String,                    // 学科：CHINESE(语文), MATH(数学), ENGLISH(英语), PHYSICS(物理), etc.
    val grade: Int,                         // 年级：1-12
    val difficulty: Int,                    // 难度：1(简单), 2(中等), 3(困难), 4(挑战)
    
    // 答案和解析
    val answer: String?,                    // 答案
    val analysis: String?,                  // 解析
    val options: String?,                   // 选项（JSON数组，用于选择题）
    
    // 分类和标签
    val knowledgePoints: String,            // 知识点（JSON数组）
    val tags: String = "[]",                // 标签（JSON数组）
    val chapter: String? = null,            // 章节
    
    // 媒体资源
    val images: String,                     // 图片URL列表（JSON数组）
    val audioUrl: String? = null,           // 音频URL（用于听力题）
    val videoUrl: String? = null,           // 视频URL
    
    // 来源和状态
    val source: String?,                    // 来源：OCR, MANUAL(手动), IMPORT(导入)
    val sourceDetail: String? = null,       // 来源详情（如试卷名称）
    val isFromOcr: Boolean = false,         // 是否来自OCR
    val ocrConfidence: Float? = null,       // OCR识别置信度
    
    // 统计信息
    val viewCount: Int = 0,                 // 查看次数
    val wrongCount: Int = 0,                // 错误次数
    val correctCount: Int = 0,              // 正确次数
    val lastViewedAt: Long? = null,         // 最后查看时间
    
    // 关联信息
    val folderId: Long? = null,             // 所属收藏夹ID
    val paperIds: String = "[]",            // 所属试卷ID列表（JSON数组）
    
    // 状态标记
    val isFavorite: Boolean = false,        // 是否收藏
    val isWrong: Boolean = false,           // 是否错题
    val isMarked: Boolean = false,          // 是否标记
    val status: String = "ACTIVE",          // 状态：ACTIVE(活跃), ARCHIVED(归档), DELETED(已删除)
    
    // 时间戳
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) {
    companion object {
        // 题型常量
        const val TYPE_CHOICE = "CHOICE"        // 选择题
        const val TYPE_FILL = "FILL"            // 填空题
        const val TYPE_ANSWER = "ANSWER"        // 简答题
        const val TYPE_CALC = "CALC"            // 计算题
        const val TYPE_JUDGE = "JUDGE"          // 判断题
        const val TYPE_ESSAY = "ESSAY"          // 作文题
        const val TYPE_READING = "READING"      // 阅读理解
        const val TYPE_TRANSLATE = "TRANSLATE"  // 翻译题
        
        // 学科常量
        const val SUBJECT_CHINESE = "CHINESE"   // 语文
        const val SUBJECT_MATH = "MATH"         // 数学
        const val SUBJECT_ENGLISH = "ENGLISH"   // 英语
        const val SUBJECT_PHYSICS = "PHYSICS"   // 物理
        const val SUBJECT_CHEMISTRY = "CHEMISTRY" // 化学
        const val SUBJECT_BIOLOGY = "BIOLOGY"   // 生物
        const val SUBJECT_POLITICS = "POLITICS" // 政治
        const val SUBJECT_HISTORY = "HISTORY"   // 历史
        const val SUBJECT_GEOGRAPHY = "GEOGRAPHY" // 地理
        
        // 难度常量
        const val DIFFICULTY_EASY = 1           // 简单
        const val DIFFICULTY_MEDIUM = 2         // 中等
        const val DIFFICULTY_HARD = 3           // 困难
        const val DIFFICULTY_CHALLENGE = 4      // 挑战
    }
}
