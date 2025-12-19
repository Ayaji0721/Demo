package com.example.studyapp.data.local.dao

import androidx.room.*
import com.example.studyapp.data.local.entity.PaperEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PaperDao {
    @Query("SELECT * FROM papers ORDER BY updatedAt DESC")
    fun getAllPapers(): Flow<List<PaperEntity>>

    @Query("SELECT * FROM papers WHERE id = :id")
    suspend fun getPaperById(id: Long): PaperEntity?

    @Query("SELECT * FROM papers WHERE type = :type ORDER BY updatedAt DESC")
    fun getPapersByType(type: String): Flow<List<PaperEntity>>
    
    // 获取书包中的试卷
    @Query("SELECT * FROM papers WHERE isInBag = 1 ORDER BY updatedAt DESC")
    fun getBagPapers(): Flow<List<PaperEntity>>
    
    // 获取试卷库中的试卷
    @Query("SELECT * FROM papers WHERE isInBag = 0 ORDER BY updatedAt DESC")
    fun getLibraryPapers(): Flow<List<PaperEntity>>
    
    // 试卷库筛选
    @Query("""
        SELECT * FROM papers 
        WHERE isInBag = 0
        AND (:subject IS NULL OR subject = :subject)
        AND (:grade IS NULL OR grade = :grade)
        AND (:type IS NULL OR type = :type)
        ORDER BY updatedAt DESC
    """)
    fun getLibraryPapersFiltered(
        subject: String?,
        grade: Int?,
        type: String?
    ): Flow<List<PaperEntity>>
    
    // 试卷库搜索
    @Query("SELECT * FROM papers WHERE isInBag = 0 AND name LIKE '%' || :keyword || '%' ORDER BY updatedAt DESC")
    fun searchLibraryPapers(keyword: String): Flow<List<PaperEntity>>
    
    // 根据原始试卷ID查找答案试卷
    @Query("SELECT * FROM papers WHERE originalPaperId = :paperId AND type = 'ANSWER' LIMIT 1")
    suspend fun getAnswerPaperByOriginalId(paperId: Long): PaperEntity?

    @Query("SELECT * FROM papers WHERE subject = :subject ORDER BY updatedAt DESC")
    fun getPapersBySubject(subject: String): Flow<List<PaperEntity>>

    @Query("SELECT * FROM papers WHERE grade = :grade ORDER BY updatedAt DESC")
    fun getPapersByGrade(grade: Int): Flow<List<PaperEntity>>

    // 组合筛选
    @Query("""
        SELECT * FROM papers 
        WHERE (:subject IS NULL OR subject = :subject)
        AND (:grade IS NULL OR grade = :grade)
        AND (:type IS NULL OR type = :type)
        ORDER BY updatedAt DESC
    """)
    fun getPapersFiltered(
        subject: String?,
        grade: Int?,
        type: String?
    ): Flow<List<PaperEntity>>

    // 搜索
    @Query("SELECT * FROM papers WHERE name LIKE '%' || :keyword || '%' ORDER BY updatedAt DESC")
    fun searchPapers(keyword: String): Flow<List<PaperEntity>>

    // 统计
    @Query("SELECT COUNT(*) FROM papers")
    suspend fun getPaperCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPaper(paper: PaperEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPapers(papers: List<PaperEntity>): List<Long>

    @Update
    suspend fun updatePaper(paper: PaperEntity)

    @Delete
    suspend fun deletePaper(paper: PaperEntity)

    @Query("DELETE FROM papers")
    suspend fun deleteAllPapers()
}
