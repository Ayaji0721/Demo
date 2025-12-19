package com.example.studyapp.data.local.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.studyapp.data.local.dao.FolderDao
import com.example.studyapp.data.local.dao.PaperDao
import com.example.studyapp.data.local.dao.QuestionDao
import com.example.studyapp.data.local.dao.StudyRecordDao
import com.example.studyapp.data.local.entity.FolderEntity
import com.example.studyapp.data.local.entity.PaperEntity
import com.example.studyapp.data.local.entity.QuestionEntity
import com.example.studyapp.data.local.entity.StudyRecordEntity

@Database(
    entities = [
        QuestionEntity::class,
        PaperEntity::class,
        FolderEntity::class,
        StudyRecordEntity::class
    ],
    version = 5,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun questionDao(): QuestionDao
    abstract fun paperDao(): PaperDao
    abstract fun folderDao(): FolderDao
    abstract fun studyRecordDao(): StudyRecordDao
}
