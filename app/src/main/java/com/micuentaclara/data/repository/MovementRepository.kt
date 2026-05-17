package com.micuentaclara.data.repository

import com.micuentaclara.data.dao.MovementDao
import com.micuentaclara.data.entity.MovementEntity
import com.micuentaclara.domain.model.MovementType
import kotlinx.coroutines.flow.Flow
import java.util.Calendar

class MovementRepository(private val movementDao: MovementDao) {
    fun observeMovementsDesc(): Flow<List<MovementEntity>> = movementDao.observeMovementsDesc()

    suspend fun addMovement(input: MovementEntity) {
        val asc = movementDao.getMovementsAsc()
        val previousBalance = asc.lastOrNull()?.balanceAfter ?: 0.0
        val newBalance = previousBalance + input.type.balanceDelta(input.amount)
        val now = System.currentTimeMillis()
        movementDao.insert(
            input.copy(
                date = normalizeToDayStart(input.date),
                balanceAfter = newBalance,
                createdAt = now,
                updatedAt = now
            )
        )
    }

    suspend fun deleteMovement(id: Long) {
        val movement = movementDao.getById(id) ?: return
        movementDao.delete(movement)
        recalculateBalances()
    }

    suspend fun updateMovementAmount(id: Long, amount: Double) {
        val movement = movementDao.getById(id) ?: return
        movementDao.update(
            movement.copy(
                amount = kotlin.math.abs(amount),
                updatedAt = System.currentTimeMillis()
            )
        )
        recalculateBalances()
    }

    suspend fun registerLoanPayment(
        personName: String,
        amount: Double,
        description: String,
        category: String,
        paymentMethod: String,
        date: Long,
        notes: String,
        confirmed: Boolean
    ) {
        addMovement(
            MovementEntity(
                date = date,
                type = MovementType.LOAN_PAYMENT_RECEIVED,
                amount = amount,
                description = description,
                category = category,
                personName = personName,
                paymentMethod = paymentMethod,
                confirmed = confirmed,
                balanceAfter = 0.0,
                notes = notes,
                createdAt = 0L,
                updatedAt = 0L
            )
        )
    }

    private suspend fun recalculateBalances() {
        val movements = movementDao.getMovementsAsc()
        var runningBalance = 0.0
        movements.forEach { movement ->
            runningBalance += movement.type.balanceDelta(movement.amount)
            movementDao.update(
                movement.copy(
                    balanceAfter = runningBalance,
                    updatedAt = System.currentTimeMillis()
                )
            )
        }
    }

    private fun MovementType.balanceDelta(amount: Double): Double {
        return when (this) {
            MovementType.EXPENSE -> -kotlin.math.abs(amount)
            MovementType.INCOME -> kotlin.math.abs(amount)
            MovementType.LOAN_GIVEN -> -kotlin.math.abs(amount)
            MovementType.LOAN_PAYMENT_RECEIVED -> kotlin.math.abs(amount)
            MovementType.ADJUSTMENT -> amount
            MovementType.TRANSFER -> 0.0
        }
    }

    private fun normalizeToDayStart(value: Long): Long {
        val calendar = Calendar.getInstance()
        calendar.timeInMillis = value
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        return calendar.timeInMillis
    }
}
