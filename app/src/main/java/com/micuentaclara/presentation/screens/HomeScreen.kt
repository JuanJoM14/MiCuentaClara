package com.micuentaclara.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.MoneyOff
import androidx.compose.material.icons.filled.Paid
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PointOfSale
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.micuentaclara.data.entity.MovementEntity
import com.micuentaclara.domain.model.DashboardData
import com.micuentaclara.domain.model.DebtItem
import com.micuentaclara.domain.model.MovementType
import com.micuentaclara.domain.model.displayNameEs
import com.micuentaclara.presentation.components.softColor
import com.micuentaclara.presentation.components.toCurrency
import com.micuentaclara.presentation.components.toDateText
import java.util.Calendar

@Composable
fun HomeScreen(
    dashboard: DashboardData,
    debts: List<DebtItem>,
    movements: List<MovementEntity>,
    onAddMovement: (MovementType) -> Unit,
    onOpenDebts: () -> Unit,
    onOpenMovements: () -> Unit
) {
    val todayCalendar = Calendar.getInstance()
    val todayExpenses = movements
        .filter { it.type == MovementType.EXPENSE && isSameDay(it.date, todayCalendar) }
        .sumOf { kotlin.math.abs(it.amount) }
    val todayMovementsCount = movements.count { isSameDay(it.date, todayCalendar) }
    val pendingDebts = debts.filter { it.pendingAmount > 0.0 }
    val recentMovements = movements.take(5)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF8F7FC))
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Inicio", style = MaterialTheme.typography.headlineSmall)

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFF1ECFF)),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconBadge(
                    icon = Icons.Default.AccountBalanceWallet,
                    containerColor = Color(0xFFE3D8FF),
                    tint = Color(0xFF6E50CF)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Dinero disponible", style = MaterialTheme.typography.titleMedium)
                    Text(
                        dashboard.currentBalance.toCurrency(),
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text("Total estimado: ${dashboard.estimatedTotal.toCurrency()}")
                }
                Icon(
                    imageVector = Icons.Default.ArrowForward,
                    contentDescription = null,
                    tint = Color(0xFF7D66C2)
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            MetricCard(
                title = "Por cobrar",
                value = dashboard.totalReceivable.toCurrency(),
                icon = Icons.Default.Paid,
                borderColor = Color(0xFFCAE0FF),
                iconContainer = Color(0xFFE3EEFF),
                iconTint = Color(0xFF3568B4),
                modifier = Modifier.weight(1f)
            )
            MetricCard(
                title = "Gastado hoy",
                value = todayExpenses.toCurrency(),
                icon = Icons.Default.MoneyOff,
                borderColor = Color(0xFFFFD9BF),
                iconContainer = Color(0xFFFFEBDC),
                iconTint = Color(0xFFD7712A),
                modifier = Modifier.weight(1f)
            )
            MetricCard(
                title = "Movimientos de hoy",
                value = todayMovementsCount.toString(),
                icon = Icons.Default.List,
                borderColor = Color(0xFFE0D4FF),
                iconContainer = Color(0xFFEDE6FF),
                iconTint = Color(0xFF7257CC),
                modifier = Modifier.weight(1f)
            )
        }

        Text("Acciones rápidas", style = MaterialTheme.typography.headlineSmall)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            QuickActionCard(
                title = "Registrar gasto",
                icon = Icons.Default.PointOfSale,
                color = Color(0xFFFCE4E4),
                tint = Color(0xFFC94B4B),
                modifier = Modifier.weight(1f),
                onClick = { onAddMovement(MovementType.EXPENSE) }
            )
            QuickActionCard(
                title = "Registrar ingreso",
                icon = Icons.Default.AttachMoney,
                color = Color(0xFFE4F5E7),
                tint = Color(0xFF3C8E49),
                modifier = Modifier.weight(1f),
                onClick = { onAddMovement(MovementType.INCOME) }
            )
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            QuickActionCard(
                title = "Prestar dinero",
                icon = Icons.Default.Person,
                color = Color(0xFFE5EEFF),
                tint = Color(0xFF3B6FC6),
                modifier = Modifier.weight(1f),
                onClick = { onAddMovement(MovementType.LOAN_GIVEN) }
            )
            QuickActionCard(
                title = "Registrar pago",
                icon = Icons.Default.Paid,
                color = Color(0xFFEEE5FF),
                tint = Color(0xFF6C49BE),
                modifier = Modifier.weight(1f),
                onClick = { onAddMovement(MovementType.LOAN_PAYMENT_RECEIVED) }
            )
        }

        SectionHeader(
            title = "Pendientes",
            actionLabel = "Ver todas",
            onActionClick = onOpenDebts
        )
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            if (pendingDebts.isEmpty()) {
                Text(
                    "No tienes préstamos pendientes.",
                    modifier = Modifier.padding(16.dp)
                )
            } else {
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                    pendingDebts.forEachIndexed { index, debt ->
                        DebtRow(debt = debt)
                        if (index < pendingDebts.lastIndex) {
                            Divider(color = Color(0xFFEAEAEA))
                        }
                    }
                }
            }
        }

        SectionHeader(
            title = "Últimos movimientos",
            actionLabel = "Ver todos",
            onActionClick = onOpenMovements
        )
        if (recentMovements.isEmpty()) {
            Text("Aún no hay movimientos registrados.")
        } else {
            recentMovements.forEach { movement ->
                RecentMovementRow(movement = movement)
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
    }
}

@Composable
private fun SectionHeader(
    title: String,
    actionLabel: String,
    onActionClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, style = MaterialTheme.typography.headlineSmall)
        TextButton(onClick = onActionClick) {
            Text(actionLabel)
        }
    }
}

@Composable
private fun MetricCard(
    title: String,
    value: String,
    icon: ImageVector,
    borderColor: Color,
    iconContainer: Color,
    iconTint: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, borderColor, RoundedCornerShape(18.dp))
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            IconBadge(icon = icon, containerColor = iconContainer, tint = iconTint)
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun QuickActionCard(
    title: String,
    icon: ImageVector,
    color: Color,
    tint: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            IconBadge(icon = icon, containerColor = color, tint = tint)
            Text(title, style = MaterialTheme.typography.titleSmall)
        }
    }
}

@Composable
private fun DebtRow(debt: DebtItem) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val initial = debt.personName.firstOrNull()?.uppercase() ?: "?"
        Row(
            modifier = Modifier
                .size(42.dp)
                .background(Color(0xFFF6E3E3), CircleShape),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(initial, color = Color(0xFFC25B5B), fontWeight = FontWeight.SemiBold)
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(debt.personName, style = MaterialTheme.typography.titleMedium)
            Text("Te debe", color = Color(0xFF6D6D6D))
        }
        Text(debt.pendingAmount.toCurrency(), style = MaterialTheme.typography.titleMedium)
    }
}

@Composable
private fun RecentMovementRow(movement: MovementEntity) {
    val isNegative = movement.type == MovementType.EXPENSE || movement.type == MovementType.LOAN_GIVEN
    val signedValue = if (isNegative) {
        "- ${kotlin.math.abs(movement.amount).toCurrency()}"
    } else {
        "+ ${kotlin.math.abs(movement.amount).toCurrency()}"
    }
    val amountColor = when (movement.type) {
        MovementType.EXPENSE -> Color(0xFFC43C3C)
        MovementType.INCOME -> Color(0xFF2E8A45)
        MovementType.LOAN_GIVEN -> Color(0xFF2D65B5)
        MovementType.LOAN_PAYMENT_RECEIVED -> Color(0xFF6A3FB8)
        MovementType.ADJUSTMENT -> Color(0xFF5E5E5E)
        MovementType.TRANSFER -> Color(0xFF9A6A2F)
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = movement.type.softColor().copy(alpha = 0.20f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconBadge(
                icon = iconForMovementType(movement.type),
                containerColor = movement.type.softColor().copy(alpha = 0.35f),
                tint = amountColor
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    movement.type.displayNameEs(),
                    style = MaterialTheme.typography.titleMedium,
                    color = amountColor,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    movement.description,
                    color = Color(0xFF555555)
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Column(horizontalAlignment = Alignment.End) {
                Text(movement.date.toDateText(), color = Color(0xFF666666))
                Text(
                    signedValue,
                    color = amountColor,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun IconBadge(
    icon: ImageVector,
    containerColor: Color,
    tint: Color
) {
    Row(
        modifier = Modifier
            .size(46.dp)
            .background(containerColor, CircleShape),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = tint)
    }
}

private fun iconForMovementType(type: MovementType): ImageVector {
    return when (type) {
        MovementType.EXPENSE -> Icons.Default.MoneyOff
        MovementType.INCOME -> Icons.Default.AttachMoney
        MovementType.LOAN_GIVEN -> Icons.Default.Person
        MovementType.LOAN_PAYMENT_RECEIVED -> Icons.Default.Paid
        MovementType.ADJUSTMENT -> Icons.Default.List
        MovementType.TRANSFER -> Icons.Default.ArrowForward
    }
}

private fun isSameDay(timestamp: Long, todayCalendar: Calendar): Boolean {
    val movementCalendar = Calendar.getInstance().apply { timeInMillis = timestamp }
    return movementCalendar.get(Calendar.YEAR) == todayCalendar.get(Calendar.YEAR) &&
        movementCalendar.get(Calendar.DAY_OF_YEAR) == todayCalendar.get(Calendar.DAY_OF_YEAR)
}

