package com.example.hundertspiel.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.hundertspiel.data.GameState
import com.example.hundertspiel.data.Player

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GameScreen(
    gameState: GameState,
    onDiceSelect: (Int) -> Unit,
    onStopRound: () -> Unit,
    onEndGame: () -> Unit,
    onResetGame: () -> Unit,
    onShowStats: () -> Unit,
    onAddPlayer: () -> Unit,
    onRemovePlayer: () -> Unit,
    onPlayerClick: (Player) -> Unit,
    onUndoDice: () -> Unit = {},
    onShowConfiguration: () -> Unit = {},
    allowUndo: Boolean = true
) {
    val currentPlayer = gameState.currentPlayer

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Hundert Spiel") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                ),
                actions = {
                    IconButton(onClick = onAddPlayer) {
                        Icon(Icons.Default.Add, "Spieler hinzufügen", tint = MaterialTheme.colorScheme.onPrimaryContainer)
                    }
                    TextButton(onClick = onShowStats) {
                        Text("📊", color = MaterialTheme.colorScheme.onPrimaryContainer, fontSize = 20.sp)
                    }
                    TextButton(onClick = onShowConfiguration) {
                        Text("⚙️", color = MaterialTheme.colorScheme.onPrimaryContainer, fontSize = 20.sp)
                    }
                    TextButton(onClick = onEndGame) {
                        Text("Spiel beenden", color = MaterialTheme.colorScheme.onPrimaryContainer, fontSize = 12.sp)
                    }
                    TextButton(onClick = onResetGame) {
                        Text("Neue Runde", color = MaterialTheme.colorScheme.onPrimaryContainer)
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Aktueller Spieler Anzeige
            currentPlayer?.let { player ->
                // Kompakte Spieler & Punkte Anzeige
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = player.name,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Runde ${player.roundHistory.size + 1}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                        )
                    }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CompactScore(label = "Alt", score = player.totalScore)
                        CompactScore(label = "Runde", score = player.currentRoundScore)
                        CompactScore(label = "Neu", score = player.displayScore, highlight = true)
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Aktive Modifikatoren anzeigen
                if (gameState.activeModifiers.isNotEmpty()) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.tertiaryContainer
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(8.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Aktive Effekte: ",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                            gameState.activeModifiers.forEach { modifier ->
                                Text(
                                    text = modifier.getDisplayText(),
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 4.dp)
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Würfelauswahl - alle sichtbar + Undo Button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        for (i in 1..6) {
                            DiceButton(
                                value = i,
                                enabled = gameState.selectedDice.size < gameState.diceCount,
                                onClick = { onDiceSelect(i) }
                            )
                        }
                    }

                    // Undo Button (klein und unauffällig) - nur wenn allowUndo aktiviert
                    IconButton(
                        onClick = onUndoDice,
                        enabled = allowUndo && (gameState.selectedDice.isNotEmpty() || gameState.currentRoundDiceHistory.isNotEmpty()),
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            Icons.Default.ArrowBack,
                            "Würfel zurück",
                            tint = if (allowUndo && (gameState.selectedDice.isNotEmpty() || gameState.currentRoundDiceHistory.isNotEmpty()))
                                MaterialTheme.colorScheme.primary
                            else
                                MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Würfel-History (unauffällig, klein)
                if (gameState.currentRoundDiceHistory.isNotEmpty()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        gameState.currentRoundDiceHistory.forEach { diceList ->
                            Row(
                                modifier = Modifier.padding(horizontal = 2.dp),
                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                diceList.forEach { diceValue ->
                                    DiceDisplay(value = diceValue, size = 20.dp)
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Gewählte Würfel Anzeige
                if (gameState.selectedDice.isNotEmpty()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Gewählt (${gameState.selectedDice.size}/${gameState.diceCount}): ",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold
                        )
                        gameState.selectedDice.forEach { dice ->
                            Spacer(modifier = Modifier.width(8.dp))
                            DiceDisplay(value = dice, size = 40.dp)
                        }
                    }
                } else if (gameState.diceCount > 2) {
                    // Zeige Hinweis für mehr als 2 Würfel
                    Text(
                        text = "Wähle ${gameState.diceCount} Würfel",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Stop Button
                Button(
                    onClick = onStopRound,
                    enabled = player.currentRoundScore > 0 && gameState.selectedDice.isEmpty(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.secondary
                    )
                ) {
                    Text(
                        text = "STOP - Punkte sichern",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Rundenhistorie-Tabelle
                RoundHistoryTable(
                    players = gameState.players,
                    onAddPlayer = onAddPlayer,
                    onPlayerClick = onPlayerClick,
                    completedPlayerIds = gameState.completedPlayerIds,
                    getPlayerPlacement = { playerId -> gameState.getPlayerPlacement(playerId) },
                    currentPlayerId = gameState.currentPlayer?.id
                )
            }
        }
    }
}

@Composable
fun CompactScore(
    label: String,
    score: Int,
    highlight: Boolean = false
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontSize = 10.sp
        )
        Text(
            text = score.toString(),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = if (highlight) FontWeight.Bold else FontWeight.Normal,
            color = if (highlight) MaterialTheme.colorScheme.primary else Color.Unspecified
        )
    }
}

@Composable
fun DiceButton(
    value: Int,
    enabled: Boolean,
    onClick: () -> Unit
) {
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier.size(50.dp),
        shape = CircleShape,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
        contentPadding = PaddingValues(0.dp),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = if (value == 1) MaterialTheme.colorScheme.errorContainer
            else MaterialTheme.colorScheme.surface
        )
    ) {
        Text(
            text = getDiceSymbol(value),
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun DiceDisplay(
    value: Int,
    size: Dp
) {
    Box(
        modifier = Modifier
            .size(size)
            .background(
                color = if (value == 1) MaterialTheme.colorScheme.error
                else MaterialTheme.colorScheme.primary,
                shape = MaterialTheme.shapes.medium
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = getDiceSymbol(value),
            fontSize = (size.value * 0.6).sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
    }
}

fun getDiceSymbol(value: Int): String {
    return when (value) {
        1 -> "⚀"
        2 -> "⚁"
        3 -> "⚂"
        4 -> "⚃"
        5 -> "⚄"
        6 -> "⚅"
        else -> value.toString()
    }
}
