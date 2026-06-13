package com.example.duidtrack.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.duidtrack.data.database.dao.AchievementDao
import com.example.duidtrack.data.database.dao.CategoryDao
import com.example.duidtrack.data.database.dao.ExpenseDao
import com.example.duidtrack.data.database.dao.PlayerStateDao
import com.example.duidtrack.data.database.dao.QuestDao
import com.example.duidtrack.data.database.dao.UserDao
import com.example.duidtrack.data.database.entities.AchievementEntity
import com.example.duidtrack.data.database.entities.CategoryEntity
import com.example.duidtrack.data.database.entities.ExpenseEntity
import com.example.duidtrack.data.database.entities.PlayerStateEntity
import com.example.duidtrack.data.database.entities.QuestEntity
import com.example.duidtrack.data.database.entities.UserEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        ExpenseEntity::class,
        CategoryEntity::class,
        PlayerStateEntity::class,
        AchievementEntity::class,
        QuestEntity::class,
        UserEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun expenseDao(): ExpenseDao
    abstract fun categoryDao(): CategoryDao
    abstract fun playerStateDao(): PlayerStateDao
    abstract fun achievementDao(): AchievementDao
    abstract fun questDao(): QuestDao
    abstract fun userDao(): UserDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS users (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        displayName TEXT NOT NULL,
                        email TEXT NOT NULL,
                        passwordHash TEXT NOT NULL,
                        passwordSalt TEXT NOT NULL,
                        createdAt INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE UNIQUE INDEX IF NOT EXISTS index_users_email ON users(email)"
                )
            }
        }

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "duidtrack_database"
                )
                    .addMigrations(MIGRATION_1_2)
                    .addCallback(AppDatabaseCallback())
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class AppDatabaseCallback : RoomDatabase.Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            INSTANCE?.let { database ->
                CoroutineScope(Dispatchers.IO).launch {
                    populateDefaultCategories(database.categoryDao())
                    populateInitialAchievements(database.achievementDao())
                    initializePlayerState(database.playerStateDao())
                }
            }
        }

        private suspend fun populateDefaultCategories(dao: CategoryDao) {
            val defaults = listOf(
                "Food",
                "Transport",
                "Bills",
                "Shopping",
                "Health",
                "Other"
            )
            defaults.forEach { name ->
                dao.insert(CategoryEntity(name = name, isDefault = true))
            }
        }

        private suspend fun populateInitialAchievements(dao: AchievementDao) {
            val keys = listOf(
                "first_entry",
                "streak_7",
                "streak_30",
                "entries_100",
                "month_complete"
            )
            keys.forEach { key ->
                dao.insert(AchievementEntity(key = key))
            }
        }

        private suspend fun initializePlayerState(dao: PlayerStateDao) {
            dao.insert(PlayerStateEntity())
        }
    }
}
