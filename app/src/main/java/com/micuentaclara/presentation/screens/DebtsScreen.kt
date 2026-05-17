package com.micuentaclara.presentation.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.micuentaclara.domain.model.DebtItem
import com.micuentaclara.presentation.components.toCurrency

@Composable
fun DebtsScreen(
    debts: List<DebtItem>,
    onRegisterPayment: (String, Double) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text("Deudas pendientes", style = MaterialTheme.typography.headlineSmall)
        if (debts.isEmpty()) {
            Text("No hay personas con deuda pendiente")
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(debts, key = { it.personName }) { debt ->
                    var paymentText by remember(debt.personName) { mutableStateOf("") }
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(debt.personName, style = MaterialTheme.typography.titleMedium)
                            Text("Pendiente: ${debt.pendingAmount.toCurrency()}")
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = paymentText,
                                    onValueChange = { paymentText = it },
                                    label = { Text("Pago") },
                                    modifier = Modifier.weight(1f)
                                )
                                Button(onClick = {
                                    val value = paymentText.toDoubleOrNull() ?: 0.0
                                    if (value > 0.0) {
                                        onRegisterPayment(debt.personName, value)
                                        paymentText = ""
                                    }
                                }) {
                                    Text("Registrar")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
