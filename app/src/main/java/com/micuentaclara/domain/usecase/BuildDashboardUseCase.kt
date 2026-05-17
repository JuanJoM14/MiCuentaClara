package com.micuentaclara.domain.usecase

import com.micuentaclara.data.entity.MovementEntity
import com.micuentaclara.domain.model.DashboardData
import com.micuentaclara.domain.model.DebtItem
import com.micuentaclara.domain.model.MovementType
import com.micuentaclara.domain.model.SummaryData

class BuildDashboardUseCase {
    operator fun invoke(movementsDesc: List<MovementEntity>): DashboardData {
        val currentBalance = movementsDesc.firstOrNull()?.balanceAfter ?: 0.0
        val debts = calculateDebts(movementsDesc)
        val totalReceivable = debts.sumOf { it.pendingAmount }
        return DashboardData(
            currentBalance = currentBalance,
            totalReceivable = totalReceivable,
            estimatedTotal = currentBalance + totalReceivable,
            recentMovements = movementsDesc.take(8)
        )
    }

    private fun calculateDebts(movements: List<MovementEntity>): List<DebtItem> {
        val byPerson = movements
            .filter { !it.personName.isNullOrBlank() }
            .groupBy { it.personName!!.trim() }

        return byPerson.mapNotNull { (person, personMovements) ->
            val given = personMovements
                .filter { it.type == MovementType.LOAN_GIVEN }
                .sumOf { kotlin.math.abs(it.amount) }
            val paid = personMovements
                .filter { it.type == MovementType.LOAN_PAYMENT_RECEIVED }
                .sumOf { kotlin.math.abs(it.amount) }
            val pending = given - paid
            if (pending > 0.0) DebtItem(person, pending) else null
        }.sortedByDescending { it.pendingAmount }
    }
}
