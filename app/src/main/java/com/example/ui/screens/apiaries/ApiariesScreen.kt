package com.example.ui.screens.apiaries

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.entity.ApiaryEntity
import com.example.data.local.entity.HiveEntity
import com.example.ui.components.HiveRationalBoxIcon
import com.example.ui.components.StatusBadge
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ApiariesScreen(
    apiaries: List<ApiaryEntity>,
    allHives: List<HiveEntity>,
    selectedApiaryId: Long?,
    onSelectApiary: (Long) -> Unit,
    onSelectHive: (Long) -> Unit,
    onCreateApiary: (name: String, zone: String, location: String) -> Unit,
    onUpdateApiary: (ApiaryEntity) -> Unit,
    onDeleteApiary: (ApiaryEntity) -> Unit,
    onCreateHive: (apiaryId: Long, name: String, colorHex: String) -> Unit
) {
    var showAddApiaryDialog by remember { mutableStateOf(false) }
    var showAddHiveDialog by remember { mutableStateOf(false) }
    var showDeleteConfirmDialog by remember { mutableStateOf<ApiaryEntity?>(null) }
    var apiaryToEdit by remember { mutableStateOf<ApiaryEntity?>(null) }

    val activeApiary = apiaries.firstOrNull { it.id == selectedApiaryId } ?: apiaries.firstOrNull()
    val apiaryHives = allHives.filter { it.apiaryId == (activeApiary?.id ?: 0L) }

    val sdf = SimpleDateFormat("d MMM", Locale.ITALIAN)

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
            // TOP HEADER & ADD APIARY BUTTON
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "I Tuoi Apiari",
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )

                    Button(
                        onClick = { showAddApiaryDialog = true },
                        colors = ButtonDefaults.buttonColors(containerColor = CyberTealContainer),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.AddLocationAlt, contentDescription = null, tint = OnCyberTealContainer, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Nuovo Apiario", color = OnCyberTealContainer, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // APIARY SELECTOR CHIPS (Grandi pulsanti/chip per apicoltori)
            item {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(apiaries) { apiary ->
                        val isSelected = apiary.id == activeApiary?.id
                        val count = allHives.count { it.apiaryId == apiary.id }

                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (isSelected) CyberTealPrimary else SurfaceLight,
                            border = androidx.compose.foundation.BorderStroke(
                                width = if (isSelected) 2.dp else 1.dp,
                                color = if (isSelected) CyberTealDark else BorderLight
                            ),
                            modifier = Modifier.clickable { onSelectApiary(apiary.id) }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Place,
                                    contentDescription = null,
                                    tint = if (isSelected) Color.White else CyberTealDark,
                                    modifier = Modifier.size(20.dp)
                                )
                                Column {
                                    Text(
                                        text = apiary.name,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp,
                                        color = if (isSelected) Color.White else TextPrimary
                                    )
                                    Text(
                                        text = "$count arnie • ${apiary.zone}",
                                        fontSize = 13.sp,
                                        color = if (isSelected) Color.White.copy(alpha = 0.85f) else TextMuted
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // ACTIVE APIARY DETAILS CARD (Compact, refined layout)
            if (activeApiary != null) {
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, BorderLight, RoundedCornerShape(16.dp)),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = SurfaceLight)
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = activeApiary.name,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = TextPrimary,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "${activeApiary.location} (${activeApiary.zone})",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontSize = 11.5.sp,
                                        color = TextSecondary
                                    )
                                }

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(onClick = { apiaryToEdit = activeApiary }) {
                                        Icon(Icons.Default.Edit, contentDescription = "Modifica Apiario", tint = CyberTealDark, modifier = Modifier.size(20.dp))
                                    }
                                    IconButton(onClick = { showDeleteConfirmDialog = activeApiary }) {
                                        Icon(Icons.Default.DeleteOutline, contentDescription = "Elimina Apiario", tint = StatusAlertRed, modifier = Modifier.size(20.dp))
                                    }
                                }
                            }
                        }
                    }
                }

                // HIVES GRID HEADER
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Arnie in ${activeApiary.name} (${apiaryHives.size})",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )

                        Button(
                            onClick = { showAddHiveDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = CyberTealPrimary),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Aggiungi Arnia", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                }

                // HIVES LIST / GRID
                if (apiaryHives.isEmpty()) {
                    item {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 20.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = SurfaceLight)
                        ) {
                            Column(
                                modifier = Modifier.padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(Icons.Default.Hive, contentDescription = null, tint = CyberTealPrimary, modifier = Modifier.size(48.dp))
                                Text(
                                    text = "Nessuna arnia in questo apiario",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimary
                                )
                                Text(
                                    text = "Tocca 'Aggiungi Arnia' per inserire la prima arnia con il suo colore identificativo.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextSecondary
                                )
                                Button(
                                    onClick = { showAddHiveDialog = true },
                                    colors = ButtonDefaults.buttonColors(containerColor = CyberTealPrimary)
                                ) {
                                    Text("Aggiungi Arnia")
                                }
                            }
                        }
                    }
                } else {
                    items(apiaryHives) { hive ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, BorderLight, RoundedCornerShape(18.dp))
                                .clickable { onSelectHive(hive.id) },
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = SurfaceLight)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                // Custom Rational Hive Graphic
                                HiveRationalBoxIcon(
                                    colorHex = hive.colorHex,
                                    status = hive.status,
                                    sizeDp = 76.dp
                                )

                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(
                                            text = hive.name,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = TextPrimary
                                        )
                                    }

                                    StatusBadge(status = hive.status)

                                    val lastCheckStr = if (hive.lastInspectionDate > 0) {
                                        "Ultimo controllo: ${sdf.format(Date(hive.lastInspectionDate))}"
                                    } else {
                                        "Nessuna ispezione"
                                    }
                                    Text(
                                        text = lastCheckStr,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextMuted
                                    )

                                    if (!hive.alertMessage.isNullOrBlank()) {
                                        Text(
                                            text = "⚠️ ${hive.alertMessage}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = if (hive.status == "ALERT") StatusAlertRed else StatusWarningYellow,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }

                                Icon(
                                    Icons.Default.ChevronRight,
                                    contentDescription = "Visualizza Dettagli Arnia",
                                    tint = TextSecondary,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // ADD APIARY DIALOG (manual text entry only)
    if (showAddApiaryDialog) {
        var name by remember { mutableStateOf("") }
        var zone by remember { mutableStateOf("Collina") }
        var location by remember { mutableStateOf("") }

        val zonesList = listOf("Collina", "Pianura", "Montagna", "Costa", "Giardino / Urbano")

        AlertDialog(
            onDismissRequest = { showAddApiaryDialog = false },
            title = { Text("Nuovo Apiario", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Nome Apiario *") },
                        placeholder = { Text("es: Bosco Nord, Postazione Colle") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = location,
                        onValueChange = { location = it },
                        label = { Text("Località o Note opzionali") },
                        placeholder = { Text("es: Podere La Quercia") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    Text("Zona climatica / ambientale:", style = MaterialTheme.typography.bodyMedium)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(zonesList) { z ->
                            FilterChip(
                                selected = z == zone,
                                onClick = { zone = z },
                                label = { Text(z) },
                                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = CyberTealContainer)
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (name.isNotBlank()) {
                            onCreateApiary(
                                name.trim(),
                                zone,
                                location.trim().ifBlank { name.trim() }
                            )
                            showAddApiaryDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CyberTealPrimary)
                ) {
                    Text("Crea Apiario")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddApiaryDialog = false }) {
                    Text("Annulla")
                }
            }
        )
    }

    // ADD HIVE DIALOG
    if (showAddHiveDialog && activeApiary != null) {
        var hiveName by remember { mutableStateOf("Arnia ${apiaryHives.size + 1}") }
        var colorHex by remember { mutableStateOf("#00B8A9") }

        val colors = listOf(
            "#00B8A9" to "Teal",
            "#FFC94A" to "Giallo",
            "#3B82F6" to "Blu",
            "#10B981" to "Verde",
            "#EF4444" to "Rosso",
            "#8B5CF6" to "Viola",
            "#F97316" to "Arancione"
        )

        AlertDialog(
            onDismissRequest = { showAddHiveDialog = false },
            title = { Text("Nuova Arnia in ${activeApiary.name}", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = hiveName,
                        onValueChange = { hiveName = it },
                        label = { Text("Nome / Numero Arnia") },
                        modifier = Modifier.fillMaxWidth()
                    )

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
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(c)
                                    .clickable { colorHex = hex }
                                    .border(
                                        width = if (isSel) 3.dp else 1.dp,
                                        color = if (isSel) TextPrimary else Color.White,
                                        shape = CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (isSel) Icon(Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (hiveName.isNotBlank()) {
                            onCreateHive(activeApiary.id, hiveName, colorHex)
                            showAddHiveDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CyberTealPrimary)
                ) {
                    Text("Aggiungi Arnia")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddHiveDialog = false }) {
                    Text("Annulla")
                }
            }
        )
    }

    // DELETE APIARY CONFIRM DIALOG
    showDeleteConfirmDialog?.let { apiaryToDelete ->
        AlertDialog(
            onDismissRequest = { showDeleteConfirmDialog = null },
            icon = { Icon(Icons.Default.Warning, contentDescription = null, tint = StatusAlertRed) },
            title = { Text("Eliminare ${apiaryToDelete.name}?", fontWeight = FontWeight.Bold) },
            text = {
                Text("Attenzione: l'eliminazione dell'apiario rimuoverà tutte le arnie e i dati associati. Questa operazione non può essere annullata.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteApiary(apiaryToDelete)
                        showDeleteConfirmDialog = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = StatusAlertRed)
                ) {
                    Text("Elimina Definitivamente")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirmDialog = null }) {
                    Text("Annulla")
                }
            }
        )
    }

    // EDIT APIARY DIALOG (manual text entry, auto-save without Save button)
    apiaryToEdit?.let { apiary ->
        var editName by remember(apiary.id) { mutableStateOf(apiary.name) }
        var editLocation by remember(apiary.id) { mutableStateOf(apiary.location) }
        var editZone by remember(apiary.id) { mutableStateOf(apiary.zone) }
        var hasEditedApiary by remember(apiary.id) { mutableStateOf(false) }
        var apiarySaveStatus by remember(apiary.id) { mutableStateOf("Salvataggio automatico attivo") }
        val zonesList = listOf("Collina", "Pianura", "Montagna", "Costa", "Giardino / Urbano")

        fun buildUpdatedApiary(): ApiaryEntity? {
            val trimmedName = editName.trim()
            if (trimmedName.isBlank()) return null
            return apiary.copy(
                name = trimmedName,
                location = editLocation.trim().ifBlank { trimmedName },
                zone = editZone
            )
        }

        fun closeApiaryDialog() {
            if (hasEditedApiary) {
                buildUpdatedApiary()?.let { onUpdateApiary(it) }
            }
            apiaryToEdit = null
        }

        LaunchedEffect(apiary.id, editName, editLocation, editZone) {
            if (!hasEditedApiary) return@LaunchedEffect
            if (editName.isBlank()) {
                apiarySaveStatus = "Inserisci un nome valido"
                return@LaunchedEffect
            }
            apiarySaveStatus = "Salvataggio..."
            delay(300)
            buildUpdatedApiary()?.let {
                onUpdateApiary(it)
                apiarySaveStatus = "Salvato automaticamente"
            }
        }

        AlertDialog(
            onDismissRequest = { closeApiaryDialog() },
            title = {
                Column {
                    Text("Modifica Apiario", fontWeight = FontWeight.Bold)
                    Text(
                        text = apiarySaveStatus,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (apiarySaveStatus == "Salvato automaticamente") StatusOkGreen else CyberTealDark,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = editName,
                        onValueChange = {
                            editName = it
                            hasEditedApiary = true
                        },
                        label = { Text("Nome Apiario *") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = editLocation,
                        onValueChange = {
                            editLocation = it
                            hasEditedApiary = true
                        },
                        label = { Text("Località o Note") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    Text("Zona climatica / ambientale:", style = MaterialTheme.typography.bodyMedium)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(zonesList) { z ->
                            FilterChip(
                                selected = z == editZone,
                                onClick = {
                                    editZone = z
                                    hasEditedApiary = true
                                },
                                label = { Text(z) },
                                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = CyberTealContainer)
                            )
                        }
                    }
                }
            },
            confirmButton = {
                FilledTonalButton(onClick = { closeApiaryDialog() }) {
                    Text("Chiudi", fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}
