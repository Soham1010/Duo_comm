package com.duocomm.app.data.repository

import com.duocomm.app.data.local.PracticeSessionDao
import com.duocomm.app.data.local.PracticeSessionEntity
import com.duocomm.app.data.local.UserProgressDao
import com.duocomm.app.data.local.UserProgressEntity
import com.duocomm.app.domain.model.DailyGoal
import com.duocomm.app.domain.model.PracticeSession
import com.duocomm.app.domain.model.PracticeType
import com.duocomm.app.domain.model.UserProgress
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.Calendar
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PracticeRepository @Inject constructor(
    private val sessionDao: PracticeSessionDao,
    private val progressDao: UserProgressDao
) {
    private val practicePrompts = mapOf(
        PracticeType.SPEECH to listOf(
            "Introduce yourself in 30 seconds",
            "Explain your favorite hobby to a stranger",
            "Give a 1-minute summary of your day",
            "Describe your dream job",
            "Teach someone how to make your favorite dish"
        ),
        PracticeType.CONVERSATION to listOf(
            "Start a conversation about the weather",
            "Ask someone about their weekend plans",
            "Compliment a stranger's style",
            "Explain a movie plot simply",
            "Discuss a recent news story"
        ),
        PracticeType.INTERVIEW to listOf(
            "Tell me about yourself",
            "What is your greatest strength?",
            "Describe a challenge you overcame",
            "Where do you see yourself in 5 years?",
            "Why should we hire you?"
        )
    )

    fun getUserProgress(): Flow<UserProgress> = progressDao.getUserProgress().map { entity ->
        entity?.toDomain() ?: UserProgress()
    }

    fun getTodaySessions(): Flow<List<PracticeSession>> {
        val startOfDay = getStartOfDay()
        return sessionDao.getTodaySessions(startOfDay).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    suspend fun getDailyGoal(): DailyGoal {
        val startOfDay = getStartOfDay()
        val completed = sessionDao.getTodayCompletedCount(startOfDay)
        return DailyGoal(targetSessions = 3, completedSessions = completed)
    }

    suspend fun completeSession(type: PracticeType, xpEarned: Int): Long {
        val prompt = practicePrompts[type]?.random() ?: "Practice communication"
        val entity = PracticeSessionEntity(
            type = type.name,
            prompt = prompt,
            completed = true,
            xpEarned = xpEarned,
            timestamp = System.currentTimeMillis()
        )
        val sessionId = sessionDao.insertSession(entity)
        
        updateProgressAfterSession(xpEarned)
        return sessionId
    }

    private suspend fun updateProgressAfterSession(xpEarned: Int) {
        val progress = progressDao.getUserProgressSync() ?: UserProgressEntity()
        val today = getStartOfDay()
        val yesterday = today - 86400000L
        
        val newStreak = when {
            progress.lastPracticeDate >= today -> progress.currentStreak
            progress.lastPracticeDate >= yesterday -> progress.currentStreak + 1
            else -> 1
        }
        
        val newBest = maxOf(newStreak, progress.bestStreak)
        val newTotalXp = progress.totalXp + xpEarned
        val newLevel = (newTotalXp / 100) + 1
        val newTotalSessions = progress.totalSessions + 1
        
        progressDao.updateStreak(newStreak, newBest, System.currentTimeMillis())
        progressDao.updateXpAndLevel(newTotalXp, newLevel, newTotalSessions)
    }

    fun getRandomPrompt(type: PracticeType): String {
        return practicePrompts[type]?.random() ?: "Practice your communication skills"
    }

    suspend fun initializeUserProgress() {
        if (progressDao.getUserProgressSync() == null) {
            progressDao.insertProgress(UserProgressEntity())
        }
    }

    private fun getStartOfDay(): Long {
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        return calendar.timeInMillis
    }

    private fun PracticeSessionEntity.toDomain() = PracticeSession(
        id = id,
        type = PracticeType.valueOf(type),
        prompt = prompt,
        completed = completed,
        xpEarned = xpEarned,
        timestamp = timestamp
    )

    private fun UserProgressEntity.toDomain() = UserProgress(
        id = id,
        currentStreak = currentStreak,
        bestStreak = bestStreak,
        totalXp = totalXp,
        level = level,
        totalSessions = totalSessions,
        lastPracticeDate = lastPracticeDate
    )
}