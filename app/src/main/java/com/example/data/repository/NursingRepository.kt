package com.example.data.repository

import com.example.data.database.DimensioningDao
import com.example.data.database.ProfessionalDao
import com.example.data.database.SectorDao
import com.example.data.model.DimensioningRecord
import com.example.data.model.Professional
import com.example.data.model.SectorDef
import kotlinx.coroutines.flow.Flow

class NursingRepository(
    private val sectorDao: SectorDao,
    private val professionalDao: ProfessionalDao,
    private val dimensioningDao: DimensioningDao
) {
    // Sectors
    val allSectors: Flow<List<SectorDef>> = sectorDao.getAllSectorsFlow()
    
    suspend fun insertSector(sector: SectorDef) {
        sectorDao.insertSector(sector)
    }

    suspend fun deleteSector(sector: SectorDef) {
        sectorDao.deleteSector(sector)
    }

    // Professionals
    val allProfessionals: Flow<List<Professional>> = professionalDao.getAllProfessionalsFlow()

    fun getProfessionalsBySector(sectorName: String): Flow<List<Professional>> {
        return professionalDao.getProfessionalsBySectorFlow(sectorName)
    }

    suspend fun insertProfessional(professional: Professional) {
        professionalDao.insertProfessional(professional)
    }

    suspend fun updateProfessional(professional: Professional) {
        professionalDao.updateProfessional(professional)
    }

    suspend fun deleteProfessional(professional: Professional) {
        professionalDao.deleteProfessional(professional)
    }

    suspend fun getProfessionalsByIds(ids: List<Int>): List<Professional> {
        return professionalDao.getProfessionalsByIds(ids)
    }

    // Dimensioning Records
    val allHistory: Flow<List<DimensioningRecord>> = dimensioningDao.getAllHistoryFlow()

    suspend fun getRecordById(id: Int): DimensioningRecord? {
        return dimensioningDao.getRecordById(id)
    }

    suspend fun insertRecord(record: DimensioningRecord): Long {
        return dimensioningDao.insertRecord(record)
    }

    suspend fun deleteRecord(record: DimensioningRecord) {
        dimensioningDao.deleteRecord(record)
    }
}
