package com.example.duidtrack.domain.usecase

import kotlin.math.pow

object ProgressionEngine {
    private const val BASE_XP = 10L
    private const val STREAK_MULTIPLIER = 0.1
    private const val NOTE_BONUS_XP = 5L
    private const val CATEGORY_BONUS_XP = 3L
    private const val QUEST_COMPLETION_XP = 25L

    fun calculateXpGain(
        currentStreak: Int,
        hasNote: Boolean,
        hasCategory: Boolean,
        completedQuests: Int = 0
    ): Long {
        var xp = BASE_XP

        val streakBonus = (BASE_XP * currentStreak * STREAK_MULTIPLIER).toLong()
        xp += streakBonus

        if (hasNote) xp += NOTE_BONUS_XP
        if (hasCategory) xp += CATEGORY_BONUS_XP

        xp += completedQuests * QUEST_COMPLETION_XP

        return xp
    }

    fun xpRequiredForLevel(level: Int): Long {
        return (BASE_XP * level.toDouble().pow(1.5)).toLong()
    }

    fun calculateLevel(totalXp: Long): Int {
        var level = 1
        var accumulatedXp = 0L
        while (true) {
            val needed = xpRequiredForLevel(level)
            if (accumulatedXp + needed > totalXp) break
            accumulatedXp += needed
            level++
        }
        return level
    }

    fun xpProgressInCurrentLevel(totalXp: Long, level: Int): Pair<Long, Long> {
        var accumulatedXp = 0L
        for (i in 1 until level) {
            accumulatedXp += xpRequiredForLevel(i)
        }
        val currentLevelXp = totalXp - accumulatedXp
        val requiredXp = xpRequiredForLevel(level)
        return currentLevelXp to requiredXp
    }

    fun updateStreak(currentStreak: Int, longestStreak: Int, lastLogDate: Long, today: Long): Pair<Int, Int> {
        val lastLogDay = lastLogDate / (24 * 60 * 60 * 1000)
        val todayDay = today / (24 * 60 * 60 * 1000)

        return when {
            lastLogDay == 0L -> 1 to maxOf(1, longestStreak)
            todayDay == lastLogDay -> currentStreak to longestStreak
            todayDay == lastLogDay + 1 -> {
                val newStreak = currentStreak + 1
                newStreak to maxOf(newStreak, longestStreak)
            }
            else -> 1 to longestStreak
        }
    }

    fun getRankTitle(level: Int): String {
        return when {
            level >= 50 -> "Legend"
            level >= 40 -> "Diamond Saver"
            level >= 30 -> "Planner Supreme"
            level >= 25 -> "Platinum Tracker"
            level >= 20 -> "Gold Strategist"
            level >= 15 -> "Silver Manager"
            level >= 10 -> "Bronze Budgeter"
            level >= 7 -> "Iron Budgeter"
            level >= 4 -> "Copper Saver"
            else -> "Novice"
        }
    }

    fun checkAchievements(
        totalEntries: Int,
        currentStreak: Int,
        longestStreak: Int,
        unlockedKeys: Set<String>
    ): List<String> {
        val newUnlocks = mutableListOf<String>()

        if (totalEntries >= 1 && !unlockedKeys.contains("first_entry")) {
            newUnlocks.add("first_entry")
        }
        if (currentStreak >= 7 && !unlockedKeys.contains("streak_7")) {
            newUnlocks.add("streak_7")
        }
        if (currentStreak >= 30 && !unlockedKeys.contains("streak_30")) {
            newUnlocks.add("streak_30")
        }
        if (totalEntries >= 100 && !unlockedKeys.contains("entries_100")) {
            newUnlocks.add("entries_100")
        }

        return newUnlocks
    }

    fun getAchievementTitle(key: String): String {
        return when (key) {
            "first_entry" -> "First Step"
            "streak_7" -> "Week Warrior"
            "streak_30" -> "Month Master"
            "entries_100" -> "Centurion"
            "month_complete" -> "Full Circle"
            else -> key
        }
    }
}
