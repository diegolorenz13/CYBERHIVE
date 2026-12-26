package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.local.entity.HiveEntity
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class QueenColorOption(
    val label: String,
    val color: Color,
    val contentColor: Color,
    val yearHint: String
)

val queenColorOptions = listOf(
    QueenColorOption("Blu", Color(0xFF3B82F6), Color.White, "0 / 5"),
    QueenColorOption("Bianco", Color(0xFFE2E8F0), Color.Black, "1 / 6"),
    QueenColorOption("Giallo", Color(0xFFFBBF24), Color.Black, "2 / 7"),
    QueenColorOption("Rosso", Color(0xFFEF4444), Color.White, "3 / 8"),
    QueenColorOption("Verde", Color(0xFF10B981), Color.White, "4 / 9"),
    QueenColorOption("Non marcata", Color(0xFF64748B), Color.White, "—")
)

fun suggestedQueenColorForYear(year: Int): String = when (year % 5) {
    0 -> "Blu"
    1 -> "Bianco"
    2 -> "Giallo"
    3 -> "Rosso"
    4 -> "Verde"
    else -> "Blu"
}

fun queenColorValue(colorName: String): Color = when (colorName.lowercase(Locale.ITALIAN)) {
    "blu" -> Color(0xFF3B82F6)
    "bianco" -> Color(0xFFE2E8F0)
    "giallo" -> Color(0xFFFBBF24)
    "rosso" -> Color(0xFFEF4444)
    "verde" -> Color(0xFF10B981)
    else -> Color(0xFF64748B)
}

fun queenColorContentColor(colorName: String): Color = when (colorName.lowercase(Locale.ITALIAN)) {
    "bianco", "giallo" -> Color.Black
    else -> Color.White
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditQueenDialog(
    hive: HiveEntity,
    onDismiss: () -> Unit,
    onSave: (HiveEntity) -> Unit
) {
    val currentYear = remember { Calendar.getInstance().get(Calendar.YEAR) }
    val sdf = remember { SimpleDateFormat("dd/MM/yyyy", Locale.ITALIAN) }

    var queenYearText by remember(hive.id) { mutableStateOf(hive.queenYear.toString()) }
    var queenMarked by remember(hive.id) { mutableStateOf(hive.queenMarked) }
    var queenColor by remember(hive.id) { mutableStateOf(hive.queenColor.ifBlank { suggestedQueenColorForYear(hive.queenYear) }) }
    var queenOrigin by remember(hive.id) { mutableStateOf(hive.queenOrigin) }
    var queenMotherHive by remember(hive.id) { mutableStateOf(hive.queenMotherHive) }
    var queenLastSeenDate by remember(hive.id) { mutableStateOf(hive.queenLastSeenDate) }
    var showDatePicker by remember { mutableStateOf(false) }
    var hasUserEdited by remember(hive.id) { mutableStateOf(false) }
    var saveStatus by remember(hive.id) { mutableStateOf("Salvataggio automatico attivo") }

    val parsedYear = queenYearText.toIntOrNull()?.coerceIn(2015, currentYear + 1) ?: hive.queenYear
    val ageYears = (currentYear - parsedYear).coerceAtLeast(0)

    fun buildUpdatedHive(): HiveEntity = hive.copy(
        queenYear = parsedYear,
        queenMarked = queenMarked,
        queenColor = queenColor.ifBlank { suggestedQueenColorForYear(parsedYear) },
        queenOrigin = queenOrigin.trim().ifBlank { "Non specificata" },
        queenMotherHive = queenMotherHive.trim().ifBlank { "Non specificata" },
        queenLastSeenDate = queenLastSeenDate
    )

    fun closeWithFlush() {
        if (hasUserEdited) {
            onSave(buildUpdatedHive())
        }
        onDismiss()
    }

    LaunchedEffect(
        hive.id,
        queenYearText,
        queenMarked,
        queenColor,
        queenOrigin,
        queenMotherHive,
        queenLastSeenDate
    ) {
        if (!hasUserEdited) return@LaunchedEffect
        saveStatus = "Salvataggio..."
        delay(300)
        onSave(buildUpdatedHive())
        saveStatus = "Salvato automaticamente"
    }

    Dialog(
        onDismissRequest = { closeWithFlush() },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 24.dp),
            shape = RoundedCornerShape(22.dp),
            color = SurfaceLight,
            border = BorderStroke(1.dp, BorderLight),
            shadowElevation = 8.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            Icons.Default.Female,
                            contentDescription = null,
                            tint = HoneyGoldDark,
                            modifier = Modifier.size(26.dp)
                        )
                        Column {
                            Text(
                                text = "Modifica Scheda Regina",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                            Text(
                                text = "${hive.name} • $saveStatus",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (saveStatus == "Salvato automaticamente") StatusOkGreen else CyberTealDark,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    IconButton(onClick = { closeWithFlush() }) {
                        Icon(Icons.Default.Close, contentDescription = "Chiudi", tint = TextSecondary)
                    }
                }

                HorizontalDivider(color = BorderLight)

                // Scrollable Form
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 460.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Anno di nascita + quick steppers
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Anno di Nascita ($ageYears ${if (ageYears == 1) "anno" else "anni"})",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = TextPrimary
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedIconButton(
                                onClick = {
                                    val newYear = (parsedYear - 1).coerceAtLeast(2015)
                                    queenYearText = newYear.toString()
                                    if (queenMarked) queenColor = suggestedQueenColorForYear(newYear)
                                    hasUserEdited = true
                                },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(Icons.Default.Remove, contentDescription = "Anno precedente")
                            }

                            OutlinedTextField(
                                value = queenYearText,
                                onValueChange = { input ->
                                    val digits = input.filter { it.isDigit() }.take(4)
                                    queenYearText = digits
                                    val y = digits.toIntOrNull()
                                    if (y != null && y in 2015..2040 && queenMarked) {
                                        queenColor = suggestedQueenColorForYear(y)
                                    }
                                    hasUserEdited = true
                                },
                                label = { Text("Anno") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("queen_year_input"),
                                shape = RoundedCornerShape(12.dp)
                            )

                            OutlinedIconButton(
                                onClick = {
                                    val newYear = (parsedYear + 1).coerceAtMost(currentYear + 1)
                                    queenYearText = newYear.toString()
                                    if (queenMarked) queenColor = suggestedQueenColorForYear(newYear)
                                    hasUserEdited = true
                                },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(Icons.Default.Add, contentDescription = "Anno successivo")
                            }
                        }
                    }

                    // Marcata switch
                    Surface(
                        color = SurfaceVariantLight,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Regina marcata",
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    color = TextPrimary
                                )
                                Text(
                                    text = "Colore consigliato per $parsedYear: ${suggestedQueenColorForYear(parsedYear)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                            Switch(
                                checked = queenMarked,
                                onCheckedChange = { checked ->
                                    queenMarked = checked
                                    if (!checked) {
                                        queenColor = "Non marcata"
                                    } else if (queenColor.equals("Non marcata", ignoreCase = true)) {
                                        queenColor = suggestedQueenColorForYear(parsedYear)
                                    }
                                    hasUserEdited = true
                                },
                                modifier = Modifier.testTag("queen_marked_switch"),
                                colors = SwitchDefaults.colors(checkedThumbColor = CyberTealPrimary)
                            )
                        }
                    }

                    // Colore marcatura chips
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Colore Marcatura",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = TextPrimary
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            queenColorOptions.forEach { opt ->
                                val isSelected = queenColor.equals(opt.label, ignoreCase = true)
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (isSelected) CyberTealContainer else SurfaceLight,
                                    border = BorderStroke(
                                        width = if (isSelected) 2.dp else 1.dp,
                                        color = if (isSelected) CyberTealPrimary else BorderLight
                                    ),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clickable {
                                            queenColor = opt.label
                                            queenMarked = opt.label != "Non marcata"
                                            hasUserEdited = true
                                        }
                                        .testTag("queen_color_${opt.label.lowercase(Locale.ITALIAN).replace(" ", "_")}")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(16.dp)
                                                .clip(CircleShape)
                                                .background(opt.color)
                                                .border(1.dp, TextPrimary.copy(alpha = 0.2f), CircleShape)
                                        )
                                        Text(
                                            text = opt.label,
                                            fontSize = 13.sp,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                            color = TextPrimary
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Provenienza
                    OutlinedTextField(
                        value = queenOrigin,
                        onValueChange = {
                            queenOrigin = it
                            hasUserEdited = true
                        },
                        label = { Text("Provenienza / Razza") },
                        placeholder = { Text("es: Ligustica selezionata, Buckfast, sciame...") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("queen_origin_input"),
                        shape = RoundedCornerShape(12.dp)
                    )

                    // Arnia Madre
                    OutlinedTextField(
                        value = queenMotherHive,
                        onValueChange = {
                            queenMotherHive = it
                            hasUserEdited = true
                        },
                        label = { Text("Arnia Madre / Origine") },
                        placeholder = { Text("es: Arnia 1, Allevamento locale...") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("queen_mother_hive_input"),
                        shape = RoundedCornerShape(12.dp)
                    )

                    // Ultima volta vista
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Ultima Volta Vista",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = TextPrimary
                        )
                        Surface(
                            color = SurfaceVariantLight,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = if (queenLastSeenDate != null && queenLastSeenDate!! > 0L) {
                                        sdf.format(Date(queenLastSeenDate!!))
                                    } else {
                                        "Non registrata"
                                    },
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (queenLastSeenDate != null && queenLastSeenDate!! > 0L) StatusOkGreen else TextSecondary
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    FilledTonalButton(
                                        onClick = {
                                            queenLastSeenDate = System.currentTimeMillis()
                                            hasUserEdited = true
                                        },
                                        modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                                        contentPadding = PaddingValues(horizontal = 8.dp)
                                    ) {
                                        Icon(Icons.Default.Today, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Oggi", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                    }

                                    OutlinedButton(
                                        onClick = { showDatePicker = true },
                                        modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                                        contentPadding = PaddingValues(horizontal = 8.dp)
                                    ) {
                                        Icon(Icons.Default.CalendarMonth, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Data", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                    }

                                    if (queenLastSeenDate != null && queenLastSeenDate!! > 0L) {
                                        IconButton(
                                            onClick = {
                                                queenLastSeenDate = null
                                                hasUserEdited = true
                                            },
                                            modifier = Modifier.size(48.dp)
                                        ) {
                                            Icon(
                                                Icons.Default.Clear,
                                                contentDescription = "Rimuovi data",
                                                tint = StatusAlertRed
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                HorizontalDivider(color = BorderLight)

                // Auto-save status + single Chiudi button (no Salva button)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = if (saveStatus == "Salvato automaticamente") Icons.Default.CheckCircle else Icons.Default.Sync,
                            contentDescription = null,
                            tint = if (saveStatus == "Salvato automaticamente") StatusOkGreen else CyberTealDark,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = saveStatus,
                            style = MaterialTheme.typography.bodySmall,
                            color = if (saveStatus == "Salvato automaticamente") StatusOkGreen else TextSecondary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    FilledTonalButton(
                        onClick = { closeWithFlush() },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("close_queen_dialog_button")
                    ) {
                        Text("Chiudi", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = queenLastSeenDate ?: System.currentTimeMillis()
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let {
                            queenLastSeenDate = it
                            hasUserEdited = true
                        }
                        showDatePicker = false
                    }
                ) {
                    Text("Conferma", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Annulla")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}
