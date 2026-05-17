package com.micuentaclara.domain.usecase

import com.micuentaclara.data.entity.MovementEntity
import com.micuentaclara.domain.model.MovementType
import com.micuentaclara.domain.model.SummaryData

class BuildSummaryUseCase {
    operator fun invoke(movementsDesc: List<MovementEntity>, totalReceivable: Double): SummaryData {
        val totalExpenses = movementsDesc
            .filter { it.type == MovementType.EXPENSE }
            .sumOf { kotlin.math.abs(it.amount) }
        val totalIncome = movementsDesc
            .filter { it.type == MovementType.INCOME }
            .sumOf { kotlin.math.abs(it.amount) }
        val totalLoanGiven = movementsDesc
            .filter { it.type == MovementType.LOAN_GIVEN }
            .sumOf { kotlin.math.abs(it.amount) }
        val totalLoanPaymentsReceived = movementsDesc
            .filter { it.type == MovementType.LOAN_PAYMENT_RECEIVED }
            .sumOf { kotlin.math.abs(it.amount) }
        val balanceCurrent = movementsDesc.firstOrNull()?.balanceAfter ?: 0.0

        return SummaryData(
            totalExpenses = totalExpenses,
            totalIncome = totalIncome,
            totalLoanGiven = totalLoanGiven,
            totalLoanPaymentsReceived = totalLoanPaymentsReceived,
            balanceCurrent = balanceCurrent,
            totalReceivable = totalReceivable
        )
    }
}
