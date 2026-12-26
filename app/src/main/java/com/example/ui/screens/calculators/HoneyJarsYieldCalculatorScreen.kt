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
import com.example.data.local.entity.HarvestEntity
import com.example.ui.theme.*

@Composable
fun HoneyJarsYieldCalculatorScreen(
    harvests: List<HarvestEntity> = emptyList(),
    onBack: () -> Unit
) {
    // Ingressi
    var kgInput by remember { mutableStateOf("25.0") }
    var pricePerKgInput by remember { mutableStateOf("12.0") }
    var jarCostInput by remember { mutableStateOf("0.55") } // Vasetto + capsula + etichetta
    var formatDistribution by remember { mutableIntStateOf(0) } // 0 = 500g (Classico), 1 = 1000g (1kg), 2 = 250g (Piccolo), 3 = Mix Bilanciato

    // Calcoli
    val totalKg = kgInput.toDoubleOrNull() ?: 0.0
    val pricePerKg = pricePerKgInput.toDoubleOrNull() ?: 0.0
    val packagingCostPerJar = jarCostInput.toDoubleOrNull() ?: 0.0

    // Calcolo quantitativi in base alla selezione formato
    val (jars250g, jars500g, jars1000g) = when (formatDistribution) {
        0 -> Triple(0, (totalKg / 0.5).toInt(), 0) // Solo 500g
        1 -> Triple(0, 0, (totalKg / 1.0).toInt()) // Solo 1kg
        2 -> Triple((totalKg / 0.25).toInt(), 0, 0) // Solo 250g
        else -> {
            // Mix: 20% a 250g, 60% a 500g, 20% a 1kg
            val kg250 = totalKg * 0.2
            val kg500 = totalKg * 0.6
            val kg1000 = totalKg * 0.2
            Triple((kg250 / 0.25).toInt(), (kg500 / 0.5).toInt(), (kg1000 / 1.0).toInt())
        }
    }

    val totalJarsCount = jars250g + jars500g + jars1000g
    val grossRevenue = totalKg * pricePerKg
    val totalPackagingCost = totalJarsCount * packagingCostPerJar
    val netProfit = grossRevenue - totalPackagingCost

    // Suggerimento prezzi singoli vasetti con piccolo sovrapprezzo per formati piccoli
    val suggestedPrice1000g = pricePerKg
    val suggestedPrice500g = (pricePerKg * 0.5) * 1.10 // +10% margine porzione
    val suggestedPrice250g = (pricePerKg * 0.25) * 1.25 // +25% margine vasetto regalo

    val totalHarvestedFromApp = harvests.sumOf { it.kg }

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
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Indietro")
                    }
                    Column {
                        Text(
                            text = "Calcolatore Miele & Barattoli",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Text(
                            text = "Resa melari, vasetti necessari e stima ricavi",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMuted
                        )
                    }
                }
            }
        }

        // CARICAMENTO RAPIDO DA RACCOLTI REGISTRATI (SE PRESENTI)
        if (totalHarvestedFromApp > 0) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = HoneyGoldContainer.copy(alpha = 0.4f)),
                    border = androidx.compose.foundation.BorderStroke(1.dp, HoneyGoldDark.copy(alpha = 0.3f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Default.Savings, contentDescription = null, tint = HoneyGoldDark)
                            Column {
                                Text("Totale Miele Smielato in App:", fontSize = 12.sp, color = TextMuted)
                                Text(
                                    text = String.format("%.1f kg", totalHarvestedFromApp),
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary
                                )
                            }
                        }
                        Button(
                            onClick = { kgInput = String.format("%.1f", totalHarvestedFromApp) },
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = HoneyGoldDark),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text("Usa Questo Peso", fontSize = 12.sp)
                        }
                    }
                }
            }
        }

        // SEZIONE INPUT PESO E PREZZI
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
                        text = "1. Inserisci Quantità e Prezzi",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = TextPrimary
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = kgInput,
                            onValueChange = { kgInput = it },
                            label = { Text("Peso Miele (kg) *") },
                            leadingIcon = { Icon(Icons.Default.Scale, contentDescription = null, tint = HoneyGoldDark) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            singleLine = true
                        )

                        OutlinedTextField(
                            value = pricePerKgInput,
                            onValueChange = { pricePerKgInput = it },
                            label = { Text("Prezzo Vendita (€/kg) *") },
                            leadingIcon = { Icon(Icons.Default.Euro, contentDescription = null, tint = CyberTealDark) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            singleLine = true
                        )
                    }

                    OutlinedTextField(
                        value = jarCostInput,
                        onValueChange = { jarCostInput = it },
                        label = { Text("Costo per Vasetto Vuoto + Capsula + Etichetta (€)") },
                        leadingIcon = { Icon(Icons.Default.ShoppingBag, contentDescription = null, tint = TextMuted) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true
                    )
                }
            }
        }

        // SELEZIONE FORMATO VASETTI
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
                        text = "2. Scelta Confezionamento Vasetti",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = TextPrimary
                    )

                    val options = listOf(
                        "Solo 500g (Standard)",
                        "Solo 1 kg (Grande)",
                        "Solo 250g (Degustazione)",
                        "Mix Assortito (250g / 500g / 1kg)"
                    )

                    options.forEachIndexed { index, label ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (formatDistribution == index) CyberBlueContainer.copy(alpha = 0.35f) else Color.Transparent)
                                .clickable { formatDistribution = index }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = formatDistribution == index,
                                onClick = { formatDistribution = index }
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = label,
                                fontSize = 14.sp,
                                fontWeight = if (formatDistribution == index) FontWeight.Bold else FontWeight.Normal,
                                color = if (formatDistribution == index) CyberBluePrimary else TextPrimary
                            )
                        }
                    }
                }
            }
        }

        // RISULTATI E STIMA ECONOMICA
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
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .background(HoneyGoldDark, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.MonetizationOn, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                            }
                            Text(
                                text = "Bilancio & Resa Totale",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = TextPrimary
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = StatusOkBg
                        ) {
                            Text(
                                text = "${String.format("%.1f", totalKg)} kg Miele",
                                color = StatusOkGreen,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Divider(color = BorderLight)

                    // GRIGLIA CONTEGGIO BARATTOLI
                    Text(
                        text = "📦 BARATTOLI DA PREPARARE:",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        JarCountBadge("250g", "$jars250g pz", String.format("€ %.2f", suggestedPrice250g), Modifier.weight(1f))
                        JarCountBadge("500g", "$jars500g pz", String.format("€ %.2f", suggestedPrice500g), Modifier.weight(1f))
                        JarCountBadge("1 kg", "$jars1000g pz", String.format("€ %.2f", suggestedPrice1000g), Modifier.weight(1f))
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(SurfaceLight, RoundedCornerShape(12.dp))
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Totale Vasetti Richiesti:", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                        Text(
                            text = "$totalJarsCount barattoli",
                            fontWeight = FontWeight.ExtraBold,
                            color = CyberBluePrimary,
                            fontSize = 15.sp
                        )
                    }

                    Divider(color = BorderLight)

                    // CONTO ECONOMICO
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Ricavo Lordo Totale:", color = TextSecondary, fontSize = 13.sp)
                        Text(
                            text = String.format("€ %.2f", grossRevenue),
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = TextPrimary
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Costo Vasetti/Capsule/Etichette:", color = TextSecondary, fontSize = 13.sp)
                        Text(
                            text = String.format("- € %.2f", totalPackagingCost),
                            fontWeight = FontWeight.Medium,
                            fontSize = 13.sp,
                            color = StatusAlertRed
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(StatusOkBg.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "GUADAGNO NETTO STIMATO:",
                            fontWeight = FontWeight.ExtraBold,
                            color = StatusOkGreen,
                            fontSize = 13.sp
                        )
                        Text(
                            text = String.format("€ %.2f", netProfit),
                            fontWeight = FontWeight.ExtraBold,
                            color = StatusOkGreen,
                            fontSize = 20.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun JarCountBadge(
    sizeLabel: String,
    countStr: String,
    suggestedPrice: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = SurfaceLight,
        border = androidx.compose.foundation.BorderStroke(1.dp, BorderLight)
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(sizeLabel, fontSize = 11.sp, color = TextMuted, fontWeight = FontWeight.Bold)
            Text(countStr, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = CyberBluePrimary)
            Text(suggestedPrice, fontSize = 11.sp, color = HoneyGoldDark, fontWeight = FontWeight.SemiBold)
        }
    }
}
