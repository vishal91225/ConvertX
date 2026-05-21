package com.convertx.app.data.local.dao

import androidx.room.*
import com.convertx.app.data.local.entity.CustomUnitEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CustomUnitDao {

    @Query("SELECT * FROM custom_units WHERE category = :category")
    fun getCustomUnitsForCategory(category: String): Flow<List<CustomUnitEntity>>

    @Query("SELECT * FROM custom_units")
    fun getAllCustomUnits(): Flow<List<CustomUnitEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCustomUnit(unit: CustomUnitEntity)

    @Query("DELETE FROM custom_units WHERE id = :id")
    suspend fun deleteCustomUnit(id: String)
}