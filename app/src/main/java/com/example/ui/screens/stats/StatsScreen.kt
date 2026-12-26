package com.example.ui.screens.stats

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.entity.ApiaryEntity
import com.example.data.local.entity.HarvestEntity
import com.example.data.local.entity.HiveEntity
import com.example.ui.components.RecordHarvestDialog
import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun StatsScreen(
    harvests: List<HarvestEntity>,
    apiaries: List<ApiaryEntity>,
    hives: List<HiveEntity>,
    onSaveHarvest: (apiaryId: Long, hiveId: Long?, kg: Double, honeyType: String, notes: String?) -> Unit,
    onDeleteHarvest: (HarvestEntity) -> Unit
) {
    var selectedYear by remember { mutableStateOf("ALL") }
    var selectedHoneyTypeFilter by remember { mutableStateOf("ALL") }
    var selectedApiaryFilter by remember { mutableStateOf<Long?>(null) }

    var showRecordDialog by remember { mutableStateOf(false) }
    var itemToDelete by remember { mutableStateOf<HarvestEntity?>(null) }

    val sdf = remember { SimpleDateFormat("dd/MM/yyyy", Locale.ITALIAN) }
    val yearFormat = remember { SimpleDateFormat("yyyy", Locale.ITALIAN) }

    // Available years from harvests
    val availableYears = remember(harvests) {
        val years = harvests.map {
            val cal = Calendar.getInstance()
            cal.timeInMillis = it.date
            cal.get(Calendar.YEAR).toString()
        }.distinct().sortedDescending()
        years
    }

    // Filtered harvests
    val filteredHarvests = remember(harvests, selectedYear, selectedHoneyTypeFilter, selectedApiaryFilter) {
        harvests.filter { harvest ->
            val matchYear = if (selectedYear == "ALL") true else {
                val cal = Calendar.getInstance()
                cal.timeInMillis = harvest.date
                cal.get(Calendar.YEAR).toString() == selectedYear
            }
            val matchType = if (selectedHoneyTypeFilter == "ALL") true else harvest.honeyType.equals(selectedHoneyTypeFilter, ignoreCase = true)
            val matchApiary = if (selectedApiaryFilter == null) true else harvest.apiaryId == selectedApiaryFilter
            matchYear && matchType && matchApiary
        }
    }

    val totalKg = filteredHarvests.sumOf { it.kg }
    val byType = filteredHarvests.groupBy { it.honeyType }
    val totalJars500g = (totalKg / 0.5).toInt()
    val totalJars1000g = (totalKg / 1.0).toInt()
    val avgKgPerHive = if (hives.isNotEmpty()) totalKg / hives.size else 0.0

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundLight)
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(top = 16.dp, bottom = 100.dp)
        ) {
            // HEADER & ACTION BUTTON
            item {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Storico & Raccolti",
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Archivio smielature, lotti e resa produttiva",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMuted,
                            modifier = Modifier.weight(1f)
                        )

                        Button(
                            onClick = { showRecordDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0284C7)),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Icon(Icons.Default.WaterDrop, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Nuova Smielatura", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                }
            }

            // FILTER ROW (YEARS & HONEY TYPES)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    // Year Filter
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        item {
                            FilterChip(
                                selected = selectedYear == "ALL",
                                onClick = { selectedYear = "ALL" },
                                label = { Text("Tutti gli Anni") }
                            )
                        }
                        if (availableYears.isEmpty()) {
                            item {
                                FilterChip(
                                    selected = selectedYear == "2026",
                                    onClick = { selectedYear = "2026" },
                                    label = { Text("2026") }
                                )
                            }
                        } else {
                            items(availableYears) { year ->
                                FilterChip(
                                    selected = selectedYear == year,
                                    onClick = { selectedYear = year },
                                    label = { Text(year) }
                                )
                            }
                        }
                    }

                    // Honey Type Filter Chips
                    val types = listOf("ALL") + harvests.map { it.honeyType }.distinct()
                    if (types.size > 1) {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(types) { type ->
                                val isSelected = selectedHoneyTypeFilter == type
                                FilterChip(
                                    selected = isSelected,
                                    onClick = { selectedHoneyTypeFilter = type },
                                    label = { Text(if (type == "ALL") "Tutte le varietà" else type) }
                                )
                            }
                        }
                    }
                }
            }

            // TOTAL HARVEST HERO CARD
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, BorderLight, RoundedCornerShape(22.dp)),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = HoneyGoldContainer)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = if (selectedYear == "ALL") "Totale Miele Storico" else "Raccolto Stagione $selectedYear",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = OnHoneyGoldContainer
                                )
                                Text(
                                    text = "${"%.1f".format(totalKg)} kg",
                                    style = MaterialTheme.typography.displayLarge,
                                    color = OnHoneyGoldContainer,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .size(54.dp)
                                    .background(HoneyGoldDark, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = Color.White, modifier = Modifier.size(30.dp))
                            }
                        }

                        Divider(color = HoneyGoldDark.copy(alpha = 0.3f))

                        // KPI Quick Grid
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text("Vasetti 500g", fontSize = 11.sp, color = OnHoneyGoldContainer.copy(alpha = 0.8f))
                                Text("~$totalJars500g pz", fontWeight = FontWeight.Bold, color = OnHoneyGoldContainer, fontSize = 14.sp)
                            }
                            Column {
                                Text("Vasetti 1kg", fontSize = 11.sp, color = OnHoneyGoldContainer.copy(alpha = 0.8f))
                                Text("~$totalJars1000g pz", fontWeight = FontWeight.Bold, color = OnHoneyGoldContainer, fontSize = 14.sp)
                            }
                            Column {
                                Text("Media / Arnia", fontSize = 11.sp, color = OnHoneyGoldContainer.copy(alpha = 0.8f))
                                Text("${"%.1f".format(avgKgPerHive)} kg", fontWeight = FontWeight.Bold, color = OnHoneyGoldContainer, fontSize = 14.sp)
                            }
                            Column {
                                Text("Smielature", fontSize = 11.sp, color = OnHoneyGoldContainer.copy(alpha = 0.8f))
                                Text("${filteredHarvests.size} lotti", fontWeight = FontWeight.Bold, color = OnHoneyGoldContainer, fontSize = 14.sp)
                            }
                        }
                    }
                }
            }

            // BREAKDOWN BY HONEY TYPE
            if (byType.isNotEmpty()) {
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, BorderLight, RoundedCornerShape(18.dp)),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = SurfaceLight)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = "Ripartizione per Tipologia di Miele",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )

                            byType.forEach { (type, list) ->
                                val sumKg = list.sumOf { it.kg }
                                val percent = if (totalKg > 0) (sumKg / totalKg * 100).toInt() else 0

                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(type, fontWeight = FontWeight.Bold, color = TextPrimary)
                                        Text("${"%.1f".format(sumKg)} kg ($percent%)", fontWeight = FontWeight.Bold, color = CyberTealDark)
                                    }
                                    LinearProgressIndicator(
                                        progress = { (percent / 100f).coerceIn(0f, 1f) },
                                        modifier = Modifier.fillMaxWidth().height(8.dp),
                                        color = when (type.lowercase()) {
                                            "acacia" -> Color(0xFFFDE047)
                                            "castagno" -> Color(0xFF78350F)
                                            "millefiori" -> HoneyGoldDark
                                            "tiglio" -> Color(0xFF84CC16)
                                            "agrumi" -> Color(0xFFF97316)
                                            "melata di bosco", "melata" -> Color(0xFF451A03)
                                            else -> CyberTealPrimary
                                        },
                                        trackColor = BorderLight
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // HARVEST LOGS LIST
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Storico Smielature",
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            if (filteredHarvests.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = SurfaceLight),
                        border = BorderStroke(1.dp, BorderLight)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                Icons.Default.WaterDrop,
                                contentDescription = null,
                                tint = HoneyGoldDark,
                                modifier = Modifier.size(44.dp)
                            )
                            Text(
                                text = "Nessuna smielatura registrata",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                            Text(
                                text = "Tocca 'Nuova Smielatura' per salvare il tuo primo raccolto specificando tipologia di miele, kg, umidità e arnia.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextMuted,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                            Button(
                                onClick = { showRecordDialog = true },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0284C7)),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Registra Ora", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            } else {
                items(filteredHarvests, key = { it.id }) { harvest ->
                    val apiaryName = apiaries.firstOrNull { it.id == harvest.apiaryId }?.name ?: "Apiario"
                    val hiveName = hives.firstOrNull { it.id == harvest.hiveId }?.name ?: "Tutto l'apiario"

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, BorderLight, RoundedCornerShape(16.dp)),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = SurfaceLight)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .background(HoneyGoldContainer, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.WaterDrop, contentDescription = null, tint = HoneyGoldDark)
                                }

                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "${harvest.honeyType} • ${"%.1f".format(harvest.kg)} kg",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = TextPrimary
                                        )
                                        if (harvest.lotNumber.isNotBlank()) {
                                            Surface(
                                                shape = RoundedCornerShape(6.dp),
                                                color = SurfaceVariantLight,
                                                border = BorderStroke(1.dp, BorderLight)
                                            ) {
                                                Text(
                                                    text = harvest.lotNumber,
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = TextSecondary,
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                )
                                            }
                                        }
                                    }
                                    Text(
                                        text = "$apiaryName ($hiveName) • ${sdf.format(Date(harvest.date))}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary
                                    )
                                }

                                IconButton(onClick = { itemToDelete = harvest }) {
                                    Icon(Icons.Default.DeleteOutline, contentDescription = "Elimina", tint = StatusAlertRed)
                                }
                            }

                            if (harvest.moisturePercent != null && harvest.moisturePercent > 0) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "💧 Umidità: ${harvest.moisturePercent}%",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (harvest.moisturePercent <= 18.0) StatusOkGreen else Color(0xFFD97706)
                                    )
                                }
                            }

                            if (!harvest.notes.isNullOrBlank()) {
                                Text(
                                    text = harvest.notes,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextMuted
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // RECORD HARVEST DIALOG
    if (showRecordDialog) {
        RecordHarvestDialog(
            apiaries = apiaries,
            hives = hives,
            onDismiss = { showRecordDialog = false },
            onSave = { apiaryId, hiveId, kg, honeyType, notes ->
                onSaveHarvest(apiaryId, hiveId, kg, honeyType, notes)
            }
        )
    }

    // DELETE CONFIRM
    itemToDelete?.let { h ->
        AlertDialog(
            onDismissRequest = { itemToDelete = null },
            title = { Text("Eliminare smielatura?") },
            text = { Text("Confermi l'eliminazione del raccolto di ${h.kg} kg di miele ${h.honeyType}?") },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteHarvest(h)
                        itemToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = StatusAlertRed)
                ) {
                    Text("Elimina")
                }
            },
            dismissButton = {
                TextButton(onClick = { itemToDelete = null }) {
                    Text("Annulla")
                }
            }
        )
    }
}
