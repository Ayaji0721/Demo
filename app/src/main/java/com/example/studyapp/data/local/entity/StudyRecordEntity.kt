package com.example.studyapp.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * 学习记录实体
 * 记录用户的学习历史和答题情况
 */
@Entity(tableName = "study_records")
data class StudyRecordEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    
    // 关联信息
    val questionId: Long,                   // 题目ID
    val paperId: Long? = null,              // 试卷ID
    
    // 答题信息
    val userAnswer: String?,                // 用户答案
    val isCorrect: Boolean,                 // 是否正确
    val score: Float? = null,               // 得分
    val maxScore: Float? = null,            // 满分
    
    // 时间信息
    val startTime: Long,                    // 开始时间
    val endTime: Long,                      // 结束时间
    val duration: Long,                     // 用时（秒）
    
    // 状态信息
    val attemptCount: Int = 1,              // 尝试次数
    val isMarked: Boolean = false,          // 是否标记
    val note: String? = null,               // 笔记
    
    // 时间戳
    val createdAt: Long = System.currentTimeMillis()
)
