package com.micuentaclara.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.micuentaclara.data.entity.MovementEntity
import com.micuentaclara.domain.model.DebtItem
import com.micuentaclara.domain.model.MovementType
import com.micuentaclara.domain.model.SummaryData
import com.micuentaclara.presentation.components.toCurrency

@Composable
fun SummaryScreen(
    summary: SummaryData,
    debts: List<DebtItem>,
    movements: List<MovementEntity>
) {
    val estimatedTotal = summary.balanceCurrent + summary.totalReceivable
    val periodBalance =
        summary.totalIncome - summary.totalExpenses
    val pendingDebts = debts.filter { it.pendingAmount > 0.0 }
    val topExpenseCategory = movements
        .filter { it.type == MovementType.EXPENSE }
        .groupBy { it.category.ifBlank { "Sin categoría" } }
        .mapValues { (_, categoryMovements) -> categoryMovements.sumOf { kotlin.math.abs(it.amount) } }
        .maxByOrNull { it.value }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Resumen", style = MaterialTheme.typography.headlineSmall)

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFEAF5FF))
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Dinero disponible actual", style = MaterialTheme.typography.titleSmall)
                Text(
                    summary.balanceCurrent.toCurrency(),
                    style = MaterialTheme.typography.headlineMedium
                )
                Text("Total por cobrar: ${summary.totalReceivable.toCurrency()}")
                Text("Total estimado: ${estimatedTotal.toCurrency()}")
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = when {
                    periodBalance > 0 -> Color(0xFFEAF8EE)
                    periodBalance < 0 -> Color(0xFFFDECEC)
                    else -> Color(0xFFF1F3F5)
                }
            )
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text("Balance general", style = MaterialTheme.typography.titleMedium)
                Text(periodBalance.toCurrency(), style = MaterialTheme.typography.headlineSmall)
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SummarySmallCard(
                    title = "Gastos",
                    value = summary.totalExpenses,
                    backgroundColor = Color(0xFFFDECEC),
                    modifier = Modifier.weight(1f)
                )
                SummarySmallCard(
                    title = "Ingresos",
                    value = summary.totalIncome,
                    backgroundColor = Color(0xFFEAF8EE),
                    modifier = Modifier.weight(1f)
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SummarySmallCard(
                    title = "Prestado",
                    value = summary.totalLoanGiven,
                    backgroundColor = Color(0xFFEAF3FF),
                    modifier = Modifier.weight(1f)
                )
                SummarySmallCard(
                    title = "Recibido de deudas",
                    value = summary.totalLoanPaymentsReceived,
                    backgroundColor = Color(0xFFF3EDFF),
                    modifier = Modifier.weight(1f)
                )
            }
        }

        SectionCard(title = "Deudas pendientes") {
            if (pendingDebts.isEmpty()) {
                Text("No tienes deudas pendientes por cobrar.")
            } else {
                pendingDebts.forEach { debt ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(debt.personName)
                        Text(debt.pendingAmount.toCurrency())
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                }
            }
        }

        SectionCard(title = "Mayor gasto") {
            if (topExpenseCategory == null) {
                Text("Aún no hay gastos registrados.")
            } else {
                Text(
                    "${topExpenseCategory.key}: ${topExpenseCategory.value.toCurrency()}",
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }
    }
}

@Composable
private fun SummarySmallCard(
    title: String,
    value: Double,
    backgroundColor: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = backgroundColor)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(value.toCurrency(), style = MaterialTheme.typography.titleMedium)
        }
    }
}

@Composable
private fun SectionCard(
    title: String,
    content: @Composable () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            content()
        }
    }
}
