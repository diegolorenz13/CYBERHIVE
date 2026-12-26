package com.example.ui.screens.bloom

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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*
import java.util.Calendar

data class BloomPlant(
    val name: String,
    val scientificName: String,
    val months: List<Int>, // 1..12
    val nectarPotential: Int, // 1..5 stars
    val pollenPotential: Int, // 1..5 stars
    val zones: List<String>,
    val beekeeperAction: String
)

@Composable
fun BloomCalendarScreen() {
    val currentMonth = Calendar.getInstance().get(Calendar.MONTH) + 1
    var selectedMonth by remember { mutableStateOf(currentMonth) }
    var selectedZone by remember { mutableStateOf("Tutte") }

    val monthNames = listOf(
        1 to "Gen", 2 to "Feb", 3 to "Mar", 4 to "Apr", 5 to "Mag", 6 to "Giu",
        7 to "Lug", 8 to "Ago", 9 to "Set", 10 to "Ott", 11 to "Nov", 12 to "Dic"
    )

    val plants = listOf(
        BloomPlant("Nocciolo", "Corylus avellana", listOf(1, 2), 1, 5, listOf("Collina", "Montagna", "Pianura"), "Fornisce polline prezioso per la ripresa della covata di fine inverno."),
        BloomPlant("Salice", "Salix caprea", listOf(2, 3), 3, 5, listOf("Pianura", "Collina"), "Primo grande stimolo proteico primaverile."),
        BloomPlant("Tarassaco", "Taraxacum officinale", listOf(3, 4, 5), 4, 5, listOf("Pianura", "Collina", "Montagna"), "Sviluppo rapido della colonia ed eventuale primo miele primaverile."),
        BloomPlant("Rosmarino & Timo", "Salvia rosmarinus", listOf(3, 4, 5), 5, 3, listOf("Costa", "Collina"), "Fioritura aromatica intensa tipica delle zone litoranee e collinari."),
        BloomPlant("Fruttiferi & Ciliegio", "Prunus avium", listOf(4), 4, 4, listOf("Pianura", "Collina"), "Fondamentale per la crescita della covata. Attenzione ai trattamenti insetticidi nei frutteti vicini."),
        BloomPlant("Acacia (Robinia)", "Robinia pseudoacacia", listOf(5), 5, 2, listOf("Pianura", "Collina"), "Il principale flusso di miele primaverile. Posare i melari e prevenire la sciamatura."),
        BloomPlant("Agrumi (Zagara)", "Citrus aurantium", listOf(4, 5), 5, 3, listOf("Costa", "Pianura"), "Grande flusso nettarifero dolce e aromatico nelle zone mediterranee."),
        BloomPlant("Tiglio", "Tilia cordata", listOf(6), 5, 3, listOf("Pianura", "Collina", "Giardino / Urbano"), "Profumo balsamico e abbondante nettare e melata."),
        BloomPlant("Castagno", "Castanea sativa", listOf(6, 7), 5, 5, listOf("Collina", "Montagna"), "Fioritura abbondante di miele scuro amaro e polline ricco di tannini."),
        BloomPlant("Lavanda", "Lavandula angustifolia", listOf(6, 7), 4, 2, listOf("Collina", "Montagna"), "Miele pregiato e profumato in ambiente collinare."),
        BloomPlant("Girasole", "Helianthus annuus", listOf(7, 8), 4, 4, listOf("Pianura", "Collina"), "Flusso estivo intenso di miele dorato a rapida cristallizzazione."),
        BloomPlant("Melata di Bosco (Abete/Quercia)", "Metcalfa pruinosa / Afidi", listOf(7, 8), 5, 1, listOf("Montagna", "Collina"), "Produzione di melata scura ad alto contenuto minerale."),
        BloomPlant("Edera", "Hedera helix", listOf(9, 10), 4, 5, listOf("Collina", "Pianura", "Costa"), "Ultima grande fioritura autunnale indispensabile per le scorte invernali."),
        BloomPlant("Corbezzolo", "Arbutus unedo", listOf(10, 11), 4, 3, listOf("Costa", "Collina"), "Famoso miele amaro autunnale della macchia mediterranea.")
    )

    val filteredPlants = plants.filter { plant ->
        plant.months.contains(selectedMonth) &&
                (selectedZone == "Tutte" || plant.zones.contains(selectedZone))
    }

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
            Column {
                Text(
                    text = "Calendario Fioriture",
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextPrimary
                )
                Text(
                    text = "Guida alle fioriture mellifere e consigli per la posa melari",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted
                )
            }
        }

        // MONTH SELECTOR STRIP
        item {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(monthNames) { (num, name) ->
                    val isSel = num == selectedMonth
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (isSel) CyberTealPrimary else SurfaceLight,
                        border = androidx.compose.foundation.BorderStroke(1.dp, if (isSel) CyberTealDark else BorderLight),
                        modifier = Modifier
                            .clickable { selectedMonth = num }
                            .padding(vertical = 2.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = name,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = if (isSel) Color.White else TextPrimary
                            )
                            if (num == currentMonth) {
                                Text("Oggi", fontSize = 10.sp, color = if (isSel) Color.White else HoneyGoldDark, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // ZONE FILTER CHIPS
        item {
            val zones = listOf("Tutte", "Collina", "Pianura", "Montagna", "Costa")
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(zones) { z ->
                    val isSel = z == selectedZone
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (isSel) CyberTealPrimary else SurfaceLight,
                        border = androidx.compose.foundation.BorderStroke(
                            width = if (isSel) 1.5.dp else 1.dp,
                            color = if (isSel) CyberTealDark else BorderLight
                        ),
                        modifier = Modifier
                            .clickable { selectedZone = z }
                            .padding(vertical = 2.dp)
                    ) {
                        Text(
                            text = z,
                            fontSize = 13.sp,
                            fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSel) Color.White else TextPrimary,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                        )
                    }
                }
            }
        }

        // LIST OF BLOOMING PLANTS IN SELECTED MONTH
        if (filteredPlants.isEmpty()) {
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
                        Icon(Icons.Default.LocalFlorist, contentDescription = null, tint = TextMuted, modifier = Modifier.size(40.dp))
                        Text("Nessuna fioritura principale registrata per questo mese nella zona selezionata.", color = TextSecondary, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                    }
                }
            }
        } else {
            items(filteredPlants) { plant ->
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
                                    text = plant.name,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary
                                )
                                Text(
                                    text = plant.scientificName,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextMuted,
                                    fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .background(HoneyGoldContainer, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.LocalFlorist, contentDescription = null, tint = HoneyGoldDark, modifier = Modifier.size(20.dp))
                            }
                        }

                        HorizontalDivider(color = BorderLight)

                        // Nectar & Pollen Indicators (Clean Badges instead of stars)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            val nectarLabel = when (plant.nectarPotential) {
                                5 -> "Flusso Massimo"
                                4 -> "Abbondante"
                                3 -> "Buono"
                                2 -> "Moderato"
                                else -> "Basso"
                            }
                            val pollenLabel = when (plant.pollenPotential) {
                                5 -> "Abbondante"
                                4 -> "Alto"
                                3 -> "Buono"
                                2 -> "Moderato"
                                else -> "Basso"
                            }

                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = HoneyGoldContainer,
                                modifier = Modifier.weight(1f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text("🍯", fontSize = 12.sp)
                                    Column {
                                        Text("Nettare / Miele", fontSize = 10.sp, color = TextMuted, fontWeight = FontWeight.SemiBold)
                                        Text(nectarLabel, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = HoneyGoldDark)
                                    }
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = CyberBlueContainer,
                                modifier = Modifier.weight(1f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text("🌼", fontSize = 12.sp)
                                    Column {
                                        Text("Polline", fontSize = 10.sp, color = TextMuted, fontWeight = FontWeight.SemiBold)
                                        Text(pollenLabel, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = CyberBluePrimary)
                                    }
                                }
                            }
                        }

                        // Beekeeper Advice
                        Surface(
                            color = CyberTealContainer,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.Top,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Default.TipsAndUpdates, contentDescription = null, tint = OnCyberTealContainer, modifier = Modifier.size(18.dp).padding(top = 2.dp))
                                Text(
                                    text = plant.beekeeperAction,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = OnCyberTealContainer,
                                    lineHeight = 20.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
