package com.duocomm.app.di

import android.content.Context
import androidx.room.Room
import com.duocomm.app.data.local.DuoCommDatabase
import com.duocomm.app.data.local.PracticeSessionDao
import com.duocomm.app.data.local.UserProgressDao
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
    fun provideDatabase(@ApplicationContext context: Context): DuoCommDatabase {
        return Room.databaseBuilder(
            context,
            DuoCommDatabase::class.java,
            "duocomm_database"
        ).build()
    }

    @Provides
    fun providePracticeSessionDao(database: DuoCommDatabase): PracticeSessionDao {
        return database.practiceSessionDao()
    }

    @Provides
    fun provideUserProgressDao(database: DuoCommDatabase): UserProgressDao {
        return database.userProgressDao()
    }
}