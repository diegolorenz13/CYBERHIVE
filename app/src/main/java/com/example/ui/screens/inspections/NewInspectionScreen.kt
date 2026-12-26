package com.example.ui.screens.inspections

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.entity.HiveEntity
import com.example.ui.theme.*
import com.example.util.AppPrefs
import kotlinx.coroutines.delay

@Composable
fun NewInspectionScreen(
    hive: HiveEntity,
    onBack: () -> Unit,
    onAutoSave: (
        sessionKey: Long,
        inspectionDate: Long,
        temperament: String,
        strength: String,
        queenSeen: Boolean,
        eggsPresent: Boolean,
        broodState: String,
        queenCellsCount: Int,
        queenCellsType: String,
        varroaCount: Int,
        diseaseSacBrood: Boolean,
        diseaseFoulbrood: Boolean,
        diseaseDeformedWing: Boolean,
        diseaseNosema: Boolean,
        pestWaxMoth: Boolean,
        pestAnts: Boolean,
        pestWasps: Boolean,
        honeyStoresPercent: Int,
        pollenStoresPercent: Int,
        spaceAvailablePercent: Int,
        feedingNeeded: Boolean,
        notes: String,
        photoUri: String?,
        nextCheckPlan: String,
        onSaved: (Long) -> Unit
    ) -> Unit,
    onDiscardSaved: (inspectionId: Long, sessionKey: Long) -> Unit = { _, _ -> }
) {
    val context = LocalContext.current
    val sessionKey = remember(hive.id) { System.nanoTime() }
    val inspectionDate = remember(hive.id) { System.currentTimeMillis() }
    val initialDraft = remember(hive.id) { AppPrefs.loadInspectionDraft(context, hive.id) }
    var draftRestored by remember(hive.id) { mutableStateOf(initialDraft != null) }
    var savedInspectionId by remember(hive.id) { mutableStateOf<Long?>(null) }
    var saveStatusText by remember(hive.id) { mutableStateOf("Salvataggio automatico attivo") }
    var isSavedInDb by remember(hive.id) { mutableStateOf(false) }

    var temperament by remember(hive.id) { mutableStateOf(initialDraft?.temperament ?: "Docile") }
    var strength by remember(hive.id) { mutableStateOf(initialDraft?.strength ?: hive.colonyStrength) }
    var queenSeen by remember(hive.id) { mutableStateOf(initialDraft?.queenSeen ?: false) }
    var eggsPresent by remember(hive.id) { mutableStateOf(initialDraft?.eggsPresent ?: true) }
    var broodState by remember(hive.id) { mutableStateOf(initialDraft?.broodState ?: "Buona") }
    var queenCellsCount by remember(hive.id) { mutableStateOf(initialDraft?.queenCellsCount ?: 0) }
    var queenCellsType by remember(hive.id) { mutableStateOf(initialDraft?.queenCellsType ?: "Nessuna") }
    var varroaCount by remember(hive.id) { mutableStateOf(initialDraft?.varroaCount ?: 0) }

    var diseaseFoulbrood by remember(hive.id) { mutableStateOf(initialDraft?.diseaseFoulbrood ?: false) }
    var diseaseSacBrood by remember(hive.id) { mutableStateOf(initialDraft?.diseaseSacBrood ?: false) }
    var diseaseDeformedWing by remember(hive.id) { mutableStateOf(initialDraft?.diseaseDeformedWing ?: false) }
    var diseaseNosema by remember(hive.id) { mutableStateOf(initialDraft?.diseaseNosema ?: false) }
    var pestWaxMoth by remember(hive.id) { mutableStateOf(initialDraft?.pestWaxMoth ?: false) }
    var pestAnts by remember(hive.id) { mutableStateOf(initialDraft?.pestAnts ?: false) }
    var pestWasps by remember(hive.id) { mutableStateOf(initialDraft?.pestWasps ?: false) }

    var honeyStoresPercent by remember(hive.id) { mutableStateOf(initialDraft?.honeyStoresPercent ?: 60) }
    var pollenStoresPercent by remember(hive.id) { mutableStateOf(initialDraft?.pollenStoresPercent ?: 50) }
    var spaceAvailablePercent by remember(hive.id) { mutableStateOf(initialDraft?.spaceAvailablePercent ?: 40) }
    var feedingNeeded by remember(hive.id) { mutableStateOf(initialDraft?.feedingNeeded ?: false) }

    var notes by remember(hive.id) { mutableStateOf(initialDraft?.notes ?: "") }
    var nextCheckPlan by remember(hive.id) { mutableStateOf(initialDraft?.nextCheckPlan ?: hive.nextActionNote) }

    var initialCompositionDone by remember(hive.id) { mutableStateOf(false) }
    var hasUserEdited by remember(hive.id) { mutableStateOf(initialDraft != null) }

    fun flushAutoSave() {
        onAutoSave(
            sessionKey,
            inspectionDate,
            temperament,
            strength,
            queenSeen,
            eggsPresent,
            broodState,
            queenCellsCount,
            queenCellsType,
            varroaCount,
            diseaseSacBrood,
            diseaseFoulbrood,
            diseaseDeformedWing,
            diseaseNosema,
            pestWaxMoth,
            pestAnts,
            pestWasps,
            honeyStoresPercent,
            pollenStoresPercent,
            spaceAvailablePercent,
            feedingNeeded,
            notes,
            null,
            nextCheckPlan
        ) { newId ->
            savedInspectionId = newId
            isSavedInDb = true
            draftRestored = false
            saveStatusText = "Salvato automaticamente nello storico"
            AppPrefs.clearInspectionDraft(context, hive.id)
        }
    }

    fun leaveScreenSafely() {
        if (hasUserEdited) {
            flushAutoSave()
        }
        onBack()
    }

    BackHandler {
        leaveScreenSafely()
    }

    LaunchedEffect(
        hive.id,
        temperament, strength, queenSeen, eggsPresent, broodState,
        queenCellsCount, queenCellsType, varroaCount,
        diseaseFoulbrood, diseaseSacBrood, diseaseDeformedWing, diseaseNosema,
        pestWaxMoth, pestAnts, pestWasps,
        honeyStoresPercent, pollenStoresPercent, spaceAvailablePercent,
        feedingNeeded, notes, nextCheckPlan
    ) {
        if (!initialCompositionDone) {
            initialCompositionDone = true
            return@LaunchedEffect
        }
        hasUserEdited = true
        saveStatusText = "Salvataggio automatico..."
        delay(350)
        flushAutoSave()
    }

    Scaffold(
        containerColor = BackgroundLight,
        topBar = {
            Surface(color = SurfaceLight, shadowElevation = 2.dp) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        IconButton(
                            onClick = { leaveScreenSafely() },
                            modifier = Modifier.testTag("inspection_back_button")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Torna all'arnia")
                        }
                        Column {
                            Text(
                                text = "Nuova Ispezione",
                                style = MaterialTheme.typography.titleLarge,
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (isSavedInDb) "${hive.name} • Salvata" else hive.name,
                                style = MaterialTheme.typography.bodySmall,
                                color = if (isSavedInDb) StatusOkGreen else CyberTealDark,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    if (isSavedInDb && savedInspectionId != null) {
                        TextButton(
                            onClick = {
                                val idToDelete = savedInspectionId ?: 0L
                                onDiscardSaved(idToDelete, sessionKey)
                                AppPrefs.clearInspectionDraft(context, hive.id)
                                onBack()
                            },
                            modifier = Modifier.testTag("discard_saved_inspection_button")
                        ) {
                            Text("Scarta", color = StatusAlertRed, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        },
        bottomBar = {
            Surface(
                color = if (isSavedInDb) StatusOkBg else SurfaceLight,
                shadowElevation = 6.dp,
                border = BorderStroke(
                    1.dp,
                    if (isSavedInDb) StatusOkGreen.copy(alpha = 0.4f) else BorderLight
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = if (isSavedInDb) Icons.Default.CheckCircle else Icons.Default.Sync,
                            contentDescription = saveStatusText,
                            tint = if (isSavedInDb) StatusOkGreen else CyberTealDark,
                            modifier = Modifier.size(20.dp)
                        )
                        Column {
                            Text(
                                text = if (isSavedInDb) "Salvato automaticamente" else if (hasUserEdited) "Salvataggio..." else "Auto-salvataggio attivo",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (isSavedInDb) StatusOkGreen else TextPrimary
                            )
                            Text(
                                text = if (hasUserEdited) "Ogni modifica è già al sicuro" else "Compila i campi che ti servono",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    }

                    Spacer(Modifier.width(8.dp))

                    FilledTonalButton(
                        onClick = { leaveScreenSafely() },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("inspection_done_button")
                    ) {
                        Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Fine", fontWeight = FontWeight.Bold)
                    }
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
            contentPadding = PaddingValues(top = 16.dp, bottom = 24.dp)
        ) {
            if (draftRestored) {
                item {
                    Surface(
                        color = CyberTealContainer,
                        shape = RoundedCornerShape(14.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, CyberTealPrimary.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    Icons.Default.Restore,
                                    contentDescription = "Bozza ripristinata",
                                    tint = CyberTealDark,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "Bozza ripristinata automaticamente",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = CyberTealDark
                                )
                            }
                            TextButton(
                                onClick = {
                                    AppPrefs.clearInspectionDraft(context, hive.id)
                                    temperament = "Docile"
                                    strength = hive.colonyStrength
                                    queenSeen = false
                                    eggsPresent = true
                                    broodState = "Buona"
                                    queenCellsCount = 0
                                    queenCellsType = "Nessuna"
                                    varroaCount = 0
                                    diseaseFoulbrood = false
                                    diseaseSacBrood = false
                                    diseaseDeformedWing = false
                                    diseaseNosema = false
                                    pestWaxMoth = false
                                    pestAnts = false
                                    pestWasps = false
                                    honeyStoresPercent = 60
                                    pollenStoresPercent = 50
                                    spaceAvailablePercent = 40
                                    feedingNeeded = false
                                    notes = ""
                                    nextCheckPlan = hive.nextActionNote
                                    draftRestored = false
                                    saveStatusText = "Salvataggio automatico attivo"
                                    initialCompositionDone = false
                                    hasUserEdited = false
                                },
                                modifier = Modifier.testTag("discard_inspection_draft_button")
                            ) {
                                Text("Scarta", color = StatusAlertRed, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // 1. TEMPERAMENTO (Docile, Nervosa, Aggressiva)
            item {
                InspectionSectionCard(title = "1. Temperamento delle Api") {
                    val options = listOf("Docile" to StatusOkGreen, "Nervosa" to StatusWarningYellow, "Aggressiva" to StatusAlertRed)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        options.forEach { (opt, color) ->
                            val isSel = temperament == opt
                            Button(
                                onClick = { temperament = opt },
                                modifier = Modifier.weight(1f).height(50.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isSel) color else SurfaceVariantLight
                                ),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(
                                    text = opt,
                                    color = if (isSel) Color.White else TextPrimary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                            }
                        }
                    }
                }
            }

            // 2. FORZA DELLA COLONIA
            item {
                InspectionSectionCard(title = "2. Forza della Colonia") {
                    val strengthList = listOf("Forte", "Media", "Scarsa")
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        strengthList.forEach { opt ->
                            val isSel = strength == opt
                            Button(
                                onClick = { strength = opt },
                                modifier = Modifier.weight(1f).height(50.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isSel) CyberTealPrimary else SurfaceVariantLight
                                ),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(
                                    text = opt,
                                    color = if (isSel) Color.White else TextPrimary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                            }
                        }
                    }
                }
            }

            // 3. REGINA & UOVA FRESCHE
            item {
                InspectionSectionCard(title = "3. Regina e Uova Fresche") {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Regina vista direttamente?", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
                            Switch(
                                checked = queenSeen,
                                onCheckedChange = { queenSeen = it },
                                colors = SwitchDefaults.colors(checkedThumbColor = CyberTealPrimary)
                            )
                        }

                        Divider(color = BorderLight)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Uova fresche (1-3 gg) presenti?", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
                            Switch(
                                checked = eggsPresent,
                                onCheckedChange = { eggsPresent = it },
                                colors = SwitchDefaults.colors(checkedThumbColor = CyberTealPrimary)
                            )
                        }
                    }
                }
            }

            // 4. STATO COVATA
            item {
                InspectionSectionCard(title = "4. Stato della Covata") {
                    val broodOptions = listOf("Buona" to "Compatta e uniforme", "Sparsa" to "Discontinua", "Assente" to "Nessuna covata")
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        broodOptions.forEach { (opt, desc) ->
                            val isSel = broodState == opt
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (isSel) CyberTealContainer else SurfaceLight,
                                border = androidx.compose.foundation.BorderStroke(
                                    width = if (isSel) 2.dp else 1.dp,
                                    color = if (isSel) CyberTealPrimary else BorderLight
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { broodState = opt }
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column {
                                        Text(opt, fontWeight = FontWeight.Bold, color = TextPrimary)
                                        Text(desc, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                    }
                                    if (isSel) Icon(Icons.Default.CheckCircle, contentDescription = null, tint = CyberTealPrimary)
                                }
                            }
                        }
                    }
                }
            }

            // 5. CELLE REALI (AVVISO SCIAMATURA)
            item {
                InspectionSectionCard(title = "5. Celle Reali") {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        val types = listOf("Nessuna", "Sciamatura", "Emergenza", "Sostituzione")
                        androidx.compose.foundation.lazy.LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            items(types.size) { index ->
                                val t = types[index]
                                val isSel = queenCellsType == t
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (isSel) CyberTealPrimary else SurfaceLight,
                                    border = androidx.compose.foundation.BorderStroke(
                                        width = if (isSel) 1.5.dp else 1.dp,
                                        color = if (isSel) CyberTealDark else BorderLight
                                    ),
                                    modifier = Modifier
                                        .clickable {
                                            queenCellsType = t
                                            if (t == "Nessuna") queenCellsCount = 0 else if (queenCellsCount == 0) queenCellsCount = 1
                                        }
                                ) {
                                    Text(
                                        text = t,
                                        fontSize = 13.sp,
                                        fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isSel) Color.White else TextPrimary,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                                    )
                                }
                            }
                        }

                        if (queenCellsType != "Nessuna") {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Numero di celle reali:", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    IconButton(onClick = { if (queenCellsCount > 0) queenCellsCount-- }) {
                                        Icon(Icons.Default.RemoveCircleOutline, contentDescription = "Meno")
                                    }
                                    Text("$queenCellsCount", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                                    IconButton(onClick = { queenCellsCount++ }) {
                                        Icon(Icons.Default.AddCircleOutline, contentDescription = "Più")
                                    }
                                }
                            }

                            if (queenCellsType == "Sciamatura") {
                                Surface(
                                    color = StatusAlertBg,
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.fillMaxWidth().border(1.dp, StatusAlertRed, RoundedCornerShape(10.dp))
                                ) {
                                    Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Text("⚠️", fontSize = 20.sp)
                                        Text("Attenzione: Rischio imminente di sciamatura! Valuta divisione o allargamento spazio.", color = StatusAlertRed, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 6. VARROA CONTATA
            item {
                InspectionSectionCard(title = "6. Conteggio Varroa") {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Acari caduti (24h/ispezione):", style = MaterialTheme.typography.bodyMedium)
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                IconButton(onClick = { if (varroaCount > 0) varroaCount-- }) {
                                    Icon(Icons.Default.RemoveCircleOutline, contentDescription = "Meno")
                                }
                                Text(
                                    text = "$varroaCount",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = if (varroaCount >= 8) StatusAlertRed else if (varroaCount >= 3) StatusWarningYellow else StatusOkGreen
                                )
                                IconButton(onClick = { varroaCount++ }) {
                                    Icon(Icons.Default.AddCircleOutline, contentDescription = "Più")
                                }
                            }
                        }

                        Text(
                            text = if (varroaCount < 3) "🟢 Soglia normale (<3)" else if (varroaCount < 8) "🟡 Da monitorare attentamente (3-8)" else "🔴 Soglia critica (>8 acari) - Necessario trattamento!",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            color = if (varroaCount < 3) StatusOkGreen else if (varroaCount < 8) StatusWarningYellow else StatusAlertRed
                        )
                    }
                }
            }

            // 7. STATO SANITARIO & PATOLOGIE
            item {
                InspectionSectionCard(title = "7. Salute, Malattie e Parassiti") {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        CheckboxRow(label = "Peste (Americana / Europea)", checked = diseaseFoulbrood, onChecked = { diseaseFoulbrood = it }, isCritical = true)
                        CheckboxRow(label = "Covata a Sacco (SBV)", checked = diseaseSacBrood, onChecked = { diseaseSacBrood = it })
                        CheckboxRow(label = "Ali Deformi (DWV)", checked = diseaseDeformedWing, onChecked = { diseaseDeformedWing = it })
                        CheckboxRow(label = "Nosemiasi (Nosema)", checked = diseaseNosema, onChecked = { diseaseNosema = it })
                        CheckboxRow(label = "Tarma della Cera", checked = pestWaxMoth, onChecked = { pestWaxMoth = it })
                        CheckboxRow(label = "Formiche o Vespe / Calabroni", checked = pestAnts || pestWasps, onChecked = { pestAnts = it; pestWasps = it })
                    }
                }
            }

            // 8. SCORTE & SPAZIO
            item {
                InspectionSectionCard(title = "8. Scorte & Spazio Nido") {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Scorte di Miele: $honeyStoresPercent%", style = MaterialTheme.typography.bodyMedium)
                        Slider(
                            value = honeyStoresPercent.toFloat(),
                            onValueChange = { honeyStoresPercent = it.toInt() },
                            valueRange = 0f..100f,
                            steps = 9
                        )

                        Text("Scorte di Polline: $pollenStoresPercent%", style = MaterialTheme.typography.bodyMedium)
                        Slider(
                            value = pollenStoresPercent.toFloat(),
                            onValueChange = { pollenStoresPercent = it.toInt() },
                            valueRange = 0f..100f,
                            steps = 9
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Necessita di nutrizione (candito/sciroppo)?", style = MaterialTheme.typography.bodyMedium)
                            Switch(
                                checked = feedingNeeded,
                                onCheckedChange = { feedingNeeded = it }
                            )
                        }
                    }
                }
            }

            // 9. NOTE & PROSSIMO CONTROLLO (CRUCIALE)
            item {
                InspectionSectionCard(title = "9. Note & Da Controllare la Prossima Volta") {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = nextCheckPlan,
                            onValueChange = { nextCheckPlan = it },
                            label = { Text("Compito per la prossima ispezione (In primo piano)") },
                            placeholder = { Text("es: Verificare cella reale, aggiungere melario") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        )

                        OutlinedTextField(
                            value = notes,
                            onValueChange = { notes = it },
                            label = { Text("Note generali dell'ispezione") },
                            placeholder = { Text("Osservazioni sul comportamento, meteo, melari...") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            minLines = 3
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun InspectionSectionCard(
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, BorderLight, RoundedCornerShape(18.dp)),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceLight)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary,
                fontWeight = FontWeight.Bold
            )
            content()
        }
    }
}

@Composable
private fun CheckboxRow(
    label: String,
    checked: Boolean,
    onChecked: (Boolean) -> Unit,
    isCritical: Boolean = false
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onChecked(!checked) }
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = if (checked && isCritical) StatusAlertRed else TextPrimary,
            fontWeight = if (checked) FontWeight.Bold else FontWeight.Normal
        )
        Checkbox(
            checked = checked,
            onCheckedChange = onChecked,
            colors = CheckboxDefaults.colors(
                checkedColor = if (isCritical) StatusAlertRed else CyberTealPrimary
            )
        )
    }
}
