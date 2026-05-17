package com.micuentaclara.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.micuentaclara.data.entity.MovementEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MovementDao {
    @Query("SELECT * FROM movements ORDER BY (date / 86400000) DESC, createdAt DESC, id DESC")
    fun observeMovementsDesc(): Flow<List<MovementEntity>>

    @Query("SELECT * FROM movements ORDER BY (date / 86400000) ASC, createdAt ASC, id ASC")
    suspend fun getMovementsAsc(): List<MovementEntity>

    @Insert
    suspend fun insert(movement: MovementEntity): Long

    @Update
    suspend fun update(movement: MovementEntity)

    @Delete
    suspend fun delete(movement: MovementEntity)

    @Query("SELECT * FROM movements WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): MovementEntity?
}
