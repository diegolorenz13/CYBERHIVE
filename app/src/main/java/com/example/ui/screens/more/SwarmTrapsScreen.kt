package com.example.ui.screens.more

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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.entity.ApiaryEntity
import com.example.data.local.entity.SwarmTrapEntity
import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun SwarmTrapsScreen(
    swarmTraps: List<SwarmTrapEntity>,
    apiaries: List<ApiaryEntity>,
    onBack: () -> Unit,
    onSaveTrap: (name: String, location: String, apiaryId: Long?, notes: String?) -> Unit,
    onConvertTrapToHive: (SwarmTrapEntity, targetApiaryId: Long, hiveName: String) -> Unit,
    onDeleteTrap: (SwarmTrapEntity) -> Unit
) {
    var showAddDialog by remember { mutableStateOf(false) }
    var trapToConvert by remember { mutableStateOf<SwarmTrapEntity?>(null) }
    var trapToDelete by remember { mutableStateOf<SwarmTrapEntity?>(null) }
    val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.ITALIAN)

    Scaffold(
        containerColor = BackgroundLight,
        topBar = {
            Surface(color = SurfaceLight, shadowElevation = 2.dp) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Indietro")
                    }
                    Text(
                        text = "Arnie Esca & Cattura Sciami",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                }
            }
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = Color(0xFF10B981),
                contentColor = Color.White,
                shape = RoundedCornerShape(16.dp),
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("Posiziona Nuova Esca", fontWeight = FontWeight.Bold) }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            contentPadding = PaddingValues(top = 16.dp, bottom = 96.dp)
        ) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFDCFCE7)),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Default.FilterVintage, contentDescription = null, tint = Color(0xFF16A34A))
                        Text(
                            text = "Monitora le arnie esca posizionate sugli alberi o nei boschi per catturare gli sciami naturali primaverili e trasformali istantaneamente in una nuova arnia produttiva.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFF14532D)
                        )
                    }
                }
            }

            if (swarmTraps.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 20.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = SurfaceLight)
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Default.FilterVintage, contentDescription = null, tint = TextMuted, modifier = Modifier.size(40.dp))
                            Text("Nessuna arnia esca posizionata.", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                        }
                    }
                }
            } else {
                items(swarmTraps) { trap ->
                    val isOccupied = trap.status == "Occupata"

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, if (isOccupied) StatusOkGreen else BorderLight, RoundedCornerShape(18.dp)),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isOccupied) StatusOkBg else SurfaceLight
                        )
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
                                        text = trap.name,
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = TextPrimary
                                    )
                                    Text(
                                        text = "Posizione: ${trap.location}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = TextSecondary
                                    )
                                }

                                Surface(
                                    color = if (isOccupied) StatusOkGreen else HoneyGoldContainer,
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        text = trap.status,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        color = if (isOccupied) Color.White else OnHoneyGoldContainer
                                    )
                                }
                            }

                            Text(
                                text = "Installata il: ${sdf.format(Date(trap.datePlaced))}",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextMuted
                            )

                            if (!trap.notes.isNullOrBlank()) {
                                Text(
                                    text = "Note: ${trap.notes}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }

                            Divider(color = BorderLight)

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Button(
                                    onClick = { trapToConvert = trap },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Icon(Icons.Default.Hive, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Converti in Nuova Arnia")
                                }

                                IconButton(onClick = { trapToDelete = trap }) {
                                    Icon(Icons.Default.DeleteOutline, contentDescription = "Elimina", tint = StatusAlertRed)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // ADD TRAP DIALOG
    if (showAddDialog) {
        var name by remember { mutableStateOf("Esca Quercia Alta") }
        var location by remember { mutableStateOf("Ai margini del bosco a 4m d'altezza") }
        var notes by remember { mutableStateOf("Con favo vecchio e gocce di olio essenziale di citronella / lemongrass") }

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Posiziona Nuova Arnia Esca", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Nome Esca") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = location,
                        onValueChange = { location = it },
                        label = { Text("Luogo / Quota Albero") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = { Text("Attrattivo & Note") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 2
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (name.isNotBlank()) {
                            onSaveTrap(name, location, null, notes)
                            showAddDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981))
                ) {
                    Text("Salva Esca")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) {
                    Text("Annulla")
                }
            }
        )
    }

    // CONVERT TO HIVE DIALOG
    trapToConvert?.let { trap ->
        var hiveName by remember { mutableStateOf("Arnia Sciame ${trap.name}") }
        var selectedApiaryId by remember { mutableStateOf(apiaries.firstOrNull()?.id ?: 1L) }

        AlertDialog(
            onDismissRequest = { trapToConvert = null },
            title = { Text("Converti Sciame in Nuova Arnia", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Lo sciame catturato verrà inserito ufficialmente come nuova arnia produttiva nel tuo apiario.", style = MaterialTheme.typography.bodyMedium)

                    OutlinedTextField(
                        value = hiveName,
                        onValueChange = { hiveName = it },
                        label = { Text("Nome della Nuova Arnia") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text("Seleziona Apiario di Destinazione:", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                    apiaries.forEach { ap ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selectedApiaryId = ap.id }
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            RadioButton(selected = ap.id == selectedApiaryId, onClick = { selectedApiaryId = ap.id })
                            Text(ap.name, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onConvertTrapToHive(trap, selectedApiaryId, hiveName)
                        trapToConvert = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981))
                ) {
                    Text("Crea Arnia")
                }
            },
            dismissButton = {
                TextButton(onClick = { trapToConvert = null }) {
                    Text("Annulla")
                }
            }
        )
    }

    // DELETE CONFIRM
    trapToDelete?.let { t ->
        AlertDialog(
            onDismissRequest = { trapToDelete = null },
            title = { Text("Eliminare arnia esca?") },
            text = { Text("Confermi l'eliminazione dell'esca '${t.name}'?") },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteTrap(t)
                        trapToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = StatusAlertRed)
                ) {
                    Text("Elimina")
                }
            },
            dismissButton = {
                TextButton(onClick = { trapToDelete = null }) {
                    Text("Annulla")
                }
            }
        )
    }
}
