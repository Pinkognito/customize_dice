package com.example.hundertspiel.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.hundertspiel.data.database.PlayerEntity

enum class StatView {
    OVERVIEW,
    DICE_DISTRIBUTION,
    COMBINATIONS,
    STOP_SCORES
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlayerManagementScreen(
    allPlayers: List<PlayerEntity>,
    onBack: () -> Unit,
    onDeletePlayer: (PlayerEntity) -> Unit,
    navigationHeader: @Composable RowScope.() -> Unit
) {
    var selectedPlayer by remember { mutableStateOf<PlayerEntity?>(null) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var playerToDelete by remember { mutableStateOf<PlayerEntity?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                ),
                actions = navigationHeader
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            if (selectedPlayer != null) {
                // Detailansicht für ausgewählten Spieler
                PlayerDetailView(
                    player = selectedPlayer!!,
                    onBack = { selectedPlayer = null },
                    onDelete = {
                        playerToDelete = selectedPlayer
                        showDeleteDialog = true
                    }
                )
            } else {
                // Liste aller Spieler
                if (allPlayers.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Noch keine gespeicherten Spieler",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )
                    }
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(allPlayers.sortedByDescending { it.eternalScore }) { player ->
                            PlayerListItem(
                                player = player,
                                onClick = { selectedPlayer = player },
                                onDelete = {
                                    playerToDelete = player
                                    showDeleteDialog = true
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    // Lösch-Bestätigungsdialog
    if (showDeleteDialog && playerToDelete != null) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Spieler löschen") },
            text = { Text("Möchtest du ${playerToDelete?.name} wirklich dauerhaft löschen? Alle Statistiken gehen verloren.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        playerToDelete?.let { onDeletePlayer(it) }
                        showDeleteDialog = false
                        selectedPlayer = null
                        playerToDelete = null
                    },
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text("Löschen")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Abbrechen")
                }
            }
        )
    }
}

@Composable
fun PlayerListItem(
    player: PlayerEntity,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = player.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "⭐ ${player.eternalScore}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "🎮 ${player.totalGamesPlayed} Spiele",
                        style = MaterialTheme.typography.bodySmall
                    )
                    if (player.firstPlaceCount > 0 || player.secondPlaceCount > 0 || player.thirdPlaceCount > 0) {
                        Text(
                            text = "🥇${player.firstPlaceCount} 🥈${player.secondPlaceCount} 🥉${player.thirdPlaceCount}",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
            IconButton(onClick = onDelete) {
                Icon(
                    Icons.Default.Delete,
                    contentDescription = "Löschen",
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

@Composable
fun PlayerDetailView(
    player: PlayerEntity,
    onBack: () -> Unit,
    onDelete: () -> Unit
) {
    var currentView by remember { mutableStateOf(StatView.OVERVIEW) }
    var sortDescending by remember { mutableStateOf(true) }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Header mit Name
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = player.name,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Text(
                    text = "⭐ ${player.eternalScore}",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary,
                    fontSize = 24.sp
                )
            }
        }

        // View Selector
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            ViewButton("📊", currentView == StatView.OVERVIEW) { currentView = StatView.OVERVIEW }
            ViewButton("🎲", currentView == StatView.DICE_DISTRIBUTION) { currentView = StatView.DICE_DISTRIBUTION }
            ViewButton("🎯", currentView == StatView.COMBINATIONS) { currentView = StatView.COMBINATIONS }
            ViewButton("⏹️", currentView == StatView.STOP_SCORES) { currentView = StatView.STOP_SCORES }
        }

        // Content basierend auf View
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp)
            ) {
                when (currentView) {
                    StatView.OVERVIEW -> OverviewStats(player)
                    StatView.DICE_DISTRIBUTION -> DiceDistributionStats(player, sortDescending) {
                        sortDescending = !sortDescending
                    }
                    StatView.COMBINATIONS -> CombinationStats(player, sortDescending) {
                        sortDescending = !sortDescending
                    }
                    StatView.STOP_SCORES -> StopScoreStats(player, sortDescending) {
                        sortDescending = !sortDescending
                    }
                }
            }
        }

        // Aktionen
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = onBack,
                modifier = Modifier.weight(1f)
            ) {
                Text("Zurück")
            }
            Button(
                onClick = onDelete,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error
                ),
                modifier = Modifier.weight(1f)
            ) {
                Text("Löschen")
            }
        }
    }
}

@Composable
fun RowScope.ViewButton(label: String, isSelected: Boolean, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = Modifier.weight(1f),
        colors = if (isSelected) {
            ButtonDefaults.buttonColors()
        } else {
            ButtonDefaults.outlinedButtonColors()
        }
    ) {
        Text(label, fontSize = 18.sp)
    }
}

@Composable
fun OverviewStats(player: PlayerEntity) {
    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            Text(
                text = "Übersicht",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Divider()
        }
        item { PlayerStatRow("Gespielte Spiele", player.totalGamesPlayed.toString()) }
        item { PlayerStatRow("Erste Plätze", "🥇 ${player.firstPlaceCount}") }
        item { PlayerStatRow("Zweite Plätze", "🥈 ${player.secondPlaceCount}") }
        item { PlayerStatRow("Dritte Plätze", "🥉 ${player.thirdPlaceCount}") }
        item { PlayerStatRow("Gesamt-Würfe", player.totalDiceRolls.toString()) }
        item { PlayerStatRow("Einer gewürfelt", player.totalOnesRolled.toString()) }
        item { PlayerStatRow("Schlangenaugen", "🐍 ${player.totalSnakeEyes}") }
        item { PlayerStatRow("Gesamt-Augen", player.totalDiceEyes.toString()) }
        if (player.totalDiceRolls > 0) {
            item {
                val avgEyes = player.totalDiceEyes.toFloat() / player.totalDiceRolls
                PlayerStatRow("Durchschnitt/Wurf", String.format("%.2f", avgEyes))
            }
        }
    }
}

@Composable
fun DiceDistributionStats(player: PlayerEntity, sortDescending: Boolean, onToggleSort: () -> Unit) {
    val sorted = if (sortDescending) {
        player.diceDistribution.entries.sortedByDescending { it.value }
    } else {
        player.diceDistribution.entries.sortedBy { it.value }
    }

    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Würfelverteilung (1-6)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                TextButton(onClick = onToggleSort) {
                    Text(if (sortDescending) "↓ Meiste" else "↑ Wenigste")
                }
            }
            Divider()
        }

        items(sorted) { entry ->
            PlayerStatRow(
                "Würfel ${entry.key}",
                "${entry.value}x"
            )
        }

        if (sorted.isEmpty()) {
            item {
                Text(
                    text = "Noch keine Daten",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
            }
        }
    }
}

@Composable
fun CombinationStats(player: PlayerEntity, sortDescending: Boolean, onToggleSort: () -> Unit) {
    val sorted = if (sortDescending) {
        player.combinationCounts.entries.sortedByDescending { it.value }
    } else {
        player.combinationCounts.entries.sortedBy { it.value }
    }

    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Kombinationen",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                TextButton(onClick = onToggleSort) {
                    Text(if (sortDescending) "↓ Meiste" else "↑ Wenigste")
                }
            }
            Divider()
        }

        items(sorted) { entry ->
            PlayerStatRow(
                entry.key,
                "${entry.value}x"
            )
        }

        if (sorted.isEmpty()) {
            item {
                Text(
                    text = "Noch keine Daten",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
            }
        }
    }
}

@Composable
fun StopScoreStats(player: PlayerEntity, sortDescending: Boolean, onToggleSort: () -> Unit) {
    // Kombiniere Scores mit Runden
    val combined = player.stopScores.zip(player.stopRounds)
    val sorted = if (sortDescending) {
        combined.sortedByDescending { it.first }
    } else {
        combined.sortedBy { it.first }
    }

    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Ausstieg-Punkte",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                TextButton(onClick = onToggleSort) {
                    Text(if (sortDescending) "↓ Höchste" else "↑ Niedrigste")
                }
            }
            Divider()
        }

        if (sorted.isNotEmpty()) {
            item {
                PlayerStatRow("Durchschnitt", String.format("%.1f", sorted.map { it.first }.average()))
            }
            item { Divider() }
        }

        items(sorted) { (score, round) ->
            PlayerStatRow(
                "Runde $round",
                "$score Punkte"
            )
        }

        if (sorted.isEmpty()) {
            item {
                Text(
                    text = "Noch keine Daten",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
            }
        }
    }
}

@Composable
private fun PlayerStatRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold
        )
    }
}
