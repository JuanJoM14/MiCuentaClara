package com.micuentaclara.presentation.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.micuentaclara.domain.model.MovementType
import com.micuentaclara.domain.model.displayNameEs
import com.micuentaclara.presentation.components.getTodayDisplayDate
import com.micuentaclara.presentation.components.isFutureDate
import com.micuentaclara.presentation.components.parseDisplayDateToMillis

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddMovementScreen(
    initialType: MovementType = MovementType.EXPENSE,
    onSave: (Long, MovementType, Double, String, String, String?) -> Unit,
    onCancel: () -> Unit
) {
    var type by remember(initialType) { mutableStateOf(initialType) }
    var dateText by remember { mutableStateOf(getTodayDisplayDate()) }
    var dateError by remember { mutableStateOf<String?>(null) }
    var amount by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("") }
    var personName by remember { mutableStateOf("") }
    var expanded by remember { mutableStateOf(false) }

    val allowedMovementTypes = remember {
        listOf(
            MovementType.EXPENSE,
            MovementType.INCOME,
            MovementType.LOAN_GIVEN,
            MovementType.LOAN_PAYMENT_RECEIVED
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text("Agregar movimiento", style = MaterialTheme.typography.headlineSmall)

        ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }) {
            OutlinedTextField(
                value = type.displayNameEs(),
                onValueChange = {},
                readOnly = true,
                label = { Text("Tipo") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                modifier = Modifier
                    .menuAnchor()
                    .fillMaxWidth()
            )
            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                allowedMovementTypes.forEach { item ->
                    DropdownMenuItem(
                        text = { Text(item.displayNameEs()) },
                        onClick = {
                            type = item
                            expanded = false
                        }
                    )
                }
            }
        }

        OutlinedTextField(
            value = dateText,
            onValueChange = {
                dateText = it
                dateError = null
            },
            label = { Text("Fecha") },
            placeholder = { Text("dd/MM/yyyy") },
            isError = dateError != null,
            supportingText = {
                if (dateError != null) {
                    Text(dateError!!)
                }
            },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(value = amount, onValueChange = { amount = it }, label = { Text("Valor") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Descripcion") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = category, onValueChange = { category = it }, label = { Text("Categoria") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = personName, onValueChange = { personName = it }, label = { Text("Persona (opcional)") }, modifier = Modifier.fillMaxWidth())

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TextButton(onClick = onCancel) { Text("Cancelar") }
            Button(onClick = {
                val parsedAmount = amount.toDoubleOrNull() ?: 0.0
                val trimmedDate = dateText.trim()
                val parsedDateMillis = parseDisplayDateToMillis(trimmedDate)

                if (trimmedDate.isBlank() || parsedDateMillis == null) {
                    dateError = "Ingresa una fecha válida con formato dd/MM/yyyy."
                    return@Button
                }

                if (isFutureDate(trimmedDate)) {
                    dateError = "La fecha no puede ser futura."
                    return@Button
                }

                if (parsedAmount != 0.0) {
                    onSave(
                        parsedDateMillis,
                        type,
                        parsedAmount,
                        description.ifBlank { "Sin descripcion" },
                        category.ifBlank { "General" },
                        personName
                    )
                }
            }) {
                Text("Guardar")
            }
        }
    }
}
