package com.micuentaclara.domain.model

data class SummaryData(
    val totalExpenses: Double,
    val totalIncome: Double,
    val totalLoanGiven: Double,
    val totalLoanPaymentsReceived: Double,
    val balanceCurrent: Double,
    val totalReceivable: Double
)
