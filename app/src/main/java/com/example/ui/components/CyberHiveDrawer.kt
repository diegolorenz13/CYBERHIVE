package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*

@Composable
fun CyberHiveDrawerContent(
    currentScreen: String,
    isTextEnlarged: Boolean,
    onNavigate: (String) -> Unit,
    onOpenCloudBackup: () -> Unit,
    onToggleTextSize: () -> Unit,
    onReloadDemoData: () -> Unit,
    onCloseDrawer: () -> Unit
) {
    ModalDrawerSheet(
        drawerContainerColor = Color(0xFFF8FAFC),
        drawerContentColor = TextPrimary,
        modifier = Modifier
            .width(320.dp)
            .fillMaxHeight()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            // DRAWER HEADER
            Surface(
                color = GlassSurface,
                border = androidx.compose.foundation.BorderStroke(1.dp, BorderLight),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .shadow(6.dp, CircleShape, spotColor = CyberBluePrimary.copy(alpha = 0.3f))
                                .background(
                                    Brush.linearGradient(listOf(CyberBluePrimary, CyberTealPrimary)),
                                    CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.Hive,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "Cyber",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp,
                                    color = TextPrimary
                                )
                                Text(
                                    text = "Hive",
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 18.sp,
                                    color = HoneyGoldDark
                                )
                            }
                            Text(
                                text = "MENU & STRUMENTI APICOLTURA",
                                fontSize = 8.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = CyberTealDark,
                                letterSpacing = 0.8.sp
                            )
                        }
                    }

                    IconButton(
                        onClick = onCloseDrawer,
                        modifier = Modifier
                            .size(36.dp)
                            .background(SurfaceLight, CircleShape)
                            .border(1.dp, BorderLight, CircleShape)
                    ) {
                        Icon(
                            Icons.Default.Close,
                            contentDescription = "Chiudi menu",
                            tint = TextSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            // SCROLLABLE DRAWER ITEMS
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // SEZIONE 1: CAMPO & GESTIONE
                DrawerSectionHeader(title = "CAMPO & GESTIONE")

                DrawerMenuItem(
                    icon = Icons.Default.Hive,
                    iconTint = CyberBluePrimary,
                    iconBg = CyberBlueContainer,
                    title = "Apiari & Arnie",
                    subtitle = "Gestione postazioni e famiglie",
                    isSelected = currentScreen == "APIARIES",
                    onClick = { onNavigate("APIARIES") }
                )

                DrawerMenuItem(
                    icon = Icons.Default.NotificationsActive,
                    iconTint = CyberBluePrimary,
                    iconBg = CyberBlueContainer,
                    title = "Promemoria & Notifiche",
                    subtitle = "Avvisi locali dall'app per visite e scadenze",
                    isSelected = currentScreen in listOf("REMINDERS", "HOME_TODOS"),
                    onClick = { onNavigate("REMINDERS") }
                )

                DrawerMenuItem(
                    icon = Icons.Default.PestControl,
                    iconTint = HoneyGoldDark,
                    iconBg = HoneyGoldContainer,
                    title = "Cattura Sciami & Trappole",
                    subtitle = "Mappatura arnie esca e recupero colonie",
                    isSelected = currentScreen == "SWARM_TRAPS",
                    onClick = { onNavigate("SWARM_TRAPS") }
                )

                DrawerMenuItem(
                    icon = Icons.Default.CallSplit,
                    iconTint = CyberTealDark,
                    iconBg = CyberTealContainer,
                    title = "Sciami & Nuclei (Splits)",
                    subtitle = "Divisione famiglie e assegnazione regine",
                    isSelected = currentScreen == "SPLITS",
                    onClick = { onNavigate("SPLITS") }
                )

                DrawerMenuItem(
                    icon = Icons.Default.Book,
                    iconTint = CyberBluePrimary,
                    iconBg = CyberBlueContainer,
                    title = "Diario Apistico",
                    subtitle = "Annotazioni climatiche e osservazioni",
                    isSelected = currentScreen == "DIARY",
                    onClick = { onNavigate("DIARY") }
                )

                // SEZIONE 2: CALCOLATORI & LABORATORIO
                DrawerSectionHeader(title = "CALCOLATORI & LABORATORIO")

                DrawerMenuItem(
                    icon = Icons.Default.WaterDrop,
                    iconTint = HoneyGoldDark,
                    iconBg = HoneyGoldContainer,
                    title = "Calcolatore Vasi Miele",
                    subtitle = "Resa vasetti da 250g, 500g, 1kg e lotti",
                    isSelected = currentScreen == "CALC_HONEY_JARS",
                    onClick = { onNavigate("CALC_HONEY_JARS") }
                )

                DrawerMenuItem(
                    icon = Icons.Default.Science,
                    iconTint = CyberTealDark,
                    iconBg = CyberTealContainer,
                    title = "Calcolatore Sciroppi",
                    subtitle = "Sciroppo 1:1, 2:1, candito e zuccheri",
                    isSelected = currentScreen == "CALC_SYRUP",
                    onClick = { onNavigate("CALC_SYRUP") }
                )

                DrawerMenuItem(
                    icon = Icons.Default.Calculate,
                    iconTint = CyberBluePrimary,
                    iconBg = CyberBlueContainer,
                    title = "Calcolatore Varroa & Blocco",
                    subtitle = "Dinamica acari e gabbia regina",
                    isSelected = currentScreen == "CALC_VARROA",
                    onClick = { onNavigate("CALC_VARROA") }
                )

                DrawerMenuItem(
                    icon = Icons.Default.Inventory2,
                    iconTint = HoneyGoldDark,
                    iconBg = HoneyGoldContainer,
                    title = "Magazzino & Inventario",
                    subtitle = "Fogli cerei, melari, telaini e attrezzatura",
                    isSelected = currentScreen == "INVENTORY",
                    onClick = { onNavigate("INVENTORY") }
                )

                // SEZIONE 3: CONDIVISIONE & SISTEMA
                DrawerSectionHeader(title = "SISTEMA & PREFERENZE")

                DrawerMenuItem(
                    icon = Icons.Default.CloudSync,
                    iconTint = CyberBluePrimary,
                    iconBg = CyberBlueContainer,
                    title = "Backup Cloud Personale",
                    subtitle = "Salva i tuoi dati sul tuo account Google",
                    badge = "Cloud",
                    badgeColor = CyberBluePrimary,
                    badgeBg = CyberBlueContainer,
                    isSelected = false,
                    onClick = onOpenCloudBackup
                )

                DrawerMenuItem(
                    icon = Icons.Default.TextFields,
                    iconTint = TextPrimary,
                    iconBg = SurfaceLight,
                    title = "Dimensione Caratteri",
                    subtitle = if (isTextEnlarged) "Modalità attuale: A++ (Ingrandito per guanti)" else "Modalità attuale: Standard A+",
                    badge = if (isTextEnlarged) "A++" else "A+",
                    badgeColor = if (isTextEnlarged) OnHoneyGoldContainer else TextPrimary,
                    badgeBg = if (isTextEnlarged) HoneyGoldContainer else SurfaceLight,
                    isSelected = false,
                    onClick = onToggleTextSize
                )

                DrawerMenuItem(
                    icon = Icons.Default.Settings,
                    iconTint = TextPrimary,
                    iconBg = SurfaceLight,
                    title = "Impostazioni & Backup Dati",
                    subtitle = "Esportazione JSON e sicurezza archivio",
                    isSelected = currentScreen == "SETTINGS_BACKUP",
                    onClick = { onNavigate("SETTINGS_BACKUP") }
                )

                Spacer(Modifier.height(8.dp))

                // DEMO DATA BUTTON
                OutlinedButton(
                    onClick = onReloadDemoData,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = HoneyGoldDark),
                    border = androidx.compose.foundation.BorderStroke(1.dp, HoneyGold.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Ricarica Dati Demo Campagna", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }

                Spacer(Modifier.height(12.dp))
            }
        }
    }
}

@Composable
private fun DrawerSectionHeader(title: String) {
    Text(
        text = title,
        fontSize = 10.5.sp,
        fontWeight = FontWeight.ExtraBold,
        color = TextMuted,
        letterSpacing = 1.sp,
        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
    )
}

@Composable
private fun DrawerMenuItem(
    icon: ImageVector,
    iconTint: Color,
    iconBg: Color,
    title: String,
    subtitle: String,
    badge: String? = null,
    badgeColor: Color = Color.Unspecified,
    badgeBg: Color = Color.Unspecified,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = if (isSelected) CyberBlueContainer.copy(alpha = 0.6f) else Color.Transparent,
        border = if (isSelected) androidx.compose.foundation.BorderStroke(1.dp, CyberBluePrimary.copy(alpha = 0.4f)) else null,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .background(iconBg, RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(20.dp)
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                        color = if (isSelected) CyberBluePrimary else TextPrimary,
                        fontSize = 13.5.sp
                    )

                    if (badge != null) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = badgeBg,
                            modifier = Modifier.padding(start = 2.dp)
                        ) {
                            Text(
                                text = badge,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = badgeColor,
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                            )
                        }
                    }
                }

                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    fontSize = 11.sp,
                    color = TextSecondary,
                    maxLines = 1
                )
            }
        }
    }
}
