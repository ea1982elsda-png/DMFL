package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "sectors")
data class SectorDef(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String
)

@Entity(tableName = "professionals")
data class Professional(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val gender: String, // "Feminino", "Masculino", "Outro"
    val category: String, // "Enfermeiro", "Técnico de Enfermagem", "Auxiliar de Enfermagem"
    val sectorName: String, // Name of the sector they belong to
    val isActive: Boolean = true
)

@Entity(tableName = "dimensioning_records")
data class DimensioningRecord(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val sectorName: String,
    val dateMillis: Long,
    val shift: String, // "Manhã", "Tarde", "Noite", "Único"
    
    // Beds and their complexities encoded as: "BedName:Complexity|BedName:Complexity"
    // Complexities are: "Mínimo", "Intermediário", "Alta Dependência", "Semi-Intensivo", "Intensivo"
    val bedsEncoded: String,
    
    // Assigned professional IDs encoded as: "1|2|5"
    val assignedProfessionalIdsEncoded: String,
    
    val totalRequiredHours: Double,
    val recommendedNurses: Double,
    val recommendedTechs: Double,
    val isCofenCompliant: Boolean,
    val notes: String
)

data class Bed(
    val id: String, // e.g., "Leito 1"
    val complexity: String // "Mínimo", "Intermediário", "Alta Dependência", "Semi-Intensivo", "Intensivo"
) {
    companion object {
        fun encodeList(list: List<Bed>): String {
            return list.joinToString("|") { "${it.id}:${it.complexity}" }
        }

        fun decodeList(encoded: String): List<Bed> {
            if (encoded.isBlank()) return emptyList()
            return encoded.split("|").mapNotNull {
                val parts = it.split(":")
                if (parts.size == 2) {
                    Bed(parts[0], parts[1])
                } else null
            }
        }
    }
}
