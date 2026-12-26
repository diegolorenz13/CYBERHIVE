package com.example.ui.screens.more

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
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.entity.InventoryEntity
import com.example.ui.theme.*

@Composable
fun InventoryScreen(
    inventory: List<InventoryEntity>,
    onBack: () -> Unit,
    onUpdateQuantity: (InventoryEntity, Int) -> Unit,
    onSaveItem: (name: String, category: String, quantity: Int, minThreshold: Int, unit: String) -> Unit,
    onDeleteItem: (InventoryEntity) -> Unit
) {
    var showAddDialog by remember { mutableStateOf(false) }
    var selectedCategory by remember { mutableStateOf("Tutte") }
    var itemToDelete by remember { mutableStateOf<InventoryEntity?>(null) }

    val categories = listOf("Tutte", "Telaini & Fogli Cerei", "Materiale Arnie", "Nutrizione", "Attrezzi & DPI", "Barattoli & Confezionamento", "Trattamenti")

    val filteredList = if (selectedCategory == "Tutte") inventory else inventory.filter { it.category == selectedCategory }

    Scaffold(
        containerColor = BackgroundLight,
        topBar = {
            Surface(color = SurfaceLight, shadowElevation = 2.dp) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Indietro")
                    }
                    Text(
                        text = "Inventario & Magazzino",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                }
            }
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = HoneyGoldDark,
                contentColor = Color.White,
                shape = RoundedCornerShape(16.dp),
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("Aggiungi Articolo", fontWeight = FontWeight.Bold) }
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
            // CATEGORY FILTER CHIPS
            item {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(categories) { cat ->
                        FilterChip(
                            selected = cat == selectedCategory,
                            onClick = { selectedCategory = cat },
                            label = { Text(cat, fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = HoneyGoldContainer)
                        )
                    }
                }
            }

            // LIST OF INVENTORY ITEMS
            if (filteredList.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 20.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = SurfaceLight)
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Default.Inventory2, contentDescription = null, tint = TextMuted, modifier = Modifier.size(40.dp))
                            Text("Nessun articolo trovato in questa categoria.", color = TextSecondary)
                        }
                    }
                }
            } else {
                items(filteredList) { item ->
                    val isUnderThreshold = item.quantity <= item.minThreshold

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, if (isUnderThreshold) StatusAlertRed else BorderLight, RoundedCornerShape(16.dp)),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isUnderThreshold) StatusAlertBg else SurfaceLight
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = item.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary
                                )
                                Text(
                                    text = item.category,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                                if (isUnderThreshold) {
                                    Text(
                                        text = "⚠️ Scorta quasi esaurita (min. ${item.minThreshold} ${item.unit})",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = StatusAlertRed,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            // Stepper Quantity buttons (Pulsanti comodi grandi)
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                IconButton(
                                    onClick = { onUpdateQuantity(item, -1) },
                                    modifier = Modifier
                                        .size(36.dp)
                                        .background(SurfaceVariantLight, CircleShape)
                                ) {
                                    Icon(Icons.Default.Remove, contentDescription = "Meno", tint = TextPrimary)
                                }

                                Text(
                                    text = "${item.quantity} ${item.unit}",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = if (isUnderThreshold) StatusAlertRed else CyberTealDark
                                )

                                IconButton(
                                    onClick = { onUpdateQuantity(item, 1) },
                                    modifier = Modifier
                                        .size(36.dp)
                                        .background(SurfaceVariantLight, CircleShape)
                                ) {
                                    Icon(Icons.Default.Add, contentDescription = "Più", tint = TextPrimary)
                                }
                            }

                            IconButton(onClick = { itemToDelete = item }) {
                                Icon(Icons.Default.DeleteOutline, contentDescription = "Elimina", tint = TextMuted, modifier = Modifier.size(20.dp))
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        var name by remember { mutableStateOf("") }
        var category by remember { mutableStateOf("Telaini & Fogli Cerei") }
        var quantity by remember { mutableStateOf("10") }
        var threshold by remember { mutableStateOf("3") }
        var unit by remember { mutableStateOf("pz") }

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Nuovo Articolo Magazzino", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Nome Articolo") },
                        placeholder = { Text("es: Melari Dadant da 9 favi") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text("Categoria:", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(categories.drop(1)) { c ->
                            FilterChip(
                                selected = category == c,
                                onClick = { category = c },
                                label = { Text(c, fontSize = 11.sp) }
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = quantity,
                            onValueChange = { quantity = it },
                            label = { Text("Quantità") },
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = unit,
                            onValueChange = { unit = it },
                            label = { Text("Unità (pz, kg)") },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    OutlinedTextField(
                        value = threshold,
                        onValueChange = { threshold = it },
                        label = { Text("Soglia Minima Avviso") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (name.isNotBlank()) {
                            onSaveItem(
                                name,
                                category,
                                quantity.toIntOrNull() ?: 1,
                                threshold.toIntOrNull() ?: 0,
                                unit.ifBlank { "pz" }
                            )
                            showAddDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = HoneyGoldDark)
                ) {
                    Text("Salva Articolo")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) {
                    Text("Annulla")
                }
            }
        )
    }

    itemToDelete?.let { i ->
        AlertDialog(
            onDismissRequest = { itemToDelete = null },
            title = { Text("Eliminare articolo?") },
            text = { Text("Confermi l'eliminazione di '${i.name}'?") },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteItem(i)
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
