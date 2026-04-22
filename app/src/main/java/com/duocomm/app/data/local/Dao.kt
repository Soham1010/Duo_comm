package com.duocomm.app.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface PracticeSessionDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: PracticeSessionEntity): Long

    @Query("SELECT * FROM practice_sessions ORDER BY timestamp DESC")
    fun getAllSessions(): Flow<List<PracticeSessionEntity>>

    @Query("SELECT * FROM practice_sessions WHERE timestamp >= :startOfDay ORDER BY timestamp DESC")
    fun getTodaySessions(startOfDay: Long): Flow<List<PracticeSessionEntity>>

    @Query("SELECT COUNT(*) FROM practice_sessions WHERE timestamp >= :startOfDay AND completed = 1")
    suspend fun getTodayCompletedCount(startOfDay: Long): Int
}

@Dao
interface UserProgressDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProgress(progress: UserProgressEntity)

    @Update
    suspend fun updateProgress(progress: UserProgressEntity)

    @Query("SELECT * FROM user_progress WHERE id = 1")
    fun getUserProgress(): Flow<UserProgressEntity?>

    @Query("SELECT * FROM user_progress WHERE id = 1")
    suspend fun getUserProgressSync(): UserProgressEntity?

    @Query("UPDATE user_progress SET currentStreak = :streak, bestStreak = :best, lastPracticeDate = :date WHERE id = 1")
    suspend fun updateStreak(streak: Int, best: Int, date: Long)

    @Query("UPDATE user_progress SET totalXp = :xp, level = :level, totalSessions = :sessions WHERE id = 1")
    suspend fun updateXpAndLevel(xp: Int, level: Int, sessions: Int)
}