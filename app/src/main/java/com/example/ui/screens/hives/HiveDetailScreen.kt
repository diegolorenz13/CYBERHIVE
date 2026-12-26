package com.example.ui.screens.hives

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import android.widget.Toast
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import com.example.data.local.entity.*
import com.example.ui.components.EditQueenDialog
import com.example.ui.components.HiveRationalBoxIcon
import com.example.ui.components.StatusBadge
import com.example.ui.components.queenColorContentColor
import com.example.ui.components.queenColorValue
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun HiveDetailScreen(
    hive: HiveEntity,
    apiary: ApiaryEntity?,
    inspections: List<InspectionEntity>,
    varroaRecords: List<VarroaEntity>,
    treatments: List<TreatmentEntity>,
    harvests: List<HarvestEntity>,
    onBack: () -> Unit,
    onOpenFolder: (Long) -> Unit = {},
    onNewInspection: (Long) -> Unit,
    onOpenFrameMap: (Long) -> Unit,
    onNewVarroa: (Long) -> Unit,
    onNewTreatment: (Long) -> Unit,
    onNewHarvest: (Long) -> Unit,
    onUpdateHive: (HiveEntity) -> Unit,
    onDeleteHive: (HiveEntity) -> Unit
) {
    val context = LocalContext.current
    var showEditHiveDialog by remember { mutableStateOf(false) }
    var showEditQueenDialog by remember { mutableStateOf(false) }
    var showDeleteConfirmDialog by remember { mutableStateOf(false) }
    var nextCheckNoteText by remember { mutableStateOf(hive.nextActionNote) }

    val sdf = remember { SimpleDateFormat("dd/MM/yyyy", Locale.ITALIAN) }
    val currentYear = remember { Calendar.getInstance().get(Calendar.YEAR) }
    val queenAgeYears = (currentYear - hive.queenYear).coerceAtLeast(0)
    val latestVarroa = varroaRecords.firstOrNull()
    val activeTreatment = treatments.firstOrNull { !it.isCompleted }

    Scaffold(
        containerColor = BackgroundLight,
        topBar = {
            Surface(color = SurfaceLight, shadowElevation = 2.dp) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        IconButton(onClick = onBack) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "Indietro")
                        }
                        Column {
                            Text(
                                text = hive.name,
                                style = MaterialTheme.typography.titleLarge,
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = apiary?.name ?: "Apiario",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextMuted
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        IconButton(onClick = { showEditHiveDialog = true }) {
                            Icon(Icons.Default.Edit, contentDescription = "Modifica Arnia", tint = TextSecondary)
                        }
                        IconButton(onClick = { showDeleteConfirmDialog = true }) {
                            Icon(Icons.Default.DeleteOutline, contentDescription = "Elimina Arnia", tint = StatusAlertRed)
                        }
                    }
                }
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(top = 16.dp, bottom = 96.dp)
        ) {
            // 1. IN CIMA: "DA CONTROLLARE LA PROSSIMA VOLTA" (PRIORITÀ ASSOLUTA)
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = HoneyGoldContainer),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(2.dp, HoneyGoldDark, RoundedCornerShape(18.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Default.PushPin, contentDescription = null, tint = OnHoneyGoldContainer)
                            Text(
                                text = "DA CONTROLLARE LA PROSSIMA VOLTA",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = OnHoneyGoldContainer
                            )
                        }

                        Text(
                            text = hive.nextActionNote.ifBlank { "Nessun compito specifico segnato per la prossima ispezione." },
                            style = MaterialTheme.typography.bodyLarge,
                            color = TextPrimary,
                            fontWeight = FontWeight.Medium
                        )

                        if (!hive.alertMessage.isNullOrBlank()) {
                            Surface(
                                color = if (hive.status == "ALERT") StatusAlertBg else StatusWarningBg,
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(if (hive.status == "ALERT") "🔴 ✕" else "🟡 !", fontSize = 14.sp)
                                    Text(
                                        text = hive.alertMessage ?: "",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = if (hive.status == "ALERT") StatusAlertRed else StatusWarningYellow
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 2. RIEPILOGO ARNIA (Dati reali salvati)
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceLight),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, BorderLight, RoundedCornerShape(20.dp))
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .background(StatusOkGreen, CircleShape)
                                )
                                Text(
                                    text = "Riepilogo Arnia",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            StatusBadge(status = hive.status, isLarge = true)
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            HiveRationalBoxIcon(
                                colorHex = hive.colorHex,
                                status = hive.status,
                                sizeDp = 86.dp
                            )

                            // Real saved summary grid
                            Column(
                                modifier = Modifier.weight(1f).padding(start = 16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column {
                                        Text("Forza Colonia", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                                        Text(hive.colonyStrength, style = MaterialTheme.typography.titleMedium, color = CyberTealDark, fontWeight = FontWeight.Bold)
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text("Ultimo Controllo", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                                        Text(
                                            text = if (hive.lastInspectionDate > 0) sdf.format(Date(hive.lastInspectionDate)) else "Mai",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = TextPrimary,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column {
                                        Text("Ispezioni", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                                        Text("${inspections.size}", style = MaterialTheme.typography.titleMedium, color = TextPrimary, fontWeight = FontWeight.Bold)
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text("Regina", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                                        Text(
                                            text = "${hive.queenColor} ${hive.queenYear}",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = TextPrimary,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 3. ACTION BUTTONS GRID (Pulsanti Grandi comodi con i guanti)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Azioni per questa Arnia",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )

                    // Big Hero Buttons: Fascicolo Storico & Nuova Ispezione
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = { onOpenFolder(hive.id) },
                            colors = ButtonDefaults.buttonColors(containerColor = CyberTealPrimary),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.weight(1f).height(54.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp)
                        ) {
                            Icon(Icons.Default.FolderOpen, contentDescription = null, tint = Color.Black, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(6.dp))
                            Column {
                                Text("Fascicolo Storico", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 12.sp, maxLines = 1)
                                Text("Archivio e telaini", color = Color.Black.copy(alpha = 0.75f), fontSize = 10.sp, maxLines = 1)
                            }
                        }

                        Button(
                            onClick = { onNewInspection(hive.id) },
                            colors = ButtonDefaults.buttonColors(containerColor = CyberTealPrimary),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.weight(1f).height(54.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp)
                        ) {
                            Icon(Icons.Default.Assignment, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(6.dp))
                            Column {
                                Text("Nuova Ispezione", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp, maxLines = 1)
                                Text("Registra visita campo", color = Color.White.copy(alpha = 0.85f), fontSize = 10.sp, maxLines = 1)
                            }
                        }
                    }

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = { onNewInspection(hive.id) },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0F172A)),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f).height(48.dp),
                            contentPadding = PaddingValues(horizontal = 6.dp)
                        ) {
                            Icon(Icons.Default.AssignmentTurnedIn, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Compila Scheda", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp, maxLines = 1)
                        }

                        Button(
                            onClick = { onOpenFrameMap(hive.id) },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF334155)),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f).height(48.dp),
                            contentPadding = PaddingValues(horizontal = 6.dp)
                        ) {
                            Icon(Icons.Default.ViewWeek, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Mappa Telaini", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp, maxLines = 1)
                        }
                    }

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { onNewVarroa(hive.id) },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f).height(48.dp),
                            contentPadding = PaddingValues(horizontal = 4.dp)
                        ) {
                            Icon(Icons.Default.BugReport, contentDescription = null, tint = StatusAlertRed, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(3.dp))
                            Text("Varroa", color = TextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 12.sp, maxLines = 1)
                        }

                        OutlinedButton(
                            onClick = { onNewTreatment(hive.id) },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f).height(48.dp),
                            contentPadding = PaddingValues(horizontal = 4.dp)
                        ) {
                            Icon(Icons.Default.Medication, contentDescription = null, tint = CyberTealDark, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(3.dp))
                            Text("Cura", color = TextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 12.sp, maxLines = 1)
                        }

                        OutlinedButton(
                            onClick = { onNewHarvest(hive.id) },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f).height(48.dp),
                            contentPadding = PaddingValues(horizontal = 4.dp)
                        ) {
                            Icon(Icons.Default.WaterDrop, contentDescription = null, tint = Color(0xFF0284C7), modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(3.dp))
                            Text("Miele", color = TextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 12.sp, maxLines = 1)
                        }
                    }
                }
            }

            // 4. SCHEDA DELLA REGINA (Modificabile)
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, BorderLight, RoundedCornerShape(18.dp))
                        .clickable { showEditQueenDialog = true }
                        .testTag("queen_card"),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceLight)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.Female, contentDescription = null, tint = HoneyGoldDark, modifier = Modifier.size(24.dp))
                                Text(
                                    text = "Scheda Regina",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = TextPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                // Marking Color Pill
                                Surface(
                                    color = queenColorValue(hive.queenColor),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        text = hive.queenColor,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        color = queenColorContentColor(hive.queenColor)
                                    )
                                }

                                IconButton(
                                    onClick = { showEditQueenDialog = true },
                                    modifier = Modifier.testTag("edit_queen_button")
                                ) {
                                    Icon(
                                        Icons.Default.Edit,
                                        contentDescription = "Modifica Scheda Regina",
                                        tint = CyberTealDark
                                    )
                                }
                            }
                        }

                        HorizontalDivider(color = BorderLight)

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Column {
                                Text("Anno di Nascita", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                                Text(
                                    "${hive.queenYear} ($queenAgeYears ${if (queenAgeYears == 1) "anno" else "anni"})",
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary
                                )
                            }
                            Column {
                                Text("Marcata", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                                Text(if (hive.queenMarked) "Sì ✓" else "No ✕", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold, color = if (hive.queenMarked) StatusOkGreen else StatusWarningYellow)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text("Ultima volta vista", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                                val seenText = if (hive.queenLastSeenDate != null && hive.queenLastSeenDate > 0) sdf.format(Date(hive.queenLastSeenDate)) else "Non registrata"
                                Text(seenText, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold, color = TextPrimary)
                            }
                        }

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Provenienza", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                                Text(hive.queenOrigin.ifBlank { "Non specificata" }, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                            }
                            Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.End) {
                                Text("Arnia Madre", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                                Text(hive.queenMotherHive.ifBlank { "Non specificata" }, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            Text(
                                text = "Tocca per modificare",
                                style = MaterialTheme.typography.labelSmall,
                                color = CyberTealDark,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }

            // 5. STATUS RIEPILOGO: VARROA & TRATTAMENTI
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    // Varroa Box
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .border(1.dp, BorderLight, RoundedCornerShape(16.dp)),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = SurfaceLight)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Icon(Icons.Default.BugReport, contentDescription = null, tint = StatusAlertRed, modifier = Modifier.size(18.dp))
                                Text("Varroa", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = TextPrimary)
                            }
                            val count = latestVarroa?.miteCount ?: 0
                            Text(
                                text = "$count acari",
                                style = MaterialTheme.typography.headlineMedium,
                                color = if (count >= 8) StatusAlertRed else if (count >= 3) StatusWarningYellow else StatusOkGreen,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (latestVarroa != null) sdf.format(Date(latestVarroa.date)) else "Nessun dato",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextMuted
                            )
                        }
                    }

                    // Trattamento Box
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .border(1.dp, BorderLight, RoundedCornerShape(16.dp)),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = SurfaceLight)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Icon(Icons.Default.Medication, contentDescription = null, tint = CyberTealDark, modifier = Modifier.size(18.dp))
                                Text("Trattamento", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = TextPrimary)
                            }
                            if (activeTreatment != null) {
                                Text(activeTreatment.productName, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = TextPrimary)
                                Text("Sospensione: ${activeTreatment.withdrawalDays} gg", style = MaterialTheme.typography.bodySmall, color = StatusWarningYellow, fontWeight = FontWeight.Bold)
                            } else {
                                Text("Nessun trattamento", style = MaterialTheme.typography.bodyMedium, color = StatusOkGreen, fontWeight = FontWeight.SemiBold)
                                Text("in corso", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                            }
                        }
                    }
                }
            }

            // 6. STORICO ISPEZIONI
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Storico Ispezioni (${inspections.size})",
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary
                    )
                }
            }

            if (inspections.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = SurfaceLight)
                    ) {
                        Text(
                            text = "Nessuna ispezione registrata per questa arnia.",
                            modifier = Modifier.padding(16.dp),
                            color = TextSecondary
                        )
                    }
                }
            } else {
                items(inspections) { insp ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, BorderLight, RoundedCornerShape(14.dp)),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = SurfaceLight)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = sdf.format(Date(insp.date)),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = CyberTealDark
                                )
                                Text(
                                    text = "Temp.: ${insp.temperament} • Forza: ${insp.strength}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                Text("Regina vista: ${if (insp.queenSeen) "Sì ✓" else "No ✕"}", style = MaterialTheme.typography.bodySmall, color = TextPrimary)
                                Text("Covata: ${insp.broodState}", style = MaterialTheme.typography.bodySmall, color = TextPrimary)
                                Text("Varroa: ${insp.varroaCount}", style = MaterialTheme.typography.bodySmall, color = TextPrimary)
                            }

                            if (insp.notes.isNotBlank()) {
                                Text(
                                    text = "Note: ${insp.notes}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextSecondary
                                )
                            }
                        }
                    }
                }
            }
        }
    }



    // EDIT QUEEN DIALOG (auto-save, no Save button)
    if (showEditQueenDialog) {
        EditQueenDialog(
            hive = hive,
            onDismiss = { showEditQueenDialog = false },
            onSave = { updatedHive ->
                onUpdateHive(updatedHive)
            }
        )
    }

    // EDIT HIVE DIALOG (auto-save, no Save button)
    if (showEditHiveDialog) {
        var name by remember(hive.id) { mutableStateOf(hive.name) }
        var colorHex by remember(hive.id) { mutableStateOf(hive.colorHex) }
        var strength by remember(hive.id) { mutableStateOf(hive.colonyStrength) }
        var nextAction by remember(hive.id) { mutableStateOf(hive.nextActionNote) }
        var hasEditedHive by remember(hive.id) { mutableStateOf(false) }
        var hiveSaveStatus by remember(hive.id) { mutableStateOf("Salvataggio automatico attivo") }

        fun buildUpdatedHive() = hive.copy(
            name = name.trim().ifBlank { hive.name },
            colorHex = colorHex,
            colonyStrength = strength,
            nextActionNote = nextAction
        )

        fun closeHiveDialog() {
            if (hasEditedHive) {
                onUpdateHive(buildUpdatedHive())
            }
            showEditHiveDialog = false
        }

        LaunchedEffect(hive.id, name, colorHex, strength, nextAction) {
            if (!hasEditedHive) return@LaunchedEffect
            hiveSaveStatus = "Salvataggio..."
            delay(300)
            onUpdateHive(buildUpdatedHive())
            hiveSaveStatus = "Salvato automaticamente"
        }

        val colors = listOf(
            "#00B8A9" to "Teal",
            "#FFC94A" to "Giallo",
            "#3B82F6" to "Blu",
            "#10B981" to "Verde",
            "#EF4444" to "Rosso",
            "#8B5CF6" to "Viola"
        )

        AlertDialog(
            onDismissRequest = { closeHiveDialog() },
            title = {
                Column {
                    Text("Modifica ${hive.name}", fontWeight = FontWeight.Bold)
                    Text(
                        text = hiveSaveStatus,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (hiveSaveStatus == "Salvato automaticamente") StatusOkGreen else CyberTealDark,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = {
                            name = it
                            hasEditedHive = true
                        },
                        label = { Text("Nome Arnia") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = nextAction,
                        onValueChange = {
                            nextAction = it
                            hasEditedHive = true
                        },
                        label = { Text("Da controllare prossima volta") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedButton(
                        onClick = {
                            closeHiveDialog()
                            showEditQueenDialog = true
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Default.Female, contentDescription = null, tint = HoneyGoldDark, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Modifica Scheda Regina", fontWeight = FontWeight.SemiBold)
                    }

                    Text("Colore identificativo cassa:", style = MaterialTheme.typography.bodyMedium)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        colors.forEach { (hex, _) ->
                            val c = Color(android.graphics.Color.parseColor(hex))
                            val isSel = hex == colorHex
                            Box(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(c)
                                    .clickable {
                                        colorHex = hex
                                        hasEditedHive = true
                                    }
                                    .border(if (isSel) 3.dp else 1.dp, if (isSel) TextPrimary else Color.White, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                if (isSel) Icon(Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            },
            confirmButton = {
                FilledTonalButton(onClick = { closeHiveDialog() }) {
                    Text("Chiudi", fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    // DELETE CONFIRM DIALOG
    if (showDeleteConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirmDialog = false },
            icon = { Icon(Icons.Default.Warning, contentDescription = null, tint = StatusAlertRed) },
            title = { Text("Vuoi davvero eliminare ${hive.name}?", fontWeight = FontWeight.Bold) },
            text = {
                Text("L'eliminazione rimuoverà l'arnia e tutti i controlli salvati. Confermi?")
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteHive(hive)
                        showDeleteConfirmDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = StatusAlertRed)
                ) {
                    Text("Elimina")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirmDialog = false }) {
                    Text("Annulla")
                }
            }
        )
    }
}
