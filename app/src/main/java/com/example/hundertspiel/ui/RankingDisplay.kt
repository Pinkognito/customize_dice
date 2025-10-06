package com.example.hundertspiel.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.hundertspiel.data.Player

@Composable
fun RankingDisplay(ranking: List<Player>) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = "🏆 Rangliste",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.heightIn(max = 200.dp)
            ) {
                itemsIndexed(ranking) { index, player ->
                    RankingItem(
                        position = index + 1,
                        player = player
                    )
                }
            }
        }
    }
}

@Composable
fun RankingItem(position: Int, player: Player) {
    val backgroundColor = when (position) {
        1 -> Color(0xFFFFD700) // Gold
        2 -> Color(0xFFC0C0C0) // Silber
        3 -> Color(0xFFCD7F32) // Bronze
        else -> MaterialTheme.colorScheme.surfaceVariant
    }

    val textColor = when (position) {
        1, 2, 3 -> Color.Black
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                color = backgroundColor,
                shape = MaterialTheme.shapes.small
            )
            .padding(12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Position
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .background(
                        color = if (position <= 3) Color.White.copy(alpha = 0.3f)
                        else MaterialTheme.colorScheme.primary,
                        shape = MaterialTheme.shapes.small
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = position.toString(),
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = if (position <= 3) textColor else Color.White
                )
            }

            // Name
            Text(
                text = player.name,
                fontWeight = if (player.isActive) FontWeight.Bold else FontWeight.Normal,
                fontSize = 16.sp,
                color = textColor
            )

            // Aktiv-Indikator
            if (player.isActive) {
                Text(
                    text = "▶",
                    color = MaterialTheme.colorScheme.primary,
                    fontSize = 18.sp
                )
            }
        }

        // Punkte
        Column(
            horizontalAlignment = Alignment.End
        ) {
            Text(
                text = player.displayScore.toString(),
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                color = textColor
            )
            if (player.currentRoundScore > 0) {
                Text(
                    text = "(+${player.currentRoundScore})",
                    fontSize = 12.sp,
                    color = textColor.copy(alpha = 0.7f)
                )
            }
        }
    }
}
