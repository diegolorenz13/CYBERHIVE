package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.entity.ApiaryEntity
import com.example.data.local.entity.ColonySplitEntity
import com.example.data.local.entity.HiveEntity
import com.example.ui.components.RecordColonySplitDialog
import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SplitsScreen(
    splits: List<ColonySplitEntity>,
    apiaries: List<ApiaryEntity>,
    hives: List<HiveEntity>,
    onSaveSplit: (
        name: String,
        splitType: String,
        targetApiaryId: Long,
        donor1Name: String,
        donor1Brood: Int,
        donor1Store: Int,
        donor2Name: String,
        donor2Brood: Int,
        donor2Store: Int,
        shakenBeesNotes: String,
        queenType: String,
        queenDetails: String,
        notes: String,
        createAsHive: Boolean
    ) -> Unit,
    onUpdateSplit: (ColonySplitEntity) -> Unit,
    onDeleteSplit: (ColonySplitEntity) -> Unit,
    onNavigateBack: () -> Unit
) {
    var showCreateDialog by remember { mutableStateOf(false) }
    var selectedFilter by remember { mutableStateOf("ALL") }

    val filteredSplits = when (selectedFilter) {
        "NUCLEO" -> splits.filter { it.splitType == "NUCLEO" }
        "APIDEA" -> splits.filter { it.splitType == "APIDEA" }
        "SCISSIONE_TOTALE" -> splits.filter { it.splitType == "SCISSIONE_TOTALE" }
        "PACCO_D_API" -> splits.filter { it.splitType == "PACCO_D_API" }
        else -> splits
    }

    val apiaryMap = remember(apiaries) { apiaries.associateBy { it.id } }
    val dateFormat = remember { SimpleDateFormat("dd/MM/yyyy", Locale.ITALIAN) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Nuclei, Scissioni & Apidee",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Text(
                            text = "${splits.size} formazioni registrate",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMuted
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Indietro")
                    }
                },
                actions = {
                    FilledTonalButton(
                        onClick = { showCreateDialog = true },
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = CyberTealPrimary,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.padding(end = 8.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Nuovo", fontWeight = FontWeight.Bold)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = SurfaceLight)
            )
        },
        containerColor = SurfaceLight
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Filter chips
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    FilterChip(
                        selected = selectedFilter == "ALL",
                        onClick = { selectedFilter = "ALL" },
                        label = { Text("Tutti (${splits.size})") }
                    )
                }
                item {
                    val count = splits.count { it.splitType == "NUCLEO" }
                    FilterChip(
                        selected = selectedFilter == "NUCLEO",
                        onClick = { selectedFilter = "NUCLEO" },
                        label = { Text("🐝 Nuclei ($count)") }
                    )
                }
                item {
                    val count = splits.count { it.splitType == "APIDEA" }
                    FilterChip(
                        selected = selectedFilter == "APIDEA",
                        onClick = { selectedFilter = "APIDEA" },
                        label = { Text("🏠 Apidee ($count)") }
                    )
                }
                item {
                    val count = splits.count { it.splitType == "SCISSIONE_TOTALE" }
                    FilterChip(
                        selected = selectedFilter == "SCISSIONE_TOTALE",
                        onClick = { selectedFilter = "SCISSIONE_TOTALE" },
                        label = { Text("⚡ Sdoppiamenti ($count)") }
                    )
                }
                item {
                    val count = splits.count { it.splitType == "PACCO_D_API" }
                    FilterChip(
                        selected = selectedFilter == "PACCO_D_API",
                        onClick = { selectedFilter = "PACCO_D_API" },
                        label = { Text("📦 Pacchi d'Api ($count)") }
                    )
                }
            }

            if (filteredSplits.isEmpty()) {
                // Empty state
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = SurfaceVariantLight),
                        border = BorderStroke(1.dp, BorderLight),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(64.dp)
                                    .background(CyberTealContainer, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Default.CallSplit,
                                    contentDescription = null,
                                    tint = CyberTealDark,
                                    modifier = Modifier.size(32.dp)
                                )
                            }

                            Text(
                                text = "Nessun Nucleo o Apidea",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )

                            Text(
                                text = "Non hai ancora registrato nuclei, scissioni o cassettini di fecondazione apidea.\n\nTocca il pulsante qui sotto per formare una nuova colonia selezionando i telaini prelevati da una o più arnie madri.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )

                            Button(
                                onClick = { showCreateDialog = true },
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = CyberTealPrimary)
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null)
                                Spacer(Modifier.width(8.dp))
                                Text("Crea Nuovo Nucleo / Apidea", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 24.dp)
                ) {
                    items(filteredSplits, key = { it.id }) { split ->
                        SplitItemCard(
                            split = split,
                            targetApiaryName = apiaryMap[split.targetApiaryId]?.name ?: "Apiario",
                            dateFormatted = dateFormat.format(Date(split.date)),
                            onUpdateStatus = { newStatus ->
                                onUpdateSplit(split.copy(status = newStatus))
                            },
                            onDelete = { onDeleteSplit(split) }
                        )
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        RecordColonySplitDialog(
            apiaries = apiaries,
            hives = hives,
            onDismiss = { showCreateDialog = false },
            onSave = { name, splitType, targetApiaryId, donor1Name, donor1Brood, donor1Store, donor2Name, donor2Brood, donor2Store, shakenBeesNotes, queenType, queenDetails, notes, createAsHive ->
                onSaveSplit(
                    name,
                    splitType,
                    targetApiaryId,
                    donor1Name,
                    donor1Brood,
                    donor1Store,
                    donor2Name,
                    donor2Brood,
                    donor2Store,
                    shakenBeesNotes,
                    queenType,
                    queenDetails,
                    notes,
                    createAsHive
                )
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SplitItemCard(
    split: ColonySplitEntity,
    targetApiaryName: String,
    dateFormatted: String,
    onUpdateStatus: (String) -> Unit,
    onDelete: () -> Unit
) {
    var showStatusMenu by remember { mutableStateOf(false) }

    val typeColor = when (split.splitType) {
        "APIDEA" -> Color(0xFFF59E0B)
        "SCISSIONE_TOTALE" -> Color(0xFF6366F1)
        "PACCO_D_API" -> Color(0xFFEC4899)
        else -> Color(0xFF00B8A9)
    }

    val typeLabel = when (split.splitType) {
        "APIDEA" -> "🏠 Apidea Fecondazione"
        "SCISSIONE_TOTALE" -> "⚡ Sdoppiamento"
        "PACCO_D_API" -> "📦 Pacco d'Api"
        else -> "🐝 Nucleo Standard"
    }

    val (statusLabel, statusColor, statusBg) = when (split.status) {
        "FECONDATA_ATTIVA" -> Triple("🟢 Fecondata & Attiva", StatusOkGreen, StatusOkBg)
        "CONVERTITO_IN_ARNIA" -> Triple("👑 Convertito in Arnia", Color(0xFF0284C7), Color(0xFFE0F2FE))
        "FALLITO" -> Triple("🔴 Non Riuscito", StatusAlertRed, StatusAlertBg)
        else -> Triple("⏳ Attesa Fecondazione", Color(0xFFD97706), HoneyGoldContainer)
    }

    val queenLabel = when (split.queenType) {
        "CELLA_REALE" -> "Cella Reale"
        "REGINA_VERGINE" -> "Regina Vergine"
        "REGINA_FECONDATA" -> "Regina Fecondata"
        "REGINA_MADRE_VECCHIA" -> "Regina Madre Vecchia"
        else -> "Celle d'Emergenza"
    }

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceLight),
        border = BorderStroke(1.dp, BorderLight),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .background(typeColor.copy(alpha = 0.15f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.CallSplit,
                            contentDescription = null,
                            tint = typeColor,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column {
                        Text(
                            text = split.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Text(
                            text = "$typeLabel • $dateFormatted",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMuted
                        )
                    }
                }

                // Status chip with dropdown
                Box {
                    Surface(
                        modifier = Modifier.clickable { showStatusMenu = true },
                        shape = RoundedCornerShape(10.dp),
                        color = statusBg,
                        border = BorderStroke(1.dp, statusColor.copy(alpha = 0.4f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = statusLabel,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = statusColor
                            )
                            Icon(
                                Icons.Default.ArrowDropDown,
                                contentDescription = null,
                                tint = statusColor,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    DropdownMenu(
                        expanded = showStatusMenu,
                        onDismissRequest = { showStatusMenu = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("⏳ Attesa Fecondazione") },
                            onClick = {
                                onUpdateStatus("ATTESA_FECONDAZIONE")
                                showStatusMenu = false
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("🟢 Fecondata & Attiva") },
                            onClick = {
                                onUpdateStatus("FECONDATA_ATTIVA")
                                showStatusMenu = false
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("👑 Convertito in Arnia") },
                            onClick = {
                                onUpdateStatus("CONVERTITO_IN_ARNIA")
                                showStatusMenu = false
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("🔴 Non Riuscito") },
                            onClick = {
                                onUpdateStatus("FALLITO")
                                showStatusMenu = false
                            }
                        )
                    }
                }
            }

            Divider(color = BorderLight)

            // Donor Hives Breakdown Card
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = SurfaceVariantLight,
                border = BorderStroke(1.dp, BorderLight),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Origine Favi & Api:",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = TextSecondary
                    )

                    // Donor 1
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "➔ ${split.donorHive1Name}",
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp,
                            color = TextPrimary
                        )
                        Text(
                            text = "${split.donorHive1BroodFrames} covata + ${split.donorHive1StoreFrames} scorte",
                            fontSize = 12.sp,
                            color = CyberTealDark,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    // Donor 2
                    if (split.donorHive2Name.isNotBlank() && (split.donorHive2BroodFrames > 0 || split.donorHive2StoreFrames > 0)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "➔ ${split.donorHive2Name}",
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp,
                                color = TextPrimary
                            )
                            Text(
                                text = "${split.donorHive2BroodFrames} covata + ${split.donorHive2StoreFrames} scorte",
                                fontSize = 12.sp,
                                color = HoneyGoldDark,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // Shaken bees
                    if (split.shakenBeesNotes.isNotBlank()) {
                        Text(
                            text = "📦 Api scrollate: ${split.shakenBeesNotes}",
                            fontSize = 12.sp,
                            color = TextSecondary
                        )
                    }
                }
            }

            // Queen & Target Details
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("Regina / Inserimento", fontSize = 11.sp, color = TextMuted)
                    Text(
                        text = queenLabel + if (split.queenDetails.isNotBlank()) " (${split.queenDetails})" else "",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextPrimary
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text("Apiario Destinazione", fontSize = 11.sp, color = TextMuted)
                    Text(
                        text = targetApiaryName,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = CyberBlueDark
                    )
                }
            }

            if (split.notes.isNotBlank()) {
                Text(
                    text = "Note: ${split.notes}",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }

            // Delete button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(
                    onClick = onDelete,
                    colors = ButtonDefaults.textButtonColors(contentColor = StatusAlertRed)
                ) {
                    Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Elimina", fontSize = 12.sp)
                }
            }
        }
    }
}
