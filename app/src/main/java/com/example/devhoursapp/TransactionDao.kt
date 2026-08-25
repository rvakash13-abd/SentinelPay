package com.example.devhoursapp

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface TransactionDao {

    // =============================
    // INSERT
    // =============================

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(transaction: TransactionModel)

    // 🔥 Used for OTP flow (returns generated ID)
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAndReturnId(transaction: TransactionModel): Long


    // =============================
    // DELETE
    // =============================

    @Delete
    suspend fun deleteTransaction(transaction: TransactionModel)


    // =============================
    // UPDATE STATUS (OTP / Manual)
    // =============================

    @Query("UPDATE transactions SET status = :newStatus WHERE id = :transactionId")
    suspend fun updateTransactionStatus(
        transactionId: Long,
        newStatus: String
    )


    // =============================
    // BASIC QUERIES (FLOW)
    // =============================

    @Query("SELECT * FROM transactions ORDER BY timestamp DESC")
    fun getAllTransactions(): Flow<List<TransactionModel>>

    @Query("SELECT * FROM transactions WHERE userId = :userId ORDER BY timestamp DESC")
    fun getTransactionsByUser(userId: String): Flow<List<TransactionModel>>


    // =============================
    // SINGLE FETCH (NON FLOW)
    // =============================

    @Query("SELECT * FROM transactions WHERE id = :transactionId LIMIT 1")
    suspend fun getTransactionById(transactionId: Long): TransactionModel?


    // =============================
    // DASHBOARD OPTIMIZATION
    // =============================

    @Query("SELECT COUNT(*) FROM transactions WHERE status = :status")
    suspend fun getCountByStatus(status: String): Int

    @Query("SELECT * FROM transactions WHERE timestamp >= :startOfDay")
    suspend fun getTodayTransactions(startOfDay: Long): List<TransactionModel>

    @Query("""
        SELECT * FROM transactions
        WHERE userId = :userId
        ORDER BY timestamp DESC
        LIMIT 1
    """)
    suspend fun getLastTransactionForUser(userId: String): TransactionModel?
}