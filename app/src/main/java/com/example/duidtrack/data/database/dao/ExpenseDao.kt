package com.example.duidtrack.data.database.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.duidtrack.data.database.entities.ExpenseEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ExpenseDao {
    @Query("SELECT * FROM expenses ORDER BY createdAt DESC")
    fun getAllExpenses(): Flow<List<ExpenseEntity>>

    @Query("SELECT * FROM expenses ORDER BY createdAt DESC LIMIT :limit")
    fun getRecentExpenses(limit: Int = 10): Flow<List<ExpenseEntity>>

    @Query("SELECT * FROM expenses WHERE createdAt >= :startMillis AND createdAt <= :endMillis ORDER BY createdAt DESC")
    fun getExpensesInRange(startMillis: Long, endMillis: Long): Flow<List<ExpenseEntity>>

    @Query("SELECT * FROM expenses WHERE categoryId = :categoryId ORDER BY createdAt DESC")
    fun getExpensesByCategory(categoryId: Long): Flow<List<ExpenseEntity>>

    @Query("SELECT SUM(amount) FROM expenses WHERE createdAt >= :startMillis AND createdAt <= :endMillis")
    fun getTotalAmountInRange(startMillis: Long, endMillis: Long): Flow<Double?>

    @Insert
    suspend fun insert(expense: ExpenseEntity): Long

    @Update
    suspend fun update(expense: ExpenseEntity)

    @Delete
    suspend fun delete(expense: ExpenseEntity)
}
