package com.micuentaclara.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.micuentaclara.data.entity.MovementEntity
import com.micuentaclara.data.repository.MovementRepository
import com.micuentaclara.domain.model.DashboardData
import com.micuentaclara.domain.model.DebtItem
import com.micuentaclara.domain.model.MovementType
import com.micuentaclara.domain.model.SummaryData
import com.micuentaclara.domain.usecase.BuildDashboardUseCase
import com.micuentaclara.domain.usecase.BuildSummaryUseCase
import com.micuentaclara.domain.usecase.CalculateDebtsUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class UiState(
    val dashboard: DashboardData = DashboardData(0.0, 0.0, 0.0, emptyList()),
    val movements: List<MovementEntity> = emptyList(),
    val debts: List<DebtItem> = emptyList(),
    val summary: SummaryData = SummaryData(0.0, 0.0, 0.0, 0.0, 0.0, 0.0)
)

class MainViewModel(
    private val repository: MovementRepository,
    private val buildDashboardUseCase: BuildDashboardUseCase,
    private val calculateDebtsUseCase: CalculateDebtsUseCase,
    private val buildSummaryUseCase: BuildSummaryUseCase
) : ViewModel() {
    private val _uiState = MutableStateFlow(UiState())
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.observeMovementsDesc().collect { movements ->
                val debts = calculateDebtsUseCase(movements)
                val totalReceivable = debts.sumOf { it.pendingAmount }
                _uiState.update {
                    it.copy(
                        movements = movements,
                        debts = debts,
                        dashboard = buildDashboardUseCase(movements),
                        summary = buildSummaryUseCase(movements, totalReceivable)
                    )
                }
            }
        }
    }

    fun addMovement(
        date: Long,
        type: MovementType,
        amount: Double,
        description: String,
        category: String,
        personName: String?
    ) {
        viewModelScope.launch {
            repository.addMovement(
                MovementEntity(
                    date = date,
                    type = type,
                    amount = amount,
                    description = description,
                    category = category,
                    personName = personName?.takeIf { it.isNotBlank() },
                    paymentMethod = "Efectivo",
                    confirmed = true,
                    balanceAfter = 0.0,
                    notes = "",
                    createdAt = 0L,
                    updatedAt = 0L
                )
            )
        }
    }

    fun deleteMovement(id: Long) {
        viewModelScope.launch {
            repository.deleteMovement(id)
        }
    }

    fun updateMovementAmount(id: Long, amount: Double) {
        viewModelScope.launch {
            repository.updateMovementAmount(id, amount)
        }
    }

    fun registerDebtPayment(personName: String, amount: Double) {
        viewModelScope.launch {
            repository.registerLoanPayment(
                personName = personName,
                amount = amount,
                description = "Pago de deuda recibido",
                category = "Deudas",
                paymentMethod = "Efectivo",
                date = System.currentTimeMillis(),
                notes = "",
                confirmed = true
            )
        }
    }
}

class MainViewModelFactory(
    private val repository: MovementRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MainViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return MainViewModel(
                repository,
                BuildDashboardUseCase(),
                CalculateDebtsUseCase(),
                BuildSummaryUseCase()
            ) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
