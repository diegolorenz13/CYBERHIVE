package com.example.ui.screens.more

import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*
import kotlinx.coroutines.launch

import androidx.compose.material.icons.automirrored.filled.ArrowBack
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun SettingsBackupScreen(
    userProfile: String = "Apicoltore",
    onUpdateUserProfile: (String) -> Unit = {},
    lastSavedAt: Long = 0L,
    lastSavedAction: String = "",
    onBack: () -> Unit,
    onReloadDemoData: () -> Unit,
    onClearAllData: () -> Unit,
    onGetJsonExport: suspend () -> String
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    var showClearConfirmDialog by remember { mutableStateOf(false) }
    var showReloadConfirmDialog by remember { mutableStateOf(false) }
    var isExporting by remember { mutableStateOf(false) }

    val formattedLastSave = remember(lastSavedAt) {
        if (lastSavedAt > 0L) {
            SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.ITALIAN).format(Date(lastSavedAt))
        } else {
            null
        }
    }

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
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Indietro")
                    }
                    Text(
                        text = "Impostazioni & Backup",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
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
            // 0. STATO SALVATAGGIO AUTOMATICO
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, StatusOkGreen.copy(alpha = 0.45f), RoundedCornerShape(18.dp)),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = StatusOkBg)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            Icons.Default.CheckCircle,
                            contentDescription = "Salvataggio automatico attivo",
                            tint = StatusOkGreen,
                            modifier = Modifier.size(28.dp)
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "Salvataggio Automatico Attivo",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                            Text(
                                text = if (formattedLastSave != null) {
                                    "Ultimo salvataggio: $formattedLastSave" + if (lastSavedAction.isNotBlank()) " • $lastSavedAction" else ""
                                } else {
                                    "Tutte le modifiche, bozze ispezione, mappe telaini e impostazioni vengono salvate subito."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    }
                }
            }

            // 1. BACKUP & EXPORT
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, BorderLight, RoundedCornerShape(18.dp)),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceLight)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Default.CloudDownload, contentDescription = null, tint = CyberTealDark)
                            Text("Salvataggio & Esportazione Dati", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = TextPrimary)
                        }

                        Text("Esporta l'intero archivio di apiari, arnie, ispezioni e trattamenti in formato standard JSON sicuro e condivisibile.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)

                        Button(
                            onClick = {
                                coroutineScope.launch {
                                    isExporting = true
                                    val json = onGetJsonExport()
                                    isExporting = false
                                    val sendIntent = Intent().apply {
                                        action = Intent.ACTION_SEND
                                        putExtra(Intent.EXTRA_TEXT, json)
                                        type = "application/json"
                                    }
                                    context.startActivity(Intent.createChooser(sendIntent, "Esporta Backup CYBERHIVE JSON"))
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = CyberTealPrimary),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().height(50.dp)
                        ) {
                            Icon(Icons.Default.Share, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Esporta Backup Completo (JSON)", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // 2. PROFILO PERSONALE
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, BorderLight, RoundedCornerShape(18.dp)),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceLight)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Default.Person, contentDescription = null, tint = HoneyGoldDark)
                            Text("Profilo Apicoltore", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = TextPrimary)
                        }

                        OutlinedTextField(
                            value = userProfile,
                            onValueChange = { onUpdateUserProfile(it) },
                            label = { Text("Nome Apicoltore") },
                            supportingText = { Text("Salvato automaticamente ad ogni modifica") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        )
                    }
                }
            }

            // 3. GESTIONE DATI DEMO & RESET
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, BorderLight, RoundedCornerShape(18.dp)),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceLight)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("Gestione Database Locale", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = TextPrimary)

                        OutlinedButton(
                            onClick = { showReloadConfirmDialog = true },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) {
                            Icon(Icons.Default.RestartAlt, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Ricarica Dati Demo Completi", fontWeight = FontWeight.SemiBold)
                        }

                        OutlinedButton(
                            onClick = { showClearConfirmDialog = true },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = StatusAlertRed)
                        ) {
                            Icon(Icons.Default.DeleteForever, contentDescription = null, tint = StatusAlertRed)
                            Spacer(Modifier.width(8.dp))
                            Text("Svuota Tutti i Dati Locali", color = StatusAlertRed, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }

            // 5. ABOUT APP
            item {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text("CYBERHIVE • Precision Beekeeping", fontWeight = FontWeight.Bold, color = CyberTealDark, fontSize = 14.sp)
                    Text("Versione 1.0.0 • Progettata per Apicoltori Professionisti e Amatoriali", color = TextMuted, fontSize = 12.sp)
                    Text("Completamente offline-first & conforme alle norme di campo", color = TextMuted, fontSize = 11.sp)
                }
            }
        }
    }

    // RELOAD DEMO CONFIRM
    if (showReloadConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showReloadConfirmDialog = false },
            title = { Text("Ricaricare i dati demo?") },
            text = { Text("Questa operazione ripristinerà gli apiari demo (Valle dei Pini, Collina Est) con arnie, ispezioni e trattamenti di esempio.") },
            confirmButton = {
                Button(
                    onClick = {
                        onReloadDemoData()
                        showReloadConfirmDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CyberTealPrimary)
                ) {
                    Text("Ricarica Demo")
                }
            },
            dismissButton = {
                TextButton(onClick = { showReloadConfirmDialog = false }) {
                    Text("Annulla")
                }
            }
        )
    }

    // CLEAR ALL CONFIRM
    if (showClearConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showClearConfirmDialog = false },
            icon = { Icon(Icons.Default.Warning, contentDescription = null, tint = StatusAlertRed) },
            title = { Text("Eliminare TUTTI i dati?", fontWeight = FontWeight.Bold) },
            text = { Text("Attenzione: tutte le arnie, apiari, controlli, smielature e inventario verranno eliminati definitivamente.") },
            confirmButton = {
                Button(
                    onClick = {
                        onClearAllData()
                        showClearConfirmDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = StatusAlertRed)
                ) {
                    Text("Elimina Tutto")
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearConfirmDialog = false }) {
                    Text("Annulla")
                }
            }
        )
    }
}
