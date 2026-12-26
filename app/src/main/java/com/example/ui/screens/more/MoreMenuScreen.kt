package com.example.ui.screens.more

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
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*

data class MoreMenuItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val iconBgColor: Color,
    val iconTint: Color
)

@Composable
fun MoreMenuScreen(
    onNavigateTo: (String) -> Unit
) {
    val menuItems = listOf(
        MoreMenuItem(
            id = "REMINDERS",
            title = "Promemoria e Notifiche",
            subtitle = "Ricevi notifiche locali direttamente dall'app per visite e scadenze",
            icon = Icons.Default.NotificationsActive,
            iconBgColor = CyberBlueContainer,
            iconTint = CyberBluePrimary
        ),
        MoreMenuItem(
            id = "CALC_HONEY_JARS",
            title = "Calcolatore Vasi Miele",
            subtitle = "Calcola quanti vasi da 250g, 500g e 1000g ricavi dai tuoi maturatori",
            icon = Icons.Default.Scale,
            iconBgColor = HoneyGoldContainer,
            iconTint = HoneyGoldDark
        ),
        MoreMenuItem(
            id = "CALC_SYRUP",
            title = "Calcolatore Nutrizione e Sciroppi",
            subtitle = "Dosaggi precisi per sciroppo 1:1 estivo, 2:1 autunnale e candito proteico",
            icon = Icons.Default.Science,
            iconBgColor = CyberTealContainer,
            iconTint = CyberTealDark
        ),
        MoreMenuItem(
            id = "CALC_VARROA",
            title = "Calcolatore Varroa e Blocco Covata",
            subtitle = "Simula l'efficacia del blocco covata e stima la dinamica degli acari",
            icon = Icons.Default.Calculate,
            iconBgColor = Color(0xFFFEE2E2),
            iconTint = StatusAlertRed
        ),
        MoreMenuItem(
            id = "CLOUD_BACKUP",
            title = "Backup Cloud Personale",
            subtitle = "Accedi con Google per salvare una copia privata dei tuoi dati",
            icon = Icons.Default.CloudSync,
            iconBgColor = CyberBlueContainer,
            iconTint = CyberBluePrimary
        ),
        MoreMenuItem(
            id = "SPLITS",
            title = "Nuclei, Scissioni e Apidee",
            subtitle = "Gestione formazioni da arnie madri, sciami artificiali e fecondazione",
            icon = Icons.Default.CallSplit,
            iconBgColor = Color(0xFFFEF3C7),
            iconTint = Color(0xFFD97706)
        ),
        MoreMenuItem(
            id = "INVENTORY",
            title = "Inventario e Magazzino",
            subtitle = "Gestione scorte di fogli cerei, melari, telaini, barattoli e candito",
            icon = Icons.Default.Inventory2,
            iconBgColor = HoneyGoldContainer,
            iconTint = HoneyGoldDark
        ),
        MoreMenuItem(
            id = "DIARY",
            title = "Diario dell'Apicoltore",
            subtitle = "Annotazioni libere di campo, osservazioni meteo e memorie stagionali",
            icon = Icons.Default.MenuBook,
            iconBgColor = Color(0xFFE0F2FE),
            iconTint = Color(0xFF0284C7)
        ),
        MoreMenuItem(
            id = "SWARM_TRAPS",
            title = "Arnie Esca e Cattura Sciami",
            subtitle = "Posizionamento trappole e conversione diretta in nuova arnia produttiva",
            icon = Icons.Default.FilterVintage,
            iconBgColor = Color(0xFFDCFCE7),
            iconTint = Color(0xFF16A34A)
        ),
        MoreMenuItem(
            id = "SETTINGS_BACKUP",
            title = "Impostazioni e Backup",
            subtitle = "Esportazione dati in formato JSON, profilo operatore e gestione archivio",
            icon = Icons.Default.Settings,
            iconBgColor = SurfaceVariantLight,
            iconTint = TextPrimary
        )
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundLight)
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 96.dp)
    ) {
        item {
            Column {
                Text(
                    text = "Strumenti e Gestione",
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextPrimary
                )
                Text(
                    text = "Funzionalità avanzate per la conduzione professionale dell'apiario",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted
                )
            }
        }

        items(menuItems) { item ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, BorderLight, RoundedCornerShape(18.dp))
                    .clickable { onNavigateTo(item.id) },
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceLight)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .background(item.iconBgColor, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = item.icon,
                            contentDescription = item.title,
                            tint = item.iconTint,
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = item.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Text(
                            text = item.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMuted,
                            lineHeight = 16.sp
                        )
                    }

                    Icon(
                        imageVector = Icons.Default.ChevronRight,
                        contentDescription = "Apri",
                        tint = TextSecondary
                    )
                }
            }
        }
    }
}
