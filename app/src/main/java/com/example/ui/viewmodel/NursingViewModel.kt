package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.model.Bed
import com.example.data.model.DimensioningRecord
import com.example.data.model.Professional
import com.example.data.model.SectorDef
import com.example.data.repository.NursingRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.math.ceil

class NursingViewModel(private val repository: NursingRepository) : ViewModel() {

    // Sectors from database
    val sectors: StateFlow<List<SectorDef>> = repository.allSectors
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // All professionals from database
    val professionals: StateFlow<List<Professional>> = repository.allProfessionals
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Sizing History
    val history: StateFlow<List<DimensioningRecord>> = repository.allHistory
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Current calculation states
    private val _selectedSector = MutableStateFlow("")
    val selectedSector = _selectedSector.asStateFlow()

    private val _selectedShift = MutableStateFlow("Manhã")
    val selectedShift = _selectedShift.asStateFlow()

    private val _activeBeds = MutableStateFlow<List<Bed>>(emptyList())
    val activeBeds = _activeBeds.asStateFlow()

    private val _assignedProfessionalIds = MutableStateFlow<Set<Int>>(emptySet())
    val assignedProfessionalIds = _assignedProfessionalIds.asStateFlow()

    private val _notes = MutableStateFlow("")
    val notes = _notes.asStateFlow()

    private val _isDarkMode = MutableStateFlow(false)
    val isDarkMode = _isDarkMode.asStateFlow()

    fun toggleDarkMode() {
        _isDarkMode.value = !_isDarkMode.value
    }

    // Initialize defaults when sectors are loaded
    init {
        viewModelScope.launch {
            sectors.collect { list ->
                if (list.isNotEmpty() && _selectedSector.value.isEmpty()) {
                    _selectedSector.value = list.first().name
                }
            }
        }
    }

    // Filter professionals by the currently selected sector
    val professionalsInSelectedSector: StateFlow<List<Professional>> = combine(
        professionals,
        _selectedSector
    ) { allProfs, secName ->
        allProfs.filter { it.sectorName == secName && it.isActive }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun selectSector(sector: String) {
        _selectedSector.value = sector
        // Reset assignments since we changed sector
        _assignedProfessionalIds.value = emptySet()
    }

    fun selectShift(shift: String) {
        _selectedShift.value = shift
    }

    fun setNotes(notes: String) {
        _notes.value = notes
    }

    // Bed operations
    fun addBed(id: String, complexity: String = "Mínimo") {
        val current = _activeBeds.value.toMutableList()
        // Prevent duplicate beds with exact same name/id
        if (current.none { it.id == id }) {
            current.add(Bed(id, complexity))
            _activeBeds.value = current
        }
    }

    fun removeBed(id: String) {
        _activeBeds.value = _activeBeds.value.filterNot { it.id == id }
    }

    fun updateBedComplexity(id: String, newComplexity: String) {
        _activeBeds.value = _activeBeds.value.map {
            if (it.id == id) it.copy(complexity = newComplexity) else it
        }
    }

    fun prefillBeds(count: Int, complexity: String) {
        val current = _activeBeds.value.toMutableList()
        var added = 0
        var index = current.size + 1
        while (added < count) {
            val bedName = "Leito $index"
            if (current.none { it.id == bedName }) {
                current.add(Bed(bedName, complexity))
                added++
            }
            index++
        }
        _activeBeds.value = current
    }

    fun clearBeds() {
        _activeBeds.value = emptyList()
        _assignedProfessionalIds.value = emptySet()
    }

    // Professional Assignments
    fun toggleProfessionalAssignment(profId: Int) {
        val current = _assignedProfessionalIds.value.toMutableSet()
        if (current.contains(profId)) {
            current.remove(profId)
        } else {
            current.add(profId)
        }
        _assignedProfessionalIds.value = current
    }

    // Real-time COFEN compliance metrics
    // Structure: (TotalHours, IdealNurses, IdealTechs)
    val cofenRequirements: StateFlow<CofenMetrics> = _activeBeds.map { beds ->
        var totalHours = 0.0
        var weightedNurses = 0.0
        var weightedTechs = 0.0

        beds.forEach { bed ->
            val ratio = when (bed.complexity) {
                "Mínimo" -> BedCOFENConfig(4.0, 1.0 / 6.0, 0.33)
                "Intermediário" -> BedCOFENConfig(5.6, 1.0 / 4.0, 0.33)
                "Alta Dependência" -> BedCOFENConfig(10.0, 1.0 / 2.4, 0.36)
                "Semi-Intensivo" -> BedCOFENConfig(10.0, 1.0 / 2.4, 0.42)
                "Intensivo" -> BedCOFENConfig(18.0, 1.0 / 1.33, 0.52)
                else -> BedCOFENConfig(4.0, 1.0 / 6.0, 0.33)
            }
            totalHours += ratio.hours
            
            // Raw staff contribution for this specific patient:
            val totalBedsCapacity = ratio.patientCapacityContribution
            val patientNurses = totalBedsCapacity * ratio.nursePercentage
            val patientTechs = totalBedsCapacity * (1.0 - ratio.nursePercentage)
            
            weightedNurses += patientNurses
            weightedTechs += patientTechs
        }

        // Round of to nearest ceiling for real physical people required on floor
        val recommendedNurses = ceil(weightedNurses)
        val recommendedTechs = ceil(weightedTechs)

        CofenMetrics(
            totalHours = totalHours,
            recommendedNurses = recommendedNurses.toInt(),
            recommendedTechs = recommendedTechs.toInt(),
            totalRecommended = (recommendedNurses + recommendedTechs).toInt()
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), CofenMetrics())

    // Active state of assigned professionals
    val assignedProfessionals: StateFlow<List<Professional>> = combine(
        professionals,
        _assignedProfessionalIds
    ) { list, ids ->
        list.filter { ids.contains(it.id) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Sector Management
    fun addSector(name: String) {
        viewModelScope.launch {
            repository.insertSector(SectorDef(name = name))
        }
    }

    fun deleteSector(sector: SectorDef) {
        viewModelScope.launch {
            repository.deleteSector(sector)
        }
    }

    // Professional Management
    fun addProfessional(name: String, gender: String, category: String, sector: String) {
        viewModelScope.launch {
            repository.insertProfessional(
                Professional(
                    name = name,
                    gender = gender,
                    category = category,
                    sectorName = sector
                )
            )
        }
    }

    fun deleteProfessional(professional: Professional) {
        viewModelScope.launch {
            repository.deleteProfessional(professional)
        }
    }

    // History Record saving
    fun saveDimensioning() {
        val beds = _activeBeds.value
        if (beds.isEmpty()) return

        val sector = _selectedSector.value
        val shift = _selectedShift.value
        val notesText = _notes.value
        
        val metrics = cofenRequirements.value
        val assignedIds = _assignedProfessionalIds.value
        
        // Count actual assigned staff
        val assignedProfs = assignedProfessionals.value
        val actualNurses = assignedProfs.count { it.category == "Enfermeiro" }
        val actualTechs = assignedProfs.count { it.category != "Enfermeiro" }
        
        val isCompliant = actualNurses >= metrics.recommendedNurses && actualTechs >= metrics.recommendedTechs

        val record = DimensioningRecord(
            title = "Sizing $sector - $shift",
            sectorName = sector,
            dateMillis = System.currentTimeMillis(),
            shift = shift,
            bedsEncoded = Bed.encodeList(beds),
            assignedProfessionalIdsEncoded = assignedIds.joinToString("|"),
            totalRequiredHours = metrics.totalHours,
            recommendedNurses = metrics.recommendedNurses.toDouble(),
            recommendedTechs = metrics.recommendedTechs.toDouble(),
            isCofenCompliant = isCompliant,
            notes = notesText
        )

        viewModelScope.launch {
            repository.insertRecord(record)
            // Reset sizing screen options
            clearBeds()
            _notes.value = ""
        }
    }

    fun deleteHistoryRecord(record: DimensioningRecord) {
        viewModelScope.launch {
            repository.deleteRecord(record)
        }
    }

    // --- Inverse Sizing (Dimensionamento por Profissionais) ---
    private val _availableNursesInput = MutableStateFlow(0)
    val availableNursesInput = _availableNursesInput.asStateFlow()

    private val _availableTechsInput = MutableStateFlow(0)
    val availableTechsInput = _availableTechsInput.asStateFlow()

    fun updateAvailableNurses(value: Int) {
        _availableNursesInput.value = if (value < 0) 0 else value
    }

    fun updateAvailableTechs(value: Int) {
        _availableTechsInput.value = if (value < 0) 0 else value
    }

    private val _syncWithChecklist = MutableStateFlow(true)
    val syncWithChecklist = _syncWithChecklist.asStateFlow()

    fun setSyncWithChecklist(sync: Boolean) {
        _syncWithChecklist.value = sync
    }

    // Current effective available staff
    val effectiveAvailableStaff: StateFlow<Pair<Int, Int>> = combine(
        assignedProfessionals,
        _syncWithChecklist,
        _availableNursesInput,
        _availableTechsInput
    ) { assigned, sync, manualNurses, manualTechs ->
        if (sync) {
            val nurses = assigned.count { it.category == "Enfermeiro" }
            val techs = assigned.count { it.category != "Enfermeiro" }
            Pair(nurses, techs)
        } else {
            Pair(manualNurses, manualTechs)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), Pair(0, 0))

    // Patient capacities based on available staff (how many patients the staff is qualified to handle of EACH class)
    val patientCapacities: StateFlow<UnitCapacity> = effectiveAvailableStaff.map { (nurses, techs) ->
        if (nurses == 0 && techs == 0) {
            UnitCapacity(0, 0, 0, 0, 0)
        } else {
            val minCap = if (nurses == 0) 0 else {
                val capN = (nurses.toDouble() / 0.055).toInt()
                val capT = if (techs == 0) 0 else (techs.toDouble() / 0.1117).toInt()
                if (techs == 0) (nurses * 6) else minOf(capN, capT)
            }

            val interCap = if (nurses == 0) 0 else {
                val capN = (nurses.toDouble() / 0.0825).toInt()
                val capT = if (techs == 0) 0 else (techs.toDouble() / 0.1675).toInt()
                if (techs == 0) (nurses * 4) else minOf(capN, capT)
            }

            val altaCap = if (nurses == 0) 0 else {
                val capN = (nurses.toDouble() / 0.1500).toInt()
                val capT = if (techs == 0) 0 else (techs.toDouble() / 0.2667).toInt()
                if (techs == 0) (nurses * 2) else minOf(capN, capT)
            }

            val semiCap = if (nurses == 0) 0 else {
                val capN = (nurses.toDouble() / 0.1750).toInt()
                val capT = if (techs == 0) 0 else (techs.toDouble() / 0.2417).toInt()
                if (techs == 0) (nurses * 2) else minOf(capN, capT)
            }

            val intensivoCap = if (nurses == 0) 0 else {
                val capN = (nurses.toDouble() / 0.3910).toInt()
                val capT = if (techs == 0) 0 else (techs.toDouble() / 0.3609).toInt()
                if (techs == 0) (nurses * 1) else minOf(capN, capT)
            }

            UnitCapacity(
                minimo = maxOf(0, minCap),
                intermediario = maxOf(0, interCap),
                altaDependencia = maxOf(0, altaCap),
                semiIntensivo = maxOf(0, semiCap),
                intensivo = maxOf(0, intensivoCap)
            )
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UnitCapacity(0, 0, 0, 0, 0))
}

data class UnitCapacity(
    val minimo: Int,
    val intermediario: Int,
    val altaDependencia: Int,
    val semiIntensivo: Int,
    val intensivo: Int
)

// COFEN configurations for a single patient complexity profile
data class BedCOFENConfig(
    val hours: Double,
    val patientCapacityContribution: Double, // Fraction of a full staff member needed (e.g. 1/6 of a person for Minimal Care)
    val nursePercentage: Double
)

data class CofenMetrics(
    val totalHours: Double = 0.0,
    val recommendedNurses: Int = 0,
    val recommendedTechs: Int = 0,
    val totalRecommended: Int = 0
)

class NursingViewModelFactory(private val repository: NursingRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(NursingViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return NursingViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
