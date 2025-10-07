package com.example.hundertspiel

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.hundertspiel.data.Player
import com.example.hundertspiel.presentation.GameViewModel
import com.example.hundertspiel.ui.*
import com.example.hundertspiel.ui.theme.HundertSpielTheme

class MainActivity : ComponentActivity() {
    private val viewModel: GameViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            HundertSpielTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    HundertSpielApp(viewModel)
                }
            }
        }
    }
}

enum class Screen {
    GAME, PLAYER_MANAGEMENT, CONFIGURATION, STATISTICS
}

@Composable
fun HundertSpielApp(viewModel: GameViewModel) {
    val gameState by viewModel.gameState.collectAsState()
    val searchResults by viewModel.searchResults.collectAsState()
    val allPlayers by viewModel.allPlayers.collectAsState()
    val configuration by viewModel.configuration.collectAsState()

    var currentScreen by remember { mutableStateOf(Screen.GAME) }
    var showAddPlayerDialog by remember { mutableStateOf(false) }
    var showNewRoundDialog by remember { mutableStateOf(false) }
    var playerToDelete by remember { mutableStateOf<Player?>(null) }

    // Gemeinsame Navigation Header Actions
    @Composable
    fun NavigationHeader(
        onNavigate: (Screen) -> Unit,
        currentScreen: Screen,
        onAddPlayer: () -> Unit,
        onResetGame: () -> Unit
    ) {
        // Spieler hinzufügen
        FilledIconButton(
            onClick = onAddPlayer,
            colors = IconButtonDefaults.filledIconButtonColors(
                containerColor = MaterialTheme.colorScheme.primary
            ),
            modifier = Modifier.size(40.dp)
        ) {
            Icon(
                Icons.Default.Add,
                contentDescription = "Spieler hinzufügen",
                tint = MaterialTheme.colorScheme.onPrimary
            )
        }

        Spacer(modifier = Modifier.width(4.dp))

        // Home (Spiel)
        FilledTonalIconButton(
            onClick = { onNavigate(Screen.GAME) },
            modifier = Modifier.size(40.dp),
            colors = if (currentScreen == Screen.GAME) {
                IconButtonDefaults.filledTonalIconButtonColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            } else {
                IconButtonDefaults.filledTonalIconButtonColors()
            }
        ) {
            Icon(
                Icons.Default.Home,
                contentDescription = "Zum Spiel",
                tint = MaterialTheme.colorScheme.onSecondaryContainer
            )
        }

        Spacer(modifier = Modifier.width(4.dp))

        // Spielerverwaltung
        FilledTonalIconButton(
            onClick = { onNavigate(Screen.PLAYER_MANAGEMENT) },
            modifier = Modifier.size(40.dp),
            colors = if (currentScreen == Screen.PLAYER_MANAGEMENT) {
                IconButtonDefaults.filledTonalIconButtonColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            } else {
                IconButtonDefaults.filledTonalIconButtonColors()
            }
        ) {
            Icon(
                Icons.Default.Person,
                contentDescription = "Spielerverwaltung",
                tint = MaterialTheme.colorScheme.onSecondaryContainer
            )
        }

        Spacer(modifier = Modifier.width(4.dp))

        // Statistiken
        FilledTonalIconButton(
            onClick = { onNavigate(Screen.STATISTICS) },
            modifier = Modifier.size(40.dp),
            colors = if (currentScreen == Screen.STATISTICS) {
                IconButtonDefaults.filledTonalIconButtonColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            } else {
                IconButtonDefaults.filledTonalIconButtonColors()
            }
        ) {
            Icon(
                Icons.Default.Star,
                contentDescription = "Statistiken",
                tint = MaterialTheme.colorScheme.onSecondaryContainer
            )
        }

        Spacer(modifier = Modifier.width(4.dp))

        // Einstellungen
        FilledTonalIconButton(
            onClick = { onNavigate(Screen.CONFIGURATION) },
            modifier = Modifier.size(40.dp),
            colors = if (currentScreen == Screen.CONFIGURATION) {
                IconButtonDefaults.filledTonalIconButtonColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            } else {
                IconButtonDefaults.filledTonalIconButtonColors()
            }
        ) {
            Icon(
                Icons.Default.Settings,
                contentDescription = "Einstellungen",
                tint = MaterialTheme.colorScheme.onSecondaryContainer
            )
        }

        Spacer(modifier = Modifier.width(8.dp))

        // Neue Runde Button
        Button(
            onClick = onResetGame,
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                contentColor = MaterialTheme.colorScheme.onTertiaryContainer
            ),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
            modifier = Modifier.height(40.dp)
        ) {
            Icon(
                Icons.Default.Refresh,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = "Neue Runde",
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium
            )
        }

        Spacer(modifier = Modifier.width(8.dp))
    }

    when (currentScreen) {
        Screen.PLAYER_MANAGEMENT -> {
            PlayerManagementScreen(
                allPlayers = allPlayers,
                onBack = { currentScreen = Screen.GAME },
                onDeletePlayer = { viewModel.deletePlayerFromDatabase(it) },
                navigationHeader = {
                    NavigationHeader(
                        onNavigate = { currentScreen = it },
                        currentScreen = currentScreen,
                        onAddPlayer = { showAddPlayerDialog = true },
                        onResetGame = { showNewRoundDialog = true }
                    )
                }
            )
        }
        Screen.CONFIGURATION -> {
            ConfigurationScreen(
                configuration = configuration,
                onConfigurationChange = { viewModel.updateConfiguration(it) },
                onBack = { currentScreen = Screen.GAME },
                navigationHeader = {
                    NavigationHeader(
                        onNavigate = { currentScreen = it },
                        currentScreen = currentScreen,
                        onAddPlayer = { showAddPlayerDialog = true },
                        onResetGame = { showNewRoundDialog = true }
                    )
                }
            )
        }
        Screen.STATISTICS -> {
            StatisticsScreen(
                stats = viewModel.getGameStats(),
                onClose = { currentScreen = Screen.GAME },
                navigationHeader = {
                    NavigationHeader(
                        onNavigate = { currentScreen = it },
                        currentScreen = currentScreen,
                        onAddPlayer = { showAddPlayerDialog = true },
                        onResetGame = { showNewRoundDialog = true }
                    )
                }
            )
        }
        Screen.GAME -> {
            // Game Screen
            GameScreen(
                gameState = gameState,
                onDiceSelect = { viewModel.selectDice(it) },
                onStopRound = { viewModel.stopRound() },
                onResetGame = { showNewRoundDialog = true },
                onShowStats = { currentScreen = Screen.STATISTICS },
                onAddPlayer = { showAddPlayerDialog = true },
                onRemovePlayer = { /* wird über table click gehandhabt */ },
                onPlayerClick = { playerToDelete = it },
                onUndoDice = { viewModel.undoLastDice() },
                onRedoDice = { viewModel.redoLastDice() },
                onShowConfiguration = { currentScreen = Screen.CONFIGURATION },
                onShowPlayerManagement = { currentScreen = Screen.PLAYER_MANAGEMENT },
                allowUndo = configuration.allowUndo,
                navigationHeader = {
                    NavigationHeader(
                        onNavigate = { currentScreen = it },
                        currentScreen = currentScreen,
                        onAddPlayer = { showAddPlayerDialog = true },
                        onResetGame = { showNewRoundDialog = true }
                    )
                }
            )
        }
    }

    // Dialoge bleiben bei allen Screens verfügbar
    // Add Player Dialog
    if (showAddPlayerDialog) {
        PlayerSearchDialog(
            searchResults = searchResults,
            onSearchQueryChange = { viewModel.updateSearchQuery(it) },
            onPlayerSelect = { viewModel.addPlayerFromEntity(it) },
            onCreateNew = { viewModel.addPlayer(it) },
            onDismiss = { showAddPlayerDialog = false }
        )
    }

    // New Round Dialog
    if (showNewRoundDialog) {
        NewRoundDialog(
            onNewPlayers = { viewModel.resetGameNewPlayers() },
            onSamePlayers = { viewModel.resetGameSamePlayers() },
            onDismiss = { showNewRoundDialog = false }
        )
    }

    // Delete Player Dialog
    playerToDelete?.let { player ->
        DeletePlayerDialog(
            player = player,
            onConfirm = { viewModel.removePlayer(player) },
            onDismiss = { playerToDelete = null }
        )
    }

    // 88 Punkte Warnung
    if (gameState.showWarning88) {
        gameState.currentPlayer?.let { player ->
            Warning88Dialog(
                playerName = player.name,
                onDismiss = { viewModel.closeWarning88Dialog() }
            )
        }
    }

    // Regel-Nachricht Dialog
    gameState.showMessage?.let { message ->
        RuleMessageDialog(
            message = message,
            requireConfirmation = gameState.messageRequiresConfirmation,
            durationMs = 500,
            onDismiss = { viewModel.closeMessageDialog() }
        )
    }

    // Gewinner Dialog
    gameState.winner?.let { winner ->
        WinnerDialog(
            winner = winner,
            onNewGame = { viewModel.newGame() },
            onNewRound = { viewModel.startGame() },
            onContinue = { viewModel.continueAfterWinner() }
        )
    }
}
