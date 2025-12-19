package com.example.studyapp.data.repository

import com.example.studyapp.data.local.dao.FolderDao
import com.example.studyapp.data.local.entity.FolderEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FolderRepository @Inject constructor(
    private val folderDao: FolderDao
) {
    fun getAllFolders(): Flow<List<FolderEntity>> = folderDao.getAllFolders()

    suspend fun getFolderById(id: Long): FolderEntity? =
        folderDao.getFolderById(id)

    suspend fun insertFolder(folder: FolderEntity): Long =
        folderDao.insertFolder(folder)

    suspend fun updateFolder(folder: FolderEntity) =
        folderDao.updateFolder(folder)

    suspend fun deleteFolder(folder: FolderEntity) =
        folderDao.deleteFolder(folder)
}
