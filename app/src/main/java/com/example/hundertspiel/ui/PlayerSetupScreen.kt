package com.example.hundertspiel.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.hundertspiel.data.Player
import com.example.hundertspiel.data.database.PlayerEntity

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlayerSetupScreen(
    players: List<Player>,
    searchResults: List<PlayerEntity>,
    onSearchQueryChange: (String) -> Unit,
    onPlayerSelect: (PlayerEntity) -> Unit,
    onCreateNew: (String) -> Unit,
    onRemovePlayer: (Player) -> Unit,
    onStartGame: () -> Unit
) {
    var showSearchDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Hundert Spiel") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                ),
                actions = {
                    IconButton(onClick = { showSearchDialog = true }) {
                        Icon(Icons.Default.Add, "Spieler hinzufügen")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Tabelle immer sichtbar
            RoundHistoryTable(players = players)

            Spacer(modifier = Modifier.weight(1f))

            // Start Button
            Button(
                onClick = onStartGame,
                enabled = players.size >= 2,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
            ) {
                Text(
                    text = if (players.isEmpty()) "Spieler hinzufügen"
                           else "Spiel starten (${players.size} Spieler)",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            if (players.size < 2 && players.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Mindestens 2 Spieler erforderlich",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }

    // Player Search Dialog
    if (showSearchDialog) {
        PlayerSearchDialog(
            searchResults = searchResults,
            onSearchQueryChange = onSearchQueryChange,
            onPlayerSelect = onPlayerSelect,
            onCreateNew = onCreateNew,
            onDismiss = { showSearchDialog = false }
        )
    }
}
