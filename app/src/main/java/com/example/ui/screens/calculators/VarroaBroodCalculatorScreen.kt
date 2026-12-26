package com.example.ui.screens.calculators

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun VarroaBroodCalculatorScreen(
    onBack: () -> Unit
) {
    // 0 = Blocco di Covata & Trattamento Estivo, 1 = Calcolatore Dosaggio Acido Ossalico (Gocciolato/Sublimato), 2 = Test Zucchero a Velo / Mite Count
    var activeTab by remember { mutableIntStateOf(0) }

    // Blocco di covata
    var cageType by remember { mutableIntStateOf(0) } // 0 = Gabbietta Caging (25 gg), 1 = Favetto Isolatore (Scalvini/Chiorbi 24 gg), 2 = Asportazione Totale Covata
    var daysToRelease by remember { mutableIntStateOf(25) }

    // Dosaggio Ossalico
    var oxalicMethod by remember { mutableIntStateOf(0) } // 0 = Gocciolato in Sciroppo, 1 = Sublimato ad aria calda
    var oxalicHivesCountInput by remember { mutableStateOf("8") }
    var framesDensity by remember { mutableIntStateOf(1) } // 0 = 6-7 telaini (debole/nucleo), 1 = 8-10 telaini (standard), 2 = 10+ telaini (forte)

    // Test infestazione Zucchero a velo (300 api ~ mezzo bicchiere)
    var mitesFoundInput by remember { mutableStateOf("4") }
    var beesCountInput by remember { mutableStateOf("300") }

    val sdf = SimpleDateFormat("dd MMMM yyyy", Locale.ITALIAN)
    val todayCal = Calendar.getInstance()
    val releaseCal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, if (cageType == 0) 25 else if (cageType == 1) 24 else 21) }
    val treatmentCal = Calendar.getInstance().apply {
        time = releaseCal.time
        add(Calendar.DAY_OF_YEAR, if (cageType == 2) 0 else 1) // Trattamento subito dopo liberazione quando non c'è covata opercolata residua
    }

    val hivesCount = oxalicHivesCountInput.toIntOrNull() ?: 1
    val mlPerHive = when (framesDensity) {
        0 -> 35.0
        1 -> 45.0
        else -> 50.0
    }
    val totalSyrupMl = hivesCount * mlPerHive
    // Ricetta standard Ministero Salute / CRA-API per gocciolato: 100g acido ossalico diidrato in 1L sciroppo 1:1 (circa 600g zucchero + 600ml acqua)
    val oxalicGramsNeeded = (totalSyrupMl / 1000.0) * 100.0
    val waterMlForOxalic = (totalSyrupMl / 1000.0) * 600.0
    val sugarGramsForOxalic = (totalSyrupMl / 1000.0) * 600.0

    val sublimatedGramsNeeded = hivesCount * 2.0 // 2g a famiglia standard DB 10 favi

    val mitesFound = mitesFoundInput.toIntOrNull() ?: 0
    val beesCount = beesCountInput.toIntOrNull() ?: 300
    val infestationPercent = if (beesCount > 0) (mitesFound.toDouble() / beesCount.toDouble()) * 100.0 else 0.0

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundLight)
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 96.dp)
    ) {
        // HEADER
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Indietro")
                }
                Column {
                    Text(
                        text = "Varroa & Blocco Covata",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Text(
                        text = "Calendario cicli, dosi ossalico e soglia infestazione",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted
                    )
                }
            }
        }

        // SELETTORE TAB
        item {
            TabRow(
                selectedTabIndex = activeTab,
                containerColor = SurfaceVariantLight,
                contentColor = CyberBluePrimary,
                modifier = Modifier.clip(RoundedCornerShape(14.dp))
            ) {
                Tab(
                    selected = activeTab == 0,
                    onClick = { activeTab = 0 },
                    text = { Text("📅 Blocco Covata", fontSize = 12.sp, fontWeight = if (activeTab == 0) FontWeight.Bold else FontWeight.Normal) }
                )
                Tab(
                    selected = activeTab == 1,
                    onClick = { activeTab = 1 },
                    text = { Text("🧪 Dosi Ossalico", fontSize = 12.sp, fontWeight = if (activeTab == 1) FontWeight.Bold else FontWeight.Normal) }
                )
                Tab(
                    selected = activeTab == 2,
                    onClick = { activeTab = 2 },
                    text = { Text("🔍 Mite Test %", fontSize = 12.sp, fontWeight = if (activeTab == 2) FontWeight.Bold else FontWeight.Normal) }
                )
            }
        }

        if (activeTab == 0) {
            // TAB 0: BLOCCO DI COVATA
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceLight),
                    border = androidx.compose.foundation.BorderStroke(1.dp, BorderLight)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text("Metodo di Blocco Covata Estivo", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = TextPrimary)

                        val methods = listOf(
                            "Gabbietta d'isolamento regina (25 giorni)",
                            "Favetto d'isolamento Scalvini / Chiorbi (24 giorni)",
                            "Asportazione totale covata / Spazzolamento (21 giorni)"
                        )

                        methods.forEachIndexed { idx, label ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (cageType == idx) CyberBlueContainer.copy(alpha = 0.35f) else Color.Transparent)
                                    .clickable { cageType = idx }
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(selected = cageType == idx, onClick = { cageType = idx })
                                Spacer(Modifier.width(6.dp))
                                Text(label, fontSize = 13.sp, fontWeight = if (cageType == idx) FontWeight.Bold else FontWeight.Normal)
                            }
                        }
                    }
                }
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = HoneyGoldContainer.copy(alpha = 0.3f)),
                    border = androidx.compose.foundation.BorderStroke(1.5.dp, HoneyGoldDark.copy(alpha = 0.5f))
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(
                            text = "CALENDARIO CRONOLOGICO BLOCCO:",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )

                        TimelineStep(
                            dayStr = "Giorno 0 (Oggi)",
                            dateStr = sdf.format(todayCal.time),
                            action = "Ingabbiamento Regina / Inizio Blocco",
                            detail = "La regina non depone più nel nido. Tutte le varroe presenti rimangono legate alla covata che sfarfallerà.",
                            color = HoneyGoldDark
                        )

                        TimelineStep(
                            dayStr = if (cageType == 0) "Giorno 25" else if (cageType == 1) "Giorno 24" else "Giorno 21",
                            dateStr = sdf.format(releaseCal.time),
                            action = "Liberazione Regina & Controllo Celle",
                            detail = "Tutta la covata opercolata è sfarfallata al 100%. Le varroe sono ora tutte esposte ('foretiche') sul corpo delle api.",
                            color = CyberBluePrimary
                        )

                        TimelineStep(
                            dayStr = "Subito dopo (entro 24h)",
                            dateStr = sdf.format(treatmentCal.time),
                            action = "Trattamento Acido Ossalico (Efficacia > 97%)",
                            detail = "Esegui gocciolato o sublimato. In assenza di covata opercolata, l'efficacia abbattente è massima e senza residui.",
                            color = StatusOkGreen
                        )
                    }
                }
            }

        } else if (activeTab == 1) {
            // TAB 1: ACIDO OSSALICO
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceLight),
                    border = androidx.compose.foundation.BorderStroke(1.dp, BorderLight)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text("Metodo di Applicazione Ossalico", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = TextPrimary)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilterChip(
                                selected = oxalicMethod == 0,
                                onClick = { oxalicMethod = 0 },
                                label = { Text("Gocciolato (Sciroppo)") },
                                modifier = Modifier.weight(1f)
                            )
                            FilterChip(
                                selected = oxalicMethod == 1,
                                onClick = { oxalicMethod = 1 },
                                label = { Text("Sublimato (Vaporizzatore)") },
                                modifier = Modifier.weight(1f)
                            )
                        }

                        OutlinedTextField(
                            value = oxalicHivesCountInput,
                            onValueChange = { oxalicHivesCountInput = it },
                            label = { Text("Numero Arnie da Trattare") },
                            leadingIcon = { Icon(Icons.Default.Hive, contentDescription = null, tint = HoneyGoldDark) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            singleLine = true
                        )

                        if (oxalicMethod == 0) {
                            Text("Forza Famiglie (Spazio Interfavi):", fontSize = 12.sp, color = TextSecondary)
                            val strengths = listOf("6-7 favi (35ml)", "8-9 favi (45ml)", "10+ favi (50ml)")
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                strengths.forEachIndexed { i, str ->
                                    FilterChip(
                                        selected = framesDensity == i,
                                        onClick = { framesDensity = i },
                                        label = { Text(str, fontSize = 11.sp) }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = CyberBlueContainer.copy(alpha = 0.3f)),
                    border = androidx.compose.foundation.BorderStroke(1.5.dp, CyberBluePrimary.copy(alpha = 0.4f))
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(
                            text = if (oxalicMethod == 0) "DOSI GOCCIOLATO PER $hivesCount ARNIE (${String.format("%.0f", totalSyrupMl)} ml Totali):" else "DOSI SUBLIMATO PER $hivesCount ARNIE:",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )

                        if (oxalicMethod == 0) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                DoseBadge("ACIDO OSSALICO", String.format("%.1f g", oxalicGramsNeeded), "Puro diidrato", CyberBluePrimary, Modifier.weight(1f))
                                DoseBadge("ACQUA", String.format("%.0f ml", waterMlForOxalic), "Acqua demineralizzata", HoneyGoldDark, Modifier.weight(1f))
                                DoseBadge("ZUCCHERO", String.format("%.0f g", sugarGramsForOxalic), "Saccarosio", TextPrimary, Modifier.weight(1f))
                            }

                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = SurfaceLight
                            ) {
                                Text(
                                    text = "Istruzioni: Somministra 5 ml di soluzione tiepida (circa 35-37°C) con siringa per ogni spazio interfavo densamente popolato da api.",
                                    fontSize = 11.sp,
                                    color = TextSecondary,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        } else {
                            DoseBadge("ACIDO OSSALICO IN POLVERE", String.format("%.1f g totali", sublimatedGramsNeeded), "2.0g per arnia nido standard", CyberBluePrimary, Modifier.fillMaxWidth())

                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = StatusAlertBg
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Default.Warning, contentDescription = null, tint = StatusAlertRed, modifier = Modifier.size(24.dp))
                                    Text(
                                        text = "ATTENZIONE DPI: I vapori di acido ossalico sono altamente corrosivi. Indossa SEMPRE maschera antigas con filtri per vapori acidi (tipo ABEK o FFP3), occhiali a tenuta e guanti protettivi.",
                                        fontSize = 11.sp,
                                        color = StatusAlertRed,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }
                }
            }

        } else {
            // TAB 2: TEST INFESTAZIONE ZUCCHERO A VELO
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceLight),
                    border = androidx.compose.foundation.BorderStroke(1.dp, BorderLight)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text("Calcolo Percentuale Infestazione Foretica", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = TextPrimary)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedTextField(
                                value = mitesFoundInput,
                                onValueChange = { mitesFoundInput = it },
                                label = { Text("Varroe Contate") },
                                leadingIcon = { Icon(Icons.Default.BugReport, contentDescription = null, tint = StatusAlertRed) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp),
                                singleLine = true
                            )

                            OutlinedTextField(
                                value = beesCountInput,
                                onValueChange = { beesCountInput = it },
                                label = { Text("Api Campionate") },
                                leadingIcon = { Icon(Icons.Default.Groups, contentDescription = null, tint = CyberBluePrimary) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp),
                                singleLine = true
                            )
                        }
                    }
                }
            }

            item {
                val isSevere = infestationPercent >= 3.0
                val isWarning = infestationPercent in 1.5..2.9

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSevere) StatusAlertBg else if (isWarning) HoneyGoldContainer.copy(alpha = 0.35f) else StatusOkBg.copy(alpha = 0.4f)
                    ),
                    border = androidx.compose.foundation.BorderStroke(
                        1.5.dp,
                        if (isSevere) StatusAlertRed else if (isWarning) HoneyGoldDark else StatusOkGreen
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("TASSO DI INFESTAZIONE:", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = TextMuted)
                            Text(
                                text = String.format("%.2f %%", infestationPercent),
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 24.sp,
                                color = if (isSevere) StatusAlertRed else if (isWarning) HoneyGoldDark else StatusOkGreen,
                                fontFamily = FontFamily.Monospace
                            )
                        }

                        Divider(color = BorderLight)

                        Text(
                            text = when {
                                isSevere -> "🚨 LIVELLO CRITICO (> 3%): Rischio collasso colonia. Trattamento immediato necessario con blocco covata o acido formico."
                                isWarning -> "⚠️ LIVELLO ATTENZIONE (1.5% - 3%): Monitorare settimanalmente e pianificare il trattamento estivo a breve."
                                else -> "🟢 LIVELLO SOTTO SOGLIA (< 1.5%): Colonia in equilibrio sicuro per la produzione e per la salute dell'alveare."
                            },
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TextPrimary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TimelineStep(
    dayStr: String,
    dateStr: String,
    action: String,
    detail: String,
    color: Color
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(14.dp)
                    .background(color, CircleShape)
            )
            Box(
                modifier = Modifier
                    .width(2.dp)
                    .height(60.dp)
                    .background(BorderLight)
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(dayStr, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = color)
                Text("• $dateStr", fontSize = 11.sp, color = TextMuted)
            }
            Text(action, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = TextPrimary)
            Text(detail, fontSize = 12.sp, color = TextSecondary, lineHeight = 16.sp)
        }
    }
}

@Composable
private fun DoseBadge(
    title: String,
    amount: String,
    sub: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = SurfaceLight,
        border = androidx.compose.foundation.BorderStroke(1.dp, color.copy(alpha = 0.3f))
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(title, fontSize = 10.sp, color = TextMuted, fontWeight = FontWeight.Bold)
            Text(amount, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = color, fontFamily = FontFamily.Monospace)
            Text(sub, fontSize = 10.sp, color = TextSecondary)
        }
    }
}

@Composable
private fun rememberMutableIntState(init: Int): MutableState<Int> = remember { mutableIntStateOf(init) }
