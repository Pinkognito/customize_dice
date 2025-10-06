package com.example.hundertspiel.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.hundertspiel.data.Player

enum class TableViewMode {
    POINTS, COMBINATIONS, MIN_MAX_SUM
}

@Composable
fun RoundHistoryTable(
    players: List<Player>,
    onAddPlayer: () -> Unit = {},
    onPlayerClick: (Player) -> Unit = {},
    completedPlayerIds: Set<Int> = emptySet(),
    getPlayerPlacement: (Int) -> Int? = { null },
    currentPlayerId: Int? = null
) {
    val maxRounds = players.maxOfOrNull { it.roundHistory.size } ?: 0

    var viewMode by remember { mutableStateOf(TableViewMode.POINTS) }
    // Maintain original player order by ID instead of sorting by score
    val displayedPlayers = players.sortedBy { it.id }

    // Spieler mit meisten Schlangenaugen
    val maxSnakeEyes = players.maxOfOrNull { it.snakeEyesCount } ?: 0
    val snakeEyesLeaders = players.filter { it.snakeEyesCount == maxSnakeEyes && maxSnakeEyes > 0 }.map { it.id }

    // Calculate placements per round (top 3)
    val placementsPerRound = (0 until maxRounds).map { round ->
        val scoresInRound = displayedPlayers.mapNotNull { player ->
            val cumulativeScore = player.roundHistory.take(round + 1).sumOf { it.points }
            if (player.roundHistory.size > round) player.id to cumulativeScore else null
        }
        val sortedScores = scoresInRound.sortedByDescending { it.second }
        val placements = mutableMapOf<Int, Int>()

        var currentPlacement = 1
        var previousScore: Int? = null
        sortedScores.forEachIndexed { index, (playerId, score) ->
            if (previousScore != null && score < previousScore!!) {
                currentPlacement = index + 1
            }
            if (currentPlacement <= 3) {
                placements[playerId] = currentPlacement
            }
            previousScore = score
        }
        placements
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "📊 Rundenhistorie",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(
                        onClick = onAddPlayer,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            Icons.Default.Add,
                            "Spieler hinzufügen",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                // Ansicht-Umschalter
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    SmallButton(
                        text = "Pkt",
                        selected = viewMode == TableViewMode.POINTS,
                        onClick = { viewMode = TableViewMode.POINTS }
                    )
                    SmallButton(
                        text = "Kombi",
                        selected = viewMode == TableViewMode.COMBINATIONS,
                        onClick = { viewMode = TableViewMode.COMBINATIONS }
                    )
                    SmallButton(
                        text = "Min/Max",
                        selected = viewMode == TableViewMode.MIN_MAX_SUM,
                        onClick = { viewMode = TableViewMode.MIN_MAX_SUM }
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
            ) {
                // Header mit Spielernamen
                Row(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .width(40.dp)
                            .background(MaterialTheme.colorScheme.primaryContainer)
                            .border(0.5.dp, Color.Gray)
                            .padding(4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "R",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                    }

                    displayedPlayers.forEach { player ->
                        val placement = getPlayerPlacement(player.id)
                        val isCurrentPlayer = player.id == currentPlayerId

                        val headerBgColor = when {
                            isCurrentPlayer -> MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)  // Aktiver Spieler
                            placement == 1 -> Color(0xFFFFD700).copy(alpha = 0.3f)  // Gold
                            placement == 2 -> Color(0xFFC0C0C0).copy(alpha = 0.3f)  // Silber
                            placement == 3 -> Color(0xFFCD7F32).copy(alpha = 0.3f)  // Bronze
                            else -> Color.Transparent
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .background(headerBgColor)
                                .border(
                                    width = if (isCurrentPlayer) 2.dp else 0.5.dp,
                                    color = if (isCurrentPlayer) MaterialTheme.colorScheme.primary else Color.Gray
                                )
                                .clickable { onPlayerClick(player) }
                                .padding(4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(2.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (isCurrentPlayer) {
                                    Text(text = "▶", fontSize = 8.sp, color = MaterialTheme.colorScheme.primary)
                                }
                                Text(
                                    text = player.name.take(6),
                                    fontSize = 10.sp,
                                    fontWeight = if (isCurrentPlayer) FontWeight.ExtraBold else FontWeight.Bold,
                                    maxLines = 1,
                                    textAlign = TextAlign.Center,
                                    color = if (isCurrentPlayer) MaterialTheme.colorScheme.primary else Color.Unspecified
                                )
                                if (player.id in snakeEyesLeaders) {
                                    Text(text = "❤️", fontSize = 8.sp)
                                }
                            }
                        }
                    }
                }

                // Aktuelle Punkte Zeile (Summen zuerst)
                Row(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .width(40.dp)
                            .background(MaterialTheme.colorScheme.primaryContainer)
                            .border(0.5.dp, Color.Gray)
                            .padding(4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Σ",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                    }

                    displayedPlayers.forEach { player ->
                        // Highlight top 3 players in sum row
                        val placement = getPlayerPlacement(player.id)
                        val bgColor = when (placement) {
                            1 -> Color(0xFFFFD700).copy(alpha = 0.4f)  // Gold
                            2 -> Color(0xFFC0C0C0).copy(alpha = 0.4f)  // Silber
                            3 -> Color(0xFFCD7F32).copy(alpha = 0.4f)  // Bronze
                            else -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .background(bgColor)
                                .border(0.5.dp, Color.Gray)
                                .padding(4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = player.totalScore.toString(),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                // Runden - NEUESTE OBEN (umgekehrte Reihenfolge)
                for (round in (maxRounds - 1) downTo 0) {
                    Row(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            modifier = Modifier
                                .width(40.dp)
                                .background(Color.Transparent)
                                .border(0.5.dp, Color.Gray)
                                .padding(4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = (round + 1).toString(),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Normal,
                                textAlign = TextAlign.Center
                            )
                        }

                        displayedPlayers.forEach { player ->
                            val result = player.roundHistory.getOrNull(round)
                            // Highlight top 3 for this specific round
                            val placement = placementsPerRound.getOrNull(round)?.get(player.id)
                            val bgColor = when (placement) {
                                1 -> Color(0xFFFFD700).copy(alpha = 0.3f)  // Gold
                                2 -> Color(0xFFC0C0C0).copy(alpha = 0.3f)  // Silber
                                3 -> Color(0xFFCD7F32).copy(alpha = 0.3f)  // Bronze
                                else -> Color.Transparent
                            }

                            // Berechne Würfe für diese Runde (vereinfacht)
                            val roundRolls = player.allDiceRolls.takeWhile { true }

                            val mostFreqCombo = roundRolls
                                .groupBy { "${minOf(it.dice1, it.dice2)}-${maxOf(it.dice1, it.dice2)}" }
                                .maxByOrNull { it.value.size }?.key ?: "-"

                            val minSum = roundRolls.minOfOrNull { it.total } ?: 0
                            val maxSum = roundRolls.maxOfOrNull { it.total } ?: 0

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .background(bgColor)
                                    .border(0.5.dp, Color.Gray)
                                    .padding(4.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = when (viewMode) {
                                        TableViewMode.POINTS -> when {
                                            result == null -> "-"
                                            result.isSnakeEyes -> "//"
                                            result.isOne -> "/"
                                            else -> result.points.toString()
                                        }
                                        TableViewMode.COMBINATIONS -> if (result != null) mostFreqCombo else "-"
                                        TableViewMode.MIN_MAX_SUM -> if (result != null && roundRolls.isNotEmpty()) "$minSum/$maxSum" else "-"
                                    },
                                    fontSize = 10.sp,
                                    textAlign = TextAlign.Center,
                                    color = when {
                                        result?.isSnakeEyes == true && viewMode == TableViewMode.POINTS -> MaterialTheme.colorScheme.error
                                        result?.isOne == true && viewMode == TableViewMode.POINTS -> MaterialTheme.colorScheme.error.copy(alpha = 0.7f)
                                        else -> Color.Unspecified
                                    },
                                    fontWeight = if (result?.isSnakeEyes == true || result?.isOne == true)
                                        FontWeight.Bold else FontWeight.Normal
                                )
                            }
                        }
                    }
                }

            }

            // Legende
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                when (viewMode) {
                    TableViewMode.POINTS -> {
                        Text(text = "/ = 1", fontSize = 9.sp, color = Color.Gray)
                        Text(text = "// = 🐍", fontSize = 9.sp, color = Color.Gray)
                        Text(text = "❤️ = Meiste 🐍", fontSize = 9.sp, color = Color.Gray)
                    }
                    TableViewMode.COMBINATIONS -> {
                        Text(text = "Häufigste Würfelkombi der Runde", fontSize = 9.sp, color = Color.Gray)
                    }
                    TableViewMode.MIN_MAX_SUM -> {
                        Text(text = "Min/Max Würfelsumme der Runde", fontSize = 9.sp, color = Color.Gray)
                    }
                }
            }
        }
    }
}

@Composable
fun SmallButton(
    text: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .background(
                color = if (selected) MaterialTheme.colorScheme.primary
                       else MaterialTheme.colorScheme.surfaceVariant,
                shape = MaterialTheme.shapes.small
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontSize = 10.sp,
            color = if (selected) MaterialTheme.colorScheme.onPrimary
                   else MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
        )
    }
}
