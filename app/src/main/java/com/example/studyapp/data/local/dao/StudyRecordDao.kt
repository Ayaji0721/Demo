package com.example.studyapp.data.local.dao

import androidx.room.*
import com.example.studyapp.data.local.entity.StudyRecordEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface StudyRecordDao {
    @Query("SELECT * FROM study_records ORDER BY createdAt DESC")
    fun getAllRecords(): Flow<List<StudyRecordEntity>>

    @Query("SELECT * FROM study_records WHERE questionId = :questionId ORDER BY createdAt DESC")
    fun getRecordsByQuestion(questionId: Long): Flow<List<StudyRecordEntity>>

    @Query("SELECT * FROM study_records WHERE paperId = :paperId ORDER BY createdAt DESC")
    fun getRecordsByPaper(paperId: Long): Flow<List<StudyRecordEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecord(record: StudyRecordEntity): Long

    @Delete
    suspend fun deleteRecord(record: StudyRecordEntity)

    @Query("DELETE FROM study_records WHERE questionId = :questionId")
    suspend fun deleteRecordsByQuestion(questionId: Long)
}
