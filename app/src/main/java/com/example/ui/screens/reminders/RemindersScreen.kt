package com.example.ui.screens.reminders

import android.Manifest
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.entity.ApiaryEntity
import com.example.data.local.entity.HiveEntity
import com.example.data.local.entity.TodoEntity
import com.example.ui.theme.*
import com.example.util.ReminderNotificationHelper
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun RemindersScreen(
    todos: List<TodoEntity>,
    apiaries: List<ApiaryEntity> = emptyList(),
    hives: List<HiveEntity> = emptyList(),
    onBack: () -> Unit,
    onToggleTodo: (TodoEntity) -> Unit,
    onSaveTodo: (
        title: String,
        description: String?,
        isAtHome: Boolean,
        priority: String,
        dueDate: Long?,
        apiaryId: Long?,
        hiveId: Long?,
        enableNotification: Boolean
    ) -> Unit,
    onDeleteTodo: (TodoEntity) -> Unit
) {
    val context = LocalContext.current
    var showAddDialog by remember { mutableStateOf(false) }
    var selectedCategoryFilter by remember { mutableStateOf("TUTTI") }
    var itemToDelete by remember { mutableStateOf<TodoEntity?>(null) }
    var hasNotifPermission by remember {
        mutableStateOf(ReminderNotificationHelper.hasNotificationPermission(context))
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasNotifPermission = granted || ReminderNotificationHelper.hasNotificationPermission(context)
        if (hasNotifPermission) {
            Toast.makeText(context, "Notifiche dell'app attivate", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(context, "Permesso notifiche negato: attivalo nelle impostazioni del telefono", Toast.LENGTH_LONG).show()
        }
    }

    val sdf = remember { SimpleDateFormat("EEE dd MMM yyyy, HH:mm", Locale.ITALIAN) }

    val filteredTodos = todos.filter { todo ->
        when (selectedCategoryFilter) {
            "CAMPO" -> !todo.isAtHomeTask
            "CASA" -> todo.isAtHomeTask
            "TRATTAMENTI" -> todo.title.contains("trattamento", ignoreCase = true) ||
                todo.title.contains("varroa", ignoreCase = true) ||
                todo.title.contains("ossalico", ignoreCase = true) ||
                todo.title.contains("blocco", ignoreCase = true)
            else -> true
        }
    }

    Scaffold(
        containerColor = BackgroundLight,
        topBar = {
            Surface(color = SurfaceLight, shadowElevation = 2.dp) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("reminders_back_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Indietro")
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Promemoria & Notifiche",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Text(
                            text = "Avvisi locali inviati direttamente dall'app",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMuted
                        )
                    }
                }
            }
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = CyberBluePrimary,
                contentColor = Color.White,
                shape = RoundedCornerShape(16.dp),
                icon = { Icon(Icons.Default.AddAlert, contentDescription = null) },
                text = { Text("Nuovo Promemoria", fontWeight = FontWeight.Bold) },
                modifier = Modifier.testTag("add_reminder_fab")
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            contentPadding = PaddingValues(top = 16.dp, bottom = 96.dp)
        ) {
            // NOTIFICATION STATUS BANNER
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (hasNotifPermission) {
                            StatusOkBg.copy(alpha = 0.65f)
                        } else {
                            StatusWarningBg.copy(alpha = 0.75f)
                        }
                    ),
                    border = BorderStroke(
                        1.dp,
                        if (hasNotifPermission) StatusOkGreen.copy(alpha = 0.4f) else StatusWarningYellow.copy(alpha = 0.5f)
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .background(Color.White, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (hasNotifPermission) Icons.Default.NotificationsActive else Icons.Default.NotificationsOff,
                                    contentDescription = null,
                                    tint = if (hasNotifPermission) StatusOkGreen else StatusWarningYellow,
                                    modifier = Modifier.size(22.dp)
                                )
                            }

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (hasNotifPermission) "Notifiche dell'app attive" else "Attiva le notifiche sul telefono",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = TextPrimary
                                )
                                Text(
                                    text = if (hasNotifPermission) {
                                        "Riceverai una notifica direttamente da Cyber Hive all'orario impostato per ogni promemoria."
                                    } else {
                                        "Concedi il permesso per ricevere avvisi e notifiche dei tuoi impegni in apiario."
                                    },
                                    fontSize = 12.sp,
                                    color = TextSecondary,
                                    lineHeight = 16.sp
                                )
                            }
                        }

                        if (!hasNotifPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            Button(
                                onClick = {
                                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = CyberBluePrimary),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("enable_notifications_button")
                            ) {
                                Icon(Icons.Default.Notifications, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text("Consenti Notifiche", fontWeight = FontWeight.Bold)
                            }
                        } else if (hasNotifPermission) {
                            OutlinedButton(
                                onClick = {
                                    ReminderNotificationHelper.showNotification(
                                        context = context,
                                        notificationId = 9001,
                                        title = "Promemoria Cyber Hive",
                                        body = "Perfetto! Le notifiche dell'app funzionano correttamente."
                                    )
                                    Toast.makeText(context, "Notifica di prova inviata", Toast.LENGTH_SHORT).show()
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("test_notification_button")
                            ) {
                                Icon(Icons.Default.NotificationsActive, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text("Invia notifica di prova", fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }

            // QUICK TEMPLATES
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Modelli Rapidi con Notifica",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = TextPrimary
                    )

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            QuickReminderChip(
                                title = "Nutrizione Sciroppo",
                                subtitle = "Domani ore 18:00",
                                color = HoneyGoldDark,
                                onClick = {
                                    val cal = Calendar.getInstance().apply {
                                        add(Calendar.DAY_OF_YEAR, 1)
                                        set(Calendar.HOUR_OF_DAY, 18)
                                        set(Calendar.MINUTE, 0)
                                        set(Calendar.SECOND, 0)
                                    }
                                    onSaveTodo(
                                        "Nutrizione Sciroppo Alveari",
                                        "Somministrare sciroppo stimolante 1:1 o scorte autunnali 2:1.",
                                        false,
                                        "HIGH",
                                        cal.timeInMillis,
                                        null,
                                        null,
                                        true
                                    )
                                    Toast.makeText(context, "Promemoria e notifica salvati", Toast.LENGTH_SHORT).show()
                                }
                            )
                        }
                        item {
                            QuickReminderChip(
                                title = "Trattamento Varroa",
                                subtitle = "Tra 3 giorni ore 09:00",
                                color = StatusAlertRed,
                                onClick = {
                                    val cal = Calendar.getInstance().apply {
                                        add(Calendar.DAY_OF_YEAR, 3)
                                        set(Calendar.HOUR_OF_DAY, 9)
                                        set(Calendar.MINUTE, 0)
                                        set(Calendar.SECOND, 0)
                                    }
                                    onSaveTodo(
                                        "Controllo & Trattamento Varroa",
                                        "Verifica caduta fondo antivarroa e somministrazione trattamento.",
                                        false,
                                        "HIGH",
                                        cal.timeInMillis,
                                        null,
                                        null,
                                        true
                                    )
                                    Toast.makeText(context, "Promemoria e notifica salvati", Toast.LENGTH_SHORT).show()
                                }
                            )
                        }
                        item {
                            QuickReminderChip(
                                title = "Controllo Regina",
                                subtitle = "Tra 14 giorni ore 10:30",
                                color = CyberBluePrimary,
                                onClick = {
                                    val cal = Calendar.getInstance().apply {
                                        add(Calendar.DAY_OF_YEAR, 14)
                                        set(Calendar.HOUR_OF_DAY, 10)
                                        set(Calendar.MINUTE, 30)
                                        set(Calendar.SECOND, 0)
                                    }
                                    onSaveTodo(
                                        "Controllo Nuova Regina",
                                        "Verifica deposizione e presenza di covata fresca nel nido.",
                                        false,
                                        "MEDIUM",
                                        cal.timeInMillis,
                                        null,
                                        null,
                                        true
                                    )
                                    Toast.makeText(context, "Promemoria e notifica salvati", Toast.LENGTH_SHORT).show()
                                }
                            )
                        }
                        item {
                            QuickReminderChip(
                                title = "Controllo Melari",
                                subtitle = "Tra 4 giorni ore 10:00",
                                color = StatusOkGreen,
                                onClick = {
                                    val cal = Calendar.getInstance().apply {
                                        add(Calendar.DAY_OF_YEAR, 4)
                                        set(Calendar.HOUR_OF_DAY, 10)
                                        set(Calendar.MINUTE, 0)
                                        set(Calendar.SECOND, 0)
                                    }
                                    onSaveTodo(
                                        "Posa / Controllo Melari",
                                        "Verifica riempimento melari e opercolatura del miele.",
                                        false,
                                        "MEDIUM",
                                        cal.timeInMillis,
                                        null,
                                        null,
                                        true
                                    )
                                    Toast.makeText(context, "Promemoria e notifica salvati", Toast.LENGTH_SHORT).show()
                                }
                            )
                        }
                        item {
                            QuickReminderChip(
                                title = "Prep. Telaini",
                                subtitle = "Tra 2 giorni ore 20:00",
                                color = CyberTealDark,
                                onClick = {
                                    val cal = Calendar.getInstance().apply {
                                        add(Calendar.DAY_OF_YEAR, 2)
                                        set(Calendar.HOUR_OF_DAY, 20)
                                        set(Calendar.MINUTE, 0)
                                        set(Calendar.SECOND, 0)
                                    }
                                    onSaveTodo(
                                        "Preparazione Telaini e Cera",
                                        "Armatura e inserimento fogli cerei in laboratorio.",
                                        true,
                                        "LOW",
                                        cal.timeInMillis,
                                        null,
                                        null,
                                        true
                                    )
                                    Toast.makeText(context, "Promemoria e notifica salvati", Toast.LENGTH_SHORT).show()
                                }
                            )
                        }
                    }
                }
            }

            // FILTER CHIPS
            item {
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(
                        listOf(
                            "TUTTI" to "Tutti (${todos.size})",
                            "CAMPO" to "In Campo",
                            "CASA" to "Casa & Lab",
                            "TRATTAMENTI" to "Sanitari"
                        )
                    ) { (id, label) ->
                        FilterChip(
                            selected = selectedCategoryFilter == id,
                            onClick = { selectedCategoryFilter = id },
                            label = { Text(label, fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = CyberBlueContainer,
                                selectedLabelColor = CyberBluePrimary
                            )
                        )
                    }
                }
            }

            // LIST
            if (filteredTodos.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 20.dp),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = SurfaceLight),
                        border = BorderStroke(1.dp, BorderLight)
                    ) {
                        Column(
                            modifier = Modifier.padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Default.NotificationsNone, contentDescription = null, tint = StatusOkGreen, modifier = Modifier.size(48.dp))
                            Text(
                                "Nessun promemoria in programma",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                            Text(
                                "Aggiungi un promemoria con il pulsante in basso o con un modello rapido: l'app ti invierà una notifica all'orario scelto.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            } else {
                items(filteredTodos, key = { it.id }) { todo ->
                    val dueDateFormatted = todo.dueDate?.let { sdf.format(Date(it)) } ?: "Senza data prefissata"
                    val linkedApiary = apiaries.firstOrNull { it.id == todo.apiaryId }
                    val linkedHive = hives.firstOrNull { it.id == todo.hiveId }
                    val isOverdue = todo.dueDate != null && todo.dueDate < System.currentTimeMillis() && !todo.isCompleted

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, BorderLight, RoundedCornerShape(18.dp)),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (todo.isCompleted) SurfaceVariantLight else SurfaceLight
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Checkbox(
                                        checked = todo.isCompleted,
                                        onCheckedChange = { onToggleTodo(todo) }
                                    )

                                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(
                                            text = todo.title,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = if (todo.isCompleted) TextMuted else TextPrimary
                                        )

                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Icon(Icons.Default.AccessTime, contentDescription = null, tint = if (isOverdue) StatusAlertRed else TextMuted, modifier = Modifier.size(14.dp))
                                            Text(
                                                text = dueDateFormatted,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = if (isOverdue) StatusAlertRed else TextSecondary
                                            )
                                        }
                                    }
                                }

                                IconButton(onClick = { itemToDelete = todo }) {
                                    Icon(Icons.Default.DeleteOutline, contentDescription = "Elimina", tint = TextMuted)
                                }
                            }

                            if (!todo.description.isNullOrBlank()) {
                                Text(
                                    text = todo.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary,
                                    lineHeight = 16.sp
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (todo.isAtHomeTask) {
                                    Surface(shape = RoundedCornerShape(6.dp), color = SurfaceVariantLight) {
                                        Text("Casa / Lab", fontSize = 11.sp, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp), color = TextSecondary)
                                    }
                                } else {
                                    Surface(shape = RoundedCornerShape(6.dp), color = HoneyGoldContainer) {
                                        Text("In Campo", fontSize = 11.sp, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp), color = HoneyGoldDark, fontWeight = FontWeight.Bold)
                                    }
                                }

                                if (linkedApiary != null) {
                                    Surface(shape = RoundedCornerShape(6.dp), color = CyberBlueContainer) {
                                        Text(linkedApiary.name, fontSize = 11.sp, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp), color = CyberBluePrimary)
                                    }
                                }

                                if (linkedHive != null) {
                                    Surface(shape = RoundedCornerShape(6.dp), color = SurfaceVariantLight) {
                                        Text(linkedHive.name, fontSize = 11.sp, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp), color = TextPrimary)
                                    }
                                }
                            }

                            HorizontalDivider(color = BorderLight)

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = if (todo.isCompleted) Icons.Default.NotificationsOff else Icons.Default.NotificationsActive,
                                        contentDescription = null,
                                        tint = if (todo.isCompleted) TextMuted else StatusOkGreen,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = if (todo.isCompleted) "Completato (notifica disattivata)" else "Notifica locale programmata",
                                        fontSize = 11.5.sp,
                                        color = if (todo.isCompleted) TextMuted else StatusOkGreen,
                                        fontWeight = FontWeight.Medium
                                    )
                                }

                                if (!todo.isCompleted) {
                                    TextButton(
                                        onClick = {
                                            if (!hasNotifPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                            } else {
                                                val targetTime = todo.dueDate ?: (System.currentTimeMillis() + 60_000L)
                                                ReminderNotificationHelper.scheduleReminder(
                                                    context = context,
                                                    todoId = todo.id,
                                                    title = todo.title,
                                                    body = todo.description,
                                                    triggerAtMillis = targetTime
                                                )
                                                Toast.makeText(context, "Notifica aggiornata", Toast.LENGTH_SHORT).show()
                                            }
                                        },
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Text("Ripianifica", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = CyberBluePrimary)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // ADD REMINDER DIALOG
    if (showAddDialog) {
        var title by remember { mutableStateOf("") }
        var description by remember { mutableStateOf("") }
        var isAtHome by remember { mutableStateOf(false) }
        var daysOffset by remember { mutableIntStateOf(1) }
        var timeSlot by remember { mutableIntStateOf(0) } // 0 = 09:00, 1 = 15:30, 2 = 18:30
        var selectedApiaryId by remember { mutableStateOf<Long?>(apiaries.firstOrNull()?.id) }
        var enableNotification by remember { mutableStateOf(true) }

        val calculatedDate = remember(daysOffset, timeSlot) {
            Calendar.getInstance().apply {
                add(Calendar.DAY_OF_YEAR, daysOffset)
                when (timeSlot) {
                    0 -> {
                        set(Calendar.HOUR_OF_DAY, 9)
                        set(Calendar.MINUTE, 0)
                    }
                    1 -> {
                        set(Calendar.HOUR_OF_DAY, 15)
                        set(Calendar.MINUTE, 30)
                    }
                    else -> {
                        set(Calendar.HOUR_OF_DAY, 18)
                        set(Calendar.MINUTE, 30)
                    }
                }
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
        }

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.AddAlert, contentDescription = null, tint = CyberBluePrimary)
                    Text("Nuovo Promemoria", fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Titolo *") },
                        placeholder = { Text("es. Controllo arnie o nutrizione") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("reminder_title_input"),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text("Note") },
                        placeholder = { Text("es. Portare sciroppo o melari") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("reminder_notes_input"),
                        shape = RoundedCornerShape(12.dp),
                        maxLines = 2
                    )

                    // Day stepper
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Quando:", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = TextPrimary)
                            Text(
                                text = sdf.format(calculatedDate.time),
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.5.sp,
                                color = CyberBluePrimary
                            )
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(SurfaceLight, RoundedCornerShape(10.dp))
                                .border(1.dp, BorderLight, RoundedCornerShape(10.dp))
                                .padding(horizontal = 8.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = when (daysOffset) {
                                    0 -> "Oggi"
                                    1 -> "Domani"
                                    else -> "Tra $daysOffset giorni"
                                },
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = TextPrimary
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = { if (daysOffset > 0) daysOffset-- }
                                ) {
                                    Icon(Icons.Default.Remove, contentDescription = "Meno giorni", tint = CyberBluePrimary)
                                }
                                Text(
                                    text = "+$daysOffset g",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = CyberBluePrimary
                                )
                                IconButton(
                                    onClick = { daysOffset++ }
                                ) {
                                    Icon(Icons.Default.Add, contentDescription = "Più giorni", tint = CyberBluePrimary)
                                }
                            }
                        }
                    }

                    // Time slot
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        listOf(0 to "09:00", 1 to "15:30", 2 to "18:30").forEach { (slot, label) ->
                            FilterChip(
                                selected = timeSlot == slot,
                                onClick = { timeSlot = slot },
                                label = { Text(label, fontSize = 12.sp, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth()) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    // Place
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = !isAtHome,
                            onClick = { isAtHome = false },
                            label = { Text("Apiario", fontSize = 12.sp) },
                            modifier = Modifier.weight(1f)
                        )
                        FilterChip(
                            selected = isAtHome,
                            onClick = { isAtHome = true },
                            label = { Text("Casa / Lab", fontSize = 12.sp) },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    // Notification toggle
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(CyberBlueContainer.copy(alpha = 0.35f))
                            .clickable { enableNotification = !enableNotification }
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.NotificationsActive, contentDescription = null, tint = CyberBluePrimary, modifier = Modifier.size(18.dp))
                            Text(
                                "Invia notifica dall'app",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = CyberBluePrimary
                            )
                        }
                        Switch(
                            checked = enableNotification,
                            onCheckedChange = { enableNotification = it }
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (title.isNotBlank()) {
                            if (enableNotification && !hasNotifPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            }
                            onSaveTodo(
                                title.trim(),
                                description.trim().ifEmpty { null },
                                isAtHome,
                                "MEDIUM",
                                calculatedDate.timeInMillis,
                                if (!isAtHome) selectedApiaryId else null,
                                null,
                                enableNotification
                            )
                            Toast.makeText(
                                context,
                                if (enableNotification) "Promemoria salvato con notifica" else "Promemoria salvato",
                                Toast.LENGTH_SHORT
                            ).show()
                            showAddDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CyberBluePrimary),
                    modifier = Modifier.testTag("save_reminder_button")
                ) {
                    Text("Salva")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) {
                    Text("Annulla")
                }
            }
        )
    }

    // DELETE CONFIRMATION
    itemToDelete?.let { todo ->
        AlertDialog(
            onDismissRequest = { itemToDelete = null },
            title = { Text("Eliminare il promemoria?") },
            text = { Text("Vuoi eliminare \"${todo.title}\"? Anche la relativa notifica programmata verrà annullata.") },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteTodo(todo)
                        itemToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = StatusAlertRed)
                ) {
                    Text("Elimina")
                }
            },
            dismissButton = {
                TextButton(onClick = { itemToDelete = null }) {
                    Text("Annulla")
                }
            }
        )
    }
}

@Composable
private fun QuickReminderChip(
    title: String,
    subtitle: String,
    color: Color,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = SurfaceLight,
        border = BorderStroke(1.dp, color.copy(alpha = 0.4f))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(title, fontWeight = FontWeight.Bold, fontSize = 12.5.sp, color = TextPrimary)
            Text(subtitle, fontSize = 11.sp, color = color, fontWeight = FontWeight.Medium)
        }
    }
}
