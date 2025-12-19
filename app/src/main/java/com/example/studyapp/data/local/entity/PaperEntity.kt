package com.example.studyapp.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "papers")
data class PaperEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    
    // 基本信息
    val name: String,                       // 试卷名称
    val type: String,                       // 类型：EXAM(试卷), WRONG_BOOK(错题本), PRACTICE(练习)
    val description: String? = null,        // 描述
    
    // 题目信息
    val questionIds: String,                // 题目ID列表（JSON数组）
    val questionCount: Int = 0,             // 题目数量
    val sections: String = "[]",            // 大题分组（JSON数组）
    
    // 分数信息
    val totalScore: Int? = null,            // 总分
    val scoreDistribution: String? = null,  // 分数分布（JSON对象）
    val passingScore: Int? = null,          // 及格分
    
    // 分类信息
    val subject: String? = null,            // 学科
    val grade: Int? = null,                 // 年级
    val difficulty: Int? = null,            // 平均难度
    val tags: String = "[]",                // 标签（JSON数组）
    
    // 时间信息
    val duration: Int? = null,              // 考试时长（分钟）
    val examDate: Long? = null,             // 考试日期
    
    // 来源信息
    val source: String? = null,             // 来源：MANUAL(手动), IMPORT(导入), TEMPLATE(模板)
    val sourceDetail: String? = null,       // 来源详情
    
    // 统计信息
    val useCount: Int = 0,                  // 使用次数
    val lastUsedAt: Long? = null,           // 最后使用时间
    val averageScore: Float? = null,        // 平均分
    val completionRate: Float? = null,      // 完成率
    
    // 状态信息
    val status: String = "DRAFT",           // 状态：DRAFT(草稿), PUBLISHED(已发布), ARCHIVED(归档)
    val isPublic: Boolean = false,          // 是否公开
    val isFavorite: Boolean = false,        // 是否收藏
    val isTemplate: Boolean = false,        // 是否模板
    val isInBag: Boolean = true,            // 是否在书包中（true=书包，false=试卷库）
    val originalPaperId: Long? = null,      // 原始试卷ID（从试卷库复制时记录）
    
    // 配置信息
    val config: String? = null,             // 配置信息（JSON对象）
    val coverImage: String? = null,         // 封面图片
    
    // 答案信息
    val answerSheet: String? = null,        // 答案和解析（JSON对象）
    val answerGeneratedAt: Long? = null,    // 答案生成时间
    
    // 时间戳
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) {
    companion object {
        // 类型常量
        const val TYPE_EXAM = "EXAM"            // 试卷
        const val TYPE_WRONG_BOOK = "WRONG_BOOK" // 错题本
        const val TYPE_PRACTICE = "PRACTICE"    // 练习
        const val TYPE_HOMEWORK = "HOMEWORK"    // 作业
        const val TYPE_TEST = "TEST"            // 测验
        const val TYPE_ANSWER = "ANSWER"        // 答案
        
        // 状态常量
        const val STATUS_DRAFT = "DRAFT"        // 草稿
        const val STATUS_PUBLISHED = "PUBLISHED" // 已发布
        const val STATUS_ARCHIVED = "ARCHIVED"  // 归档
        const val STATUS_DELETED = "DELETED"    // 已删除
        
        // 来源常量
        const val SOURCE_MANUAL = "MANUAL"      // 手动创建
        const val SOURCE_IMPORT = "IMPORT"      // 导入
        const val SOURCE_LIBRARY = "LIBRARY"    // 从试卷库复制
    }
}
