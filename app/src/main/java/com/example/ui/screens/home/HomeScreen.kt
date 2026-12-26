package com.example.ui.screens.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.entity.ApiaryEntity
import com.example.data.local.entity.HiveEntity
import com.example.data.local.entity.TodoEntity
import com.example.ui.components.HiveRationalBoxIcon
import com.example.ui.components.StatusBadge
import com.example.ui.theme.*

@Composable
fun HomeScreen(
    apiaries: List<ApiaryEntity>,
    hives: List<HiveEntity>,
    todos: List<TodoEntity>,
    isTextEnlarged: Boolean,
    onToggleTextSize: () -> Unit,
    onSelectHive: (Long) -> Unit,
    onSelectApiary: (Long) -> Unit,
    onNewInspection: () -> Unit,
    onNewTreatment: () -> Unit,
    onNewHarvest: () -> Unit,
    onNewSplit: () -> Unit = {},
    onOpenVarroa: () -> Unit = {},
    onOpenDiary: () -> Unit = {},
    onToggleTodo: (TodoEntity) -> Unit,
    onViewAllTodos: () -> Unit,
    onExploreAllHives: () -> Unit = {},
    onOpenDrawer: () -> Unit = {}
) {
    val totalApiaries = apiaries.size
    val totalHives = hives.size
    val okHives = hives.count { it.status == "OK" }
    val warningHives = hives.count { it.status == "WARNING" }
    val alertHives = hives.count { it.status == "ALERT" }

    val urgentTodos = todos.take(3)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFEBF3FC),
                        Color(0xFFF4F8FD),
                        Color(0xFFF9FAFC)
                    )
                )
            )
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 100.dp)
    ) {
        // 1. TOP BRAND HEADER (Honeycomb logo opens Drawer Menu)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Clickable Brand Logo with Hive Icon -> Opens Navigation Drawer
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { onOpenDrawer() }
                            .padding(4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .shadow(8.dp, CircleShape, spotColor = CyberBluePrimary.copy(alpha = 0.35f))
                                .background(
                                    Brush.linearGradient(listOf(CyberBluePrimary, CyberTealPrimary)),
                                    CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.Hive,
                                contentDescription = "Menu Cyber Hive",
                                tint = Color.White,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "Cyber",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = TextPrimary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 20.sp
                                )
                                Text(
                                    text = "Hive",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = HoneyGoldDark,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 20.sp
                                )
                            }
                            Text(
                                text = "APIS FUTURA",
                                style = MaterialTheme.typography.labelSmall,
                                color = CyberTealDark,
                                fontSize = 8.5.sp,
                                letterSpacing = 1.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        // 2. HERO GLASSMORPHISM CARD (Compact, refined layout)
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(6.dp, RoundedCornerShape(20.dp), spotColor = Color(0x220052CC))
                    .border(1.5.dp, Color(0x66FFFFFF), RoundedCornerShape(20.dp)),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = GlassSurface)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.radialGradient(
                                colors = listOf(
                                    Color(0x220066FF),
                                    Color(0x10FBBF24),
                                    Color(0x00FFFFFF)
                                ),
                                center = androidx.compose.ui.geometry.Offset(800f, 200f),
                                radius = 600f
                            )
                        )
                        .padding(14.dp)
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Headline + Hero Image
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(
                                modifier = Modifier.weight(1.3f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = buildAnnotatedString {
                                        append("Il futuro ")
                                        withStyle(
                                             SpanStyle(
                                                 color = CyberBlueVibrant,
                                                 fontStyle = FontStyle.Italic,
                                                 fontFamily = FontFamily.Serif,
                                                 fontWeight = FontWeight.Light
                                             )
                                         ) {
                                             append("dell'apicoltura,")
                                         }
                                        append("\noggi nelle tue mani.")
                                    },
                                    fontSize = 18.sp,
                                    lineHeight = 23.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = TextPrimary
                                )
                            }

                            // Circular Cyber Bee Hero Frame
                            Box(
                                modifier = Modifier
                                    .size(88.dp)
                                    .shadow(6.dp, CircleShape)
                                    .border(2.dp, Brush.sweepGradient(listOf(CyberBlueVibrant, HoneyGold, CyberTealPrimary, CyberBlueVibrant)), CircleShape)
                                    .clip(CircleShape)
                                    .background(Color(0xFF0F172A)),
                                contentAlignment = Alignment.Center
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.img_cyber_bee_hero),
                                    contentDescription = "Cyber Bee in Volo",
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )
                            }
                        }

                        // Action Buttons (Pill shaped)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = onExploreAllHives,
                                shape = RoundedCornerShape(50.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = CyberBluePrimary),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(42.dp)
                            ) {
                                Icon(Icons.Default.Hive, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = "Apiari",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.5.sp,
                                    maxLines = 1,
                                    softWrap = false,
                                    color = Color.White
                                )
                            }

                            OutlinedButton(
                                onClick = onNewInspection,
                                shape = RoundedCornerShape(50.dp),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = CyberBluePrimary),
                                border = androidx.compose.foundation.BorderStroke(1.5.dp, CyberBluePrimary.copy(alpha = 0.5f)),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(42.dp)
                            ) {
                                Icon(Icons.Default.Assignment, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = "Nuova ispezione",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.5.sp,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }

        // 3. STATO GENERALE ALVEARI
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, BorderLight, RoundedCornerShape(20.dp)),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceLight)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.HealthAndSafety, contentDescription = null, tint = CyberBluePrimary)
                        Text(
                            text = "Diagnostica Alveari",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                    }

                    // 3 Health Pillars
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(14.dp),
                            color = StatusOkBg.copy(alpha = 0.7f),
                            border = androidx.compose.foundation.BorderStroke(1.dp, StatusOkGreen.copy(alpha = 0.3f))
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text("🟢", fontSize = 14.sp)
                                Text("$okHives", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = StatusOkGreen)
                                Text("Alveari sani", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = StatusOkGreen)
                            }
                        }

                        Surface(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(14.dp),
                            color = StatusWarningBg.copy(alpha = 0.7f),
                            border = androidx.compose.foundation.BorderStroke(1.dp, StatusWarningYellow.copy(alpha = 0.3f))
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text("🟡", fontSize = 14.sp)
                                Text("$warningHives", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = StatusWarningYellow)
                                Text("Attenzione", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = StatusWarningYellow)
                            }
                        }

                        Surface(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(14.dp),
                            color = StatusAlertBg.copy(alpha = 0.7f),
                            border = androidx.compose.foundation.BorderStroke(1.dp, StatusAlertRed.copy(alpha = 0.3f))
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text("🔴", fontSize = 14.sp)
                                Text("$alertHives", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = StatusAlertRed)
                                Text("Critici", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = StatusAlertRed)
                            }
                        }
                    }
                }
            }
        }

        // 3B. ACCESSO RAPIDO (Funzioni Base)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Accesso Rapido",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    HomeQuickActionCard(
                        icon = Icons.Default.NotificationsActive,
                        title = "Promemoria",
                        subtitle = "Avvisi dall'app",
                        tint = CyberTealDark,
                        bg = CyberTealContainer,
                        onClick = onViewAllTodos,
                        modifier = Modifier.weight(1f)
                    )
                    HomeQuickActionCard(
                        icon = Icons.Default.BugReport,
                        title = "Varroa",
                        subtitle = "Conteggio manuale",
                        tint = StatusAlertRed,
                        bg = StatusAlertBg,
                        onClick = onOpenVarroa,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    HomeQuickActionCard(
                        icon = Icons.Default.Medication,
                        title = "Trattamenti",
                        subtitle = "Registro farmaci",
                        tint = CyberBluePrimary,
                        bg = CyberBlueContainer,
                        onClick = onNewTreatment,
                        modifier = Modifier.weight(1f)
                    )
                    HomeQuickActionCard(
                        icon = Icons.Default.EditNote,
                        title = "Diario & Note",
                        subtitle = "Annota scrivendo",
                        tint = HoneyGoldDark,
                        bg = HoneyGoldContainer,
                        onClick = onOpenDiary,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // 4. PROMEMORIA & NOTIFICHE LOCALI
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(4.dp, RoundedCornerShape(18.dp), spotColor = Color(0x330052CC))
                    .border(1.2.dp, Brush.horizontalGradient(listOf(CyberBluePrimary.copy(alpha = 0.5f), CyberTealPrimary.copy(alpha = 0.3f), HoneyGold.copy(alpha = 0.4f))), RoundedCornerShape(18.dp)),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceLight)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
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
                                    .size(32.dp)
                                    .background(
                                        Brush.linearGradient(listOf(CyberBlueContainer, CyberTealContainer)),
                                        RoundedCornerShape(8.dp)
                                    )
                                    .border(1.dp, CyberBluePrimary.copy(alpha = 0.4f), RoundedCornerShape(8.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.NotificationsActive, contentDescription = null, tint = CyberBluePrimary, modifier = Modifier.size(18.dp))
                            }
                            Column {
                                Text(
                                    text = "Promemoria & Notifiche",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = TextPrimary
                                )
                                Text(
                                    text = "Avvisi diretti dall'app sul telefono",
                                    fontSize = 10.5.sp,
                                    color = CyberTealDark,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }

                        TextButton(
                            onClick = onViewAllTodos,
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text("Apri", color = CyberBluePrimary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }

                    if (urgentTodos.isEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = SurfaceVariantLight,
                            border = androidx.compose.foundation.BorderStroke(1.dp, BorderLight),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = StatusOkGreen, modifier = Modifier.size(18.dp))
                                Text(
                                    text = "Nessun promemoria in sospeso. Agenda allineata.",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontSize = 12.sp,
                                    color = TextSecondary
                                )
                            }
                        }
                    } else {
                        urgentTodos.forEach { todo ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { onToggleTodo(todo) }
                                    .background(SurfaceVariantLight)
                                    .border(1.dp, BorderLight, RoundedCornerShape(10.dp))
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Checkbox(
                                        checked = todo.isCompleted,
                                        onCheckedChange = { onToggleTodo(todo) },
                                        modifier = Modifier.size(28.dp)
                                    )
                                    Column {
                                        Text(
                                            text = todo.title,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 12.5.sp,
                                            color = if (todo.isCompleted) TextMuted else TextPrimary
                                        )
                                        if (!todo.description.isNullOrBlank()) {
                                            Text(
                                                text = todo.description,
                                                fontSize = 10.5.sp,
                                                color = TextSecondary
                                            )
                                        }
                                    }
                                }

                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = CyberBlueContainer,
                                    border = androidx.compose.foundation.BorderStroke(0.8.dp, CyberBluePrimary.copy(alpha = 0.3f))
                                ) {
                                    Text(
                                        if (todo.isCompleted) "Fatto" else "Avviso",
                                        fontSize = 9.5.sp,
                                        color = CyberBluePrimary,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeQuickActionCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    tint: Color,
    bg: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .border(1.dp, BorderLight, RoundedCornerShape(16.dp))
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceLight)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(bg, RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = title, tint = tint, modifier = Modifier.size(22.dp))
            }
            Column {
                Text(
                    text = title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = TextPrimary,
                    maxLines = 1
                )
                Text(
                    text = subtitle,
                    fontSize = 11.sp,
                    color = TextMuted,
                    maxLines = 1
                )
            }
        }
    }
}
