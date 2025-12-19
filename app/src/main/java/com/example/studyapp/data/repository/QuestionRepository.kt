package com.example.studyapp.data.repository

import com.example.studyapp.data.local.dao.QuestionDao
import com.example.studyapp.data.local.entity.QuestionEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class QuestionRepository @Inject constructor(
    private val questionDao: QuestionDao
) {
    fun getAllQuestions(): Flow<List<QuestionEntity>> = questionDao.getAllQuestions()

    fun getQuestionsByFolder(folderId: Long): Flow<List<QuestionEntity>> =
        questionDao.getQuestionsByFolder(folderId)

    fun searchQuestions(keyword: String): Flow<List<QuestionEntity>> =
        questionDao.searchQuestions(keyword)

    fun getQuestionsFiltered(
        subject: String? = null,
        grade: Int? = null,
        difficulty: Int? = null,
        type: String? = null
    ): Flow<List<QuestionEntity>> =
        questionDao.getQuestionsFiltered(subject, grade, difficulty, type)

    fun getWrongQuestions(): Flow<List<QuestionEntity>> =
        questionDao.getWrongQuestions()

    fun getFavoriteQuestions(): Flow<List<QuestionEntity>> =
        questionDao.getFavoriteQuestions()

    suspend fun getQuestionById(id: Long): QuestionEntity? =
        questionDao.getQuestionById(id)

    suspend fun getQuestionCount(): Int = questionDao.getQuestionCount()

    suspend fun getWrongQuestionCount(): Int = questionDao.getWrongQuestionCount()

    suspend fun insertQuestion(question: QuestionEntity): Long =
        questionDao.insertQuestion(question)

    suspend fun insertQuestions(questions: List<QuestionEntity>): List<Long> =
        questionDao.insertQuestions(questions)

    suspend fun updateQuestion(question: QuestionEntity) =
        questionDao.updateQuestion(question)

    suspend fun deleteQuestion(question: QuestionEntity) =
        questionDao.deleteQuestion(question)

    suspend fun deleteQuestions(ids: List<Long>) =
        questionDao.deleteQuestions(ids)

    suspend fun deleteAllQuestions() =
        questionDao.deleteAllQuestions()
    
    suspend fun updateAnswer(id: Long, answer: String?, analysis: String?) =
        questionDao.updateAnswer(id, answer, analysis)
    
    suspend fun getQuestionsWithoutAnswer(): List<QuestionEntity> =
        questionDao.getQuestionsWithoutAnswer()
    
    suspend fun getQuestionsByIds(ids: List<Long>): List<QuestionEntity> =
        questionDao.getQuestionsByIds(ids)
}
