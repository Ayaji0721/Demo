package com.example.studyapp.data.repository

import com.example.studyapp.data.local.dao.PaperDao
import com.example.studyapp.data.local.entity.PaperEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PaperRepository @Inject constructor(
    private val paperDao: PaperDao
) {
    fun getAllPapers(): Flow<List<PaperEntity>> = paperDao.getAllPapers()
    
    // 获取书包中的试卷
    fun getBagPapers(): Flow<List<PaperEntity>> = paperDao.getBagPapers()
    
    // 获取试卷库中的试卷
    fun getLibraryPapers(): Flow<List<PaperEntity>> = paperDao.getLibraryPapers()

    fun getPapersByType(type: String): Flow<List<PaperEntity>> =
        paperDao.getPapersByType(type)

    fun getPapersFiltered(
        subject: String? = null,
        grade: Int? = null,
        type: String? = null
    ): Flow<List<PaperEntity>> =
        paperDao.getPapersFiltered(subject, grade, type)
    
    // 试卷库筛选
    fun getLibraryPapersFiltered(
        subject: String? = null,
        grade: Int? = null,
        type: String? = null
    ): Flow<List<PaperEntity>> =
        paperDao.getLibraryPapersFiltered(subject, grade, type)

    fun searchPapers(keyword: String): Flow<List<PaperEntity>> =
        paperDao.searchPapers(keyword)
    
    // 试卷库搜索
    fun searchLibraryPapers(keyword: String): Flow<List<PaperEntity>> =
        paperDao.searchLibraryPapers(keyword)
    
    // 根据原始试卷ID查找答案试卷
    suspend fun getAnswerPaperByOriginalId(paperId: Long): PaperEntity? =
        paperDao.getAnswerPaperByOriginalId(paperId)

    suspend fun getPaperById(id: Long): PaperEntity? =
        paperDao.getPaperById(id)

    suspend fun getPaperCount(): Int = paperDao.getPaperCount()

    suspend fun insertPaper(paper: PaperEntity): Long =
        paperDao.insertPaper(paper)

    suspend fun insertPapers(papers: List<PaperEntity>): List<Long> =
        paperDao.insertPapers(papers)

    suspend fun updatePaper(paper: PaperEntity) =
        paperDao.updatePaper(paper)

    suspend fun deletePaper(paper: PaperEntity) =
        paperDao.deletePaper(paper)

    suspend fun deleteAllPapers() =
        paperDao.deleteAllPapers()
}
