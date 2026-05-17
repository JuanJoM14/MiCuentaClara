package com.micuentaclara.presentation.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.micuentaclara.data.entity.MovementEntity
import com.micuentaclara.presentation.components.MovementCard

@Composable
fun MovementsScreen(
    movements: List<MovementEntity>,
    onEditAmount: (Long, Double) -> Unit,
    onDelete: (Long) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text("Historial de movimientos", style = MaterialTheme.typography.headlineSmall)
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(movements, key = { it.id }) { movement ->
                MovementCard(
                    movement = movement,
                    amountLabel = "Valor",
                    balanceLabel = "Saldo después",
                    onEditAmount = onEditAmount,
                    onDelete = onDelete
                )
            }
        }
    }
}
