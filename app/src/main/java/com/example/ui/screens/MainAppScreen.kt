package com.example.ui.screens

import android.content.Context
import android.content.Intent
import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.foundation.Canvas
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.Bed
import com.example.data.model.DimensioningRecord
import com.example.data.model.Professional
import com.example.data.model.SectorDef
import com.example.ui.viewmodel.NursingViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAppScreen(
    viewModel: NursingViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val sectors by viewModel.sectors.collectAsStateWithLifecycle()
    val professionals by viewModel.professionals.collectAsStateWithLifecycle()
    val history by viewModel.history.collectAsStateWithLifecycle()

    val selectedSector by viewModel.selectedSector.collectAsStateWithLifecycle()
    val selectedShift by viewModel.selectedShift.collectAsStateWithLifecycle()
    val activeBeds by viewModel.activeBeds.collectAsStateWithLifecycle()
    val assignedIds by viewModel.assignedProfessionalIds.collectAsStateWithLifecycle()
    val metrics by viewModel.cofenRequirements.collectAsStateWithLifecycle()
    val assignedProfs by viewModel.assignedProfessionals.collectAsStateWithLifecycle()
    val notes by viewModel.notes.collectAsStateWithLifecycle()
    val sectorProfs by viewModel.professionalsInSelectedSector.collectAsStateWithLifecycle()

    val isDarkMode by viewModel.isDarkMode.collectAsStateWithLifecycle()
    val syncWithChecklist by viewModel.syncWithChecklist.collectAsStateWithLifecycle()
    val availableNursesInput by viewModel.availableNursesInput.collectAsStateWithLifecycle()
    val availableTechsInput by viewModel.availableTechsInput.collectAsStateWithLifecycle()
    val patientCapacities by viewModel.patientCapacities.collectAsStateWithLifecycle()
    val effectiveAvailableStaff by viewModel.effectiveAvailableStaff.collectAsStateWithLifecycle()

    var activeTab by remember { mutableStateOf(0) } // 0: Dimensionamento, 1: Profissionais, 2: Setores, 3: Histórico

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        brush = Brush.linearGradient(
                            colors = listOf(Color(0xFF006A6A), Color(0xFF004F4F))
                        ),
                        shape = RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp)
                    )
                    .statusBarsPadding()
                    .padding(start = 24.dp, end = 24.dp, top = 20.dp, bottom = 24.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Dimensionamento Fácil",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                fontSize = 21.sp,
                                letterSpacing = (-0.5).sp
                            )
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "RESOLUÇÃO COFEN 543/2017",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = Color(0xFFE2F1F1),
                                letterSpacing = 1.1.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        IconButton(
                            onClick = { viewModel.toggleDarkMode() },
                            modifier = Modifier
                                .size(40.dp)
                                .background(Color.White.copy(alpha = 0.15f), CircleShape)
                        ) {
                            Text(
                                text = if (isDarkMode) "☀️" else "🌙",
                                fontSize = 18.sp
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .background(Color.White.copy(alpha = 0.2f), CircleShape)
                                .border(1.dp, Color.White.copy(alpha = 0.3f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "DF",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            }
        },
        bottomBar = {
            NavigationBar(
                windowInsets = WindowInsets.navigationBars,
                containerColor = MaterialTheme.colorScheme.surface
            ) {
                NavigationBarItem(
                    selected = activeTab == 0,
                    onClick = { activeTab = 0 },
                    icon = { Icon(Icons.Default.CheckCircle, contentDescription = "Sizing") },
                    label = { Text("Dimensionar", overflow = TextOverflow.Ellipsis, maxLines = 1) },
                    modifier = Modifier.testTag("nav_tab_sizing")
                )
                NavigationBarItem(
                    selected = activeTab == 1,
                    onClick = { activeTab = 1 },
                    icon = { Icon(Icons.Default.Person, contentDescription = "Professionals") },
                    label = { Text("Profissionais", overflow = TextOverflow.Ellipsis, maxLines = 1) },
                    modifier = Modifier.testTag("nav_tab_professionals")
                )
                NavigationBarItem(
                    selected = activeTab == 2,
                    onClick = { activeTab = 2 },
                    icon = { Icon(Icons.Default.LocationOn, contentDescription = "Sectors") },
                    label = { Text("Setores", overflow = TextOverflow.Ellipsis, maxLines = 1) },
                    modifier = Modifier.testTag("nav_tab_sectors")
                )
                NavigationBarItem(
                    selected = activeTab == 3,
                    onClick = { activeTab = 3 },
                    icon = { Icon(Icons.Default.List, contentDescription = "History") },
                    label = { Text("Histórico", overflow = TextOverflow.Ellipsis, maxLines = 1) },
                    modifier = Modifier.testTag("nav_tab_history")
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            when (activeTab) {
                0 -> DimensioningTab(
                    selectedSector = selectedSector,
                    selectedShift = selectedShift,
                    sectors = sectors,
                    activeBeds = activeBeds,
                    metrics = metrics,
                    profsInSector = sectorProfs,
                    assignedIds = assignedIds,
                    assignedProfs = assignedProfs,
                    notes = notes,
                    onSelectSector = { viewModel.selectSector(it) },
                    onSelectShift = { viewModel.selectShift(it) },
                    onAddBed = { id, complexity -> viewModel.addBed(id, complexity) },
                    onRemoveBed = { viewModel.removeBed(it) },
                    onUpdateBedComplexity = { id, complexity -> viewModel.updateBedComplexity(id, complexity) },
                    onPrefillBeds = { count, comp -> viewModel.prefillBeds(count, comp) },
                    onToggleProfAssignment = { viewModel.toggleProfessionalAssignment(it) },
                    onSetNotes = { viewModel.setNotes(it) },
                    onSave = { viewModel.saveDimensioning() },
                    onClear = { viewModel.clearBeds() },
                    syncWithChecklist = syncWithChecklist,
                    availableNursesInput = availableNursesInput,
                    availableTechsInput = availableTechsInput,
                    patientCapacities = patientCapacities,
                    effectiveAvailableStaff = effectiveAvailableStaff,
                    onSetSyncWithChecklist = { viewModel.setSyncWithChecklist(it) },
                    onUpdateAvailableNurses = { viewModel.updateAvailableNurses(it) },
                    onUpdateAvailableTechs = { viewModel.updateAvailableTechs(it) }
                )
                1 -> ProfessionalsTab(
                    professionals = professionals,
                    sectors = sectors,
                    onAddProfessional = { name, gender, cat, sec -> viewModel.addProfessional(name, gender, cat, sec) },
                    onDeleteProfessional = { viewModel.deleteProfessional(it) }
                )
                2 -> SectorsTab(
                    sectors = sectors,
                    professionals = professionals,
                    onAddSector = { viewModel.addSector(it) },
                    onDeleteSector = { viewModel.deleteSector(it) }
                )
                3 -> HistoryTab(
                    history = history,
                    professionals = professionals,
                    onDeleteHistory = { viewModel.deleteHistoryRecord(it) },
                    context = context
                )
            }
        }
    }
}

@Composable
fun DimensioningTab(
    selectedSector: String,
    selectedShift: String,
    sectors: List<SectorDef>,
    activeBeds: List<Bed>,
    metrics: com.example.ui.viewmodel.CofenMetrics,
    profsInSector: List<Professional>,
    assignedIds: Set<Int>,
    assignedProfs: List<Professional>,
    notes: String,
    onSelectSector: (String) -> Unit,
    onSelectShift: (String) -> Unit,
    onAddBed: (String, String) -> Unit,
    onRemoveBed: (String) -> Unit,
    onUpdateBedComplexity: (String, String) -> Unit,
    onPrefillBeds: (Int, String) -> Unit,
    onToggleProfAssignment: (Int) -> Unit,
    onSetNotes: (String) -> Unit,
    onSave: () -> Unit,
    onClear: () -> Unit,
    syncWithChecklist: Boolean,
    availableNursesInput: Int,
    availableTechsInput: Int,
    patientCapacities: com.example.ui.viewmodel.UnitCapacity,
    effectiveAvailableStaff: Pair<Int, Int>,
    onSetSyncWithChecklist: (Boolean) -> Unit,
    onUpdateAvailableNurses: (Int) -> Unit,
    onUpdateAvailableTechs: (Int) -> Unit
) {
    var showAddBedDialog by remember { mutableStateOf(false) }
    var showPrefillDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Step 1: Base Configuration
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    SleekSectionHeader(title = "1. Configuração do Plantão")
                    Spacer(modifier = Modifier.height(12.dp))

                    Text("Selecione o Setor:", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                    if (sectors.isEmpty()) {
                        Text(
                            "Nenhum setor cadastrado. Vá na aba \"Setores\" para adicionar.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.padding(vertical = 4.dp)
                        )
                    } else {
                        var expandedSectorDropdown by remember { mutableStateOf(false) }
                        Box(modifier = Modifier.fillMaxWidth()) {
                            OutlinedButton(
                                onClick = { expandedSectorDropdown = true },
                                modifier = Modifier.fillMaxWidth().testTag("dropdown_sector_trigger")
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = selectedSector.ifEmpty { "Selecionar Setor" },
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                                }
                            }
                            DropdownMenu(
                                expanded = expandedSectorDropdown,
                                onDismissRequest = { expandedSectorDropdown = false },
                                modifier = Modifier.fillMaxWidth(0.9f)
                            ) {
                                sectors.forEach { sec ->
                                    DropdownMenuItem(
                                        text = { Text(sec.name) },
                                        onClick = {
                                            onSelectSector(sec.name)
                                            expandedSectorDropdown = false
                                        }
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text("Turno / Período:", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(4.dp))
                    val shifts = listOf("Manhã", "Tarde", "Noite", "Único")
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        shifts.forEach { s ->
                            val isSelected = selectedShift == s
                            FilterChip(
                                selected = isSelected,
                                onClick = { onSelectShift(s) },
                                label = { Text(s) },
                                modifier = Modifier.weight(1f).testTag("chip_shift_$s")
                            )
                        }
                    }
                }
            }
        }

        // Step 2: Bed / Patients allocation
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SleekSectionHeader(title = "2. Leitos e Complexidades", modifier = Modifier.weight(1f))
                        Badge(containerColor = MaterialTheme.colorScheme.primaryContainer) {
                            Text(
                                "${activeBeds.size} Ativos",
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { showAddBedDialog = true },
                            modifier = Modifier.weight(1f).testTag("add_single_bed_btn"),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Leito", fontSize = 12.sp)
                        }

                        Button(
                            onClick = { showPrefillDialog = true },
                            modifier = Modifier.weight(1.2f).testTag("prefill_beds_btn"),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Criar Lote", fontSize = 12.sp)
                        }

                        OutlinedButton(
                            onClick = { onClear() },
                            modifier = Modifier.weight(0.9f).testTag("clear_beds_btn"),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)
                        ) {
                            Icon(Icons.Default.Clear, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Limpar", fontSize = 12.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    if (activeBeds.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(100.dp)
                                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(8.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                "Nenhum leito distribuído.\nAdicione leitos e defina as complexidades.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.outline,
                                textAlign = TextAlign.Center
                            )
                        }
                    } else {
                        // Table layout or list of beds
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            activeBeds.forEach { bed ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .border(
                                            1.dp,
                                            MaterialTheme.colorScheme.outlineVariant,
                                            RoundedCornerShape(8.dp)
                                        )
                                        .padding(8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1.5f)
                                    ) {
                                        Icon(
                                            Icons.Default.Info,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.secondary,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = bed.id,
                                            fontWeight = FontWeight.Bold,
                                            style = MaterialTheme.typography.bodyMedium
                                        )
                                    }

                                    // Complexity picker spinner/menu
                                    var complexityExpanded by remember { mutableStateOf(false) }
                                    val complexities = listOf("Mínimo", "Intermediário", "Alta Dependência", "Semi-Intensivo", "Intensivo")
                                    val colorIndex = when (bed.complexity) {
                                        "Mínimo" -> MaterialTheme.colorScheme.primary
                                        "Intermediário" -> Color(0xFF0288D1)
                                        "Alta Dependência" -> Color(0xFFFBC02D)
                                        "Semi-Intensivo" -> Color(0xFFF57C00)
                                        "Intensivo" -> Color(0xFFD32F2F)
                                        else -> MaterialTheme.colorScheme.outline
                                    }

                                    Box(modifier = Modifier.weight(2.5f), contentAlignment = Alignment.CenterEnd) {
                                        SuggestionChip(
                                            onClick = { complexityExpanded = true },
                                            label = { Text(bed.complexity) },
                                            colors = SuggestionChipDefaults.suggestionChipColors(
                                                labelColor = colorIndex
                                            ),
                                            icon = {
                                                Box(
                                                    modifier = Modifier
                                                        .size(8.dp)
                                                        .background(colorIndex, CircleShape)
                                                )
                                            },
                                            modifier = Modifier.testTag("bed_comp_${bed.id}")
                                        )

                                        DropdownMenu(
                                            expanded = complexityExpanded,
                                            onDismissRequest = { complexityExpanded = false }
                                        ) {
                                            complexities.forEach { comp ->
                                                DropdownMenuItem(
                                                    text = { Text(comp) },
                                                    onClick = {
                                                        onUpdateBedComplexity(bed.id, comp)
                                                        complexityExpanded = false
                                                    }
                                                )
                                            }
                                        }
                                    }

                                    IconButton(
                                        onClick = { onRemoveBed(bed.id) },
                                        modifier = Modifier.weight(0.5f).testTag("delete_bed_${bed.id}")
                                    ) {
                                        Icon(Icons.Default.Delete, contentDescription = "Remover leito", tint = MaterialTheme.colorScheme.error)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Complexity Distribution Donut Chart
        item {
            ComplexityDonutChart(
                activeBeds = activeBeds,
                modifier = Modifier.padding(vertical = 8.dp)
            )
        }

        // Step 3: Required staff based on COFEN Calculations vs. Current staff
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.2f)
                ),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    SleekSectionHeader(title = "3. Cálculo Requerido (COFEN 543/17)")
                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Horas Assistenciais Necessárias:", style = MaterialTheme.typography.bodyMedium)
                        Text(
                            "${String.format("%.1f", metrics.totalHours)} horas",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    Divider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                    Spacer(modifier = Modifier.height(6.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Enfermeiros Necessários (Mín):", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                            Text("Média proporcional", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.outline)
                        }
                        Text(
                            "${metrics.recommendedNurses} Enf",
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Técnicos/Auxiliares (Mín):", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                            Text("Média proporcional", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.outline)
                        }
                        Text(
                            "${metrics.recommendedTechs} Téc/Aux",
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Divider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Total Mínimo Escala:", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                        Text(
                            "${metrics.totalRecommended} Profissionais",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }

        // Step 4: Scale Distribution & Assigning specific active professionals
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    SleekSectionHeader(title = "4. Distribuição da Escala de Profissionais")
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Marque quem está escalado neste plantão ($selectedSector)",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.outline
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    if (profsInSector.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(80.dp)
                                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(8.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                "Nenhum profissional ativo para este setor.\nCadastre profissionais na aba \"Profissionais\".",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.outline,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(8.dp)
                            )
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            profsInSector.forEach { prof ->
                                val isAssigned = assignedIds.contains(prof.id)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(
                                            if (isAssigned) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
                                            else Color.Transparent
                                        )
                                        .clickable { onToggleProfAssignment(prof.id) }
                                        .border(
                                            1.dp,
                                            if (isAssigned) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                                            RoundedCornerShape(8.dp)
                                        )
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                        Box(
                                            modifier = Modifier
                                                .size(36.dp)
                                                .background(
                                                    when (prof.gender) {
                                                        "Feminino" -> Color(0xFFFCE4EC)
                                                        "Masculino" -> Color(0xFFE3F2FD)
                                                        else -> Color(0xFFEDE7F6)
                                                    },
                                                    CircleShape
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = when (prof.gender) {
                                                    "Feminino" -> "‍♀"
                                                    "Masculino" -> "‍♂"
                                                    else -> "🧑"
                                                },
                                                fontSize = 18.sp
                                            )
                                        }

                                        Spacer(modifier = Modifier.width(12.dp))

                                        Column {
                                            Text(
                                                text = prof.name,
                                                fontWeight = FontWeight.Bold,
                                                style = MaterialTheme.typography.bodyMedium
                                            )
                                            Text(
                                                text = "${prof.category} (${prof.gender})",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.outline
                                            )
                                        }
                                    }

                                    Checkbox(
                                        checked = isAssigned,
                                        onCheckedChange = { onToggleProfAssignment(prof.id) },
                                        modifier = Modifier.testTag("checkbox_assign_${prof.id}")
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Check COFEN Compliance Status
        item {
            val assignedNursesCount = assignedProfs.count { it.category == "Enfermeiro" }
            val assignedTechsCount = assignedProfs.count { it.category != "Enfermeiro" }
            
            val isNurseOk = assignedNursesCount >= metrics.recommendedNurses
            val isTechOk = assignedTechsCount >= metrics.recommendedTechs
            val totalAssigned = assignedProfs.size
            
            val complianceStatus = isNurseOk && isTechOk && totalAssigned >= metrics.totalRecommended && activeBeds.isNotEmpty()
            
            val alertColor = if (complianceStatus) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.error
            val alertBg = if (complianceStatus) Color(0xFFE8F5E9) else Color(0xFFFFEBEE)

            Card(
                modifier = Modifier.fillMaxWidth().testTag("compliance_dashboard_card"),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = alertBg),
                border = BorderStroke(1.dp, alertColor.copy(alpha = 0.5f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = if (complianceStatus) Icons.Default.CheckCircle else Icons.Default.Warning,
                            contentDescription = null,
                            tint = alertColor
                        )
                        Text(
                            text = if (complianceStatus) "ESCALA EM CONFORMIDADE (COFEN)" else "DÉFICIT NA ESCALA DETECTADO",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = alertColor
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Nurses coverage Card
                        Card(
                            modifier = Modifier.weight(1f),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Column(
                                modifier = Modifier.padding(8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text("Enfermeiros", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        "$assignedNursesCount",
                                        fontWeight = FontWeight.Bold,
                                        color = if (isNurseOk) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.error,
                                        style = MaterialTheme.typography.bodyLarge
                                    )
                                    Text(
                                        " / ${metrics.recommendedNurses}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.outline
                                    )
                                }
                                Text(
                                    text = if (isNurseOk) "OK" else "Falta ${metrics.recommendedNurses - assignedNursesCount}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isNurseOk) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.error
                                )
                            }
                        }

                        // Techs / Aux coverage Card
                        Card(
                            modifier = Modifier.weight(1f),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Column(
                                modifier = Modifier.padding(8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text("Téc & Auxiliares", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        "$assignedTechsCount",
                                        fontWeight = FontWeight.Bold,
                                        color = if (isTechOk) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.error,
                                        style = MaterialTheme.typography.bodyLarge
                                    )
                                    Text(
                                        " / ${metrics.recommendedTechs}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.outline
                                    )
                                }
                                Text(
                                    text = if (isTechOk) "OK" else "Falta ${metrics.recommendedTechs - assignedTechsCount}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isTechOk) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }

                    // Gêneros representação
                    val females = assignedProfs.count { it.gender == "Feminino" }
                    val males = assignedProfs.count { it.gender == "Masculino" }
                    val others = totalAssigned - females - males
                    if (totalAssigned > 0) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Gêneros Escalados: Feminino: $females | Masculino: $males" + (if (others > 0) " | Outro: $others" else ""),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Feature: Sizing/Capacities based on Available Staff
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.15f)
                ),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.3f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    SleekSectionHeader(title = "Cálculo Inverso: Capacidade de Pacientes")
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Quantos pacientes esta equipe profissional suporta conforme a Resolução COFEN 543/2017.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.outline
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Sync toggle
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Usar profissionais do plantão marcado:",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold
                        )
                        Switch(
                            checked = syncWithChecklist,
                            onCheckedChange = { onSetSyncWithChecklist(it) },
                            modifier = Modifier.testTag("inverse_sync_switch")
                        )
                    }

                    // If manual, show controls
                    if (!syncWithChecklist) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            // Nurses adjuster
                            Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("Enfermeiros:", style = MaterialTheme.typography.labelMedium)
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    IconButton(
                                        onClick = { onUpdateAvailableNurses(availableNursesInput - 1) },
                                        modifier = Modifier
                                            .size(32.dp)
                                            .background(MaterialTheme.colorScheme.surfaceVariant, CircleShape)
                                    ) {
                                        Text("-", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    Text(
                                        "$availableNursesInput",
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontWeight = FontWeight.Bold
                                    )
                                    IconButton(
                                        onClick = { onUpdateAvailableNurses(availableNursesInput + 1) },
                                        modifier = Modifier
                                            .size(32.dp)
                                            .background(MaterialTheme.colorScheme.surfaceVariant, CircleShape)
                                    ) {
                                        Text("+", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }

                            // Techs adjuster
                            Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("Técnicos/Auxiliares:", style = MaterialTheme.typography.labelMedium)
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    IconButton(
                                        onClick = { onUpdateAvailableTechs(availableTechsInput - 1) },
                                        modifier = Modifier
                                            .size(32.dp)
                                            .background(MaterialTheme.colorScheme.surfaceVariant, CircleShape)
                                    ) {
                                        Text("-", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    Text(
                                        "$availableTechsInput",
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontWeight = FontWeight.Bold
                                    )
                                    IconButton(
                                        onClick = { onUpdateAvailableTechs(availableTechsInput + 1) },
                                        modifier = Modifier
                                            .size(32.dp)
                                            .background(MaterialTheme.colorScheme.surfaceVariant, CircleShape)
                                    ) {
                                        Text("+", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                        }
                    } else {
                        // Show sync message
                        val effNurses = effectiveAvailableStaff.first
                        val effTechs = effectiveAvailableStaff.second
                        Spacer(modifier = Modifier.height(4.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                                .padding(8.dp)
                        ) {
                            Text(
                                text = "Equipe do plantão sincronizada: $effNurses Enfermeiro(s) e $effTechs Técnico(s)",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Capacidade Máxima de Internação por Categoria:",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    // Capacities List
                    val effNurses = effectiveAvailableStaff.first
                    if (effNurses == 0) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(60.dp)
                                .background(MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.1f), RoundedCornerShape(8.dp))
                                .border(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.2f), RoundedCornerShape(8.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                "É necessária a presença de pelo menos 1 Enfermeiro para dimensionar a unidade.",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.error,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 8.dp)
                            )
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            CapacityRow(title = "Cuidado Mínimo", capacity = patientCapacities.minimo, tintColor = Color(0xFF0D9488))
                            CapacityRow(title = "Cuidado Intermediário", capacity = patientCapacities.intermediario, tintColor = Color(0xFF2563EB))
                            CapacityRow(title = "Alta Dependência", capacity = patientCapacities.altaDependencia, tintColor = Color(0xFFD97706))
                            CapacityRow(title = "Cuidado Semi-Intensivo", capacity = patientCapacities.semiIntensivo, tintColor = Color(0xFF7C3AED))
                            CapacityRow(title = "Cuidado Intensivo", capacity = patientCapacities.intensivo, tintColor = Color(0xFFDC2626))
                        }
                    }
                }
            }
        }

        // Save & notes Area
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    SleekSectionHeader(title = "5. Observações do Plantão")
                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = notes,
                        onValueChange = { onSetNotes(it) },
                        modifier = Modifier.fillMaxWidth().height(80.dp).testTag("field_sizing_notes"),
                        placeholder = { Text("Ocorrências, observação da escala, observações de férias...", fontSize = 12.sp) }
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = { onSave() },
                        enabled = activeBeds.isNotEmpty() && selectedSector.isNotEmpty(),
                        modifier = Modifier.fillMaxWidth().testTag("save_sizing_btn"),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Icon(Icons.Default.Check, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Salvar e Registrar Histórico", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    // Dialog: Add Single Bed
    if (showAddBedDialog) {
        var bedNameInput by remember { mutableStateOf("") }
        var selectedComp by remember { mutableStateOf("Mínimo") }
        val complexities = listOf("Mínimo", "Intermediário", "Alta Dependência", "Semi-Intensivo", "Intensivo")

        AlertDialog(
            onDismissRequest = { showAddBedDialog = false },
            title = { Text("Adicionar Leito Individual") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = bedNameInput,
                        onValueChange = { bedNameInput = it },
                        label = { Text("Número/Identificador do Leito") },
                        placeholder = { Text("Ex: Leito 101, Isolamento B") },
                        modifier = Modifier.fillMaxWidth().testTag("input_bed_id")
                    )

                    Text("Complexidade do Paciente:", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall)

                    complexities.forEach { comp ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selectedComp = comp }
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = selectedComp == comp,
                                onClick = { selectedComp = comp },
                                modifier = Modifier.testTag("radio_comp_$comp")
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(comp)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val finalName = bedNameInput.ifBlank { "Leito ${activeBeds.size + 1}" }
                        onAddBed(finalName, selectedComp)
                        showAddBedDialog = false
                    },
                    modifier = Modifier.testTag("confirm_add_bed")
                ) {
                    Text("Adicionar")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddBedDialog = false }) {
                    Text("Cancelar")
                }
            }
        )
    }

    // Dialog: Prefill Batch Beds
    if (showPrefillDialog) {
        var qtyInput by remember { mutableStateOf("5") }
        var selectedComp by remember { mutableStateOf("Mínimo") }
        val complexities = listOf("Mínimo", "Intermediário", "Alta Dependência", "Semi-Intensivo", "Intensivo")

        AlertDialog(
            onDismissRequest = { showPrefillDialog = false },
            title = { Text("Gerar Lote de Leitos") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Gere múltiplos leitos sequenciais de uma vez com a mesma complexidade.", style = MaterialTheme.typography.bodySmall)

                    OutlinedTextField(
                        value = qtyInput,
                        onValueChange = { qtyInput = it },
                        label = { Text("Quantidade de Leitos") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth().testTag("input_batch_qty")
                    )

                    Text("Complexidade do Lote:", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall)

                    complexities.forEach { comp ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selectedComp = comp }
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = selectedComp == comp,
                                onClick = { selectedComp = comp }
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(comp)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val count = qtyInput.toIntOrNull() ?: 5
                        onPrefillBeds(count, selectedComp)
                        showPrefillDialog = false
                    },
                    modifier = Modifier.testTag("confirm_batch_bed")
                ) {
                    Text("Gerar Lote")
                }
            },
            dismissButton = {
                TextButton(onClick = { showPrefillDialog = false }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@Composable
fun ProfessionalsTab(
    professionals: List<Professional>,
    sectors: List<SectorDef>,
    onAddProfessional: (String, String, String, String) -> Unit,
    onDeleteProfessional: (Professional) -> Unit
) {
    var showAddDialog by remember { mutableStateOf(false) }
    var filterSectorName by remember { mutableStateOf("Todos") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "Banco de Profissionais",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Button(
                onClick = { showAddDialog = true },
                modifier = Modifier.testTag("add_professional_fab")
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(modifier = Modifier.width(4.dp))
                Text("Novo")
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Sector Filter Row
        Text("Filtrar por Setor:", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(4.dp))
        var filterDropdownExpanded by remember { mutableStateOf(false) }

        Box(modifier = Modifier.fillMaxWidth()) {
            OutlinedButton(
                onClick = { filterDropdownExpanded = true },
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(filterSectorName)
                    Icon(Icons.Default.List, contentDescription = null)
                }
            }

            DropdownMenu(
                expanded = filterDropdownExpanded,
                onDismissRequest = { filterDropdownExpanded = false },
                modifier = Modifier.fillMaxWidth(0.9f)
            ) {
                DropdownMenuItem(
                    text = { Text("Todos") },
                    onClick = {
                        filterSectorName = "Todos"
                        filterDropdownExpanded = false
                    }
                )
                sectors.forEach { sec ->
                    DropdownMenuItem(
                        text = { Text(sec.name) },
                        onClick = {
                            filterSectorName = sec.name
                            filterDropdownExpanded = false
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        val displayedProfs = if (filterSectorName == "Todos") professionals else professionals.filter { it.sectorName == filterSectorName }

        if (displayedProfs.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "Nenhum profissional cadastrado para o filtro selecionado.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.outline,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(displayedProfs) { prof ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(8.dp))
                            .background(MaterialTheme.colorScheme.surface)
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .background(
                                        when (prof.gender) {
                                            "Feminino" -> Color(0xFFFCE4EC)
                                            "Masculino" -> Color(0xFFE3F2FD)
                                            else -> Color(0xFFEDE7F6)
                                        },
                                        CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = when (prof.gender) {
                                        "Feminino" -> "👩‍⚕️"
                                        "Masculino" -> "👨‍⚕️"
                                        else -> "🧑‍⚕️"
                                    },
                                    fontSize = 20.sp
                                )
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column {
                                Text(
                                    prof.name,
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                Text(
                                    "${prof.category} | ${prof.gender}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.outline
                                )
                                Text(
                                    "Setor: ${prof.sectorName}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }

                        IconButton(
                            onClick = { onDeleteProfessional(prof) },
                            modifier = Modifier.testTag("delete_prof_${prof.id}")
                        ) {
                            Icon(Icons.Default.Delete, contentDescription = "Remover", tint = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
        }
    }

    // Modal adding Dialog
    if (showAddDialog) {
        var nameInput by remember { mutableStateOf("") }
        var selectedGender by remember { mutableStateOf("Feminino") }
        var selectedCategory by remember { mutableStateOf("Enfermeiro") }
        var selectedSectorInput by remember { mutableStateOf(sectors.firstOrNull()?.name ?: "") }

        val genders = listOf("Feminino", "Masculino", "Outro")
        val categories = listOf("Enfermeiro", "Técnico de Enfermagem", "Auxiliar de Enfermagem")

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Novo Profissional") },
            text = {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        OutlinedTextField(
                            value = nameInput,
                            onValueChange = { nameInput = it },
                            label = { Text("Nome Completo") },
                            modifier = Modifier.fillMaxWidth().testTag("input_prof_name"),
                            singleLine = true
                        )
                    }

                    item {
                        Text("Gênero do Profissional:", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall)
                        genders.forEach { gender ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { selectedGender = gender }
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = selectedGender == gender,
                                    onClick = { selectedGender = gender },
                                    modifier = Modifier.testTag("radio_gender_$gender")
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(gender)
                            }
                        }
                    }

                    item {
                        Text("Classe Profissional:", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall)
                        categories.forEach { cat ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { selectedCategory = cat }
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = selectedCategory == cat,
                                    onClick = { selectedCategory = cat },
                                    modifier = Modifier.testTag("radio_category_$cat")
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(cat)
                            }
                        }
                    }

                    item {
                        Text("Setor em que Atua:", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall)
                        if (sectors.isEmpty()) {
                            Text("Cadastre ao menos um setor primeiro!", color = MaterialTheme.colorScheme.error)
                        } else {
                            var secExpanded by remember { mutableStateOf(false) }
                            Box(modifier = Modifier.fillMaxWidth()) {
                                OutlinedButton(
                                    onClick = { secExpanded = true },
                                    modifier = Modifier.fillMaxWidth().testTag("add_prof_sector_trigger")
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(selectedSectorInput.ifEmpty { "Selecionar Setor" })
                                        Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                                    }
                                }
                                DropdownMenu(
                                    expanded = secExpanded,
                                    onDismissRequest = { secExpanded = false }
                                ) {
                                    sectors.forEach { s ->
                                        DropdownMenuItem(
                                            text = { Text(s.name) },
                                            onClick = {
                                                selectedSectorInput = s.name
                                                secExpanded = false
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (nameInput.isNotBlank() && selectedSectorInput.isNotBlank()) {
                            onAddProfessional(nameInput, selectedGender, selectedCategory, selectedSectorInput)
                            showAddDialog = false
                        }
                    },
                    enabled = nameInput.isNotBlank() && selectedSectorInput.isNotBlank(),
                    modifier = Modifier.testTag("confirm_add_prof")
                ) {
                    Text("Salvar")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@Composable
fun SectorsTab(
    sectors: List<SectorDef>,
    professionals: List<Professional>,
    onAddSector: (String) -> Unit,
    onDeleteSector: (SectorDef) -> Unit
) {
    var newSectorName by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            "Gerenciamento de Setores",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            "Crie os setores do hospital para organizar os seus plantões e profissionais.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.outline
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Save box inline
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = newSectorName,
                    onValueChange = { newSectorName = it },
                    label = { Text("Nome do Setor") },
                    placeholder = { Text("Ex: Pediatria B, Isolamento") },
                    modifier = Modifier.weight(1f).testTag("input_sector_name"),
                    singleLine = true
                )

                Button(
                    onClick = {
                        if (newSectorName.isNotBlank()) {
                            onAddSector(newSectorName)
                            newSectorName = ""
                        }
                    },
                    enabled = newSectorName.isNotBlank(),
                    modifier = Modifier.height(56.dp).testTag("save_sector_btn")
                ) {
                    Text("Salvar")
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (sectors.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "Nenhum setor cadastrado.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.outline
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(sectors) { sector ->
                    val profCount = professionals.count { it.sectorName == sector.name }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(8.dp))
                            .background(MaterialTheme.colorScheme.surface)
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                sector.name,
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Text(
                                "$profCount Profissionais Vinculados",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.outline
                            )
                        }

                        IconButton(
                            onClick = { onDeleteSector(sector) },
                            modifier = Modifier.testTag("delete_sector_${sector.id}")
                        ) {
                            Icon(Icons.Default.Delete, contentDescription = "Remover", tint = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun HistoryTab(
    history: List<DimensioningRecord>,
    professionals: List<Professional>,
    onDeleteHistory: (DimensioningRecord) -> Unit,
    context: Context
) {
    if (history.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    Icons.Default.Info,
                    contentDescription = null,
                    modifier = Modifier.size(48.dp),
                    tint = MaterialTheme.colorScheme.outline
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    "Nenhum histórico registrado ainda.\nComece dimensionando seus leitos!",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.outline,
                    textAlign = TextAlign.Center
                )
            }
        }
    } else {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Text(
                    "Plantões Gravados",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            items(history) { record ->
                var expandedDetails by remember { mutableStateOf(false) }

                val decBeds = Bed.decodeList(record.bedsEncoded)
                val totalBeds = decBeds.size
                
                // Parse assigned professional profiles
                val assignedIds = record.assignedProfessionalIdsEncoded.split("|").mapNotNull { it.toIntOrNull() }.toSet()
                val assignedProfs = professionals.filter { assignedIds.contains(it.id) }

                val sdf = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
                val formattedDate = sdf.format(Date(record.dateMillis))

                Card(
                    modifier = Modifier.fillMaxWidth().testTag("history_item_${record.id}"),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = record.sectorName,
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "Turno: ${record.shift} | $formattedDate",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.outline
                                )
                            }

                            // Compliance Ribbon
                            Spacer(modifier = Modifier.width(8.dp))
                            val compColor = if (record.isCofenCompliant) Color(0xFF2E7D32) else Color(0xFFC62828)
                            val compBg = if (record.isCofenCompliant) Color(0xFFE8F5E9) else Color(0xFFFFEBEE)
                            Badge(containerColor = compBg) {
                                Text(
                                    text = if (record.isCofenCompliant) "CONFORME COFEN" else "DÉFICIT COFEN",
                                    color = compColor,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                    fontSize = 11.sp
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Total Leitos: $totalBeds", style = MaterialTheme.typography.bodySmall)
                            Text("Escala: ${assignedProfs.size} escalados", style = MaterialTheme.typography.bodySmall)
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            // Expand button
                            OutlinedButton(
                                onClick = { expandedDetails = !expandedDetails },
                                modifier = Modifier.weight(1f).testTag("toggle_details_${record.id}"),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(if (expandedDetails) "Fechar" else "Ver Detalhes")
                            }

                            // Share / Export Button
                            Button(
                                onClick = {
                                    exportRecord(context, record, decBeds, assignedProfs)
                                },
                                modifier = Modifier.weight(1f).testTag("export_btn_${record.id}"),
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
                            ) {
                                Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Exportar")
                            }

                            // Delete button
                            IconButton(onClick = { onDeleteHistory(record) }, modifier = Modifier.testTag("delete_his_${record.id}")) {
                                Icon(Icons.Default.Delete, contentDescription = "Deletar", tint = MaterialTheme.colorScheme.error)
                            }
                        }

                        // Collapsible Expanded Details
                        AnimatedVisibility(visible = expandedDetails) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 16.dp)
                            ) {
                                Divider()
                                Spacer(modifier = Modifier.height(8.dp))

                                Text("Distribuição de Pacientes por Complexidade:", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall)

                                val grouping = decBeds.groupBy { it.complexity }
                                val complexities = listOf("Mínimo", "Intermediário", "Alta Dependência", "Semi-Intensivo", "Intensivo")
                                complexities.forEach { comp ->
                                    val count = grouping[comp]?.size ?: 0
                                    Text("• $comp: $count leitos", style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(start = 8.dp))
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                Text("Cálculo de Demanda da Escala:", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall)
                                Text("• Carga total: ${String.format("%.1f", record.totalRequiredHours)} horas assistenciais", style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(start = 8.dp))
                                Text("• Enfermeiros necessários mínimo: ${record.recommendedNurses.toInt()}", style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(start = 8.dp))
                                Text("• Técnicos/Auxiliares necessários mínimo: ${record.recommendedTechs.toInt()}", style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(start = 8.dp))

                                Spacer(modifier = Modifier.height(12.dp))

                                Text("Profissionais Escalados no Plantão:", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall)
                                if (assignedProfs.isEmpty()) {
                                    Text("Nenhum profissional foi escalado para este registro.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(start = 8.dp))
                                } else {
                                    val fCount = assignedProfs.count { it.gender == "Feminino" }
                                    val mCount = assignedProfs.count { it.gender == "Masculino" }
                                    val otherCount = assignedProfs.size - fCount - mCount
                                    
                                    assignedProfs.forEach { prof ->
                                        Text("• ${prof.name} (${prof.category} - ${prof.gender})", style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(start = 8.dp))
                                    }
                                    
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        "Relação de gêneros: $fCount Mulheres, $mCount Homens" + (if (otherCount > 0) ", $otherCount Outros" else ""),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(start = 8.dp)
                                    )
                                }

                                if (record.notes.isNotEmpty()) {
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Text("Observações adicionais:", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall)
                                    Text(record.notes, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.outline, modifier = Modifier.padding(start = 8.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// Function to generate and export plain text + CSV representation to dynamic native channels
fun exportRecord(context: Context, record: DimensioningRecord, beds: List<Bed>, professionals: List<Professional>) {
    val sdf = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
    val formattedDate = sdf.format(Date(record.dateMillis))

    val reportText = buildString {
        appendLine("==============================================")
        appendLine("RELATÓRIO DE DIMENSIONAMENTO DE ENFERMAGEM (COFEN)")
        appendLine("==============================================")
        appendLine("Setor: ${record.sectorName}")
        appendLine("Plantão/Turno: ${record.shift}")
        appendLine("Data de Emissão: $formattedDate")
        appendLine("Status de Conformidade: ${if (record.isCofenCompliant) "CONFORME RESOLUÇÃO COFEN 543/2017" else "DÉFICIT EM RELAÇÃO À COFEN"}")
        appendLine()
        
        appendLine("--- LEITOS E PACIENTES ---")
        if (beds.isEmpty()) {
            appendLine("Nenhum leito disponível.")
        } else {
            beds.forEach { bed ->
                appendLine("- Leito: ${bed.id} | Complexidade: ${bed.complexity}")
            }
            appendLine()
            appendLine("Resumo de Complexidades:")
            val grouping = beds.groupBy { it.complexity }
            listOf("Mínimo", "Intermediário", "Alta Dependência", "Semi-Intensivo", "Intensivo").forEach { comp ->
                val count = grouping[comp]?.size ?: 0
                appendLine("  • $comp: $count leitos")
            }
        }
        appendLine()
        
        appendLine("--- CÁLCULO COFEN ---")
        appendLine("Carga total assistencial requerida: ${String.format("%.1f", record.totalRequiredHours)} horas")
        appendLine("Enfermeiros recomendados: ${record.recommendedNurses.toInt()}")
        appendLine("Técnicos/Auxiliares recomendados: ${record.recommendedTechs.toInt()}")
        appendLine()
        
        appendLine("--- ESCALA REALIZADA ---")
        val nursesCount = professionals.count { it.category == "Enfermeiro" }
        val techsCount = professionals.count { it.category != "Enfermeiro" }
        
        appendLine("Total escalados: ${professionals.size} profissionais")
        appendLine("• Enfermeiros: $nursesCount ($nursesCount / ${record.recommendedNurses.toInt()})")
        appendLine("• Técnicos/Auxiliares: $techsCount ($techsCount / ${record.recommendedTechs.toInt()})")
        appendLine()
        
        appendLine("Profissionais e Atribuições:")
        if (professionals.isEmpty()) {
            appendLine("Nenhum profissional listado.")
        } else {
            val females = professionals.count { it.gender == "Feminino" }
            val males = professionals.count { it.gender == "Masculino" }
            val others = professionals.size - females - males
            
            professionals.forEach { prof ->
                appendLine("  • ${prof.name} [Classe: ${prof.category}] [Gênero: ${prof.gender}]")
            }
            appendLine("Estatísticas de Gênero: $females Femininos, $males Masculinos" + (if (others > 0) ", $others Outros" else ""))
        }
        
        if (record.notes.isNotEmpty()) {
            appendLine()
            appendLine("--- OBSERVAÇÕES DO PLANTÃO ---")
            appendLine(record.notes)
        }
        
        appendLine()
        appendLine("==============================================")
        appendLine("Exportado do aplicativo Dimensionamento Fácil")
    }

    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, "Relatório Dimensionamento ${record.sectorName} - ${record.shift}")
        putExtra(Intent.EXTRA_TEXT, reportText)
    }
    context.startActivity(Intent.createChooser(intent, "Compartilhar Histórico"))
}

@Composable
fun SleekSectionHeader(
    title: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .width(4.dp)
                .height(18.dp)
                .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(2.dp))
        )
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
    }
}

@Composable
fun CapacityRow(
    title: String,
    capacity: Int,
    tintColor: Color
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(tintColor.copy(alpha = 0.08f), RoundedCornerShape(8.dp))
            .border(1.dp, tintColor.copy(alpha = 0.15f), RoundedCornerShape(8.dp))
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .background(tintColor, CircleShape)
            )
            Text(
                text = title,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.SemiBold
            )
        }
        Text(
            text = if (capacity >= 9999) "Ilimitado" else "$capacity pac.",
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
            color = tintColor
        )
    }
}

@Composable
fun ComplexityDonutChart(
    activeBeds: List<Bed>,
    modifier: Modifier = Modifier
) {
    val counts = remember(activeBeds) {
        val map = mutableMapOf(
            "Mínimo" to 0,
            "Intermediário" to 0,
            "Alta Dependência" to 0,
            "Semi-Intensivo" to 0,
            "Intensivo" to 0
        )
        activeBeds.forEach { bed ->
            if (map.containsKey(bed.complexity)) {
                map[bed.complexity] = map[bed.complexity]!! + 1
            }
        }
        map
    }

    val total = activeBeds.size

    val items = listOf(
        ChartItem("Mínimo", counts["Mínimo"] ?: 0, Color(0xFF0D9488)),
        ChartItem("Intermediário", counts["Intermediário"] ?: 0, Color(0xFF2563EB)),
        ChartItem("Alta Dependência", counts["Alta Dependência"] ?: 0, Color(0xFFD97706)),
        ChartItem("Semi-Intensivo", counts["Semi-Intensivo"] ?: 0, Color(0xFF7C3AED)),
        ChartItem("Intensivo", counts["Intensivo"] ?: 0, Color(0xFFDC2626))
    )

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            SleekSectionHeader(title = "Distribuição de Complexidade (Gráfico de Rosca)")
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Classificação e distribuição proporcional do grau de dependência da unidade.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.outline
            )
            Spacer(modifier = Modifier.height(16.dp))

            if (total == 0) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Box(
                        modifier = Modifier.size(120.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            drawArc(
                                color = Color.LightGray.copy(alpha = 0.3f),
                                startAngle = 0f,
                                sweepAngle = 360f,
                                useCenter = false,
                                style = Stroke(width = 24f, cap = StrokeCap.Round)
                            )
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                "0",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.outline
                            )
                            Text(
                                "leitos",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.outline
                            )
                        }
                    }

                    Column(
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        items.forEach { item ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .background(item.color.copy(alpha = 0.4f), CircleShape)
                                )
                                Text(
                                    text = "${item.label}: 0%",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.outline
                                )
                            }
                        }
                    }
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Box(
                        modifier = Modifier.size(120.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            var currentAngle = -90f
                            items.filter { it.count > 0 }.forEach { item ->
                                val sweepAngle = (item.count.toFloat() / total.toFloat()) * 360f
                                drawArc(
                                    color = item.color,
                                    startAngle = currentAngle,
                                    sweepAngle = sweepAngle,
                                    useCenter = false,
                                    style = Stroke(width = 24f, cap = StrokeCap.Round)
                                )
                                currentAngle += sweepAngle
                            }
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                "$total",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                if (total == 1) "leito" else "leitos",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Column(
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        items.forEach { item ->
                            val percent = if (total > 0) (item.count * 100) / total else 0
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .background(if (item.count > 0) item.color else item.color.copy(alpha = 0.2f), CircleShape)
                                )
                                Text(
                                    text = "${item.label}: $percent% (${item.count})",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = if (item.count > 0) FontWeight.Bold else FontWeight.Normal,
                                    color = if (item.count > 0) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.outline
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

data class ChartItem(
    val label: String,
    val count: Int,
    val color: Color
)

