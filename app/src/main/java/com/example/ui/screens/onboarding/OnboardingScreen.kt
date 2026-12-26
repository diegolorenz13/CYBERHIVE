package com.example.ui.screens.onboarding

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*

@Composable
fun OnboardingScreen(
    onComplete: (apiaryName: String, zone: String, location: String, hiveName: String, colorHex: String) -> Unit,
    onSkipWithDemo: () -> Unit
) {
    var step by remember { mutableStateOf(1) }
    var apiaryName by remember { mutableStateOf("Apiario Valle dei Pini") }
    var selectedZone by remember { mutableStateOf("Collina") }
    var apiaryLocation by remember { mutableStateOf("Postazione principale") }

    var hiveName by remember { mutableStateOf("Arnia 1") }
    var selectedColor by remember { mutableStateOf("#00B8A9") }

    val zones = listOf(
        "Collina" to Icons.Default.Terrain,
        "Pianura" to Icons.Default.Agriculture,
        "Montagna" to Icons.Default.Landscape,
        "Costa" to Icons.Default.Waves,
        "Giardino / Urbano" to Icons.Default.Yard
    )

    val hiveColors = listOf(
        "#00B8A9" to "Teal Cyber",
        "#FFC94A" to "Giallo Miele",
        "#3B82F6" to "Blu Reale",
        "#10B981" to "Verde Bosco",
        "#EF4444" to "Rosso Papavero",
        "#8B5CF6" to "Lavanda"
    )


    Scaffold(
        containerColor = BackgroundLight
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top Bar with progress
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "CYBERHIVE",
                        style = MaterialTheme.typography.titleLarge,
                        color = CyberTealDark,
                        fontWeight = FontWeight.Bold
                    )
                    TextButton(onClick = onSkipWithDemo) {
                        Text("Salta con Dati Demo", color = HoneyGoldDark, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    }
                }

                Spacer(Modifier.height(16.dp))

                // Progress Indicator
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    for (i in 1..4) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(6.dp)
                                .background(
                                    if (i <= step) CyberTealPrimary else BorderLight,
                                    RoundedCornerShape(3.dp)
                                )
                        )
                    }
                }
            }

            // Step Content
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(vertical = 16.dp),
                contentAlignment = Alignment.Center
            ) {
                AnimatedContent(
                    targetState = step,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "OnboardingStep"
                ) { targetStep ->
                    when (targetStep) {
                        1 -> Step1Welcome()
                        2 -> Step2ApiaryName(
                            name = apiaryName,
                            onNameChange = { apiaryName = it },
                            location = apiaryLocation,
                            onLocationChange = { apiaryLocation = it }
                        )
                        3 -> Step3Zone(selectedZone = selectedZone, zones = zones, onSelectZone = { selectedZone = it })
                        4 -> Step4FirstHive(
                            name = hiveName,
                            onNameChange = { hiveName = it },
                            selectedColor = selectedColor,
                            colors = hiveColors,
                            onSelectColor = { selectedColor = it }
                        )
                    }
                }
            }

            // Bottom Navigation Buttons
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = {
                        if (step < 4) {
                            step++
                        } else {
                            onComplete(apiaryName, selectedZone, apiaryLocation, hiveName, selectedColor)
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = CyberTealPrimary),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text(
                        text = if (step < 4) "Continua" else "Completa e Inizia",
                        style = MaterialTheme.typography.labelLarge,
                        fontSize = 18.sp
                    )
                    Spacer(Modifier.width(8.dp))
                    Icon(Icons.Default.ArrowForward, contentDescription = null)
                }

                if (step > 1) {
                    OutlinedButton(
                        onClick = { step-- },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text("Indietro", color = TextSecondary, fontSize = 16.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun Step1Welcome() {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .size(100.dp)
                .background(CyberTealContainer, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Default.Hive,
                contentDescription = null,
                tint = CyberTealPrimary,
                modifier = Modifier.size(54.dp)
            )
        }

        Text(
            text = "Benvenuto in CYBERHIVE",
            style = MaterialTheme.typography.displayLarge,
            color = TextPrimary,
            textAlign = TextAlign.Center
        )

        Text(
            text = "La gestione semplice, professionale e intelligente dei tuoi apiari e delle tue arnie.",
            style = MaterialTheme.typography.bodyLarge,
            color = TextSecondary,
            textAlign = TextAlign.Center,
            lineHeight = 26.sp
        )

        Card(
            colors = CardDefaults.cardColors(containerColor = SurfaceLight),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth().border(1.dp, BorderLight, RoundedCornerShape(16.dp))
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = StatusOkGreen)
                    Text("Pulsanti grandi adatti all'uso con guanti", style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = StatusOkGreen)
                    Text("Schede di ispezione manuali semplici e veloci", style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = StatusOkGreen)
                    Text("Promemoria con notifiche locali dell'app", style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                }
            }
        }
    }
}

@Composable
private fun Step2ApiaryName(
    name: String,
    onNameChange: (String) -> Unit,
    location: String,
    onLocationChange: (String) -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Icon(Icons.Default.Hive, contentDescription = null, tint = CyberTealPrimary, modifier = Modifier.size(52.dp))

        Text(
            text = "Come si chiama il tuo apiario?",
            style = MaterialTheme.typography.headlineMedium,
            color = TextPrimary,
            textAlign = TextAlign.Center
        )

        Text(
            text = "Inserisci un nome e, se vuoi, una località testuale.",
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
            textAlign = TextAlign.Center
        )

        OutlinedTextField(
            value = name,
            onValueChange = onNameChange,
            label = { Text("Nome Apiario *") },
            placeholder = { Text("es: Bosco Nord, Valle dei Pini") },
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        OutlinedTextField(
            value = location,
            onValueChange = onLocationChange,
            label = { Text("Località o Note opzionali") },
            placeholder = { Text("es: Podere Collina (opzionale)") },
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
    }
}

@Composable
private fun Step3Zone(
    selectedZone: String,
    zones: List<Pair<String, androidx.compose.ui.graphics.vector.ImageVector>>,
    onSelectZone: (String) -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = "Che tipo di zona è?",
            style = MaterialTheme.typography.headlineMedium,
            color = TextPrimary,
            textAlign = TextAlign.Center
        )

        Text(
            text = "Serve per adattare il calendario delle fioriture indicative.",
            style = MaterialTheme.typography.bodyLarge,
            color = TextSecondary,
            textAlign = TextAlign.Center
        )

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            zones.forEach { (zone, icon) ->
                val isSelected = zone == selectedZone
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelectZone(zone) }
                        .border(
                            width = if (isSelected) 2.dp else 1.dp,
                            color = if (isSelected) CyberTealPrimary else BorderLight,
                            shape = RoundedCornerShape(14.dp)
                        ),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelected) CyberTealContainer else SurfaceLight
                    ),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Icon(
                            icon,
                            contentDescription = null,
                            tint = if (isSelected) CyberTealPrimary else TextSecondary,
                            modifier = Modifier.size(28.dp)
                        )
                        Text(
                            text = zone,
                            style = MaterialTheme.typography.titleMedium,
                            color = if (isSelected) OnCyberTealContainer else TextPrimary,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                        )
                        Spacer(Modifier.weight(1f))
                        if (isSelected) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = CyberTealPrimary)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Step4FirstHive(
    name: String,
    onNameChange: (String) -> Unit,
    selectedColor: String,
    colors: List<Pair<String, String>>,
    onSelectColor: (String) -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = "Aggiungi la tua prima arnia",
            style = MaterialTheme.typography.headlineMedium,
            color = TextPrimary,
            textAlign = TextAlign.Center
        )

        OutlinedTextField(
            value = name,
            onValueChange = onNameChange,
            label = { Text("Nome o Numero Arnia") },
            placeholder = { Text("es: Arnia 1, Regina Bianca") },
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Text(
            text = "Scegli il colore di riconoscimento:",
            style = MaterialTheme.typography.titleMedium,
            color = TextPrimary
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            colors.forEach { (hex, _) ->
                val color = Color(android.graphics.Color.parseColor(hex))
                val isSelected = hex == selectedColor

                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(CircleShape)
                        .background(color)
                        .clickable { onSelectColor(hex) }
                        .border(
                            width = if (isSelected) 4.dp else 1.dp,
                            color = if (isSelected) TextPrimary else Color.White,
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (isSelected) {
                        Icon(Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(22.dp))
                    }
                }
            }
        }
    }
}
