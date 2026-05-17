package com.micuentaclara.domain.model

import com.micuentaclara.data.entity.MovementEntity

data class DashboardData(
    val currentBalance: Double,
    val totalReceivable: Double,
    val estimatedTotal: Double,
    val recentMovements: List<MovementEntity>
)
