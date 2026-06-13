package com.example.duidtrack.data.repository

import com.example.duidtrack.data.database.dao.AchievementDao
import com.example.duidtrack.data.database.dao.CategoryDao
import com.example.duidtrack.data.database.dao.ExpenseDao
import com.example.duidtrack.data.database.dao.PlayerStateDao
import com.example.duidtrack.data.database.dao.QuestDao
import com.example.duidtrack.data.database.entities.AchievementEntity
import com.example.duidtrack.data.database.entities.CategoryEntity
import com.example.duidtrack.data.database.entities.ExpenseEntity
import com.example.duidtrack.data.database.entities.PlayerStateEntity
import com.example.duidtrack.data.database.entities.QuestEntity
import com.example.duidtrack.domain.usecase.ProgressionEngine
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.util.Calendar

class ExpenseRepository(
    private val expenseDao: ExpenseDao,
    private val categoryDao: CategoryDao,
    private val playerStateDao: PlayerStateDao,
    private val achievementDao: AchievementDao,
    private val questDao: QuestDao
) {
    fun getAllExpenses(): Flow<List<ExpenseEntity>> = expenseDao.getAllExpenses()

    fun getRecentExpenses(limit: Int = 10): Flow<List<ExpenseEntity>> =
        expenseDao.getRecentExpenses(limit)

    fun getExpensesByCategory(categoryId: Long): Flow<List<ExpenseEntity>> =
        expenseDao.getExpensesByCategory(categoryId)

    fun getExpensesInRange(startMillis: Long, endMillis: Long): Flow<List<ExpenseEntity>> =
        expenseDao.getExpensesInRange(startMillis, endMillis)

    fun getTotalAmountInRange(startMillis: Long, endMillis: Long): Flow<Double> =
        expenseDao.getTotalAmountInRange(startMillis, endMillis).map { it ?: 0.0 }

    fun getAllCategories(): Flow<List<CategoryEntity>> = categoryDao.getAllCategories()

    fun getPlayerState(): Flow<PlayerStateEntity?> = playerStateDao.getPlayerState()

    fun getAllAchievements(): Flow<List<AchievementEntity>> = achievementDao.getAllAchievements()

    fun getQuestsForToday(): Flow<List<QuestEntity>> {
        val today = getTodayEpochDay()
        return questDao.getQuestsForDate(today)
    }

    fun getHomeData(): Flow<HomeData> = combine(
        playerStateDao.getPlayerState(),
        questDao.getQuestsForDate(getTodayEpochDay()),
        expenseDao.getRecentExpenses(10),
        categoryDao.getAllCategories()
    ) { playerState, quests, recentExpenses, categories ->
        HomeData(
            playerState = playerState ?: PlayerStateEntity(),
            quests = quests,
            recentExpenses = recentExpenses,
            categories = categories
        )
    }

    suspend fun addExpense(amount: Double, categoryId: Long, note: String?): ExpenseResult {
        val now = System.currentTimeMillis()
        val expense = ExpenseEntity(
            amount = amount,
            categoryId = categoryId,
            note = note,
            createdAt = now
        )
        expenseDao.insert(expense)

        val playerState = playerStateDao.getPlayerState().first() ?: PlayerStateEntity()
        val today = getTodayEpochDay()

        val (newStreak, newLongestStreak) = ProgressionEngine.updateStreak(
            currentStreak = playerState.currentStreak,
            longestStreak = playerState.longestStreak,
            lastLogDate = playerState.lastLogDate,
            today = now
        )

        val questsToday = questDao.getQuestsForDate(today).first()
        val completedQuestsBefore = questsToday.count { it.completed }
        updateQuestProgress(questsToday, now)
        val questsAfter = questDao.getQuestsForDate(today).first()
        val completedQuestsAfter = questsAfter.count { it.completed }
        val newlyCompletedQuests = completedQuestsAfter - completedQuestsBefore

        val xpGain = ProgressionEngine.calculateXpGain(
            currentStreak = newStreak,
            hasNote = !note.isNullOrBlank(),
            hasCategory = categoryId > 0,
            completedQuests = newlyCompletedQuests
        )

        val newTotalXp = playerState.totalXp + xpGain
        val newLevel = ProgressionEngine.calculateLevel(newTotalXp)

        val updatedPlayerState = playerState.copy(
            totalXp = newTotalXp,
            level = newLevel,
            currentStreak = newStreak,
            longestStreak = newLongestStreak,
            lastLogDate = now
        )
        playerStateDao.update(updatedPlayerState)

        val totalEntries = expenseDao.getAllExpenses().first().size
        val unlockedKeys = achievementDao.getAllAchievements().first()
            .filter { it.unlockedAt != null }
            .map { it.key }
            .toSet()

        val newAchievements = ProgressionEngine.checkAchievements(
            totalEntries = totalEntries,
            currentStreak = newStreak,
            longestStreak = newLongestStreak,
            unlockedKeys = unlockedKeys
        )

        val newAchievementEntities = newAchievements.map { key ->
            AchievementEntity(key = key, unlockedAt = now)
        }
        newAchievementEntities.forEach { achievementDao.insert(it) }

        val leveledUp = newLevel > playerState.level

        return ExpenseResult(
            xpGain = xpGain,
            newLevel = newLevel,
            newStreak = newStreak,
            leveledUp = leveledUp,
            newAchievements = newAchievements
        )
    }

    suspend fun deleteExpense(expense: ExpenseEntity) {
        expenseDao.delete(expense)
    }

    suspend fun updateExpense(expense: ExpenseEntity) {
        expenseDao.update(expense)
    }

    suspend fun addCategory(name: String): Long {
        return categoryDao.insert(CategoryEntity(name = name, isDefault = false))
    }

    suspend fun updateCategory(category: CategoryEntity) {
        categoryDao.update(category)
    }

    suspend fun deleteCategory(category: CategoryEntity) {
        categoryDao.delete(category)
    }

    private suspend fun updateQuestProgress(quests: List<QuestEntity>, now: Long) {
        val todayExpenses = expenseDao.getExpensesInRange(
            startMillis = getStartOfDayMillis(now),
            endMillis = now
        ).first()

        quests.forEach { quest ->
            if (quest.completed) return@forEach

            val newProgress = when (quest.type) {
                QUEST_TYPE_LOG_COUNT -> todayExpenses.size
                QUEST_TYPE_CATEGORIZE -> todayExpenses.count { it.categoryId > 0 }
                QUEST_TYPE_ADD_NOTE -> todayExpenses.count { !it.note.isNullOrBlank() }
                else -> quest.progress
            }

            val updated = quest.copy(
                progress = newProgress,
                completed = newProgress >= quest.target
            )
            questDao.update(updated)
        }
    }

    suspend fun generateDailyQuestsIfNeeded() {
        val today = getTodayEpochDay()
        val existing = questDao.getQuestsForDate(today).first()
        if (existing.isNotEmpty()) return

        val quests = listOf(
            QuestEntity(date = today, type = QUEST_TYPE_LOG_COUNT, target = 3),
            QuestEntity(date = today, type = QUEST_TYPE_CATEGORIZE, target = 2),
            QuestEntity(date = today, type = QUEST_TYPE_ADD_NOTE, target = 1)
        )
        questDao.insertAll(quests)
    }

    private fun getTodayEpochDay(): Long {
        return System.currentTimeMillis() / (24 * 60 * 60 * 1000)
    }

    private fun getStartOfDayMillis(timestamp: Long): Long {
        val calendar = Calendar.getInstance().apply { timeInMillis = timestamp }
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        return calendar.timeInMillis
    }

    companion object {
        const val QUEST_TYPE_LOG_COUNT = "log_count"
        const val QUEST_TYPE_CATEGORIZE = "categorize"
        const val QUEST_TYPE_ADD_NOTE = "add_note"
    }

    data class HomeData(
        val playerState: PlayerStateEntity,
        val quests: List<QuestEntity>,
        val recentExpenses: List<ExpenseEntity>,
        val categories: List<CategoryEntity>
    )

    data class ExpenseResult(
        val xpGain: Long,
        val newLevel: Int,
        val newStreak: Int,
        val leveledUp: Boolean,
        val newAchievements: List<String>
    )
}
