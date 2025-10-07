package com.example.hundertspiel.data

data class GameState(
    val players: List<Player> = emptyList(),
    val currentPlayerIndex: Int = 0,
    val selectedDice: List<Int> = emptyList(),
    val isGameStarted: Boolean = false,
    val showSnakeEyes: Boolean = false,
    val showWarning88: Boolean = false,
    val winner: Player? = null,
    val completedPlayerIds: Set<Int> = emptySet(),  // IDs von Spielern die bereits 100+ Punkte erreicht haben
    val currentRoundDiceHistory: List<List<Int>> = emptyList(),  // Würfellisten der aktuellen Runde für Undo
    val undoneRolls: List<List<Int>> = emptyList(),  // Rückgängig gemachte Würfe für Redo
    val rollHistory: List<RollHistoryEntry> = emptyList(),  // Vollständige History für vollständiges Undo
    val activeModifiers: List<ActiveModifier> = emptyList(),  // Aktive Effekte/Modifikatoren
    val modifiersAtRoundStart: List<ActiveModifier> = emptyList(),  // Modifiers zu Beginn der Runde (für Rollback)
    val minRollsRemaining: Int = 0,  // Verbleibende Pflichtwürfe
    val diceCount: Int = 2,  // Anzahl Würfel pro Wurf (konfigurierbar)
    val showMessage: String? = null,  // Anzuzeigende Nachricht
    val messageRequiresConfirmation: Boolean = false,  // Ob Nachricht Bestätigung benötigt
    val pendingEndTurn: Boolean = false,  // Ob nach Nachricht EndTurn ausgeführt werden soll
    val pendingResetPoints: Boolean = false,  // Ob nach Nachricht ResetPoints ausgeführt werden soll
    val pendingResetIsOne: Boolean = false,  // Ob der Reset wegen einer 1 war
    val pendingResetIsSnakeEyes: Boolean = false  // Ob der Reset wegen Schlangenauge war
) {
    val currentPlayer: Player?
        get() = players.getOrNull(currentPlayerIndex)

    val ranking: List<Player>
        get() = players.sortedByDescending { it.displayScore }

    // Gibt die Platzierung (1st, 2nd, 3rd) basierend auf winningRound und winningScore zurück
    fun getPlayerPlacement(playerId: Int): Int? {
        val completedPlayers = players.filter { it.id in completedPlayerIds && it.winningRound != null }
        if (completedPlayers.isEmpty()) return null

        val sortedCompletedPlayers = completedPlayers.sortedWith(
            compareBy<Player> { it.winningRound ?: Int.MAX_VALUE }
                .thenByDescending { it.winningScore ?: 0 }
        )

        val index = sortedCompletedPlayers.indexOfFirst { it.id == playerId }
        return if (index != -1) index + 1 else null
    }
}
