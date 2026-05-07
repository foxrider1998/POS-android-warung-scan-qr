package com.example.pos.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pos.domain.model.Transaction
import com.example.pos.domain.repository.PosRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar
import javax.inject.Inject

data class GroupedDebt(
    val customerName: String,
    val totalAmount: Double,
    val transactions: List<Transaction>
)

data class ReportState(
    val transactions: List<Transaction> = emptyList(),
    val activeDebts: List<Transaction> = emptyList(),
    val groupedDebts: List<GroupedDebt> = emptyList(),
    val totalRevenue: Double = 0.0,
    val totalActiveDebt: Double = 0.0,
    val transactionCount: Int = 0
)

@HiltViewModel
class ReportViewModel @Inject constructor(
    private val repository: PosRepository
) : ViewModel() {

    private val _startDate = MutableStateFlow<Long?>(null)
    private val _endDate = MutableStateFlow<Long?>(null)

    val reportState: StateFlow<ReportState> = combine(
        repository.getAllTransactions(),
        _startDate,
        _endDate
    ) { allTransactions, start, end ->
        // Settle Transactions include: Regular transactions OR Settled Debts
        val filteredSettled = allTransactions.filter {
            val timestamp = it.timestamp
            val isMatchDate = (start == null || timestamp >= start) && (end == null || timestamp <= end)
            val isRegularOrSettled = !it.isDebt || it.isSettled
            isMatchDate && isRegularOrSettled
        }

        // Active Debts are transactions where isDebt = true AND isSettled = false
        val activeDebts = allTransactions.filter { it.isDebt && !it.isSettled }
        
        // Group by Customer Name
        val groupedDebts = activeDebts.groupBy { it.customerName ?: "Tanpa Nama" }
            .map { (name, transactions) ->
                GroupedDebt(
                    customerName = name,
                    totalAmount = transactions.sumOf { it.totalAmount },
                    transactions = transactions
                )
            }.sortedBy { it.customerName }

        ReportState(
            transactions = filteredSettled,
            activeDebts = activeDebts,
            groupedDebts = groupedDebts,
            totalRevenue = filteredSettled.sumOf { it.totalAmount },
            totalActiveDebt = activeDebts.sumOf { it.totalAmount },
            transactionCount = filteredSettled.size
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ReportState()
    )

    fun settleDebt(transaction: Transaction) {
        settleDebt(transaction, transaction.totalAmount, 0.0)
    }

    fun settleDebt(transaction: Transaction, amountPaid: Double, change: Double) {
        viewModelScope.launch {
            repository.updateTransaction(
                transaction.copy(
                    isSettled = true,
                    settledTimestamp = System.currentTimeMillis(),
                    amountPaid = amountPaid,
                    change = change
                )
            )
        }
    }

    fun settleAllDebtsForCustomer(groupedDebt: GroupedDebt, amountPaid: Double, change: Double) {
        viewModelScope.launch {
            groupedDebt.transactions.forEach { transaction ->
                repository.updateTransaction(
                    transaction.copy(
                        isSettled = true,
                        settledTimestamp = System.currentTimeMillis(),
                        amountPaid = transaction.totalAmount,
                        change = 0.0
                    )
                )
            }
            // If there's extra change, we might want to handle it, but for now simple settle
        }
    }

    fun filterByToday() {
        val cal = Calendar.getInstance()
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        _startDate.value = cal.timeInMillis
        _endDate.value = System.currentTimeMillis()
    }

    fun filterByLastWeek() {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, -7)
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        _startDate.value = cal.timeInMillis
        _endDate.value = System.currentTimeMillis()
    }

    fun filterByMonth() {
        val cal = Calendar.getInstance()
        cal.set(Calendar.DAY_OF_MONTH, 1)
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        _startDate.value = cal.timeInMillis
        _endDate.value = System.currentTimeMillis()
    }

    fun clearFilter() {
        _startDate.value = null
        _endDate.value = null
    }
    
    fun setRange(start: Long, end: Long) {
        _startDate.value = start
        _endDate.value = end
    }
}
