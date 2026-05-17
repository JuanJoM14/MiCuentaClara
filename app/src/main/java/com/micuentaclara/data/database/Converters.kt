package com.micuentaclara.data.database

import androidx.room.TypeConverter
import com.micuentaclara.domain.model.MovementType

class Converters {
    @TypeConverter
    fun fromMovementType(value: MovementType): String = value.name

    @TypeConverter
    fun toMovementType(value: String): MovementType = MovementType.valueOf(value)
}
