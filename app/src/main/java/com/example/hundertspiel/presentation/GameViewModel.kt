package com.example.hundertspiel.presentation

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.hundertspiel.data.*
import com.example.hundertspiel.data.database.*
import com.example.hundertspiel.data.rules.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class GameViewModel(application: Application) : AndroidViewModel(application) {

    private val database = GameDatabase.getDatabase(application)
    private val playerDao = database.playerDao()
    private val sessionDao = database.gameSessionDao()
    private val configurationDao = database.configurationDao()

    private val _gameState = MutableStateFlow(GameState())
    val gameState: StateFlow<GameState> = _gameState.asStateFlow()

    private val _configuration = MutableStateFlow(GameConfiguration.default())
    val configuration: StateFlow<GameConfiguration> = _configuration.asStateFlow()

    private var currentSessionId: Long? = null

    private val _searchQuery = MutableStateFlow("")
    val searchResults: StateFlow<List<PlayerEntity>> = _searchQuery
        .flatMapLatest { query ->
            if (query.isBlank()) {
                playerDao.getAllPlayers()
            } else {
                playerDao.searchPlayers(query)
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Alle Spieler für Verwaltung
    val allPlayers: StateFlow<List<PlayerEntity>> = playerDao.getAllPlayers()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        viewModelScope.launch {
            // Erst Konfiguration laden
            val config = configurationDao.getConfiguration()?.toConfiguration()
                ?: GameConfiguration.default()
            _configuration.value = config

            // Dann Session mit der geladenen Konfiguration laden
            loadLastSession()
        }
    }

    fun updateConfiguration(newConfiguration: GameConfiguration) {
        _configuration.value = newConfiguration
        // Update auch diceCount im aktuellen GameState
        _gameState.update { it.copy(diceCount = newConfiguration.diceCount) }
        viewModelScope.launch {
            configurationDao.saveConfiguration(newConfiguration.toEntity())
        }
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    private fun loadLastSession() {
        viewModelScope.launch {
            val session = sessionDao.getLastSession()
            if (session != null) {
                currentSessionId = session.id
                _gameState.value = GameState(
                    players = session.players.map { it.toPlayer() },
                    currentPlayerIndex = session.currentPlayerIndex,
                    isGameStarted = session.isGameStarted,
                    completedPlayerIds = session.completedPlayerIds,
                    diceCount = _configuration.value.diceCount
                )
            } else {
                // Erste Nutzung - setze isGameStarted auf true
                _gameState.value = GameState(
                    isGameStarted = true,
                    diceCount = _configuration.value.diceCount
                )
            }
        }
    }

    private fun saveCurrentSession() {
        viewModelScope.launch {
            val state = _gameState.value
            val session = GameSessionEntity(
                id = currentSessionId ?: 0,
                players = state.players.map { it.toSessionPlayer() },
                currentPlayerIndex = state.currentPlayerIndex,
                isGameStarted = state.isGameStarted,
                completedPlayerIds = state.completedPlayerIds,
                lastModified = System.currentTimeMillis()
            )
            if (currentSessionId == null) {
                currentSessionId = sessionDao.insertSession(session)
            } else {
                sessionDao.updateSession(session)
            }
        }
    }

    fun addPlayerFromEntity(entity: PlayerEntity) {
        val state = _gameState.value
        val maxRounds = state.players.maxOfOrNull { it.roundHistory.size } ?: 0
        val activePlayers = state.players.filter { it.id !in state.completedPlayerIds }

        // Neue Spieler brauchen maxRounds + 1 Runden (sie müssen die aktuelle Runde auch spielen)
        val roundsNeeded = if (state.isGameStarted && maxRounds >= 0) {
            // Wenn Spieler schon dran waren, braucht der neue Spieler alle gespielten Runden + die aktuelle
            if (activePlayers.isNotEmpty()) maxRounds + 1 else maxRounds
        } else {
            0
        }

        val newPlayer = Player(
            id = state.players.size,
            name = entity.name,
            dbId = entity.id,
            roundsToPlay = roundsNeeded,
            isActive = activePlayers.isEmpty() // Wenn kein aktiver Spieler existiert, wird dieser aktiv
        )

        _gameState.update { currentState ->
            val updatedPlayers = if (activePlayers.isEmpty()) {
                // Wenn kein aktiver Spieler, setze alle auf inaktiv und neuen auf aktiv
                currentState.players.map { it.copy(isActive = false) } + newPlayer
            } else {
                currentState.players + newPlayer
            }
            currentState.copy(
                players = updatedPlayers,
                currentPlayerIndex = if (activePlayers.isEmpty()) updatedPlayers.size - 1 else currentState.currentPlayerIndex
            )
        }
        saveCurrentSession()
    }

    fun addPlayer(name: String) {
        viewModelScope.launch {
            // Prüfe ob Spieler bereits in DB existiert
            val existingPlayer = playerDao.getPlayerByName(name)
            if (existingPlayer != null) {
                addPlayerFromEntity(existingPlayer)
            } else {
                // Erstelle neuen Spieler in DB
                val newEntity = PlayerEntity(name = name)
                val id = playerDao.insertPlayer(newEntity)
                val insertedPlayer = playerDao.getPlayerById(id)
                if (insertedPlayer != null) {
                    addPlayerFromEntity(insertedPlayer)
                }
            }
        }
    }

    fun removePlayer(player: Player) {
        val wasActive = player.isActive

        _gameState.update { state ->
            val newPlayers = state.players.filter { it.id != player.id }

            // Passe currentPlayerIndex an falls nötig
            val newCurrentIndex = when {
                newPlayers.isEmpty() -> 0
                state.currentPlayerIndex >= newPlayers.size -> 0
                else -> state.currentPlayerIndex
            }

            // Entferne die Player ID aus completedPlayerIds
            val newCompletedIds = state.completedPlayerIds.filter { id ->
                newPlayers.any { p -> p.id == id }
            }.toSet()

            state.copy(
                players = newPlayers,
                currentPlayerIndex = newCurrentIndex,
                completedPlayerIds = newCompletedIds
            )
        }

        saveCurrentSession()

        // Wenn der entfernte Spieler aktiv war, aktiviere den nächsten
        if (wasActive && _gameState.value.players.isNotEmpty()) {
            _gameState.update { state ->
                val updatedPlayers = state.players.mapIndexed { index, p ->
                    p.copy(isActive = index == state.currentPlayerIndex)
                }
                state.copy(players = updatedPlayers)
            }
            saveCurrentSession()
        }
    }

    fun deletePlayerFromDatabase(playerEntity: PlayerEntity) {
        viewModelScope.launch {
            // Entferne Spieler auch aus aktuellem Spiel falls vorhanden
            _gameState.value.players.find { it.dbId == playerEntity.id }?.let { player ->
                removePlayer(player)
            }
            // Lösche aus Datenbank
            playerDao.deletePlayer(playerEntity)
        }
    }

    fun startGame() {
        if (_gameState.value.players.isEmpty()) return

        _gameState.update { state ->
            val updatedPlayers = state.players.mapIndexed { index, player ->
                player.copy(
                    isActive = index == 0,
                    totalScore = 0,
                    currentRoundScore = 0
                )
            }
            state.copy(
                players = updatedPlayers,
                currentPlayerIndex = 0,
                isGameStarted = true,
                selectedDice = emptyList()
            )
        }
        saveCurrentSession()
    }

    fun selectDice(diceValue: Int) {
        val currentDice = _gameState.value.selectedDice
        val diceCount = _gameState.value.diceCount

        // Max diceCount Würfel pro Wurf
        if (currentDice.size >= diceCount) return

        val newDice = currentDice + diceValue
        _gameState.update { it.copy(selectedDice = newDice) }

        // Automatisch auswerten wenn alle Würfel gewählt
        if (newDice.size == diceCount) {
            evaluateDiceRoll(newDice)
        }
    }

    private fun evaluateDiceRoll(dice: List<Int>) {
        val currentPlayer = _gameState.value.currentPlayer ?: return

        android.util.Log.d("GameVM", "=== DICE ROLL: ${dice.joinToString("/")} by Player ${currentPlayer.id} ===")

        // Würfelwurf speichern
        val diceRoll = DiceRoll(
            dice = dice,
            playerName = currentPlayer.name
        )

        _gameState.update { state ->
            val updatedPlayers = state.players.map { player ->
                if (player.isActive) {
                    player.allDiceRolls.add(diceRoll)
                    player
                } else {
                    player
                }
            }
            state.copy(players = updatedPlayers)
        }

        // Hole aktive NextRoll Modifikatoren für aktuellen Spieler
        val nextRollModifiersToApply = _gameState.value.activeModifiers.filter {
            it.target is ActionTarget.NextRoll && it.targetPlayerId == currentPlayer.id
        }
        android.util.Log.d("GameVM", "Active modifiers: ${_gameState.value.activeModifiers.size}")
        _gameState.value.activeModifiers.forEach { mod ->
            android.util.Log.d("GameVM", "  - ${mod.target::class.simpleName} for player ${mod.targetPlayerId}: ${mod.effect}")
        }
        android.util.Log.d("GameVM", "NextRoll modifiers to apply: ${nextRollModifiersToApply.size}")

        // RuleEngine verwenden
        val ruleEngine = RuleEngine(_configuration.value.rules)
        android.util.Log.d("GameVM", "Total rules configured: ${_configuration.value.rules.size}")
        val matchingRules = ruleEngine.findMatchingRules(dice, currentPlayer.totalScore, currentPlayer.currentRoundScore)
        android.util.Log.d("GameVM", "Matching rules: ${matchingRules.size}")
        matchingRules.forEach { rule ->
            android.util.Log.d("GameVM", "  - Rule: ${rule.name} (${rule.actions.size} actions)")
        }
        val actions = ruleEngine.collectActions(matchingRules)
        android.util.Log.d("GameVM", "Total actions: ${actions.size}")

        val nextPlayerIndex = (_gameState.value.currentPlayerIndex + 1) % _gameState.value.players.size
        val nextPlayerId = _gameState.value.players.getOrNull(nextPlayerIndex)?.id ?: 0

        val actionGroups = ruleEngine.separateActionsByTarget(actions, currentPlayer.id, nextPlayerId)
        android.util.Log.d("GameVM", "Action groups - CurrentRoll: ${actionGroups.currentRoll.size}, NextRoll: ${actionGroups.nextRollModifiers.size}")

        // Wenn keine CurrentRoll/CurrentPlayer Effekte - normale Punkte addieren
        if (actionGroups.currentRoll.isEmpty() && actionGroups.currentPlayer.isEmpty()) {
            val basePoints = dice.sum()

            // Prüfe ob neue NextRoll Modifiers auch auf den aktuellen Wurf angewendet werden sollen
            val newModifiersWithApplyNow = actionGroups.nextRollModifiers.filter {
                (it.target as? ActionTarget.NextRoll)?.applyToTriggeringRoll == true
            }

            // Wende NextRoll Modifikatoren NUR an wenn KEINE neuen NextRoll Modifier hinzugefügt werden
            // ODER wenn neue Modifier auch auf aktuellen Wurf angewendet werden sollen
            val shouldApplyOldModifiers = actionGroups.nextRollModifiers.isEmpty() || newModifiersWithApplyNow.isNotEmpty()
            var multiplier = 1

            // Alte Modifier anwenden
            if (shouldApplyOldModifiers) {
                for (modifier in nextRollModifiersToApply) {
                    when (modifier.effect) {
                        is ActionEffect.MultiplyPoints -> multiplier *= (modifier.effect as ActionEffect.MultiplyPoints).multiplier
                        else -> {}
                    }
                }
            }

            // Neue Modifier die auch auf aktuellen Wurf angewendet werden
            for (modifier in newModifiersWithApplyNow) {
                when (modifier.effect) {
                    is ActionEffect.MultiplyPoints -> multiplier *= (modifier.effect as ActionEffect.MultiplyPoints).multiplier
                    else -> {}
                }
            }

            val points = basePoints * multiplier
            addPointsToCurrentRound(points)

            // Entferne Modifier NUR wenn sie angewendet wurden, sonst füge neue hinzu
            _gameState.update { state ->
                val newModifiers = if (shouldApplyOldModifiers) {
                    // Alte Modifier wurden angewendet - entferne sie, füge neue hinzu
                    state.activeModifiers.filterNot { it in nextRollModifiersToApply } +
                        actionGroups.nextRollModifiers + actionGroups.nextPlayerModifiers
                } else {
                    // Modifier wurden NICHT angewendet - behalte sie und füge neue hinzu
                    state.activeModifiers + actionGroups.nextRollModifiers + actionGroups.nextPlayerModifiers
                }
                android.util.Log.d("GameVM", "Updated modifiers: old=${state.activeModifiers.size}, applied=${if(shouldApplyOldModifiers) nextRollModifiersToApply.size else 0}, added=${actionGroups.nextRollModifiers.size + actionGroups.nextPlayerModifiers.size}, new=${newModifiers.size}")
                newModifiers.forEach { mod ->
                    android.util.Log.d("GameVM", "  Stored modifier: ${mod.target::class.simpleName} for player ${mod.targetPlayerId}: ${mod.effect}")
                }
                state.copy(
                    currentRoundDiceHistory = state.currentRoundDiceHistory + listOf(dice),
                    activeModifiers = newModifiers
                )
            }
        } else {
            // Führe Effekte aus und speichere neue Modifikatoren
            // WICHTIG: Entferne NextRoll Modifier auch wenn Regeln matchen
            applyActionEffects(actionGroups, dice, nextRollModifiersToApply)
        }

        // Würfelauswahl zurücksetzen
        _gameState.update { it.copy(selectedDice = emptyList()) }
    }

    private fun applyActionEffects(actionGroups: ActionGroups, dice: List<Int>, appliedNextRollModifiers: List<ActiveModifier>) {
        android.util.Log.d("GameVM", "=== APPLY ACTION EFFECTS ===")
        android.util.Log.d("GameVM", "Applied NextRoll modifiers: ${appliedNextRollModifiers.size}")

        var shouldResetPoints = false
        var shouldEndTurn = false
        var basePoints = dice.sum()
        var multiplier = 1

        // Wende NextRoll Modifikatoren an (falls vorhanden)
        for (modifier in appliedNextRollModifiers) {
            android.util.Log.d("GameVM", "Applying NextRoll modifier: ${modifier.effect}")
            when (modifier.effect) {
                is ActionEffect.MultiplyPoints -> {
                    val mult = (modifier.effect as ActionEffect.MultiplyPoints).multiplier
                    multiplier *= mult
                    android.util.Log.d("GameVM", "  Multiplier now: $multiplier")
                }
                else -> {}
            }
        }

        // CurrentRoll Effekte
        android.util.Log.d("GameVM", "Processing ${actionGroups.currentRoll.size} CurrentRoll effects")
        var showMessage: String? = null
        var messageRequiresConfirmation = false
        var shouldLoseGame = false
        var shouldWinGame = false
        var useRollValueAsPoints = false
        var shouldCollectSnakeEyes = false

        for (effect in actionGroups.currentRoll) {
            android.util.Log.d("GameVM", "CurrentRoll effect: $effect")
            when (effect) {
                is ActionEffect.ResetPoints -> {
                    shouldResetPoints = true
                }
                is ActionEffect.EndTurn -> shouldEndTurn = true
                is ActionEffect.CollectSnakeEyes -> {
                    shouldCollectSnakeEyes = true
                    shouldEndTurn = true
                }
                is ActionEffect.MultiplyPoints -> {
                    multiplier *= effect.multiplier
                    android.util.Log.d("GameVM", "  Multiplier now: $multiplier")
                }
                is ActionEffect.AddPoints -> basePoints += effect.points
                is ActionEffect.SubtractPoints -> basePoints -= effect.points
                is ActionEffect.LoseGame -> {
                    shouldLoseGame = true
                    shouldResetPoints = true
                    shouldEndTurn = true
                }
                is ActionEffect.WinGame -> {
                    shouldWinGame = true
                    // shouldEndTurn NICHT setzen - WinGame hat eigene Behandlung
                    break // WinGame beendet sofort alle weiteren Effects
                }
                is ActionEffect.SetToRollValue -> {
                    useRollValueAsPoints = true
                }
                is ActionEffect.ShowMessage -> {
                    // Nur die erste (höchste Priorität) Nachricht anzeigen
                    if (showMessage == null) {
                        showMessage = effect.message
                        messageRequiresConfirmation = effect.requireConfirmation
                    }
                }
                else -> {}
            }
        }

        val finalPoints = basePoints * multiplier
        android.util.Log.d("GameVM", "Base: $basePoints, Multiplier: $multiplier, Final: $finalPoints")

        _gameState.update { state ->
            var updatedState = state
            val updatedPlayers = state.players.map { player ->
                if (player.isActive) {
                    var newPlayer = player

                    if (shouldCollectSnakeEyes) {
                        // Schlangenauge sammeln: Zähle +1, setze Punkte zurück, beende Zug
                        newPlayer = newPlayer.copy(
                            snakeEyesCount = newPlayer.snakeEyesCount + 1,
                            currentRoundScore = 0
                        )
                    } else if (shouldWinGame) {
                        // Bei WinGame: Setze Spieler auf WinningScore oder darüber und markiere als completed
                        val winningScore = _configuration.value.winningScore
                        val targetScore = maxOf(winningScore, newPlayer.totalScore + newPlayer.currentRoundScore)
                        val pointsToAdd = targetScore - newPlayer.totalScore
                        // Füge RoundResult mit den Punkten hinzu die zum Sieg führen
                        newPlayer.roundHistory.add(RoundResult(pointsToAdd, false, false))
                        newPlayer = newPlayer.copy(
                            totalScore = targetScore,
                            currentRoundScore = 0,
                            winningRound = newPlayer.roundHistory.size,
                            winningScore = targetScore
                        )
                        // Markiere Spieler als completed (hat gewonnen)
                        updatedState = updatedState.copy(
                            completedPlayerIds = updatedState.completedPlayerIds + newPlayer.id
                        )
                    } else if (shouldResetPoints) {
                        // Reset current round score
                        newPlayer = newPlayer.copy(currentRoundScore = 0)
                        if (shouldLoseGame) {
                            // Bei LoseGame: Spieler eliminieren
                            newPlayer = newPlayer.copy(
                                totalScore = 0,
                                currentRoundScore = 0,
                                isEliminated = true
                            )
                        }
                    } else {
                        // Normale Berechnung: Punkte addieren
                        val points = basePoints * multiplier
                        newPlayer = newPlayer.copy(currentRoundScore = newPlayer.currentRoundScore + points)
                    }

                    // SetToRollValue überschreibt currentRoundScore unabhängig von anderen Effekten
                    if (useRollValueAsPoints) {
                        newPlayer = newPlayer.copy(currentRoundScore = dice.sum())
                    }

                    newPlayer
                } else {
                    player
                }
            }

            // Berechne neue Modifikatoren
            val newModifiers = state.activeModifiers.filterNot { it in appliedNextRollModifiers } + actionGroups.nextRollModifiers + actionGroups.nextPlayerModifiers
            android.util.Log.d("GameVM", "Old modifiers: ${state.activeModifiers.size}, Removed: ${appliedNextRollModifiers.size}, Added: ${actionGroups.nextRollModifiers.size + actionGroups.nextPlayerModifiers.size}, New total: ${newModifiers.size}")
            newModifiers.forEach { mod ->
                android.util.Log.d("GameVM", "  New modifier: ${mod.target::class.simpleName} for player ${mod.targetPlayerId}: ${mod.effect}")
            }

            // Berechne ob Reset wegen 1 oder Schlangenauge
            val hasOne = dice.contains(1) && !(dice.size == 2 && dice.all { it == 1 })
            val isSnakeEyes = dice.size == 2 && dice.all { it == 1 }

            updatedState = updatedState.copy(
                players = updatedPlayers,
                currentRoundDiceHistory = state.currentRoundDiceHistory + listOf(dice),
                undoneRolls = emptyList(),  // Redo-History löschen bei neuem Wurf
                // Entferne angewendete NextRoll Modifier und füge neue hinzu
                activeModifiers = newModifiers,
                showMessage = showMessage,
                messageRequiresConfirmation = messageRequiresConfirmation,
                pendingEndTurn = shouldEndTurn && showMessage != null,  // Merke EndTurn wenn Nachricht angezeigt wird
                pendingResetPoints = shouldResetPoints && showMessage != null,  // Merke ResetPoints wenn Nachricht angezeigt wird
                pendingResetIsOne = hasOne && shouldResetPoints && showMessage != null,
                pendingResetIsSnakeEyes = isSnakeEyes && shouldResetPoints && showMessage != null
            )

            updatedState
        }

        // WinGame hat höchste Priorität - IMMER sofort ausführen
        if (shouldWinGame) {
            // WinGame: Zug ist bereits beendet (Score gesetzt, RoundResult hinzugefügt), nur nextPlayer
            nextPlayer()
        } else if (showMessage != null) {
            // Nachricht wird angezeigt, closeMessageDialog() wird die Aktion später ausführen
            // pendingEndTurn ist bereits gesetzt wenn shouldEndTurn = true
        } else if (shouldCollectSnakeEyes) {
            // CollectSnakeEyes: Zug beenden mit isSnakeEyes Flag
            stopRoundWithFlags(isSnakeEyes = true)
        } else if (shouldResetPoints) {
            val hasOne = dice.contains(1) && !(dice.size == 2 && dice.all { it == 1 })
            val isSnakeEyes = dice.size == 2 && dice.all { it == 1 }
            loseRound(isOne = hasOne, isSnakeEyes = isSnakeEyes)
        } else if (shouldEndTurn) {
            // EndTurn: Punkte speichern wie beim Stop-Button
            stopRound()
        }
    }

    fun closeSnakeEyesDialog() {
        _gameState.update { it.copy(showSnakeEyes = false) }
        loseRound(isSnakeEyes = true)
    }

    private fun addPointsToCurrentRound(points: Int) {
        _gameState.update { state ->
            val updatedPlayers = state.players.map { player ->
                if (player.isActive) {
                    val newRoundScore = player.currentRoundScore + points
                    player.copy(currentRoundScore = newRoundScore)
                } else {
                    player
                }
            }

            state.copy(players = updatedPlayers)
        }
    }

    fun closeWarning88Dialog() {
        _gameState.update { it.copy(showWarning88 = false) }
    }

    fun closeMessageDialog() {
        val wasPendingEndTurn = _gameState.value.pendingEndTurn
        val wasPendingResetPoints = _gameState.value.pendingResetPoints
        val isOne = _gameState.value.pendingResetIsOne
        val isSnakeEyes = _gameState.value.pendingResetIsSnakeEyes

        _gameState.update {
            it.copy(
                showMessage = null,
                messageRequiresConfirmation = false,
                pendingEndTurn = false,
                pendingResetPoints = false,
                pendingResetIsOne = false,
                pendingResetIsSnakeEyes = false
            )
        }

        // Wenn ResetPoints pending war, jetzt ausführen (hat Vorrang vor EndTurn)
        if (wasPendingResetPoints) {
            loseRound(isOne = isOne, isSnakeEyes = isSnakeEyes)
        }
        // Wenn EndTurn pending war, jetzt ausführen
        else if (wasPendingEndTurn) {
            stopRound()
        }
    }

    fun undoLastDice() {
        _gameState.update { state ->
            // Wenn gerade Würfel ausgewählt werden
            if (state.selectedDice.isNotEmpty()) {
                state.copy(
                    selectedDice = state.selectedDice.dropLast(1),
                    undoneRolls = emptyList()  // Redo-History löschen bei neuer Aktion
                )
            }
            // Wenn der letzte Wurf rückgängig gemacht werden soll
            else if (state.currentRoundDiceHistory.isNotEmpty()) {
                val lastDiceRoll = state.currentRoundDiceHistory.last()
                val pointsToRemove = lastDiceRoll.sum()

                val updatedPlayers = state.players.map { player ->
                    if (player.isActive) {
                        // Entferne den letzten DiceRoll
                        if (player.allDiceRolls.isNotEmpty()) {
                            player.allDiceRolls.removeAt(player.allDiceRolls.size - 1)
                        }
                        player.copy(currentRoundScore = (player.currentRoundScore - pointsToRemove).coerceAtLeast(0))
                    } else {
                        player
                    }
                }

                state.copy(
                    players = updatedPlayers,
                    currentRoundDiceHistory = state.currentRoundDiceHistory.dropLast(1),
                    undoneRolls = state.undoneRolls + listOf(lastDiceRoll)  // Für Redo speichern
                )
            } else {
                state
            }
        }
    }

    fun redoLastDice() {
        _gameState.update { state ->
            if (state.undoneRolls.isNotEmpty()) {
                val rollToRedo = state.undoneRolls.last()
                val pointsToAdd = rollToRedo.sum()

                val updatedPlayers = state.players.map { player ->
                    if (player.isActive) {
                        // Füge den DiceRoll wieder hinzu
                        val diceRoll = DiceRoll(
                            dice = rollToRedo,
                            playerName = player.name
                        )
                        player.allDiceRolls.add(diceRoll)
                        player.copy(currentRoundScore = player.currentRoundScore + pointsToAdd)
                    } else {
                        player
                    }
                }

                state.copy(
                    players = updatedPlayers,
                    currentRoundDiceHistory = state.currentRoundDiceHistory + listOf(rollToRedo),
                    undoneRolls = state.undoneRolls.dropLast(1)
                )
            } else {
                state
            }
        }
    }

    private fun loseRound(isOne: Boolean = false, isSnakeEyes: Boolean = false) {
        _gameState.update { state ->
            val updatedPlayers = state.players.map { player ->
                if (player.isActive) {
                    player.roundHistory.add(RoundResult(0, isOne, isSnakeEyes))
                    val newRoundsToPlay = (player.roundsToPlay - 1).coerceAtLeast(0)
                    player.copy(currentRoundScore = 0, roundsToPlay = newRoundsToPlay)
                } else {
                    player
                }
            }
            // Rollback: Alle in dieser Runde hinzugefügten Modifiers entfernen
            android.util.Log.d("GameVM", "loseRound: Rolling back modifiers from ${state.activeModifiers.size} to ${state.modifiersAtRoundStart.size}")
            state.copy(
                players = updatedPlayers,
                currentRoundDiceHistory = emptyList(),
                activeModifiers = state.modifiersAtRoundStart  // Rollback auf Rundenbeginn
                // showMessage und messageRequiresConfirmation NICHT löschen - könnte von Regel gesetzt sein
            )
        }
        nextPlayer()
    }

    fun stopRound() {
        stopRoundWithFlags()
    }

    private fun stopRoundWithFlags(isOne: Boolean = false, isSnakeEyes: Boolean = false) {
        // Punkte der Runde zum Gesamtscore hinzufügen
        _gameState.update { state ->
            var newCompletedPlayerIds = state.completedPlayerIds

            val updatedPlayers = state.players.map { player ->
                if (player.isActive) {
                    val newTotalScore = player.totalScore + player.currentRoundScore
                    player.roundHistory.add(RoundResult(player.currentRoundScore, isOne, isSnakeEyes))
                    val newRoundsToPlay = (player.roundsToPlay - 1).coerceAtLeast(0)

                    // Wenn winningScore erreicht und noch nicht completed, speichere Runde und Score
                    val winningScore = _configuration.value.winningScore
                    val updatedWinningRound = if (newTotalScore >= winningScore && player.id !in state.completedPlayerIds && player.winningRound == null) {
                        player.roundHistory.size  // Rundennummer (1-basiert)
                    } else {
                        player.winningRound
                    }

                    val updatedWinningScore = if (newTotalScore >= winningScore && player.id !in state.completedPlayerIds && player.winningScore == null) {
                        newTotalScore
                    } else {
                        player.winningScore
                    }

                    // Wenn Spieler gerade gewonnen hat, füge ihn zu completedPlayerIds hinzu
                    if (updatedWinningScore != null && player.winningScore == null) {
                        newCompletedPlayerIds = newCompletedPlayerIds + player.id
                    }

                    player.copy(
                        totalScore = newTotalScore,
                        currentRoundScore = 0,
                        roundsToPlay = newRoundsToPlay,
                        winningRound = updatedWinningRound,
                        winningScore = updatedWinningScore
                    )
                } else {
                    player
                }
            }

            state.copy(
                players = updatedPlayers,
                completedPlayerIds = newCompletedPlayerIds,
                currentRoundDiceHistory = emptyList(),
                showMessage = null,
                messageRequiresConfirmation = false
            )
        }

        saveCurrentSession()
        nextPlayer()
    }

    fun endGame() {
        // Berechne Platzierungen basierend auf totalScore
        _gameState.update { state ->
            val sortedPlayers = state.players.sortedByDescending { it.totalScore }

            // Markiere Top 3 als completed
            val top3Ids = sortedPlayers.take(3).map { it.id }.toSet()

            state.copy(
                winner = sortedPlayers.firstOrNull(),  // Zeige Gewinner-Dialog
                completedPlayerIds = top3Ids
            )
        }
        // Note: Eternal scores werden in resetGameSamePlayers/resetGameNewPlayers gespeichert
    }

    fun continueAfterWinner() {
        _gameState.update { it.copy(winner = null) }
        nextPlayer()
    }

    private fun nextPlayer() {
        _gameState.update { state ->
            if (state.players.isEmpty()) return@update state

            val currentPlayer = state.players.getOrNull(state.currentPlayerIndex)

            // Wenn aktueller Spieler noch Runden aufholen muss, bleibt er dran
            if (currentPlayer != null && currentPlayer.roundsToPlay > 0) {
                val updatedPlayers = state.players.mapIndexed { index, player ->
                    player.copy(isActive = index == state.currentPlayerIndex)
                }
                return@update state.copy(
                    players = updatedPlayers,
                    selectedDice = emptyList(),
                    currentRoundDiceHistory = emptyList(),
                    showMessage = null,
                    messageRequiresConfirmation = false
                )
            }

            // Sonst gehe zum nächsten Spieler (überspringe completed und eliminated Spieler)
            var attempts = 0
            var nextIndex = (state.currentPlayerIndex + 1) % state.players.size

            // Finde den nächsten Spieler der nicht completed, eliminated oder bereits gewonnen hat
            while (attempts < state.players.size) {
                val nextPlayer = state.players[nextIndex]
                if (nextPlayer.id !in state.completedPlayerIds && !nextPlayer.isEliminated && nextPlayer.winningScore == null) {
                    break
                }
                nextIndex = (nextIndex + 1) % state.players.size
                attempts++
            }

            // Wenn alle Spieler completed oder eliminated sind, bleibt der Index wie er ist
            if (attempts >= state.players.size) {
                return@update state.copy(
                    selectedDice = emptyList(),
                    currentRoundDiceHistory = emptyList(),
                    showMessage = null,
                    messageRequiresConfirmation = false
                )
            }

            // Hole NextPlayer Modifiers für den nächsten Spieler
            val nextPlayerId = state.players[nextIndex].id
            val nextPlayerModifiers = state.activeModifiers.filter {
                it.target is ActionTarget.NextPlayer && it.targetPlayerId == nextPlayerId
            }

            android.util.Log.d("GameVM", "NextPlayer modifiers for player $nextPlayerId: ${nextPlayerModifiers.size}")

            // Wende NextPlayer Modifiers an
            var newCompletedPlayerIds = state.completedPlayerIds
            val updatedPlayers = state.players.mapIndexed { index, player ->
                val isNextPlayer = index == nextIndex
                var updatedPlayer = player.copy(isActive = isNextPlayer)

                if (isNextPlayer && nextPlayerModifiers.isNotEmpty()) {
                    // Wende alle NextPlayer Effekte auf den nächsten Spieler an
                    for (modifier in nextPlayerModifiers) {
                        android.util.Log.d("GameVM", "Applying NextPlayer effect: ${modifier.effect}")
                        updatedPlayer = when (modifier.effect) {
                            is ActionEffect.LoseGame -> {
                                android.util.Log.d("GameVM", "Eliminating player ${updatedPlayer.id}")
                                updatedPlayer.copy(
                                    totalScore = 0,
                                    currentRoundScore = 0,
                                    isEliminated = true
                                )
                            }
                            is ActionEffect.WinGame -> {
                                val winningScore = _configuration.value.winningScore
                                val targetScore = maxOf(winningScore, updatedPlayer.totalScore)
                                val pointsToAdd = targetScore - updatedPlayer.totalScore
                                // Füge RoundResult hinzu (für Gewinn-Anzeige)
                                updatedPlayer.roundHistory.add(RoundResult(pointsToAdd, false, false))
                                // Markiere Spieler als Gewinner
                                newCompletedPlayerIds = newCompletedPlayerIds + updatedPlayer.id
                                updatedPlayer.copy(
                                    totalScore = targetScore,
                                    currentRoundScore = 0,
                                    winningRound = updatedPlayer.roundHistory.size,
                                    winningScore = targetScore
                                )
                            }
                            else -> updatedPlayer
                        }
                    }
                }

                updatedPlayer
            }

            // Entferne angewendete NextPlayer Modifiers
            val newModifiers = state.activeModifiers.filterNot { it in nextPlayerModifiers }
            android.util.Log.d("GameVM", "Removed ${nextPlayerModifiers.size} NextPlayer modifiers, remaining: ${newModifiers.size}")

            state.copy(
                players = updatedPlayers,
                currentPlayerIndex = nextIndex,
                completedPlayerIds = newCompletedPlayerIds,
                selectedDice = emptyList(),
                currentRoundDiceHistory = emptyList(),
                activeModifiers = newModifiers,
                modifiersAtRoundStart = newModifiers,  // Snapshot für Rollback
                showMessage = null,
                messageRequiresConfirmation = false
            )
        }
        saveCurrentSession()
    }

    fun resetGameSamePlayers() {
        // Spieler-Statistiken in DB speichern vor dem Reset
        viewModelScope.launch {
            savePlayerStats()
        }

        _gameState.update { state ->
            val resetPlayers = state.players.map {
                it.copy(
                    totalScore = 0,
                    currentRoundScore = 0,
                    isActive = false,
                    roundHistory = mutableListOf(),
                    snakeEyesCount = 0,
                    allDiceRolls = mutableListOf(),
                    roundsToPlay = 0,
                    winningRound = null,
                    winningScore = null,
                    isEliminated = false  // Reset isEliminated
                )
            }
            val updatedPlayers = if (resetPlayers.isNotEmpty()) {
                resetPlayers.mapIndexed { index, player ->
                    player.copy(isActive = index == 0)
                }
            } else {
                resetPlayers
            }
            state.copy(
                players = updatedPlayers,
                currentPlayerIndex = 0,
                isGameStarted = true,
                selectedDice = emptyList(),
                showSnakeEyes = false,
                showWarning88 = false,
                winner = null,
                completedPlayerIds = emptySet(),
                activeModifiers = emptyList(),  // Lösche alle Modifiers
                modifiersAtRoundStart = emptyList(),  // Lösche Snapshot
                currentRoundDiceHistory = emptyList(),  // Lösche Wurf-Historie
                showMessage = null,  // Lösche Nachrichten
                messageRequiresConfirmation = false
            )
        }
        saveCurrentSession()
    }

    fun resetGameNewPlayers() {
        // Spieler-Statistiken in DB speichern vor dem Reset
        viewModelScope.launch {
            savePlayerStats()
        }

        _gameState.update { state ->
            state.copy(
                players = emptyList(),
                currentPlayerIndex = 0,
                isGameStarted = true,
                selectedDice = emptyList(),
                showSnakeEyes = false,
                showWarning88 = false,
                winner = null,
                completedPlayerIds = emptySet()
            )
        }
        saveCurrentSession()
    }

    private suspend fun savePlayerStats() {
        val players = _gameState.value.players
        if (players.isEmpty()) return

        // Sortiere Spieler nach Punkten für Platzierungen
        val sortedPlayers = players.sortedByDescending { it.totalScore }

        sortedPlayers.forEach { player ->
            player.dbId?.let { dbId ->
                val entity = playerDao.getPlayerById(dbId)
                entity?.let {
                    val placement = sortedPlayers.indexOf(player)
                    val eternalScorePoints = when (placement) {
                        0 -> 3  // 1. Platz: 3 Punkte
                        1 -> 2  // 2. Platz: 2 Punkte
                        2 -> 1  // 3. Platz: 1 Punkt
                        else -> 0
                    }

                    // Berechne Würfelverteilung (1-6)
                    val newDiceDistribution = mutableMapOf<Int, Int>()
                    for (i in 1..6) {
                        val oldCount = it.diceDistribution[i] ?: 0
                        val newCount = player.allDiceRolls.count { roll -> roll.dice.contains(i) }
                        newDiceDistribution[i] = oldCount + newCount
                    }

                    // Berechne Kombinationen
                    val newCombinationCounts = it.combinationCounts.toMutableMap()
                    player.allDiceRolls.forEach { roll ->
                        val key = roll.dice.sorted().joinToString("-")
                        newCombinationCounts[key] = (newCombinationCounts[key] ?: 0) + 1
                    }

                    // Sammle Stop-Scores und Runden
                    val newStopScores = it.stopScores.toMutableList()
                    val newStopRounds = it.stopRounds.toMutableList()
                    player.roundHistory.forEachIndexed { index, result ->
                        // Nur Runden wo Spieler gestoppt hat (Punkte > 0 und nicht durch 1 verloren)
                        if (result.points > 0 && !result.lostByOne && !result.lostBySnakeEyes) {
                            newStopScores.add(result.points)
                            newStopRounds.add(index + 1) // 1-basiert
                        }
                    }

                    val updatedEntity = it.copy(
                        totalGamesPlayed = it.totalGamesPlayed + 1,
                        firstPlaceCount = it.firstPlaceCount + if (placement == 0) 1 else 0,
                        secondPlaceCount = it.secondPlaceCount + if (placement == 1) 1 else 0,
                        thirdPlaceCount = it.thirdPlaceCount + if (placement == 2) 1 else 0,
                        eternalScore = it.eternalScore + eternalScorePoints,
                        totalDiceRolls = it.totalDiceRolls + player.allDiceRolls.size,
                        totalOnesRolled = it.totalOnesRolled + player.allDiceRolls.count { roll -> roll.hasOne },
                        totalSnakeEyes = it.totalSnakeEyes + player.snakeEyesCount,
                        totalDiceEyes = it.totalDiceEyes + player.allDiceRolls.sumOf { roll -> roll.total },
                        diceDistribution = newDiceDistribution,
                        combinationCounts = newCombinationCounts,
                        stopScores = newStopScores,
                        stopRounds = newStopRounds,
                        lastPlayed = System.currentTimeMillis()
                    )
                    playerDao.updatePlayer(updatedEntity)
                }
            }
        }
    }

    fun getGameStats(): GameStats {
        val allRolls = _gameState.value.players.flatMap { it.allDiceRolls }
        return GameStats(
            totalRolls = allRolls.size,
            snakeEyesCount = allRolls.count { it.isSnakeEyes },
            oneCount = allRolls.count { it.hasOne && !it.isSnakeEyes },
            diceDistribution = (1..6).associateWith { value ->
                allRolls.count { it.dice1 == value || it.dice2 == value }
            },
            combinationCounts = allRolls.groupBy { it.dice.sorted().joinToString("-") }
                .mapValues { it.value.size },
            playerStats = _gameState.value.players.associateBy(
                { it.name },
                { PlayerStats(
                    totalRolls = it.allDiceRolls.size,
                    snakeEyes = it.snakeEyesCount,
                    totalOnes = it.allDiceRolls.count { roll -> roll.hasOne && !roll.isSnakeEyes },
                    totalScore = it.totalScore
                )}
            )
        )
    }

    fun newGame() {
        _gameState.value = GameState(diceCount = _configuration.value.diceCount)
    }
}

data class GameStats(
    val totalRolls: Int,
    val snakeEyesCount: Int,
    val oneCount: Int,
    val diceDistribution: Map<Int, Int>,
    val combinationCounts: Map<String, Int>,
    val playerStats: Map<String, PlayerStats>
)

data class PlayerStats(
    val totalRolls: Int,
    val snakeEyes: Int,
    val totalOnes: Int,
    val totalScore: Int
)
