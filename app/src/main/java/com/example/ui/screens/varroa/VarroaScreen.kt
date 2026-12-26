package com.example.ui.screens.varroa

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.entity.HiveEntity
import com.example.data.local.entity.VarroaEntity
import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun VarroaScreen(
    varroaRecords: List<VarroaEntity>,
    hives: List<HiveEntity>,
    onSaveVarroa: (hiveId: Long, count: Int, method: String, notes: String?) -> Unit,
    onDeleteVarroa: (VarroaEntity) -> Unit
) {
    var showAddDialog by remember { mutableStateOf(false) }
    var itemToDelete by remember { mutableStateOf<VarroaEntity?>(null) }
    val sdf = remember { SimpleDateFormat("dd/MM/yyyy", Locale.ITALIAN) }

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
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Monitoraggio Varroa",
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = "Registra manualmente la caduta naturale o il conteggio dopo campionamento",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted
                    )

                    Button(
                        onClick = { showAddDialog = true },
                        enabled = hives.isNotEmpty(),
                        colors = ButtonDefaults.buttonColors(containerColor = StatusAlertRed),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Nuovo Conteggio Varroa", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                }
            }

            // THRESHOLD GUIDE CARD
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceLight),
                    modifier = Modifier.fillMaxWidth().border(1.dp, BorderLight, RoundedCornerShape(16.dp))
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Soglie di Intervento: Fondo 24h / Zucchero a Velo",
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextPrimary
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("🟢 < 3: Basso", fontSize = 11.5.sp, color = StatusOkGreen, fontWeight = FontWeight.Bold)
                            Text("🟡 3-7: Allerta", fontSize = 11.5.sp, color = StatusWarningYellow, fontWeight = FontWeight.Bold)
                            Text("🔴 ≥ 8: Trattare", fontSize = 11.5.sp, color = StatusAlertRed, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // VISUAL GRAPHIC (Bar Chart of Recent Counts)
            if (varroaRecords.isNotEmpty()) {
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
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text("Andamento Recenti Conteggi", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = TextPrimary)

                            val recentData = varroaRecords.take(7).reversed()
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(130.dp)
                                    .padding(vertical = 8.dp)
                            ) {
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    val w = size.width
                                    val h = size.height
                                    val count = recentData.size
                                    if (count > 0) {
                                        val barWidth = (w / count) * 0.55f
                                        val spacing = (w / count)
                                        val maxVal = recentData.maxOf { it.miteCount }.coerceAtLeast(10).toFloat()

                                        recentData.forEachIndexed { i, record ->
                                            val barHeight = (record.miteCount / maxVal) * (h * 0.8f)
                                            val x = i * spacing + (spacing - barWidth) / 2
                                            val y = h - barHeight

                                            val color = when {
                                                record.miteCount >= 8 -> StatusAlertRed
                                                record.miteCount >= 3 -> StatusWarningYellow
                                                else -> StatusOkGreen
                                            }

                                            drawRoundRect(
                                                color = color,
                                                topLeft = Offset(x, y),
                                                size = Size(barWidth, barHeight),
                                                cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                                            )
                                        }
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                recentData.forEach {
                                    val hiveName = hives.firstOrNull { h -> h.id == it.hiveId }?.name ?: "Arnia"
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text("${it.miteCount}", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = TextPrimary)
                                        Text(hiveName.take(6), fontSize = 10.sp, color = TextMuted)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // LIST OF RECORDS
            if (varroaRecords.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 20.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = SurfaceLight)
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Default.BugReport, contentDescription = null, tint = StatusAlertRed, modifier = Modifier.size(44.dp))
                            Text("Nessun conteggio registrato", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                            Text("Tocca 'Nuovo Conteggio Varroa' per annotare gli acari rilevati nelle tue arnie.", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                        }
                    }
                }
            } else {
                items(varroaRecords) { record ->
                    val hiveName = hives.firstOrNull { it.id == record.hiveId }?.name ?: "Arnia ${record.hiveId}"

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, BorderLight, RoundedCornerShape(16.dp)),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = SurfaceLight)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Surface(
                                color = if (record.miteCount >= 8) StatusAlertBg else if (record.miteCount >= 3) StatusWarningBg else StatusOkBg,
                                shape = RoundedCornerShape(12.dp),
                                border = androidx.compose.foundation.BorderStroke(
                                    1.dp,
                                    if (record.miteCount >= 8) StatusAlertRed else if (record.miteCount >= 3) StatusWarningYellow else StatusOkGreen
                                ),
                                modifier = Modifier.size(60.dp)
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxSize(),
                                    verticalArrangement = Arrangement.Center,
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = "${record.miteCount}",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 20.sp,
                                        color = if (record.miteCount >= 8) StatusAlertRed else if (record.miteCount >= 3) StatusWarningYellow else StatusOkGreen
                                    )
                                    Text("acari", fontSize = 10.sp, color = TextMuted)
                                }
                            }

                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = hiveName,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary
                                )
                                Text(
                                    text = "Metodo: ${record.method}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                                Text(
                                    text = sdf.format(Date(record.date)),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextMuted
                                )
                                if (!record.notes.isNullOrBlank()) {
                                    Text(
                                        text = record.notes,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary
                                    )
                                }
                            }

                            IconButton(onClick = { itemToDelete = record }) {
                                Icon(Icons.Default.DeleteOutline, contentDescription = "Elimina", tint = StatusAlertRed)
                            }
                        }
                    }
                }
            }
        }
    }

    // ADD VARROA DIALOG (Manual text & stepper input)
    if (showAddDialog) {
        var selectedHiveId by remember { mutableStateOf(hives.firstOrNull()?.id ?: 1L) }
        var countText by remember { mutableStateOf("0") }
        var method by remember { mutableStateOf("Fondo Diagnostico (24h)") }
        var notes by remember { mutableStateOf("") }

        val parsedCount = countText.toIntOrNull()?.coerceAtLeast(0) ?: 0
        val methods = listOf("Fondo Diagnostico (24h)", "Zucchero a Velo", "Alcol Wash", "Ispezione Nido")

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Registra Conteggio Varroa", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Seleziona Arnia:", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                    LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(hives) { h ->
                            FilterChip(
                                selected = h.id == selectedHiveId,
                                onClick = { selectedHiveId = h.id },
                                label = { Text(h.name, fontSize = 12.sp) }
                            )
                        }
                    }

                    Text("Numero Acari Contati:", fontWeight = FontWeight.SemiBold)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = { countText = (parsedCount - 1).coerceAtLeast(0).toString() }) {
                            Icon(Icons.Default.RemoveCircleOutline, contentDescription = "Diminuisci")
                        }
                        OutlinedTextField(
                            value = countText,
                            onValueChange = { input ->
                                if (input.all { it.isDigit() } && input.length <= 4) {
                                    countText = input
                                }
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = { countText = (parsedCount + 1).toString() }) {
                            Icon(Icons.Default.AddCircleOutline, contentDescription = "Aumenta")
                        }
                    }

                    Text("Metodo di Monitoraggio:", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                    methods.forEach { m ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { method = m }
                                .padding(vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            RadioButton(selected = method == m, onClick = { method = m })
                            Text(m, fontSize = 14.sp)
                        }
                    }

                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = { Text("Note aggiuntive (opzionali)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSaveVarroa(selectedHiveId, parsedCount, method, notes.ifBlank { null })
                        showAddDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = StatusAlertRed)
                ) {
                    Text("Salva Conteggio")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) {
                    Text("Annulla")
                }
            }
        )
    }

    // DELETE CONFIRM
    itemToDelete?.let { rec ->
        AlertDialog(
            onDismissRequest = { itemToDelete = null },
            title = { Text("Eliminare registrazione?") },
            text = { Text("Confermi l'eliminazione del conteggio varroa di ${rec.miteCount} acari?") },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteVarroa(rec)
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
