package com.example.hundertspiel

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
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

@Composable
fun HundertSpielApp(viewModel: GameViewModel) {
    val gameState by viewModel.gameState.collectAsState()
    val searchResults by viewModel.searchResults.collectAsState()
    val configuration by viewModel.configuration.collectAsState()

    var showStats by remember { mutableStateOf(false) }
    var showConfiguration by remember { mutableStateOf(false) }
    var showAddPlayerDialog by remember { mutableStateOf(false) }
    var showNewRoundDialog by remember { mutableStateOf(false) }
    var playerToDelete by remember { mutableStateOf<Player?>(null) }

    if (showConfiguration) {
        ConfigurationScreen(
            configuration = configuration,
            onConfigurationChange = { viewModel.updateConfiguration(it) },
            onBack = { showConfiguration = false }
        )
    } else if (showStats) {
        StatisticsScreen(
            stats = viewModel.getGameStats(),
            onClose = { showStats = false }
        )
    } else {
        // Game Screen (immer sichtbar)
        GameScreen(
            gameState = gameState,
            onDiceSelect = { viewModel.selectDice(it) },
            onStopRound = { viewModel.stopRound() },
            onEndGame = { viewModel.endGame() },
            onResetGame = { showNewRoundDialog = true },
            onShowStats = { showStats = true },
            onAddPlayer = { showAddPlayerDialog = true },
            onRemovePlayer = { /* wird über table click gehandhabt */ },
            onPlayerClick = { playerToDelete = it },
            onUndoDice = { viewModel.undoLastDice() },
            onShowConfiguration = { showConfiguration = true },
            allowUndo = configuration.allowUndo
        )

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
}
