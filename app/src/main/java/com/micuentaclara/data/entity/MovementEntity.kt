package com.micuentaclara.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.micuentaclara.domain.model.MovementType

@Entity(tableName = "movements")
data class MovementEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val date: Long,
    val type: MovementType,
    val amount: Double,
    val description: String,
    val category: String,
    val personName: String?,
    val paymentMethod: String,
    val confirmed: Boolean,
    val balanceAfter: Double,
    val notes: String,
    val createdAt: Long,
    val updatedAt: Long
)
