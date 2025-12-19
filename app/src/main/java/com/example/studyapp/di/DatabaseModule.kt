package com.example.studyapp.di

import android.content.Context
import androidx.room.Room
import com.example.studyapp.data.local.dao.FolderDao
import com.example.studyapp.data.local.dao.PaperDao
import com.example.studyapp.data.local.dao.QuestionDao
import com.example.studyapp.data.local.dao.StudyRecordDao
import com.example.studyapp.data.local.database.AppDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "study_app_database"
        )
            .fallbackToDestructiveMigration() // 开发阶段使用，生产环境需要提供迁移策略
            .build()
    }

    @Provides
    fun provideQuestionDao(database: AppDatabase): QuestionDao {
        return database.questionDao()
    }

    @Provides
    fun providePaperDao(database: AppDatabase): PaperDao {
        return database.paperDao()
    }

    @Provides
    fun provideFolderDao(database: AppDatabase): FolderDao {
        return database.folderDao()
    }

    @Provides
    fun provideStudyRecordDao(database: AppDatabase): StudyRecordDao {
        return database.studyRecordDao()
    }
}
