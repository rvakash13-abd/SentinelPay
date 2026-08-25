package com.example.devhoursapp

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

class TransactionViewModel(
    private val repository: TransactionRepository
) : ViewModel() {

    val allTransactions: Flow<List<TransactionModel>> =
        repository.allTransactions

    fun insert(transaction: TransactionModel) {
        viewModelScope.launch {
            repository.insert(transaction)
        }
    }

    suspend fun insertAndReturnId(transaction: TransactionModel): Long {
        return repository.insertAndReturnId(transaction)
    }

    fun delete(transaction: TransactionModel) {
        viewModelScope.launch {
            repository.delete(transaction)
        }
    }

    fun updateStatus(id: Long, status: String) {
        viewModelScope.launch {
            repository.updateStatus(id, status)
        }
    }

    suspend fun getTransactionById(id: Long): TransactionModel? {
        return repository.getTransactionById(id)
    }
}

class TransactionViewModelFactory(
    private val repository: TransactionRepository
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(TransactionViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return TransactionViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}