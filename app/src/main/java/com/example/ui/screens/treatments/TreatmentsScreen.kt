package com.example.ui.screens.treatments

import android.content.Intent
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.entity.ApiaryEntity
import com.example.data.local.entity.HiveEntity
import com.example.data.local.entity.TreatmentEntity
import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun TreatmentsScreen(
    treatments: List<TreatmentEntity>,
    apiaries: List<ApiaryEntity>,
    hives: List<HiveEntity>,
    onSaveTreatment: (
        apiaryId: Long,
        hiveId: Long?,
        productName: String,
        activeIngredient: String,
        dose: String,
        withdrawalDays: Int,
        notes: String
    ) -> Unit,
    onDeleteTreatment: (TreatmentEntity) -> Unit
) {
    val context = LocalContext.current
    var showAddDialog by remember { mutableStateOf(false) }
    var treatmentToDelete by remember { mutableStateOf<TreatmentEntity?>(null) }

    val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.ITALIAN)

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
            // HEADER & EXPORT REPORT BUTTON
            item {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Registro Trattamenti",
                            style = MaterialTheme.typography.headlineMedium,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold
                        )

                        IconButton(
                            onClick = {
                                val sb = StringBuilder()
                                sb.append("CYBERHIVE - REGISTRO TRATTAMENTI SANITARI\n")
                                sb.append("Data esportazione: ${sdf.format(Date())}\n\n")
                                treatments.forEach { t ->
                                    val apiaryName = apiaries.firstOrNull { it.id == t.apiaryId }?.name ?: "Apiario"
                                    val hiveName = hives.firstOrNull { it.id == t.hiveId }?.name ?: "Tutte le arnie"
                                    sb.append("• ${sdf.format(Date(t.startDate))} - $apiaryName ($hiveName)\n")
                                    sb.append("  Prodotto: ${t.productName} | P.Attivo: ${t.activeIngredient}\n")
                                    sb.append("  Dose: ${t.dose} | Sospensione: ${t.withdrawalDays} giorni\n")
                                    if (t.notes.isNotBlank()) sb.append("  Note: ${t.notes}\n")
                                    sb.append("\n")
                                }
                                val sendIntent = Intent().apply {
                                    action = Intent.ACTION_SEND
                                    putExtra(Intent.EXTRA_TEXT, sb.toString())
                                    type = "text/plain"
                                }
                                context.startActivity(Intent.createChooser(sendIntent, "Esporta Registro Trattamenti"))
                            },
                            modifier = Modifier
                                .size(38.dp)
                                .background(SurfaceLight, CircleShape)
                                .border(1.dp, BorderLight, CircleShape)
                        ) {
                            Icon(Icons.Default.Share, contentDescription = "Esporta", tint = CyberTealDark, modifier = Modifier.size(18.dp))
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Monitoraggio sanitario e tempi di sospensione",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMuted,
                            modifier = Modifier.weight(1f)
                        )

                        Button(
                            onClick = { showAddDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = HoneyGoldDark),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Nuovo Trattamento", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                }
            }

            // VETERINARY DISCLAIMER BANNER
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = SurfaceVariantLight),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, BorderLight, RoundedCornerShape(14.dp))
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Default.Info, contentDescription = null, tint = TextMuted, modifier = Modifier.size(22.dp))
                        Text(
                            text = "Nota: CYBERHIVE fornisce strumenti di annotazione e promemoria. Rispettare sempre le indicazioni veterinarie e i foglietti illustrativi dei farmaci veterinari autorizzati.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                            lineHeight = 16.sp
                        )
                    }
                }
            }

            // TREATMENTS LIST
            if (treatments.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = SurfaceLight)
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(Icons.Default.Medication, contentDescription = null, tint = HoneyGoldDark, modifier = Modifier.size(48.dp))
                            Text(
                                text = "Nessun trattamento registrato",
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary
                            )
                            Text(
                                text = "Registra i trattamenti per calcolare i tempi di sospensione e verificare l'avvicendamento dei principi attivi.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                        }
                    }
                }
            } else {
                items(treatments) { treatment ->
                    val apiaryName = apiaries.firstOrNull { it.id == treatment.apiaryId }?.name ?: "Apiario"
                    val hiveName = hives.firstOrNull { it.id == treatment.hiveId }?.name ?: "Tutto l'apiario"

                    val daysSinceStart = ((System.currentTimeMillis() - treatment.startDate) / (1000 * 60 * 60 * 24)).toInt()
                    val daysRemaining = (treatment.withdrawalDays - daysSinceStart).coerceAtLeast(0)
                    val isInWithdrawal = daysRemaining > 0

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
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = treatment.productName,
                                        style = MaterialTheme.typography.titleLarge,
                                        color = TextPrimary,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "Principio attivo: ${treatment.activeIngredient}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = CyberTealDark,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }

                                IconButton(onClick = { treatmentToDelete = treatment }) {
                                    Icon(Icons.Default.DeleteOutline, contentDescription = "Elimina", tint = StatusAlertRed)
                                }
                            }

                            Divider(color = BorderLight)

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Column(modifier = Modifier.weight(1.3f)) {
                                    Text("Postazione / Arnia", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                                    Text("$apiaryName • $hiveName", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = TextPrimary)
                                }
                                Column(modifier = Modifier.weight(0.9f)) {
                                    Text("Data Inizio", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                                    Text(sdf.format(Date(treatment.startDate)), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = TextPrimary)
                                }
                                Column(modifier = Modifier.weight(1.1f)) {
                                    Text("Dose", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                                    Text(treatment.dose, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = TextPrimary)
                                }
                            }

                            // Withdrawal Period Status
                            Surface(
                                color = if (isInWithdrawal) StatusWarningBg else StatusOkBg,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = if (isInWithdrawal) "⚠️ Tempo di sospensione: $daysRemaining giorni rimanenti" else "🟢 Tempo di sospensione terminato",
                                        fontWeight = FontWeight.Bold,
                                        color = if (isInWithdrawal) StatusWarningYellow else StatusOkGreen,
                                        fontSize = 13.sp
                                    )
                                    Text(
                                        text = "${treatment.withdrawalDays} gg tot.",
                                        fontSize = 12.sp,
                                        color = TextMuted
                                    )
                                }
                            }

                            if (treatment.notes.isNotBlank()) {
                                Text(
                                    text = "Note: ${treatment.notes}",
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

    // ADD TREATMENT DIALOG
    if (showAddDialog) {
        var selectedApiaryId by remember { mutableStateOf(apiaries.firstOrNull()?.id ?: 1L) }
        var selectedHiveId by remember { mutableStateOf<Long?>(null) }
        var productName by remember { mutableStateOf("Api-Bioxal") }
        var activeIngredient by remember { mutableStateOf("Acido Ossalico") }
        var dose by remember { mutableStateOf("5 ml per interfavo") }
        var withdrawalDays by remember { mutableStateOf("0") }
        var notes by remember { mutableStateOf("") }

        val commonProducts = listOf(
            Triple("Api-Bioxal", "Acido Ossalico", "0"),
            Triple("Oxybee", "Acido Ossalico", "0"),
            Triple("Apivar", "Amitraz", "0"),
            Triple("Apilife Var", "Timolo + Eucaliptolo + Mentolo", "0"),
            Triple("Thymovar", "Timolo", "0"),
            Triple("Formicpro", "Acido Formico", "0"),
            Triple("Polyvar Yellow", "Flumetrina", "0")
        )

        val latestTreatment = treatments.firstOrNull()
        val isConsecutiveSameIngredient = latestTreatment != null && latestTreatment.activeIngredient.equals(activeIngredient, ignoreCase = true)

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Nuovo Trattamento Sanitario", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Seleziona Prodotto Rapido:", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        commonProducts.take(3).forEach { (prod, active, days) ->
                            SuggestionChip(
                                onClick = {
                                    productName = prod
                                    activeIngredient = active
                                    withdrawalDays = days
                                },
                                label = { Text(prod, fontSize = 11.sp) }
                            )
                        }
                    }

                    OutlinedTextField(
                        value = productName,
                        onValueChange = { productName = it },
                        label = { Text("Nome Commerciale Farmaco") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = activeIngredient,
                        onValueChange = { activeIngredient = it },
                        label = { Text("Principio Attivo") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (isConsecutiveSameIngredient) {
                        Surface(
                            color = StatusAlertBg,
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth().border(1.dp, StatusAlertRed, RoundedCornerShape(8.dp))
                        ) {
                            Row(modifier = Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("⚠️", fontSize = 16.sp)
                                Text("Avviso: Hai usato $activeIngredient anche nel trattamento precedente. Alternare i principi attivi per prevenire resistenze.", color = StatusAlertRed, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = dose,
                            onValueChange = { dose = it },
                            label = { Text("Dose") },
                            modifier = Modifier.weight(1.2f)
                        )
                        OutlinedTextField(
                            value = withdrawalDays,
                            onValueChange = { withdrawalDays = it },
                            label = { Text("Sospensione (gg)") },
                            modifier = Modifier.weight(0.8f)
                        )
                    }

                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = { Text("Note aggiuntive") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (productName.isNotBlank()) {
                            onSaveTreatment(
                                selectedApiaryId,
                                selectedHiveId,
                                productName,
                                activeIngredient,
                                dose,
                                withdrawalDays.toIntOrNull() ?: 0,
                                notes
                            )
                            showAddDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = HoneyGoldDark)
                ) {
                    Text("Salva Trattamento")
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
    treatmentToDelete?.let { t ->
        AlertDialog(
            onDismissRequest = { treatmentToDelete = null },
            title = { Text("Eliminare registrazione?") },
            text = { Text("Confermi l'eliminazione del trattamento ${t.productName}?") },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteTreatment(t)
                        treatmentToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = StatusAlertRed)
                ) {
                    Text("Elimina")
                }
            },
            dismissButton = {
                TextButton(onClick = { treatmentToDelete = null }) {
                    Text("Annulla")
                }
            }
        )
    }
}
