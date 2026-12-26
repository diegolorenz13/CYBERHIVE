package com.example.ui.screens.hives

import android.content.Intent
import androidx.compose.animation.*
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import android.widget.Toast
import com.example.data.local.entity.*
import com.example.ui.components.EditQueenDialog
import com.example.ui.components.HiveRationalBoxIcon
import com.example.ui.components.StatusBadge
import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * CARTELLA DIGITALE DELL'ARNIA (Digital Hive Folder & Inspection Archive)
 *
 * Aperta dal dettaglio dell'arnia.
 * Presenta ogni ispezione passata come un file documento digitale:
 * "Ispezione [Giorno] [Mese] [Anno] ore [HH:mm]", rigorosamente ordinata
 * dalla più recente alla più vecchia.
 */
@Composable
fun HiveFolderScreen(
    hive: HiveEntity,
    apiary: ApiaryEntity?,
    inspections: List<InspectionEntity>,
    treatments: List<TreatmentEntity>,
    varroaRecords: List<VarroaEntity>,
    onBack: () -> Unit,
    onNewManualInspection: (hiveId: Long) -> Unit,
    onOpenFrameMap: (hiveId: Long) -> Unit,
    onUpdateHive: (HiveEntity) -> Unit = {}
) {
    val context = LocalContext.current
    var searchQuery by remember { mutableStateOf("") }
    var selectedYearFilter by remember { mutableStateOf("TUTTI") } // "TUTTI", "2026", "2025"
    var selectedInspectionForDetail by remember { mutableStateOf<InspectionEntity?>(null) }
    var showEditQueenDialog by remember { mutableStateOf(false) }

    // Date Formatters: strictly "Giorno Mese Anno ore HH:mm"
    val docTitleFormatter = remember {
        SimpleDateFormat("d MMMM yyyy 'ore' HH:mm", Locale.ITALIAN)
    }
    val shortDateFormatter = remember {
        SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.ITALIAN)
    }
    val yearFormatter = remember {
        SimpleDateFormat("yyyy", Locale.ITALIAN)
    }

    // Sort strictly from newest to oldest
    val sortedInspections = remember(inspections) {
        inspections.sortedByDescending { it.date }
    }

    // Available years for filter chips
    val availableYears = remember(sortedInspections) {
        val years = sortedInspections.map { yearFormatter.format(Date(it.date)) }.distinct()
        listOf("TUTTI") + years
    }

    // Filtered by year and search
    val filteredInspections = remember(sortedInspections, selectedYearFilter, searchQuery) {
        sortedInspections.filter { insp ->
            val matchYear = if (selectedYearFilter == "TUTTI") true else yearFormatter.format(Date(insp.date)) == selectedYearFilter
            val matchSearch = if (searchQuery.isBlank()) true else {
                val title = docTitleFormatter.format(Date(insp.date)).lowercase(Locale.ITALIAN)
                val notes = insp.notes.lowercase(Locale.ITALIAN)
                val nextPlan = insp.nextCheckPlan.lowercase(Locale.ITALIAN)
                val temp = insp.temperament.lowercase(Locale.ITALIAN)
                title.contains(searchQuery.lowercase(Locale.ITALIAN)) ||
                        notes.contains(searchQuery.lowercase(Locale.ITALIAN)) ||
                        nextPlan.contains(searchQuery.lowercase(Locale.ITALIAN)) ||
                        temp.contains(searchQuery.lowercase(Locale.ITALIAN))
            }
            matchYear && matchSearch
        }
    }

    val hiveColor = try {
        Color(android.graphics.Color.parseColor(hive.colorHex.ifBlank { "#00B8A9" }))
    } catch (e: Exception) {
        CyberTealPrimary
    }

    Scaffold(
        containerColor = Color(0xFF0F172A), // Modern Cyber/OS Dark theme for Folder
        topBar = {
            Surface(
                color = Color(0xFF1E293B),
                shadowElevation = 4.dp
            ) {
                Column {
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
                                Icon(Icons.Default.ArrowBack, contentDescription = "Indietro", tint = Color.White)
                            }
                            Column {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        Icons.Default.FolderOpen,
                                        contentDescription = null,
                                        tint = Color(0xFFFBBF24),
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Text(
                                        text = "Cartella: ${hive.name}",
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                                Text(
                                    text = "${apiary?.name ?: "Apiario"} • Fascicolo Digitale",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFF94A3B8)
                                )
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {

                            // Share / Export Dossier
                            IconButton(
                                onClick = {
                                    val exportText = buildHiveDossierText(hive, apiary, sortedInspections, docTitleFormatter)
                                    val sendIntent = Intent().apply {
                                        action = Intent.ACTION_SEND
                                        putExtra(Intent.EXTRA_TEXT, exportText)
                                        type = "text/plain"
                                    }
                                    val shareIntent = Intent.createChooser(sendIntent, "Esporta Fascicolo ${hive.name}")
                                    context.startActivity(shareIntent)
                                }
                            ) {
                                Icon(Icons.Default.Share, contentDescription = "Esporta Fascicolo", tint = Color(0xFF38BDF8))
                            }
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
            verticalArrangement = Arrangement.spacedBy(14.dp),
            contentPadding = PaddingValues(top = 14.dp, bottom = 96.dp)
        ) {
            // 1. CARTELLA HEADER DOSSIER HERO
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, Color(0xFF334155), RoundedCornerShape(20.dp)),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Folder title badge and hive icon
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(52.dp)
                                        .background(hiveColor.copy(alpha = 0.2f), RoundedCornerShape(14.dp))
                                        .border(2.dp, hiveColor, RoundedCornerShape(14.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    HiveRationalBoxIcon(colorHex = hive.colorHex, status = hive.status, sizeDp = 34.dp)
                                }

                                Column {
                                    Text(
                                        text = hive.name,
                                        style = MaterialTheme.typography.headlineSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                    Text(
                                        text = "Regina: ${hive.queenColor} (${hive.queenYear})",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color(0xFF94A3B8)
                                    )
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (hive.status == "OK") StatusOkGreen.copy(alpha = 0.2f) else StatusAlertRed.copy(alpha = 0.2f),
                                border = androidx.compose.foundation.BorderStroke(
                                    1.dp,
                                    if (hive.status == "OK") StatusOkGreen else StatusAlertRed
                                )
                            ) {
                                Text(
                                    text = if (hive.status == "OK") "🟢 In Salute" else "🔴 Allerta",
                                    color = if (hive.status == "OK") StatusOkGreen else StatusAlertRed,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }

                        HorizontalDivider(color = Color(0xFF334155))

                        // Stats & Queen Info Grid
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text("Archivio Ispezioni", fontSize = 11.sp, color = Color(0xFF94A3B8))
                                Text(
                                    "${sortedInspections.size} File Registrati",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }

                            Column(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { showEditQueenDialog = true }
                                    .padding(horizontal = 4.dp, vertical = 2.dp)
                            ) {
                                Text("Stato Regina ✎", fontSize = 11.sp, color = CyberTealPrimary)
                                Text(
                                    "👑 ${hive.queenColor} (${hive.queenYear})",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFFBBF24)
                                )
                            }

                            Column {
                                Text("Forza Colonia", fontSize = 11.sp, color = Color(0xFF94A3B8))
                                Text(
                                    "💪 ${hive.colonyStrength}",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }

                        // Promemoria Prossima Azione
                        if (hive.nextActionNote.isNotBlank()) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Color(0xFF0F172A),
                                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF334155)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        Icons.Default.TipsAndUpdates,
                                        contentDescription = null,
                                        tint = Color(0xFFFBBF24),
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Column {
                                        Text("Prossimo Obiettivo / Azione:", fontSize = 11.sp, color = Color(0xFF94A3B8), fontWeight = FontWeight.Bold)
                                        Text(hive.nextActionNote, fontSize = 13.sp, color = Color(0xFFE2E8F0), fontWeight = FontWeight.Medium)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 2. QUICK FIELD ACTIONS
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = { onNewManualInspection(hive.id) },
                        colors = ButtonDefaults.buttonColors(containerColor = CyberTealPrimary),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1.2f)
                            .height(50.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp)
                    ) {
                        Icon(Icons.Default.Assignment, contentDescription = null, tint = Color.Black, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Nuova Ispezione", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 13.sp, maxLines = 1)
                    }

                    OutlinedButton(
                        onClick = { onOpenFrameMap(hive.id) },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF475569)),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp)
                    ) {
                        Icon(Icons.Default.ViewModule, contentDescription = null, tint = Color(0xFF38BDF8), modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Mappa Favi", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, maxLines = 1)
                    }
                }
            }

            // 3. SEARCH & YEAR FILTER ROW (Come un File Explorer del PC)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    // Search Bar
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("Cerca nel fascicolo ispezioni...", color = Color(0xFF64748B), fontSize = 13.sp) },
                        leadingIcon = {
                            Icon(Icons.Default.Search, contentDescription = null, tint = Color(0xFF94A3B8), modifier = Modifier.size(18.dp))
                        },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(Icons.Default.Clear, contentDescription = "Pulisci", tint = Color(0xFF94A3B8), modifier = Modifier.size(16.dp))
                                }
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = Color(0xFF1E293B),
                            unfocusedContainerColor = Color(0xFF1E293B),
                            focusedBorderColor = CyberTealPrimary,
                            unfocusedBorderColor = Color(0xFF334155),
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        singleLine = true
                    )

                    // Year Filter Chips
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(availableYears) { year ->
                            val isSelected = year == selectedYearFilter
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = if (isSelected) CyberTealPrimary else Color(0xFF1E293B),
                                border = androidx.compose.foundation.BorderStroke(
                                    1.dp,
                                    if (isSelected) CyberTealDark else Color(0xFF334155)
                                ),
                                modifier = Modifier.clickable { selectedYearFilter = year }
                            ) {
                                Text(
                                    text = if (year == "TUTTI") "Tutti gli Anni" else "Anno $year",
                                    color = if (isSelected) Color.Black else Color(0xFFCBD5E1),
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    fontSize = 12.sp,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }

            // 4. SECTION TITLE: FILE ISPEZIONI ORDINATI DALLA PIU' RECENTE ALLA PIU' VECCHIA
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Default.FolderZip, contentDescription = null, tint = Color(0xFFFBBF24), modifier = Modifier.size(18.dp))
                        Text(
                            text = "Fascicolo Documentale (${filteredInspections.size})",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }

                    Text(
                        text = "Ordinamento: Recenti ⬇",
                        fontSize = 11.sp,
                        color = CyberTealPrimary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            // 5. INSPECTION FILES LIST
            if (filteredInspections.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, Color(0xFF334155), RoundedCornerShape(16.dp)),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                Icons.Default.FolderOff,
                                contentDescription = null,
                                tint = Color(0xFF64748B),
                                modifier = Modifier.size(48.dp)
                            )
                            Text(
                                text = "Nessun documento di ispezione trovato",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Registra una nuova scheda manuale per iniziare lo storico di questa arnia.",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFF94A3B8),
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                        }
                    }
                }
            } else {
                items(filteredInspections) { insp ->
                    InspectionDocumentFileCard(
                        inspection = insp,
                        titleFormatted = "Ispezione ${docTitleFormatter.format(Date(insp.date))}",
                        onClick = { selectedInspectionForDetail = insp }
                    )
                }
            }
        }
    }

    // INSPECTION DETAIL DIALOG (Expanded Technical Document Sheet)
    selectedInspectionForDetail?.let { insp ->
        InspectionDocumentDetailDialog(
            inspection = insp,
            hiveName = hive.name,
            apiaryName = apiary?.name ?: "Apiario",
            titleFormatted = "Ispezione ${docTitleFormatter.format(Date(insp.date))}",
            onDismiss = { selectedInspectionForDetail = null }
        )
    }

    if (showEditQueenDialog) {
        EditQueenDialog(
            hive = hive,
            onDismiss = { showEditQueenDialog = false },
            onSave = { updatedHive ->
                onUpdateHive(updatedHive)
            }
        )
    }

}

/**
 * Single Inspection Item styled as a Digital Document File (e.g. "📄 Ispezione 17 Agosto 2026 ore 10:30")
 */
@Composable
private fun InspectionDocumentFileCard(
    inspection: InspectionEntity,
    titleFormatted: String,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .border(1.dp, Color(0xFF334155), RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B))
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // File Header: Document Icon + Name (Giorno Mese Anno ore HH:mm) + Action Arrow
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .background(Color(0xFF0F172A), RoundedCornerShape(10.dp))
                            .border(1.dp, Color(0xFF475569), RoundedCornerShape(10.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.Description,
                            contentDescription = null,
                            tint = CyberTealPrimary,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    Column {
                        Text(
                            text = titleFormatted,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Doc. Id: #INSP-${inspection.id} • Formato Certificato HIVE",
                            style = MaterialTheme.typography.bodySmall,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 10.sp,
                            color = Color(0xFF64748B)
                        )
                    }
                }

                Icon(
                    Icons.Default.ChevronRight,
                    contentDescription = "Apri File",
                    tint = Color(0xFF94A3B8),
                    modifier = Modifier.size(20.dp)
                )
            }

            HorizontalDivider(color = Color(0xFF334155).copy(alpha = 0.6f))

            // Badges Row: Queen seen, Strength, Temperament, Varroa, Honey %
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // Queen
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (inspection.queenSeen) Color(0xFF065F46) else Color(0xFF7F1D1D)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            text = if (inspection.queenSeen) "👑 Regina Vista" else "👑 Non Vista",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }

                // Brood State
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color(0xFF0F172A),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF475569))
                ) {
                    Text(
                        text = "🥚 Covata: ${inspection.broodState}",
                        fontSize = 11.sp,
                        color = Color(0xFFE2E8F0),
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                    )
                }

                // Strength
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color(0xFF0F172A),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF475569))
                ) {
                    Text(
                        text = "💪 ${inspection.strength}",
                        fontSize = 11.sp,
                        color = Color(0xFFE2E8F0),
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                    )
                }

                // Varroa
                if (inspection.varroaCount > 0) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (inspection.varroaCount >= 8) Color(0xFF991B1B) else Color(0xFF854D0E)
                    ) {
                        Text(
                            text = "🦗 ${inspection.varroaCount} Varroa",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            // Notes transcript snippet
            if (inspection.notes.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color(0xFF0F172A).copy(alpha = 0.7f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            Icons.Default.ChatBubbleOutline,
                            contentDescription = null,
                            tint = Color(0xFF94A3B8),
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = inspection.notes,
                            fontSize = 12.sp,
                            color = Color(0xFFCBD5E1),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

/**
 * Full Detailed Sheet Dialog for an Inspection Document File
 */
@Composable
private fun InspectionDocumentDetailDialog(
    inspection: InspectionEntity,
    hiveName: String,
    apiaryName: String,
    titleFormatted: String,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = Color(0xFF1E293B),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF475569)),
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.85f)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = titleFormatted,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = "$hiveName • $apiaryName",
                            style = MaterialTheme.typography.bodySmall,
                            color = CyberTealPrimary
                        )
                    }

                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Chiudi", tint = Color.White)
                    }
                }

                HorizontalDivider(color = Color(0xFF334155))

                // Scrollable Document Body
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Parametri Principali
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("PARAMETRI COLONIA", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF94A3B8))

                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Regina vista:", color = Color(0xFFCBD5E1), fontSize = 13.sp)
                                    Text(if (inspection.queenSeen) "Sì ✓ (Presente)" else "Non vista ✕", fontWeight = FontWeight.Bold, color = if (inspection.queenSeen) StatusOkGreen else StatusAlertRed, fontSize = 13.sp)
                                }
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Presenza Uova / Covata fresca:", color = Color(0xFFCBD5E1), fontSize = 13.sp)
                                    Text(if (inspection.eggsPresent) "Presenti ✓" else "Assenti ✕", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 13.sp)
                                }
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Stato Covata:", color = Color(0xFFCBD5E1), fontSize = 13.sp)
                                    Text(inspection.broodState, fontWeight = FontWeight.Bold, color = Color.White, fontSize = 13.sp)
                                }
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Forza Popolazione:", color = Color(0xFFCBD5E1), fontSize = 13.sp)
                                    Text(inspection.strength, fontWeight = FontWeight.Bold, color = Color.White, fontSize = 13.sp)
                                }
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Temperamento Api:", color = Color(0xFFCBD5E1), fontSize = 13.sp)
                                    Text(inspection.temperament, fontWeight = FontWeight.Bold, color = Color.White, fontSize = 13.sp)
                                }
                            }
                        }
                    }

                    // Scorte & Nutrizione
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("SCORTE & RISORSE", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF94A3B8))

                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Scorte Miele:", color = Color(0xFFCBD5E1), fontSize = 13.sp)
                                    Text("${inspection.honeyStoresPercent}%", fontWeight = FontWeight.Bold, color = Color(0xFFFBBF24), fontSize = 13.sp)
                                }
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Scorte Polline (Pane d'api):", color = Color(0xFFCBD5E1), fontSize = 13.sp)
                                    Text("${inspection.pollenStoresPercent}%", fontWeight = FontWeight.Bold, color = Color(0xFFFBBF24), fontSize = 13.sp)
                                }
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Spazio nido disponibile:", color = Color(0xFFCBD5E1), fontSize = 13.sp)
                                    Text("${inspection.spaceAvailablePercent}%", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 13.sp)
                                }
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Nutrizione di soccorso:", color = Color(0xFFCBD5E1), fontSize = 13.sp)
                                    Text(if (inspection.feedingNeeded) "Necessaria ⚠️" else "Non necessaria", fontWeight = FontWeight.Bold, color = if (inspection.feedingNeeded) StatusWarningYellow else StatusOkGreen, fontSize = 13.sp)
                                }
                            }
                        }
                    }

                    // Sanità & Celle Reali
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("SANITA' & CELLE REALI", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF94A3B8))

                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Celle Reali:", color = Color(0xFFCBD5E1), fontSize = 13.sp)
                                    Text("${inspection.queenCellsCount} (${inspection.queenCellsType})", fontWeight = FontWeight.Bold, color = if (inspection.queenCellsCount > 0) StatusWarningYellow else Color.White, fontSize = 13.sp)
                                }
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Conteggio Varroa:", color = Color(0xFFCBD5E1), fontSize = 13.sp)
                                    Text("${inspection.varroaCount} acari", fontWeight = FontWeight.Bold, color = if (inspection.varroaCount >= 8) StatusAlertRed else Color.White, fontSize = 13.sp)
                                }
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Sospetto Peste Americana/Europea:", color = Color(0xFFCBD5E1), fontSize = 13.sp)
                                    Text(if (inspection.diseaseFoulbrood) "POSITIVO ⚠️" else "Negativo", fontWeight = FontWeight.Bold, color = if (inspection.diseaseFoulbrood) StatusAlertRed else StatusOkGreen, fontSize = 13.sp)
                                }
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Ali Deformi / DWV:", color = Color(0xFFCBD5E1), fontSize = 13.sp)
                                    Text(if (inspection.diseaseDeformedWing) "Rilevato ⚠️" else "Assente", fontWeight = FontWeight.Bold, color = if (inspection.diseaseDeformedWing) StatusWarningYellow else StatusOkGreen, fontSize = 13.sp)
                                }
                            }
                        }
                    }

                    // Note dell'Ispezione
                    if (inspection.notes.isNotBlank()) {
                        item {
                            Card(
                                colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Icon(Icons.Default.EditNote, contentDescription = null, tint = CyberTealPrimary, modifier = Modifier.size(16.dp))
                                        Text("NOTE DELL'ISPEZIONE", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF94A3B8))
                                    }
                                    Text(inspection.notes, fontSize = 13.sp, color = Color(0xFFE2E8F0), lineHeight = 18.sp)
                                }
                            }
                        }
                    }

                    // Piano Prossimo Controllo
                    if (inspection.nextCheckPlan.isNotBlank()) {
                        item {
                            Card(
                                colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Icon(Icons.Default.NextPlan, contentDescription = null, tint = Color(0xFFFBBF24), modifier = Modifier.size(16.dp))
                                        Text("PIANO PER LA PROSSIMA VISITA", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF94A3B8))
                                    }
                                    Text(inspection.nextCheckPlan, fontSize = 13.sp, color = Color(0xFFE2E8F0), fontWeight = FontWeight.Medium)
                                }
                            }
                        }
                    }
                }

                // Footer Actions
                Button(
                    onClick = {
                        val singleDocText = """
                            FASCICOLO ISPEZIONE - $hiveName
                            Apiario: $apiaryName
                            $titleFormatted
                            -----------------------------------------
                            • Regina Vista: ${if (inspection.queenSeen) "Sì" else "No"}
                            • Uova Presenti: ${if (inspection.eggsPresent) "Sì" else "No"}
                            • Covata: ${inspection.broodState}
                            • Forza: ${inspection.strength}
                            • Temperamento: ${inspection.temperament}
                            • Scorte Miele: ${inspection.honeyStoresPercent}%
                            • Varroa: ${inspection.varroaCount} acari
                            • Celle Reali: ${inspection.queenCellsCount} (${inspection.queenCellsType})
                            • Note: ${inspection.notes}
                            • Prossima Azione: ${inspection.nextCheckPlan}
                        """.trimIndent()

                        val sendIntent = Intent().apply {
                            action = Intent.ACTION_SEND
                            putExtra(Intent.EXTRA_TEXT, singleDocText)
                            type = "text/plain"
                        }
                        context.startActivity(Intent.createChooser(sendIntent, "Condividi Documento Ispezione"))
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CyberTealPrimary),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Icon(Icons.Default.Share, contentDescription = null, tint = Color.Black, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Condividi / Stampa Documento", color = Color.Black, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

/**
 * Builds printable text summary of all past inspections for the hive
 */
private fun buildHiveDossierText(
    hive: HiveEntity,
    apiary: ApiaryEntity?,
    inspections: List<InspectionEntity>,
    formatter: SimpleDateFormat
): String {
    val sb = StringBuilder()
    sb.appendLine("==============================================")
    sb.appendLine("📁 FASCICOLO DIGITALE ARNIA: ${hive.name}")
    sb.appendLine("Apiario: ${apiary?.name ?: "Apiario principale"}")
    sb.appendLine("Regina: ${hive.queenColor} (${hive.queenYear}) - ${if (hive.queenMarked) "Marcata" else "Non marcata"}")
    sb.appendLine("Forza Attuale: ${hive.colonyStrength} | Stato: ${hive.status}")
    sb.appendLine("Totale Ispezioni Archiviate: ${inspections.size}")
    sb.appendLine("==============================================")
    sb.appendLine()

    inspections.forEachIndexed { index, insp ->
        sb.appendLine("📄 [${index + 1}] Ispezione ${formatter.format(Date(insp.date))}")
        sb.appendLine("   • Regina: ${if (insp.queenSeen) "Vista ✓" else "Non vista ✕"} | Uova: ${if (insp.eggsPresent) "Presenti ✓" else "Assenti ✕"} | Covata: ${insp.broodState}")
        sb.appendLine("   • Forza: ${insp.strength} | Temperamento: ${insp.temperament}")
        sb.appendLine("   • Scorte miele: ${insp.honeyStoresPercent}% | Varroa: ${insp.varroaCount} acari")
        if (insp.queenCellsCount > 0) {
            sb.appendLine("   • Celle reali: ${insp.queenCellsCount} (${insp.queenCellsType})")
        }
        if (insp.notes.isNotBlank()) {
            sb.appendLine("   • Note: ${insp.notes}")
        }
        if (insp.nextCheckPlan.isNotBlank()) {
            sb.appendLine("   • Prossima azione: ${insp.nextCheckPlan}")
        }
        sb.appendLine("----------------------------------------------")
    }

    sb.appendLine("Generato da CyberHive AI Studio Beekeeping Suite")
    return sb.toString()
}
