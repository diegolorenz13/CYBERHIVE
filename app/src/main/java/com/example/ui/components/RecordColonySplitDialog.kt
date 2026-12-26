package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.local.entity.ApiaryEntity
import com.example.data.local.entity.HiveEntity
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecordColonySplitDialog(
    apiaries: List<ApiaryEntity>,
    hives: List<HiveEntity>,
    initialApiaryId: Long? = null,
    onDismiss: () -> Unit,
    onSave: (
        name: String,
        splitType: String,
        targetApiaryId: Long,
        donor1Name: String,
        donor1Brood: Int,
        donor1Store: Int,
        donor2Name: String,
        donor2Brood: Int,
        donor2Store: Int,
        shakenBeesNotes: String,
        queenType: String,
        queenDetails: String,
        notes: String,
        createAsHive: Boolean
    ) -> Unit
) {
    var splitType by remember { mutableStateOf("NUCLEO") } // "NUCLEO", "APIDEA", "SCISSIONE_TOTALE", "PACCO_D_API"
    var name by remember {
        mutableStateOf("Nucleo N-${(System.currentTimeMillis() % 100).toString().padStart(2, '0')}")
    }

    var selectedApiaryId by remember {
        mutableStateOf(initialApiaryId ?: apiaries.firstOrNull()?.id ?: 1L)
    }

    // Donor 1
    var donor1HiveName by remember {
        mutableStateOf(hives.firstOrNull()?.name ?: "Arnia 1")
    }
    var donor1Brood by remember { mutableStateOf(2) }
    var donor1Store by remember { mutableStateOf(1) }

    // Donor 2 (optional)
    var useDonor2 by remember { mutableStateOf(false) }
    var donor2HiveName by remember {
        mutableStateOf(hives.getOrNull(1)?.name ?: "Arnia 2")
    }
    var donor2Brood by remember { mutableStateOf(1) }
    var donor2Store by remember { mutableStateOf(0) }

    // Shaken bees
    var includeShakenBees by remember { mutableStateOf(false) }
    var shakenBeesNotes by remember { mutableStateOf("") }

    // Queen
    var selectedQueenType by remember { mutableStateOf("CELLA_REALE") }
    var queenDetails by remember { mutableStateOf("") }

    var createAsHive by remember { mutableStateOf(true) }
    var notes by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val splitTypes = listOf(
        Triple("NUCLEO", "🐝 Nucleo Favi", "Creazione nucleo 5 favi standard"),
        Triple("APIDEA", "🏠 Apidea / Mini-Plus", "Cassettino di fecondazione regina"),
        Triple("SCISSIONE_TOTALE", "⚡ Sdoppiamento", "Divisione totale della famiglia madre"),
        Triple("PACCO_D_API", "📦 Pacco d'Api", "Scrollata api con regina vergine/fecondata")
    )

    val queenTypes = listOf(
        Pair("CELLA_REALE", "Cella Reale pronta"),
        Pair("REGINA_VERGINE", "Regina Vergine"),
        Pair("REGINA_FECONDATA", "Regina Fecondata"),
        Pair("REGINA_MADRE_VECCHIA", "Regina Madre vecchia"),
        Pair("EMERGENZA", "Allevamento naturale (Celle d'emergenza)")
    )

    val totalBrood = donor1Brood + (if (useDonor2) donor2Brood else 0)
    val totalStore = donor1Store + (if (useDonor2) donor2Store else 0)
    val totalFrames = totalBrood + totalStore

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = SurfaceLight),
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .fillMaxHeight(0.92f)
                .padding(vertical = 8.dp)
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
                                    .background(Color(0xFF00B8A9), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Default.CallSplit,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = "Crea Nido / Nucleo / Apidea",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary
                                )
                                Text(
                                    text = "Prelievo telaini e composizione nuova colonia",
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

                // Scrollable Form
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    if (errorMessage != null) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = StatusAlertBg,
                            border = BorderStroke(1.dp, StatusAlertRed),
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

                    // 1. TIPO DI CREAZIONE
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "1. Tipo di Operazione *",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )

                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            items(splitTypes) { (typeKey, typeTitle, _) ->
                                val isSelected = splitType == typeKey
                                Surface(
                                    modifier = Modifier.clickable {
                                        splitType = typeKey
                                        if (typeKey == "APIDEA") {
                                            name = "Apidea A-${(System.currentTimeMillis() % 100).toString().padStart(2, '0')}"
                                            donor1Brood = 1
                                            donor1Store = 0
                                        } else {
                                            name = "Nucleo N-${(System.currentTimeMillis() % 100).toString().padStart(2, '0')}"
                                            donor1Brood = 2
                                            donor1Store = 1
                                        }
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (isSelected) CyberTealContainer else SurfaceVariantLight,
                                    border = BorderStroke(
                                        width = if (isSelected) 2.dp else 1.dp,
                                        color = if (isSelected) CyberTealDark else BorderLight
                                    )
                                ) {
                                    Text(
                                        text = typeTitle,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isSelected) CyberTealDark else TextSecondary,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                        fontSize = 13.sp
                                    )
                                }
                            }
                        }
                    }

                    // 2. NOME & DESTINAZIONE
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Nome identificativo colonia *") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )

                    // Apiario di destinazione
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Apiario di destinazione *",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )

                        if (apiaries.isEmpty()) {
                            Text(
                                "Nessun apiario presente. Verrà creato un apiario predefinito.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextMuted
                            )
                        } else {
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                items(apiaries) { apiary ->
                                    val isSelected = apiary.id == selectedApiaryId
                                    Surface(
                                        modifier = Modifier.clickable { selectedApiaryId = apiary.id },
                                        shape = RoundedCornerShape(12.dp),
                                        color = if (isSelected) CyberBluePrimary else SurfaceVariantLight,
                                        border = BorderStroke(1.dp, if (isSelected) CyberBlueDark else BorderLight)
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
                    }

                    // 3. ARNIA DONATRICE 1 (Telaini)
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = SurfaceVariantLight),
                        border = BorderStroke(1.dp, BorderLight),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Arnia Donatrice 1 *",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary
                                )
                                Text(
                                    text = "${donor1Brood + donor1Store} favi totali",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = CyberTealDark,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            // Hive selector or free text
                            if (hives.isNotEmpty()) {
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    items(hives) { hive ->
                                        val isSelected = donor1HiveName == hive.name
                                        FilterChip(
                                            selected = isSelected,
                                            onClick = { donor1HiveName = hive.name },
                                            label = { Text(hive.name, fontSize = 12.sp) }
                                        )
                                    }
                                }
                            } else {
                                OutlinedTextField(
                                    value = donor1HiveName,
                                    onValueChange = { donor1HiveName = it },
                                    label = { Text("Nome arnia donatrice (es: Arnia 1)") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(10.dp)
                                )
                            }

                            // Steppers for Brood & Store
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                // Brood Stepper
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Telaini Covata", fontSize = 12.sp, color = TextSecondary, fontWeight = FontWeight.SemiBold)
                                    Spacer(Modifier.height(4.dp))
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        IconButton(
                                            onClick = { if (donor1Brood > 0) donor1Brood-- },
                                            modifier = Modifier
                                                .size(36.dp)
                                                .background(SurfaceLight, CircleShape)
                                                .border(1.dp, BorderLight, CircleShape)
                                        ) {
                                            Text("-", fontWeight = FontWeight.Bold)
                                        }
                                        Text(
                                            "$donor1Brood",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 16.sp,
                                            color = CyberTealDark,
                                            modifier = Modifier.padding(horizontal = 4.dp)
                                        )
                                        IconButton(
                                            onClick = { donor1Brood++ },
                                            modifier = Modifier
                                                .size(36.dp)
                                                .background(SurfaceLight, CircleShape)
                                                .border(1.dp, BorderLight, CircleShape)
                                        ) {
                                            Text("+", fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }

                                // Store Stepper
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Telaini Scorte", fontSize = 12.sp, color = TextSecondary, fontWeight = FontWeight.SemiBold)
                                    Spacer(Modifier.height(4.dp))
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        IconButton(
                                            onClick = { if (donor1Store > 0) donor1Store-- },
                                            modifier = Modifier
                                                .size(36.dp)
                                                .background(SurfaceLight, CircleShape)
                                                .border(1.dp, BorderLight, CircleShape)
                                        ) {
                                            Text("-", fontWeight = FontWeight.Bold)
                                        }
                                        Text(
                                            "$donor1Store",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 16.sp,
                                            color = HoneyGoldDark,
                                            modifier = Modifier.padding(horizontal = 4.dp)
                                        )
                                        IconButton(
                                            onClick = { donor1Store++ },
                                            modifier = Modifier
                                                .size(36.dp)
                                                .background(SurfaceLight, CircleShape)
                                                .border(1.dp, BorderLight, CircleShape)
                                        ) {
                                            Text("+", fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // 4. ARNIA DONATRICE 2 (OPZIONALE)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Preleva telaini anche da una 2ª arnia",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium,
                            color = TextPrimary
                        )
                        Switch(
                            checked = useDonor2,
                            onCheckedChange = { useDonor2 = it }
                        )
                    }

                    if (useDonor2) {
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = SurfaceVariantLight),
                            border = BorderStroke(1.dp, BorderLight),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = "Arnia Donatrice 2",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary
                                )

                                if (hives.size > 1) {
                                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        items(hives.filter { it.name != donor1HiveName }) { hive ->
                                            val isSelected = donor2HiveName == hive.name
                                            FilterChip(
                                                selected = isSelected,
                                                onClick = { donor2HiveName = hive.name },
                                                label = { Text(hive.name, fontSize = 12.sp) }
                                            )
                                        }
                                    }
                                } else {
                                    OutlinedTextField(
                                        value = donor2HiveName,
                                        onValueChange = { donor2HiveName = it },
                                        label = { Text("Nome 2ª arnia donatrice") },
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(10.dp)
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("Telaini Covata", fontSize = 12.sp, color = TextSecondary, fontWeight = FontWeight.SemiBold)
                                        Spacer(Modifier.height(4.dp))
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            IconButton(
                                                onClick = { if (donor2Brood > 0) donor2Brood-- },
                                                modifier = Modifier
                                                    .size(36.dp)
                                                    .background(SurfaceLight, CircleShape)
                                                    .border(1.dp, BorderLight, CircleShape)
                                            ) {
                                                Text("-", fontWeight = FontWeight.Bold)
                                            }
                                            Text(
                                                "$donor2Brood",
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 16.sp,
                                                color = CyberTealDark,
                                                modifier = Modifier.padding(horizontal = 4.dp)
                                            )
                                            IconButton(
                                                onClick = { donor2Brood++ },
                                                modifier = Modifier
                                                    .size(36.dp)
                                                    .background(SurfaceLight, CircleShape)
                                                    .border(1.dp, BorderLight, CircleShape)
                                            ) {
                                                Text("+", fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }

                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("Telaini Scorte", fontSize = 12.sp, color = TextSecondary, fontWeight = FontWeight.SemiBold)
                                        Spacer(Modifier.height(4.dp))
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            IconButton(
                                                onClick = { if (donor2Store > 0) donor2Store-- },
                                                modifier = Modifier
                                                    .size(36.dp)
                                                    .background(SurfaceLight, CircleShape)
                                                    .border(1.dp, BorderLight, CircleShape)
                                            ) {
                                                Text("-", fontWeight = FontWeight.Bold)
                                            }
                                            Text(
                                                "$donor2Store",
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 16.sp,
                                                color = HoneyGoldDark,
                                                modifier = Modifier.padding(horizontal = 4.dp)
                                            )
                                            IconButton(
                                                onClick = { donor2Store++ },
                                                modifier = Modifier
                                                    .size(36.dp)
                                                    .background(SurfaceLight, CircleShape)
                                                    .border(1.dp, BorderLight, CircleShape)
                                            ) {
                                                Text("+", fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // 5. API SCROLLATE / PACCO
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Aggiunte api scrollate / pacco d'api",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium,
                            color = TextPrimary
                        )
                        Switch(
                            checked = includeShakenBees,
                            onCheckedChange = { includeShakenBees = it }
                        )
                    }

                    if (includeShakenBees) {
                        OutlinedTextField(
                            value = shakenBeesNotes,
                            onValueChange = { shakenBeesNotes = it },
                            label = { Text("Note api scrollate (es: scrollate api da 2 favi di Arnia 3)") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        )
                    }

                    // 6. ORIGINE REGINA
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Origine Regina",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )

                        queenTypes.forEach { (key, label) ->
                            val isSelected = selectedQueenType == key
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { selectedQueenType = key },
                                shape = RoundedCornerShape(10.dp),
                                color = if (isSelected) HoneyGoldContainer else SurfaceLight,
                                border = BorderStroke(1.dp, if (isSelected) HoneyGoldDark else BorderLight)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    RadioButton(
                                        selected = isSelected,
                                        onClick = { selectedQueenType = key }
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = label,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                        fontSize = 13.sp,
                                        color = if (isSelected) OnHoneyGoldContainer else TextPrimary
                                    )
                                }
                            }
                        }

                        OutlinedTextField(
                            value = queenDetails,
                            onValueChange = { queenDetails = it },
                            label = { Text("Dettagli regina (es: linea genetica, data inserimento)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        )
                    }

                    // 7. COMPOSIZIONE TOTALE BANNER
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = CyberTealContainer,
                        border = BorderStroke(1.dp, CyberTealDark.copy(alpha = 0.3f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    text = "Riepilogo Nuova Colonia:",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = CyberTealDark
                                )
                                Text(
                                    text = "$totalFrames favi totali ($totalBrood covata + $totalStore scorte)",
                                    fontSize = 12.sp,
                                    color = TextPrimary
                                )
                            }
                            Text(
                                text = "✓ Verifica in 14 gg",
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = CyberTealDark
                            )
                        }
                    }

                    // Create automatically in Hives list checkbox
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { createAsHive = !createAsHive },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = createAsHive,
                            onCheckedChange = { createAsHive = it }
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "Aggiungi subito come Arnia/Famiglia nell'apiario",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium,
                            color = TextPrimary
                        )
                    }

                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = { Text("Note aggiuntive") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        maxLines = 3
                    )
                }

                // Actions Footer
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 10.dp),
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
                            if (name.isBlank()) {
                                errorMessage = "Inserisci un nome per la nuova colonia."
                                return@Button
                            }
                            if (donor1HiveName.isBlank()) {
                                errorMessage = "Specifica l'arnia donatrice principale."
                                return@Button
                            }
                            if (totalFrames <= 0 && splitType != "PACCO_D_API") {
                                errorMessage = "Devi selezionare almeno 1 telaino di covata o scorte."
                                return@Button
                            }

                            onSave(
                                name.trim(),
                                splitType,
                                selectedApiaryId,
                                donor1HiveName.trim(),
                                donor1Brood,
                                donor1Store,
                                if (useDonor2) donor2HiveName.trim() else "",
                                if (useDonor2) donor2Brood else 0,
                                if (useDonor2) donor2Store else 0,
                                if (includeShakenBees) shakenBeesNotes.trim() else "",
                                selectedQueenType,
                                queenDetails.trim(),
                                notes.trim(),
                                createAsHive
                            )
                            onDismiss()
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00B8A9)),
                        modifier = Modifier
                            .weight(1.4f)
                            .height(50.dp)
                    ) {
                        Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Salva & Crea", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    }
                }
            }
        }
    }
}
