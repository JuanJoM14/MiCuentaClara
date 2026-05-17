package com.micuentaclara.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.micuentaclara.data.entity.MovementEntity
import com.micuentaclara.domain.model.MovementType
import com.micuentaclara.domain.model.displayNameEs

@Composable
fun MovementCard(
    movement: MovementEntity,
    amountLabel: String = "Valor",
    balanceLabel: String = "Saldo",
    onEditAmount: ((Long, Double) -> Unit)? = null,
    onDelete: ((Long) -> Unit)? = null
) {
    var showEditDialog by remember(movement.id) { mutableStateOf(false) }
    var amountText by remember(movement.id, movement.amount) { mutableStateOf(movement.amount.toString()) }
    var amountError by remember(movement.id) { mutableStateOf<String?>(null) }

    val amountColor = movement.type.amountColor()
    val isNegative = movement.type == MovementType.EXPENSE || movement.type == MovementType.LOAN_GIVEN
    val signedAmount = if (isNegative) {
        "- ${kotlin.math.abs(movement.amount).toCurrency()}"
    } else {
        "+ ${kotlin.math.abs(movement.amount).toCurrency()}"
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = movement.type.softColor().copy(alpha = 0.20f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(movement.type.softColor().copy(alpha = 0.20f))
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                movement.type.displayNameEs(),
                color = amountColor,
                fontWeight = FontWeight.SemiBold
            )
            Text(movement.description)
            Text("$amountLabel: $signedAmount", color = amountColor, fontWeight = FontWeight.SemiBold)
            Text("Fecha: ${movement.date.toDateText()}")
            if (!movement.personName.isNullOrBlank()) {
                Text("Persona: ${movement.personName}")
            }
            Text("$balanceLabel: ${movement.balanceAfter.toCurrency()}")
            if (onEditAmount != null || onDelete != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (onEditAmount != null) {
                        TextButton(onClick = {
                            amountText = movement.amount.toString()
                            amountError = null
                            showEditDialog = true
                        }) {
                            Text("Editar valor")
                        }
                    }
                    if (onDelete != null) {
                        Button(onClick = { onDelete(movement.id) }) {
                            Text("Eliminar")
                        }
                    }
                }
            }
        }
    }

    if (showEditDialog && onEditAmount != null) {
        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            title = { Text("Editar valor") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(
                        value = amountText,
                        onValueChange = {
                            amountText = it
                            amountError = null
                        },
                        label = { Text("Nuevo valor") },
                        isError = amountError != null
                    )
                    if (amountError != null) {
                        Text(amountError!!, color = Color(0xFFC43C3C))
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val parsedAmount = amountText.replace(",", ".").toDoubleOrNull()
                        if (parsedAmount == null || parsedAmount <= 0.0) {
                            amountError = "Ingresa un valor mayor a 0."
                            return@TextButton
                        }
                        onEditAmount(movement.id, parsedAmount)
                        showEditDialog = false
                    }
                ) {
                    Text("Guardar")
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditDialog = false }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

fun MovementType.softColor(): Color {
    return when (this) {
        MovementType.EXPENSE -> Color(0xFFF4B7B7)
        MovementType.INCOME -> Color(0xFFBDE9BF)
        MovementType.LOAN_GIVEN -> Color(0xFFBFDDF8)
        MovementType.LOAN_PAYMENT_RECEIVED -> Color(0xFFDCC6F7)
        MovementType.ADJUSTMENT -> Color(0xFFD7D7D7)
        MovementType.TRANSFER -> Color(0xFFF7DEB5)
    }
}

fun MovementType.amountColor(): Color {
    return when (this) {
        MovementType.EXPENSE -> Color(0xFFC43C3C)
        MovementType.INCOME -> Color(0xFF2E8A45)
        MovementType.LOAN_GIVEN -> Color(0xFF2D65B5)
        MovementType.LOAN_PAYMENT_RECEIVED -> Color(0xFF6A3FB8)
        MovementType.ADJUSTMENT -> Color(0xFF5E5E5E)
        MovementType.TRANSFER -> Color(0xFF9A6A2F)
    }
}
