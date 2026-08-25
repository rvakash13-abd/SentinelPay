package com.example.devhoursapp

import kotlinx.coroutines.flow.Flow

class TransactionRepository(
    private val transactionDao: TransactionDao
) {

    val allTransactions: Flow<List<TransactionModel>> =
        transactionDao.getAllTransactions()

    suspend fun insert(transaction: TransactionModel) {
        transactionDao.insertTransaction(transaction)
    }

    suspend fun insertAndReturnId(transaction: TransactionModel): Long {
        return transactionDao.insertAndReturnId(transaction)
    }

    suspend fun delete(transaction: TransactionModel) {
        transactionDao.deleteTransaction(transaction)
    }

    suspend fun updateStatus(id: Long, status: String) {
        transactionDao.updateTransactionStatus(id, status)
    }

    suspend fun getTransactionById(id: Long): TransactionModel? {
        return transactionDao.getTransactionById(id)
    }
}