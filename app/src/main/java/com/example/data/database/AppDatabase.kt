package com.example.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.model.DimensioningRecord
import com.example.data.model.Professional
import com.example.data.model.SectorDef
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(entities = [SectorDef::class, Professional::class, DimensioningRecord::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun sectorDao(): SectorDao
    abstract fun professionalDao(): ProfessionalDao
    abstract fun dimensioningDao(): DimensioningDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "nursing_dimensioning_db"
                )
                .addCallback(object : RoomDatabase.Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        super.onCreate(db)
                        // Pre-populate standard hospital wards / sectors
                        INSTANCE?.let { database ->
                            CoroutineScope(Dispatchers.IO).launch {
                                val sectorDao = database.sectorDao()
                                val standardSectors = listOf(
                                    "Clínica Médica",
                                    "Clínica Cirúrgica",
                                    "UTI Geral",
                                    "Pediatria",
                                    "Obstetrícia/Maternidade",
                                    "Pronto Socorro"
                                )
                                standardSectors.forEach { name ->
                                    sectorDao.insertSector(SectorDef(name = name))
                                }

                                // Pre-populate a couple of demo professionals so the app is instantly usable
                                val profDao = database.professionalDao()
                                profDao.insertProfessional(
                                    Professional(
                                        name = "Dr. Carlos Silva",
                                        gender = "Masculino",
                                        category = "Enfermeiro",
                                        sectorName = "UTI Geral"
                                    )
                                )
                                profDao.insertProfessional(
                                    Professional(
                                        name = "Dra. Ana Costa",
                                        gender = "Feminino",
                                        category = "Enfermeiro",
                                        sectorName = "Clínica Médica"
                                    )
                                )
                                profDao.insertProfessional(
                                    Professional(
                                        name = "Beatriz Mendes",
                                        gender = "Feminino",
                                        category = "Técnico de Enfermagem",
                                        sectorName = "Clínica Médica"
                                    )
                                )
                                profDao.insertProfessional(
                                    Professional(
                                        name = "Rodrigo Santos",
                                        gender = "Masculino",
                                        category = "Técnico de Enfermagem",
                                        sectorName = "UTI Geral"
                                    )
                                )
                            }
                        }
                    }
                })
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
