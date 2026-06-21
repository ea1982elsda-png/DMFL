package com.example.data.database

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.DimensioningRecord
import com.example.data.model.Professional
import com.example.data.model.SectorDef
import kotlinx.coroutines.flow.Flow

@Dao
interface SectorDao {
    @Query("SELECT * FROM sectors ORDER BY name ASC")
    fun getAllSectorsFlow(): Flow<List<SectorDef>>

    @Query("SELECT * FROM sectors ORDER BY name ASC")
    suspend fun getAllSectors(): List<SectorDef>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSector(sector: SectorDef)

    @Delete
    suspend fun deleteSector(sector: SectorDef)
}

@Dao
interface ProfessionalDao {
    @Query("SELECT * FROM professionals ORDER BY name ASC")
    fun getAllProfessionalsFlow(): Flow<List<Professional>>

    @Query("SELECT * FROM professionals WHERE sectorName = :sectorName ORDER BY name ASC")
    fun getProfessionalsBySectorFlow(sectorName: String): Flow<List<Professional>>

    @Query("SELECT * FROM professionals WHERE id = :id")
    suspend fun getProfessionalById(id: Int): Professional?

    @Query("SELECT * FROM professionals WHERE id IN (:ids)")
    suspend fun getProfessionalsByIds(ids: List<Int>): List<Professional>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProfessional(professional: Professional)

    @Update
    suspend fun updateProfessional(professional: Professional)

    @Delete
    suspend fun deleteProfessional(professional: Professional)
}

@Dao
interface DimensioningDao {
    @Query("SELECT * FROM dimensioning_records ORDER BY dateMillis DESC")
    fun getAllHistoryFlow(): Flow<List<DimensioningRecord>>

    @Query("SELECT * FROM dimensioning_records WHERE id = :id")
    suspend fun getRecordById(id: Int): DimensioningRecord?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecord(record: DimensioningRecord): Long

    @Delete
    suspend fun deleteRecord(record: DimensioningRecord)
}
