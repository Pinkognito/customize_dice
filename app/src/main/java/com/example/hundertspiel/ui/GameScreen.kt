package com.example.hundertspiel.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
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
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GameScreen(
    gameState: GameState,
    onDiceSelect: (Int) -> Unit,
    onStopRound: () -> Unit,
    onResetGame: () -> Unit,
    onShowStats: () -> Unit,
    onAddPlayer: () -> Unit,
    onRemovePlayer: () -> Unit,
    onPlayerClick: (Player) -> Unit,
    onUndoDice: () -> Unit = {},
    onRedoDice: () -> Unit = {},
    onShowConfiguration: () -> Unit = {},
    onShowPlayerManagement: () -> Unit = {},
    allowUndo: Boolean = true,
    navigationHeader: @Composable RowScope.() -> Unit
) {
    val currentPlayer = gameState.currentPlayer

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

                // Würfelauswahl - alle sichtbar
                Row(
                    modifier = Modifier.fillMaxWidth(),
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

                Spacer(modifier = Modifier.height(8.dp))

                // Würfel-History mit Trennungen und Punkteanzeige (horizontal scrollbar)
                if (gameState.currentRoundDiceHistory.isNotEmpty()) {
                    val scrollState = rememberScrollState()
                    val coroutineScope = rememberCoroutineScope()

                    // Auto-Scroll zum Ende wenn neue Würfel hinzukommen
                    LaunchedEffect(gameState.currentRoundDiceHistory.size) {
                        coroutineScope.launch {
                            scrollState.animateScrollTo(scrollState.maxValue)
                        }
                    }

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(scrollState)
                                .padding(8.dp),
                            horizontalArrangement = Arrangement.Start,
                            verticalAlignment = Alignment.Top
                        ) {
                            gameState.currentRoundDiceHistory.forEachIndexed { index, diceList ->
                                // Würfel-Wurf
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.padding(horizontal = 4.dp)
                                ) {
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        diceList.forEach { diceValue ->
                                            DiceDisplay(value = diceValue, size = 22.dp)
                                        }
                                    }
                                    // Punkte anzeigen
                                    Text(
                                        text = "${index + 1}. ${diceList.sum()}",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(top = 2.dp)
                                    )
                                }

                                // Trennlinie zwischen Würfen (nicht nach dem letzten)
                                if (index < gameState.currentRoundDiceHistory.size - 1) {
                                    Box(
                                        modifier = Modifier
                                            .width(1.dp)
                                            .height(32.dp)
                                            .padding(horizontal = 4.dp)
                                            .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                                    )
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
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

                // Undo/Redo und Stop Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Undo Button
                    if (allowUndo) {
                        IconButton(
                            onClick = onUndoDice,
                            enabled = gameState.selectedDice.isNotEmpty() || gameState.currentRoundDiceHistory.isNotEmpty(),
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(
                                Icons.Default.ArrowBack,
                                contentDescription = "Rückgängig",
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }

                    // Redo Button
                    if (allowUndo) {
                        IconButton(
                            onClick = onRedoDice,
                            enabled = gameState.undoneRolls.isNotEmpty(),
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(
                                Icons.Default.ArrowForward,
                                contentDescription = "Wiederherstellen",
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }

                    // Stop Button
                    Button(
                        onClick = onStopRound,
                        enabled = player.currentRoundScore > 0 && gameState.selectedDice.isEmpty(),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.secondary
                        )
                    ) {
                        Text(
                            text = "STOP",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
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
    val diceColor = getDiceColor(value)

    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier.size(50.dp),
        shape = CircleShape,
        border = BorderStroke(2.dp, diceColor.copy(alpha = if (enabled) 1f else 0.4f)),
        contentPadding = PaddingValues(0.dp),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = diceColor.copy(alpha = if (enabled) 0.2f else 0.1f)
        )
    ) {
        Text(
            text = getDiceSymbol(value),
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = diceColor.copy(alpha = if (enabled) 1f else 0.4f)
        )
    }
}

@Composable
fun DiceDisplay(
    value: Int,
    size: Dp
) {
    val diceColor = getDiceColor(value)
    val textColor = if (value == 6) Color.Black else Color.White

    Box(
        modifier = Modifier
            .size(size)
            .background(
                color = diceColor,
                shape = MaterialTheme.shapes.medium
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = getDiceSymbol(value),
            fontSize = (size.value * 0.6).sp,
            fontWeight = FontWeight.Bold,
            color = textColor
        )
    }
}

@Composable
fun getDiceColor(value: Int): Color {
    return when (value) {
        1 -> Color(0xFFE53935)  // Rot
        2 -> Color(0xFF1E88E5)  // Blau
        3 -> Color(0xFF43A047)  // Grün
        4 -> Color(0xFFFB8C00)  // Orange
        5 -> Color(0xFF8E24AA)  // Lila
        6 -> Color(0xFFFFFFFF)  // Weiß
        else -> MaterialTheme.colorScheme.primary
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
