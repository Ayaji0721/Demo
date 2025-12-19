package com.example.studyapp.data.local.dao

import androidx.room.*
import com.example.studyapp.data.local.entity.QuestionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface QuestionDao {
    @Query("SELECT * FROM questions ORDER BY createdAt DESC")
    fun getAllQuestions(): Flow<List<QuestionEntity>>

    @Query("SELECT * FROM questions WHERE id = :id")
    suspend fun getQuestionById(id: Long): QuestionEntity?

    @Query("SELECT * FROM questions WHERE folderId = :folderId")
    fun getQuestionsByFolder(folderId: Long): Flow<List<QuestionEntity>>

    @Query("SELECT * FROM questions WHERE content LIKE '%' || :keyword || '%'")
    fun searchQuestions(keyword: String): Flow<List<QuestionEntity>>

    // 筛选查询
    @Query("SELECT * FROM questions WHERE subject = :subject ORDER BY createdAt DESC")
    fun getQuestionsBySubject(subject: String): Flow<List<QuestionEntity>>

    @Query("SELECT * FROM questions WHERE grade = :grade ORDER BY createdAt DESC")
    fun getQuestionsByGrade(grade: Int): Flow<List<QuestionEntity>>

    @Query("SELECT * FROM questions WHERE difficulty = :difficulty ORDER BY createdAt DESC")
    fun getQuestionsByDifficulty(difficulty: Int): Flow<List<QuestionEntity>>

    @Query("SELECT * FROM questions WHERE type = :type ORDER BY createdAt DESC")
    fun getQuestionsByType(type: String): Flow<List<QuestionEntity>>

    // 组合筛选
    @Query("""
        SELECT * FROM questions 
        WHERE (:subject IS NULL OR subject = :subject)
        AND (:grade IS NULL OR grade = :grade)
        AND (:difficulty IS NULL OR difficulty = :difficulty)
        AND (:type IS NULL OR type = :type)
        ORDER BY createdAt DESC
    """)
    fun getQuestionsFiltered(
        subject: String?,
        grade: Int?,
        difficulty: Int?,
        type: String?
    ): Flow<List<QuestionEntity>>

    // 错题本
    @Query("SELECT * FROM questions WHERE isWrong = 1 ORDER BY updatedAt DESC")
    fun getWrongQuestions(): Flow<List<QuestionEntity>>

    // 收藏
    @Query("SELECT * FROM questions WHERE isFavorite = 1 ORDER BY updatedAt DESC")
    fun getFavoriteQuestions(): Flow<List<QuestionEntity>>

    // 统计
    @Query("SELECT COUNT(*) FROM questions")
    suspend fun getQuestionCount(): Int

    @Query("SELECT COUNT(*) FROM questions WHERE isWrong = 1")
    suspend fun getWrongQuestionCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuestion(question: QuestionEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuestions(questions: List<QuestionEntity>): List<Long>

    @Update
    suspend fun updateQuestion(question: QuestionEntity)

    @Delete
    suspend fun deleteQuestion(question: QuestionEntity)

    @Query("DELETE FROM questions WHERE id IN (:ids)")
    suspend fun deleteQuestions(ids: List<Long>)

    @Query("DELETE FROM questions")
    suspend fun deleteAllQuestions()
    
    // 更新题目答案和解析
    @Query("UPDATE questions SET answer = :answer, analysis = :analysis, updatedAt = :updatedAt WHERE id = :id")
    suspend fun updateAnswer(id: Long, answer: String?, analysis: String?, updatedAt: Long = System.currentTimeMillis())
    
    // 获取没有答案的题目
    @Query("SELECT * FROM questions WHERE answer IS NULL OR answer = ''")
    suspend fun getQuestionsWithoutAnswer(): List<QuestionEntity>
    
    // 根据ID列表获取题目
    @Query("SELECT * FROM questions WHERE id IN (:ids)")
    suspend fun getQuestionsByIds(ids: List<Long>): List<QuestionEntity>
}
