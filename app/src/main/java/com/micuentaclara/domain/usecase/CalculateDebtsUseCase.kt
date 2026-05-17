package com.micuentaclara.domain.usecase

import com.micuentaclara.data.entity.MovementEntity
import com.micuentaclara.domain.model.DebtItem
import com.micuentaclara.domain.model.MovementType

class CalculateDebtsUseCase {
    operator fun invoke(movementsDesc: List<MovementEntity>): List<DebtItem> {
        val byPerson = movementsDesc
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
