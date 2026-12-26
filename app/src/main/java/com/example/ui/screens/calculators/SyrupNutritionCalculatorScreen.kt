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

@Composable
fun SyrupNutritionCalculatorScreen(
    onBack: () -> Unit
) {
    // Modalità: 0 = Sciroppo Liquido (1:1 o 2:1 o 3:2), 1 = Candito Solido (Invernale / Proteico)
    var selectedNutritionMode by remember { mutableIntStateOf(0) }

    // Calcolo per Sciroppo
    // Rapporto: 0 = 1:1 (Primavera/Stimolo), 1 = 2:1 (Autunno/Scorte Rapide), 2 = 3:2 (Equilibrato Autunno)
    var syrupRatioType by remember { mutableIntStateOf(0) }
    var calculationBase by remember { mutableIntStateOf(0) } // 0 = Per Numero Arnie, 1 = Per Volume Desiderato (Litri)
    var hivesCountInput by remember { mutableStateOf("6") }
    var dosePerHiveLitersInput by remember { mutableStateOf("1.5") }
    var targetLitersInput by remember { mutableStateOf("10.0") }
    var sugarCostPerKgInput by remember { mutableStateOf("0.95") }

    // Calcolo per Candito
    var candyHivesCountInput by remember { mutableStateOf("6") }
    var candyKgPerHiveInput by remember { mutableStateOf("1.0") }
    var includeProteinPollen by remember { mutableStateOf(false) }

    // Logica Sciroppo
    val hivesCount = hivesCountInput.toIntOrNull() ?: 1
    val dosePerHive = dosePerHiveLitersInput.toDoubleOrNull() ?: 1.0
    val targetLiters = targetLitersInput.toDoubleOrNull() ?: 10.0
    val sugarCostPerKg = sugarCostPerKgInput.toDoubleOrNull() ?: 0.95

    val neededLiters = if (calculationBase == 0) (hivesCount * dosePerHive) else targetLiters

    // Densità e resa volume: 1 kg zucchero disciolto occupa circa 0.625 L di volume
    // Rapporto 1:1 -> 1kg zucchero + 1L acqua = 1.625 L sciroppo (densità ~ 1.23 kg/L)
    // Rapporto 2:1 -> 2kg zucchero + 1L acqua = 2.25 L sciroppo (densità ~ 1.33 kg/L)
    // Rapporto 3:2 -> 1.5kg zucchero + 1L acqua = 1.937 L sciroppo (densità ~ 1.29 kg/L)
    val (sugarKgPerLiterYield, waterLitersPerLiterYield) = when (syrupRatioType) {
        0 -> Pair(1.0 / 1.625, 1.0 / 1.625) // 1:1
        1 -> Pair(2.0 / 2.25, 1.0 / 2.25)   // 2:1
        else -> Pair(1.5 / 1.937, 1.0 / 1.937) // 3:2
    }

    val totalSugarKg = neededLiters * sugarKgPerLiterYield
    val totalWaterLiters = neededLiters * waterLitersPerLiterYield
    val totalCost = totalSugarKg * sugarCostPerKg

    // Logica Candito (Ricetta standard: 4 parti zucchero a velo + 1 parte miele o sciroppo denso)
    val candyHives = candyHivesCountInput.toIntOrNull() ?: 1
    val candyKgPerHive = candyKgPerHiveInput.toDoubleOrNull() ?: 1.0
    val totalCandyKg = candyHives * candyKgPerHive

    val candyIcingSugarKg = totalCandyKg * 0.80
    val candyHoneyOrSyrupKg = totalCandyKg * 0.20
    val candyPollenGrams = if (includeProteinPollen) (totalCandyKg * 40.0) else 0.0 // 40g per kg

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
                        text = "Calcolatore Nutrizione & Sciroppi",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Text(
                        text = "Rapporti Zucchero/Acqua e ricette Candito invernale",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted
                    )
                }
            }
        }

        // SELETTORE MODALITÀ (SCIROPPO vs CANDITO)
        item {
            TabRow(
                selectedTabIndex = selectedNutritionMode,
                containerColor = SurfaceVariantLight,
                contentColor = CyberBluePrimary,
                modifier = Modifier.clip(RoundedCornerShape(14.dp))
            ) {
                Tab(
                    selected = selectedNutritionMode == 0,
                    onClick = { selectedNutritionMode = 0 },
                    text = {
                        Text(
                            "🍯 Sciroppo Liquido",
                            fontWeight = if (selectedNutritionMode == 0) FontWeight.Bold else FontWeight.Normal,
                            fontSize = 13.sp
                        )
                    }
                )
                Tab(
                    selected = selectedNutritionMode == 1,
                    onClick = { selectedNutritionMode = 1 },
                    text = {
                        Text(
                            "❄️ Candito Invernale",
                            fontWeight = if (selectedNutritionMode == 1) FontWeight.Bold else FontWeight.Normal,
                            fontSize = 13.sp
                        )
                    }
                )
            }
        }

        if (selectedNutritionMode == 0) {
            // ==========================================
            // SEZIONE 1: SCIROPPO LIQUIDO
            // ==========================================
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
                        Text(
                            text = "Rapporto Zucchero : Acqua",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = TextPrimary
                        )

                        val ratios = listOf(
                            "1 : 1 (Stimolante Primaverile)",
                            "2 : 1 (Autunnale Scorte Rapide)",
                            "3 : 2 (Invernale Tradizionale)"
                        )

                        ratios.forEachIndexed { idx, label ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (syrupRatioType == idx) CyberBlueContainer.copy(alpha = 0.35f) else Color.Transparent)
                                    .clickable { syrupRatioType = idx }
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = syrupRatioType == idx,
                                    onClick = { syrupRatioType = idx }
                                )
                                Spacer(Modifier.width(6.dp))
                                Column {
                                    Text(
                                        text = label,
                                        fontSize = 13.sp,
                                        fontWeight = if (syrupRatioType == idx) FontWeight.Bold else FontWeight.Normal,
                                        color = if (syrupRatioType == idx) CyberBluePrimary else TextPrimary
                                    )
                                    Text(
                                        text = when (idx) {
                                            0 -> "Simula flusso nettarifero. Stimola la regina a deporre in primavera."
                                            1 -> "Molto denso. Poco lavoro di disidratazione per le api prima dell'inverno."
                                            else -> "Rapporto intermedio bilanciato per nutrizione di soccorso e fine estate."
                                        },
                                        fontSize = 11.sp,
                                        color = TextMuted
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
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceLight),
                    border = androidx.compose.foundation.BorderStroke(1.dp, BorderLight)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Modalità di Calcolo",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = TextPrimary
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilterChip(
                                selected = calculationBase == 0,
                                onClick = { calculationBase = 0 },
                                label = { Text("Per Numero di Arnie") },
                                modifier = Modifier.weight(1f)
                            )
                            FilterChip(
                                selected = calculationBase == 1,
                                onClick = { calculationBase = 1 },
                                label = { Text("Per Litri Totali") },
                                modifier = Modifier.weight(1f)
                            )
                        }

                        if (calculationBase == 0) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OutlinedTextField(
                                    value = hivesCountInput,
                                    onValueChange = { hivesCountInput = it },
                                    label = { Text("N° Arnie") },
                                    leadingIcon = { Icon(Icons.Default.Hive, contentDescription = null, tint = HoneyGoldDark) },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(12.dp),
                                    singleLine = true
                                )

                                OutlinedTextField(
                                    value = dosePerHiveLitersInput,
                                    onValueChange = { dosePerHiveLitersInput = it },
                                    label = { Text("Litri per Arnia") },
                                    leadingIcon = { Icon(Icons.Default.WaterDrop, contentDescription = null, tint = CyberBluePrimary) },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(12.dp),
                                    singleLine = true
                                )
                            }
                        } else {
                            OutlinedTextField(
                                value = targetLitersInput,
                                onValueChange = { targetLitersInput = it },
                                label = { Text("Litri Totali di Sciroppo Desiderati (L)") },
                                leadingIcon = { Icon(Icons.Default.LocalDrink, contentDescription = null, tint = CyberBluePrimary) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                singleLine = true
                            )
                        }

                        OutlinedTextField(
                            value = sugarCostPerKgInput,
                            onValueChange = { sugarCostPerKgInput = it },
                            label = { Text("Costo Zucchero (€/kg)") },
                            leadingIcon = { Icon(Icons.Default.Euro, contentDescription = null, tint = TextMuted) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            singleLine = true
                        )
                    }
                }
            }

            // RISULTATO DOSAGGIO SCIROPPO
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
                            text = "RICETTA ESATTA DA PREPARARE:",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            IngredientCard(
                                title = "ZUCCHERO",
                                amount = String.format("%.2f kg", totalSugarKg),
                                subtitle = "Saccarosio bianco",
                                color = HoneyGoldDark,
                                modifier = Modifier.weight(1f)
                            )
                            IngredientCard(
                                title = "ACQUA",
                                amount = String.format("%.2f Litri", totalWaterLiters),
                                subtitle = "Acqua tiepida (max 45°C)",
                                color = CyberBluePrimary,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Divider(color = BorderLight)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Volume Totale Sciroppo:", fontSize = 12.sp, color = TextMuted)
                                Text(
                                    text = String.format("%.1f Litri", neededLiters),
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 16.sp,
                                    color = TextPrimary
                                )
                            }

                            Column(horizontalAlignment = Alignment.End) {
                                Text("Costo Zucchero Totale:", fontSize = 12.sp, color = TextMuted)
                                Text(
                                    text = String.format("€ %.2f", totalCost),
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 16.sp,
                                    color = CyberTealDark,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = SurfaceLight
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.Lightbulb, contentDescription = null, tint = HoneyGoldDark, modifier = Modifier.size(20.dp))
                                Text(
                                    text = "Consiglio: Sciogli lo zucchero in acqua calda ma mai bollente (max 45°C) per evitare la formazione di idrossimetilfurfurale (HMF), tossico per le api.",
                                    fontSize = 11.sp,
                                    color = TextSecondary,
                                    lineHeight = 15.sp
                                )
                            }
                        }
                    }
                }
            }

        } else {
            // ==========================================
            // SEZIONE 2: CANDITO INVERNALE
            // ==========================================
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceLight),
                    border = androidx.compose.foundation.BorderStroke(1.dp, BorderLight)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(
                            text = "Parametri Candito Solido",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = TextPrimary
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedTextField(
                                value = candyHivesCountInput,
                                onValueChange = { candyHivesCountInput = it },
                                label = { Text("N° Arnie") },
                                leadingIcon = { Icon(Icons.Default.Hive, contentDescription = null, tint = HoneyGoldDark) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp),
                                singleLine = true
                            )

                            OutlinedTextField(
                                value = candyKgPerHiveInput,
                                onValueChange = { candyKgPerHiveInput = it },
                                label = { Text("kg / Panetto Arnia") },
                                leadingIcon = { Icon(Icons.Default.Scale, contentDescription = null, tint = CyberBluePrimary) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp),
                                singleLine = true
                            )
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(SurfaceVariantLight)
                                .clickable { includeProteinPollen = !includeProteinPollen }
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = includeProteinPollen,
                                onCheckedChange = { includeProteinPollen = it }
                            )
                            Spacer(Modifier.width(8.dp))
                            Column {
                                Text("Aggiungi Integrazione Proteica (Polline/Lievito)", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Text("Consigliato a fine inverno (febbraio) per stimolare lo sviluppo ghiandolare", fontSize = 11.sp, color = TextMuted)
                            }
                        }
                    }
                }
            }

            // RISULTATO RICETTA CANDITO
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = HoneyGoldContainer.copy(alpha = 0.25f)),
                    border = androidx.compose.foundation.BorderStroke(1.5.dp, HoneyGoldDark.copy(alpha = 0.5f))
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(
                            text = "DOSI CANDITO (Totale: ${String.format("%.1f", totalCandyKg)} kg):",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )

                        IngredientCard(
                            title = "ZUCCHERO A VELO FINISSIMO (80%)",
                            amount = String.format("%.2f kg", candyIcingSugarKg),
                            subtitle = "Senza amido (oppure zucchero macinato)",
                            color = HoneyGoldDark,
                            modifier = Modifier.fillMaxWidth()
                        )

                        IngredientCard(
                            title = "MIELE DEL PROPRIO APIARIO O SCIROPPO DENSO (20%)",
                            amount = String.format("%.2f kg", candyHoneyOrSyrupKg),
                            subtitle = "Usare solo miele sano delle proprie api o glucosio",
                            color = CyberBluePrimary,
                            modifier = Modifier.fillMaxWidth()
                        )

                        if (includeProteinPollen) {
                            IngredientCard(
                                title = "INTEGRAZIONE PROTEICA (4%)",
                                amount = String.format("%.0f grammi", candyPollenGrams),
                                subtitle = "Polline sterilizzato o lievito di birra inattivato",
                                color = StatusOkGreen,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = SurfaceLight
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.Info, contentDescription = null, tint = HoneyGoldDark, modifier = Modifier.size(20.dp))
                                Text(
                                    text = "Istruzioni: Impasta lo zucchero a velo con il miele/sciroppo leggermente intiepidito fino a formare una pasta morbida simile al marzapane. Sigilla in sacchetti di plastica forati sul fondo.",
                                    fontSize = 11.sp,
                                    color = TextSecondary,
                                    lineHeight = 15.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun IngredientCard(
    title: String,
    amount: String,
    subtitle: String,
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
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(title, fontSize = 11.sp, color = TextMuted, fontWeight = FontWeight.Bold)
            Text(amount, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = color, fontFamily = FontFamily.Monospace)
            Text(subtitle, fontSize = 11.sp, color = TextSecondary)
        }
    }
}
