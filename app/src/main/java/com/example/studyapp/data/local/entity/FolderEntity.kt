package com.example.studyapp.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "folders")
data class FolderEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    
    // 基本信息
    val name: String,                       // 收藏夹名称
    val type: String,                       // 类型：COLLECTION(收藏), IMPORT(导入), WRONG(错题), FAVORITE(收藏)
    val description: String? = null,        // 描述
    val icon: String? = null,               // 图标
    val color: String? = null,              // 颜色
    
    // 题目信息
    val questionIds: String,                // 题目ID列表（JSON数组）
    val questionCount: Int = 0,             // 题目数量
    
    // 分类信息
    val subject: String? = null,            // 学科
    val grade: Int? = null,                 // 年级
    val tags: String = "[]",                // 标签（JSON数组）
    
    // 父级信息
    val parentId: Long? = null,             // 父收藏夹ID（支持嵌套）
    val level: Int = 0,                     // 层级
    val path: String = "",                  // 路径
    
    // 排序信息
    val sortOrder: Int = 0,                 // 排序顺序
    val sortType: String = "TIME_DESC",     // 排序类型：TIME_DESC, TIME_ASC, NAME_ASC, NAME_DESC
    
    // 统计信息
    val viewCount: Int = 0,                 // 查看次数
    val lastViewedAt: Long? = null,         // 最后查看时间
    
    // 状态信息
    val isDefault: Boolean = false,         // 是否默认收藏夹
    val isSystem: Boolean = false,          // 是否系统收藏夹
    val isLocked: Boolean = false,          // 是否锁定
    val status: String = "ACTIVE",          // 状态：ACTIVE(活跃), ARCHIVED(归档)
    
    // 时间戳
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) {
    companion object {
        // 类型常量
        const val TYPE_COLLECTION = "COLLECTION"    // 收藏
        const val TYPE_IMPORT = "IMPORT"            // 导入
        const val TYPE_WRONG = "WRONG"              // 错题
        const val TYPE_FAVORITE = "FAVORITE"        // 收藏
        const val TYPE_RECENT = "RECENT"            // 最近
        
        // 排序类型常量
        const val SORT_TIME_DESC = "TIME_DESC"      // 时间降序
        const val SORT_TIME_ASC = "TIME_ASC"        // 时间升序
        const val SORT_NAME_ASC = "NAME_ASC"        // 名称升序
        const val SORT_NAME_DESC = "NAME_DESC"      // 名称降序
    }
}
