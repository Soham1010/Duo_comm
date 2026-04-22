package com.duocomm.app.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [PracticeSessionEntity::class, UserProgressEntity::class],
    version = 1,
    exportSchema = false
)
abstract class DuoCommDatabase : RoomDatabase() {
    abstract fun practiceSessionDao(): PracticeSessionDao
    abstract fun userProgressDao(): UserProgressDao
}