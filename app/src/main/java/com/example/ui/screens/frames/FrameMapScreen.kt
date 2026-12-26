package com.example.ui.screens.frames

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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.entity.FrameMapEntity
import com.example.data.local.entity.HiveEntity
import com.example.ui.theme.*
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FrameMapScreen(
    hive: HiveEntity,
    existingFrames: List<FrameMapEntity>,
    onBack: () -> Unit,
    onAutoSaveFrames: (snapshotDate: Long, frames: List<FrameMapEntity>) -> Unit
) {
    val contentOptions = remember {
        listOf(
            "Miele opercolato" to Color(0xFFF59E0B),
            "Miele aperto" to Color(0xFFFBBF24),
            "Polline" to Color(0xFFF97316),
            "Covata opercolata" to Color(0xFF8B5CF6),
            "Covata aperta / Uova" to Color(0xFFEC4899),
            "Favo vergine / Vuoto" to Color(0xFF94A3B8),
            "Favo da sostituire" to Color(0xFF64748B),
            "Diaframma / Assente" to Color(0xFFCBD5E1)
        )
    }

    fun normalizeContent(value: String): String = when (value) {
        "Covata aperta" -> "Covata aperta / Uova"
        else -> value
    }

    fun colorForContent(value: String): Color {
        val normalized = normalizeContent(value)
        return contentOptions.firstOrNull { it.first == normalized }?.second ?: CyberTealPrimary
    }

    fun defaultFrames(hiveId: Long, date: Long): List<FrameMapEntity> = List(10) { index ->
        val pos = index + 1
        val defaultContent = when (pos) {
            1, 10 -> "Miele opercolato"
            2, 9 -> "Polline"
            8 -> "Covata aperta / Uova"
            else -> "Covata opercolata"
        }
        FrameMapEntity(
            hiveId = hiveId,
            date = date,
            frameNumber = pos,
            leftContent = defaultContent,
            rightContent = defaultContent,
            broodQuality = "Buona",
            queenSeen = (pos == 5),
            notes = ""
        )
    }

    val snapshotDate = remember(hive.id) { System.currentTimeMillis() }
    var initializedFromDb by remember(hive.id) { mutableStateOf(false) }
    var hasUserEdited by remember(hive.id) { mutableStateOf(false) }
    var saveStatusText by remember(hive.id) { mutableStateOf("Salvataggio automatico attivo") }

    var currentFrames by remember(hive.id) {
        mutableStateOf(
            if (existingFrames.size == 10) {
                initializedFromDb = true
                existingFrames.sortedBy { it.frameNumber }.map {
                    it.copy(
                        leftContent = normalizeContent(it.leftContent),
                        rightContent = normalizeContent(it.rightContent)
                    )
                }
            } else {
                defaultFrames(hive.id, snapshotDate)
            }
        )
    }

    // Hydrate once when Room finishes emitting existing saved frames
    LaunchedEffect(hive.id, existingFrames) {
        if (!initializedFromDb && !hasUserEdited && existingFrames.isNotEmpty()) {
            val byNumber = existingFrames.associateBy { it.frameNumber }
            currentFrames = (1..10).map { pos ->
                val saved = byNumber[pos]
                if (saved != null) {
                    saved.copy(
                        leftContent = normalizeContent(saved.leftContent),
                        rightContent = normalizeContent(saved.rightContent)
                    )
                } else {
                    defaultFrames(hive.id, snapshotDate)[pos - 1]
                }
            }
            initializedFromDb = true
        }
    }

    // Auto-save whenever user edits any frame or note
    LaunchedEffect(currentFrames, hasUserEdited) {
        if (hasUserEdited) {
            saveStatusText = "Salvataggio..."
            delay(350)
            onAutoSaveFrames(snapshotDate, currentFrames)
            saveStatusText = "Salvato automaticamente"
        }
    }

    BackHandler {
        if (hasUserEdited) {
            onAutoSaveFrames(snapshotDate, currentFrames)
        }
        onBack()
    }

    var selectedFrameIndex by remember { mutableIntStateOf(0) }
    var selectedFace by remember { mutableIntStateOf(0) } // 0 = Facciata A, 1 = Facciata B
    val selectedFrame = currentFrames[selectedFrameIndex]
    val activeFaceContent = if (selectedFace == 0) selectedFrame.leftContent else selectedFrame.rightContent

    Scaffold(
        containerColor = BackgroundLight,
        topBar = {
            Surface(color = SurfaceLight, shadowElevation = 2.dp) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        IconButton(
                            onClick = {
                                if (hasUserEdited) {
                                    onAutoSaveFrames(snapshotDate, currentFrames)
                                }
                                onBack()
                            },
                            modifier = Modifier.testTag("frame_map_back_button")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Indietro", tint = TextPrimary)
                        }
                        Column {
                            Text(
                                text = "Mappa Nido D.B.",
                                style = MaterialTheme.typography.titleLarge,
                                color = TextPrimary,
                                maxLines = 1
                            )
                            Text(
                                text = "${hive.name} • $saveStatusText",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (saveStatusText == "Salvato automaticamente") StatusOkGreen else CyberTealDark,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Surface(
                        color = if (saveStatusText == "Salvato automaticamente") StatusOkBg else CyberTealContainer,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(
                            1.dp,
                            if (saveStatusText == "Salvato automaticamente") StatusOkGreen.copy(alpha = 0.5f) else CyberTealPrimary.copy(alpha = 0.4f)
                        ),
                        modifier = Modifier.testTag("frame_map_autosave_badge")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = if (saveStatusText == "Salvato automaticamente") Icons.Default.CheckCircle else Icons.Default.Sync,
                                contentDescription = saveStatusText,
                                tint = if (saveStatusText == "Salvato automaticamente") StatusOkGreen else CyberTealDark,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = when (saveStatusText) {
                                    "Salvataggio..." -> "Salvataggio"
                                    "Salvato automaticamente" -> "Salvato"
                                    else -> "Auto"
                                },
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (saveStatusText == "Salvato automaticamente") StatusOkGreen else CyberTealDark
                            )
                        }
                    }
                }
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Hive Top-Down Nest Visualization (10 Frames showing BOTH Facciata A & Facciata B)
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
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
                            Text(
                                text = "Vista Alto Nido (Favi 1-10)",
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "A | B per favo",
                                style = MaterialTheme.typography.bodySmall,
                                color = CyberTealDark,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        // The 10 Nest Frames Rack with split Face A (left) / Face B (right) bars
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(142.dp)
                                .background(Color(0xFFE2E8F0), RoundedCornerShape(12.dp))
                                .border(2.dp, BorderLight, RoundedCornerShape(12.dp))
                                .padding(6.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            currentFrames.forEachIndexed { index, frame ->
                                val isSelected = index == selectedFrameIndex
                                val faceAColor = colorForContent(frame.leftContent)
                                val faceBColor = colorForContent(frame.rightContent)

                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (isSelected) CyberTealContainer else Color.White)
                                        .border(
                                            width = if (isSelected) 2.5.dp else 1.dp,
                                            color = if (isSelected) CyberTealPrimary else BorderLight,
                                            shape = RoundedCornerShape(8.dp)
                                        )
                                        .clickable { selectedFrameIndex = index },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(
                                        modifier = Modifier.fillMaxSize().padding(vertical = 4.dp, horizontal = 2.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = "${frame.frameNumber}",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.sp,
                                            color = if (isSelected) CyberTealDark else TextSecondary
                                        )

                                        // Dual vertical color bar: Left = Facciata A, Right = Facciata B
                                        Row(
                                            modifier = Modifier
                                                .width(18.dp)
                                                .height(64.dp)
                                                .clip(RoundedCornerShape(4.dp))
                                                .border(0.5.dp, Color.Black.copy(alpha = 0.15f), RoundedCornerShape(4.dp))
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .fillMaxHeight()
                                                    .background(faceAColor)
                                            )
                                            Box(
                                                modifier = Modifier
                                                    .width(1.dp)
                                                    .fillMaxHeight()
                                                    .background(Color.White.copy(alpha = 0.85f))
                                            )
                                            Box(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .fillMaxHeight()
                                                    .background(faceBColor)
                                            )
                                        }

                                        if (frame.queenSeen) {
                                            Icon(
                                                Icons.Default.Star,
                                                contentDescription = "Regina vista",
                                                tint = HoneyGoldDark,
                                                modifier = Modifier.size(13.dp)
                                            )
                                        } else {
                                            Text(
                                                text = "A B",
                                                fontSize = 7.sp,
                                                color = TextMuted,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Text(
                            text = "Ogni telaino mostra la Facciata A a sinistra e la Facciata B a destra.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMuted
                        )
                    }
                }
            }

            // Frame Editor Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceLight)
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
                            Text(
                                text = "Telaino N° ${selectedFrame.frameNumber}",
                                style = MaterialTheme.typography.titleLarge,
                                color = CyberTealDark,
                                fontWeight = FontWeight.Bold
                            )

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = if (selectedFrame.queenSeen) "Regina QUI" else "Regina",
                                    fontWeight = FontWeight.Bold,
                                    color = if (selectedFrame.queenSeen) HoneyGoldDark else TextSecondary
                                )
                                Switch(
                                    checked = selectedFrame.queenSeen,
                                    onCheckedChange = { checked ->
                                        hasUserEdited = true
                                        currentFrames = currentFrames.mapIndexed { idx, f ->
                                            if (idx == selectedFrameIndex) f.copy(queenSeen = checked)
                                            else if (checked) f.copy(queenSeen = false)
                                            else f
                                        }
                                    },
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = HoneyGoldDark,
                                        checkedTrackColor = HoneyGoldContainer
                                    )
                                )
                            }
                        }

                        HorizontalDivider(color = BorderLight)

                        // FACCIATA A / FACCIATA B SELECTOR
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            FaceSelectorCard(
                                label = "Facciata A",
                                content = selectedFrame.leftContent,
                                color = colorForContent(selectedFrame.leftContent),
                                isSelected = selectedFace == 0,
                                onClick = { selectedFace = 0 },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("select_face_a_button")
                            )
                            FaceSelectorCard(
                                label = "Facciata B",
                                content = selectedFrame.rightContent,
                                color = colorForContent(selectedFrame.rightContent),
                                isSelected = selectedFace == 1,
                                onClick = { selectedFace = 1 },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("select_face_b_button")
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (selectedFace == 0) "Contenuto Facciata A" else "Contenuto Facciata B",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )

                            TextButton(
                                onClick = {
                                    hasUserEdited = true
                                    currentFrames = currentFrames.mapIndexed { idx, f ->
                                        if (idx == selectedFrameIndex) {
                                            if (selectedFace == 0) f.copy(rightContent = f.leftContent)
                                            else f.copy(leftContent = f.rightContent)
                                        } else f
                                    }
                                },
                                modifier = Modifier.testTag("copy_face_button")
                            ) {
                                Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = if (selectedFace == 0) "Copia su B" else "Copia su A",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            contentOptions.forEach { (optionName, optionColor) ->
                                val isChosen = normalizeContent(activeFaceContent) == optionName
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .clickable {
                                            hasUserEdited = true
                                            currentFrames = currentFrames.mapIndexed { idx, f ->
                                                if (idx == selectedFrameIndex) {
                                                    if (selectedFace == 0) f.copy(leftContent = optionName)
                                                    else f.copy(rightContent = optionName)
                                                } else f
                                            }
                                        },
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (isChosen) optionColor.copy(alpha = 0.15f) else SurfaceVariantLight,
                                    border = BorderStroke(
                                        width = if (isChosen) 2.dp else 1.dp,
                                        color = if (isChosen) optionColor else BorderLight
                                    )
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(16.dp)
                                                .background(optionColor, CircleShape)
                                        )
                                        Text(
                                            text = optionName,
                                            fontWeight = if (isChosen) FontWeight.Bold else FontWeight.Normal,
                                            color = TextPrimary,
                                            modifier = Modifier.weight(1f)
                                        )
                                        if (isChosen) {
                                            Icon(Icons.Default.Check, contentDescription = null, tint = optionColor)
                                        }
                                    }
                                }
                            }
                        }

                        OutlinedTextField(
                            value = selectedFrame.notes ?: "",
                            onValueChange = { newNote ->
                                hasUserEdited = true
                                currentFrames = currentFrames.mapIndexed { idx, f ->
                                    if (idx == selectedFrameIndex) f.copy(notes = newNote) else f
                                }
                            },
                            label = { Text("Note particolari telaino...") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FaceSelectorCard(
    label: String,
    content: String,
    color: Color,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = if (isSelected) CyberTealContainer else SurfaceVariantLight,
        border = BorderStroke(
            width = if (isSelected) 2.dp else 1.dp,
            color = if (isSelected) CyberTealPrimary else BorderLight
        ),
        modifier = modifier.heightIn(min = 56.dp)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .background(color, CircleShape)
                )
                Text(
                    text = label,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = if (isSelected) CyberTealDark else TextPrimary
                )
            }
            Text(
                text = content,
                fontSize = 11.sp,
                color = TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
