package com.duocomm.app.domain.model

enum class PracticeType {
    SPEECH,
    CONVERSATION,
    INTERVIEW
}

data class PracticeSession(
    val id: Long = 0,
    val type: PracticeType,
    val prompt: String,
    val completed: Boolean = false,
    val xpEarned: Int = 0,
    val timestamp: Long = System.currentTimeMillis()
)

data class UserProgress(
    val id: Long = 1,
    val currentStreak: Int = 0,
    val bestStreak: Int = 0,
    val totalXp: Int = 0,
    val level: Int = 1,
    val totalSessions: Int = 0,
    val lastPracticeDate: Long = 0
)

data class DailyGoal(
    val targetSessions: Int = 3,
    val completedSessions: Int = 0
)