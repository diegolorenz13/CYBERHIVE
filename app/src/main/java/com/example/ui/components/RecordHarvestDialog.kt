package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.local.entity.ApiaryEntity
import com.example.data.local.entity.HiveEntity
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecordHarvestDialog(
    apiaries: List<ApiaryEntity>,
    hives: List<HiveEntity>,
    initialApiaryId: Long? = null,
    initialHiveId: Long? = null,
    onDismiss: () -> Unit,
    onSave: (apiaryId: Long, hiveId: Long?, kg: Double, honeyType: String, notes: String?) -> Unit
) {
    var selectedApiaryId by remember {
        mutableStateOf(initialApiaryId ?: apiaries.firstOrNull()?.id ?: 1L)
    }
    var selectedHiveId by remember {
        mutableStateOf(initialHiveId)
    }

    val honeyPresets = listOf(
        "Millefiori",
        "Acacia",
        "Castagno",
        "Tiglio",
        "Tarassaco",
        "Agrumi",
        "Melata di Bosco",
        "Eucalipto",
        "Sulla",
        "Lavanda",
        "Altro..."
    )

    var selectedHoneyType by remember { mutableStateOf("Millefiori") }
    var customHoneyType by remember { mutableStateOf("") }
    var isCustomType by remember { mutableStateOf(false) }

    var kgText by remember { mutableStateOf("") }
    var moistureText by remember { mutableStateOf("") }
    var supersCountText by remember { mutableStateOf("") }
    var lottoText by remember { mutableStateOf("") }
    var notesText by remember { mutableStateOf("") }

    var errorMessage by remember { mutableStateOf<String?>(null) }

    val filteredHives = hives.filter { it.apiaryId == selectedApiaryId }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = SurfaceLight),
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .fillMaxHeight(0.90f)
                .padding(vertical = 12.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Header
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .background(Color(0xFF0284C7), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.WaterDrop, contentDescription = null, tint = Color.White, modifier = Modifier.size(24.dp))
                            }
                            Column {
                                Text(
                                    text = "Registra Smielatura",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary
                                )
                                Text(
                                    text = "Inserisci tipologia e quantitativo raccolto",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextMuted
                                )
                            }
                        }

                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Default.Close, contentDescription = "Chiudi")
                        }
                    }

                    Divider(color = BorderLight)
                }

                // Scrollable Form Fields
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    if (errorMessage != null) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = StatusAlertBg,
                            border = androidx.compose.foundation.BorderStroke(1.dp, StatusAlertRed),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = errorMessage ?: "",
                                color = StatusAlertRed,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }

                    // 1. TIPO DI MIELE
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Tipologia di Miele *",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )

                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            items(honeyPresets) { preset ->
                                val isSelected = if (preset == "Altro...") isCustomType else (selectedHoneyType == preset && !isCustomType)
                                Surface(
                                    modifier = Modifier.clickable {
                                        if (preset == "Altro...") {
                                            isCustomType = true
                                        } else {
                                            isCustomType = false
                                            selectedHoneyType = preset
                                        }
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (isSelected) HoneyGoldContainer else SurfaceVariantLight,
                                    border = androidx.compose.foundation.BorderStroke(
                                        width = if (isSelected) 2.dp else 1.dp,
                                        color = if (isSelected) HoneyGoldDark else BorderLight
                                    )
                                ) {
                                    Text(
                                        text = preset,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                        color = if (isSelected) OnHoneyGoldContainer else TextSecondary,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                        fontSize = 13.sp
                                    )
                                }
                            }
                        }

                        if (isCustomType) {
                            OutlinedTextField(
                                value = customHoneyType,
                                onValueChange = { customHoneyType = it },
                                label = { Text("Nome miele personalizzato (es: Ciliegio, Lavanda...)") },
                                textStyle = androidx.compose.ui.text.TextStyle(color = Color(0xFF0F172A), fontSize = 14.sp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = Color(0xFF0F172A),
                                    unfocusedTextColor = Color(0xFF0F172A),
                                    focusedContainerColor = Color.White,
                                    unfocusedContainerColor = Color.White,
                                    focusedBorderColor = CyberTealPrimary,
                                    unfocusedBorderColor = BorderLight,
                                    cursorColor = CyberTealPrimary
                                ),
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                singleLine = true
                            )
                        }
                    }

                    // 2. QUANTITÀ IN KG
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Quantità Raccolta (kg) *",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            // Stepper -5
                            IconButton(
                                onClick = {
                                    val cur = kgText.toDoubleOrNull() ?: 10.0
                                    val next = (cur - 5.0).coerceAtLeast(0.5)
                                    kgText = "%.1f".format(java.util.Locale.US, next)
                                },
                                modifier = Modifier
                                    .size(44.dp)
                                    .background(SurfaceVariantLight, RoundedCornerShape(10.dp))
                                    .border(1.dp, BorderLight, RoundedCornerShape(10.dp))
                            ) {
                                Text("-5", fontWeight = FontWeight.Bold, color = TextPrimary)
                            }

                            // Stepper -1
                            IconButton(
                                onClick = {
                                    val cur = kgText.toDoubleOrNull() ?: 10.0
                                    val next = (cur - 1.0).coerceAtLeast(0.5)
                                    kgText = "%.1f".format(java.util.Locale.US, next)
                                },
                                modifier = Modifier
                                    .size(44.dp)
                                    .background(SurfaceVariantLight, RoundedCornerShape(10.dp))
                                    .border(1.dp, BorderLight, RoundedCornerShape(10.dp))
                            ) {
                                Text("-1", fontWeight = FontWeight.Bold, color = TextPrimary)
                            }

                            OutlinedTextField(
                                value = kgText,
                                onValueChange = { kgText = it },
                                label = { Text("kg totali") },
                                placeholder = { Text("es: 15.0", color = TextMuted) },
                                textStyle = androidx.compose.ui.text.TextStyle(color = Color(0xFF0F172A), fontSize = 15.sp, fontWeight = FontWeight.Bold),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = Color(0xFF0F172A),
                                    unfocusedTextColor = Color(0xFF0F172A),
                                    focusedContainerColor = Color.White,
                                    unfocusedContainerColor = Color.White,
                                    focusedBorderColor = CyberTealPrimary,
                                    unfocusedBorderColor = BorderLight,
                                    cursorColor = CyberTealPrimary
                                ),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true,
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp),
                                trailingIcon = { Text("kg", fontWeight = FontWeight.Bold, color = CyberTealDark, modifier = Modifier.padding(end = 12.dp)) }
                            )

                            // Stepper +1
                            IconButton(
                                onClick = {
                                    val cur = kgText.toDoubleOrNull() ?: 0.0
                                    val next = cur + 1.0
                                    kgText = "%.1f".format(java.util.Locale.US, next)
                                },
                                modifier = Modifier
                                    .size(44.dp)
                                    .background(SurfaceVariantLight, RoundedCornerShape(10.dp))
                                    .border(1.dp, BorderLight, RoundedCornerShape(10.dp))
                            ) {
                                Text("+1", fontWeight = FontWeight.Bold, color = TextPrimary)
                            }

                            // Stepper +5
                            IconButton(
                                onClick = {
                                    val cur = kgText.toDoubleOrNull() ?: 0.0
                                    val next = cur + 5.0
                                    kgText = "%.1f".format(java.util.Locale.US, next)
                                },
                                modifier = Modifier
                                    .size(44.dp)
                                    .background(SurfaceVariantLight, RoundedCornerShape(10.dp))
                                    .border(1.dp, BorderLight, RoundedCornerShape(10.dp))
                            ) {
                                Text("+5", fontWeight = FontWeight.Bold, color = TextPrimary)
                            }
                        }
                    }

                    // 3. APIARIO E ARNIA
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Apiario di Raccolta *",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )

                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            items(apiaries) { apiary ->
                                val isSelected = apiary.id == selectedApiaryId
                                Surface(
                                    modifier = Modifier.clickable {
                                        selectedApiaryId = apiary.id
                                        selectedHiveId = null
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (isSelected) CyberTealPrimary else SurfaceVariantLight,
                                    border = androidx.compose.foundation.BorderStroke(
                                        width = 1.dp,
                                        color = if (isSelected) CyberTealDark else BorderLight
                                    )
                                ) {
                                    Text(
                                        text = apiary.name,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                        color = if (isSelected) Color.White else TextPrimary,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                        fontSize = 13.sp
                                    )
                                }
                            }
                        }
                    }

                    // Optional Hive selection
                    if (filteredHives.isNotEmpty()) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "Arnia (opzionale)",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = TextSecondary
                            )

                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                item {
                                    val isAll = selectedHiveId == null
                                    Surface(
                                        modifier = Modifier.clickable { selectedHiveId = null },
                                        shape = RoundedCornerShape(12.dp),
                                        color = if (isAll) CyberBluePrimary else SurfaceVariantLight,
                                        border = androidx.compose.foundation.BorderStroke(1.dp, BorderLight)
                                    ) {
                                        Text(
                                            text = "Tutto l'Apiario",
                                            fontWeight = if (isAll) FontWeight.Bold else FontWeight.Normal,
                                            color = if (isAll) Color.White else TextSecondary,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                            fontSize = 12.sp
                                        )
                                    }
                                }

                                items(filteredHives) { hive ->
                                    val isSelected = hive.id == selectedHiveId
                                    Surface(
                                        modifier = Modifier.clickable { selectedHiveId = hive.id },
                                        shape = RoundedCornerShape(12.dp),
                                        color = if (isSelected) CyberBluePrimary else SurfaceVariantLight,
                                        border = androidx.compose.foundation.BorderStroke(1.dp, BorderLight)
                                    ) {
                                        Text(
                                            text = hive.name,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                            color = if (isSelected) Color.White else TextSecondary,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                            fontSize = 12.sp
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // 4. DETTAGLI TECNICI (Umidità %, N° Melari, Lotto)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = moistureText,
                            onValueChange = { moistureText = it },
                            label = { Text("Umidità (%)") },
                            placeholder = { Text("es: 17.5", color = TextMuted) },
                            textStyle = androidx.compose.ui.text.TextStyle(color = Color(0xFF0F172A), fontSize = 14.sp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color(0xFF0F172A),
                                unfocusedTextColor = Color(0xFF0F172A),
                                focusedContainerColor = Color.White,
                                unfocusedContainerColor = Color.White,
                                focusedBorderColor = CyberTealPrimary,
                                unfocusedBorderColor = BorderLight,
                                cursorColor = CyberTealPrimary
                            ),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        )

                        OutlinedTextField(
                            value = supersCountText,
                            onValueChange = { supersCountText = it },
                            label = { Text("N° Melari") },
                            placeholder = { Text("es: 2", color = TextMuted) },
                            textStyle = androidx.compose.ui.text.TextStyle(color = Color(0xFF0F172A), fontSize = 14.sp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color(0xFF0F172A),
                                unfocusedTextColor = Color(0xFF0F172A),
                                focusedContainerColor = Color.White,
                                unfocusedContainerColor = Color.White,
                                focusedBorderColor = CyberTealPrimary,
                                unfocusedBorderColor = BorderLight,
                                cursorColor = CyberTealPrimary
                            ),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        )
                    }

                    OutlinedTextField(
                        value = lottoText,
                        onValueChange = { lottoText = it },
                        label = { Text("Sigla Lotto (es: 2026-A1)") },
                        textStyle = androidx.compose.ui.text.TextStyle(color = Color(0xFF0F172A), fontSize = 14.sp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color(0xFF0F172A),
                            unfocusedTextColor = Color(0xFF0F172A),
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.White,
                            focusedBorderColor = CyberTealPrimary,
                            unfocusedBorderColor = BorderLight,
                            cursorColor = CyberTealPrimary
                        ),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )

                    OutlinedTextField(
                        value = notesText,
                        onValueChange = { notesText = it },
                        label = { Text("Note & Caratteristiche (profumo, colore, decantazione...)") },
                        textStyle = androidx.compose.ui.text.TextStyle(color = Color(0xFF0F172A), fontSize = 14.sp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color(0xFF0F172A),
                            unfocusedTextColor = Color(0xFF0F172A),
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.White,
                            focusedBorderColor = CyberTealPrimary,
                            unfocusedBorderColor = BorderLight,
                            cursorColor = CyberTealPrimary
                        ),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        maxLines = 3
                    )
                }

                // Actions Footer
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                    ) {
                        Text("Annulla", color = TextSecondary, fontWeight = FontWeight.SemiBold)
                    }

                    Button(
                        onClick = {
                            val kg = kgText.toDoubleOrNull()
                            if (kg == null || kg <= 0) {
                                errorMessage = "Inserisci un valore valido di kg maggiore di 0."
                                return@Button
                            }

                            val honeyName = if (isCustomType) {
                                if (customHoneyType.isBlank()) {
                                    errorMessage = "Inserisci il nome del miele personalizzato."
                                    return@Button
                                }
                                customHoneyType.trim()
                            } else {
                                selectedHoneyType
                            }

                            val extraNotesList = mutableListOf<String>()
                            if (moistureText.isNotBlank()) extraNotesList.add("Umidità: $moistureText%")
                            if (supersCountText.isNotBlank()) extraNotesList.add("Melari: $supersCountText")
                            if (lottoText.isNotBlank()) extraNotesList.add("Lotto: $lottoText")
                            if (notesText.isNotBlank()) extraNotesList.add(notesText.trim())

                            val fullNotes = if (extraNotesList.isNotEmpty()) extraNotesList.joinToString(" • ") else null

                            onSave(selectedApiaryId, selectedHiveId, kg, honeyName, fullNotes)
                            onDismiss()
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0284C7)),
                        modifier = Modifier
                            .weight(1.3f)
                            .height(50.dp)
                    ) {
                        Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Salva Smielatura", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    }
                }
            }
        }
    }
}
