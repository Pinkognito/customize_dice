package com.example.hundertspiel.data.rules

import kotlinx.serialization.Serializable

@Serializable
sealed class ActionEffect {
    @Serializable
    data class MultiplyPoints(val multiplier: Int) : ActionEffect()

    @Serializable
    data class AddPoints(val points: Int) : ActionEffect()

    @Serializable
    data class SubtractPoints(val points: Int) : ActionEffect()

    @Serializable
    data class MinRollsRequired(val rolls: Int) : ActionEffect()

    @Serializable
    object ResetPoints : ActionEffect()

    @Serializable
    object DoublePoints : ActionEffect()

    @Serializable
    object SkipTurn : ActionEffect()

    @Serializable
    data class SetPoints(val points: Int) : ActionEffect()

    @Serializable
    object EndTurn : ActionEffect()

    @Serializable
    object LoseGame : ActionEffect()

    @Serializable
    object WinGame : ActionEffect()

    @Serializable
    object SetToRollValue : ActionEffect()

    @Serializable
    data class ShowMessage(
        val message: String,
        val durationMs: Int = 500,  // Standard: 0.5 Sekunden
        val requireConfirmation: Boolean = false
    ) : ActionEffect()

    @Serializable
    object CollectSnakeEyes : ActionEffect()

    fun getDisplayName(): String {
        return when (this) {
            is MultiplyPoints -> "Punkte ×$multiplier"
            is AddPoints -> "Punkte +$points"
            is SubtractPoints -> "Punkte -$points"
            is MinRollsRequired -> "Min. $rolls Würfe"
            is ResetPoints -> "Punkte zurücksetzen"
            is DoublePoints -> "Punkte verdoppeln"
            is SkipTurn -> "Zug überspringen"
            is SetPoints -> "Punkte = $points"
            is EndTurn -> "Zug beenden"
            is LoseGame -> "Spiel verlieren"
            is WinGame -> "Spiel gewinnen"
            is SetToRollValue -> "Rundenpunkte = Wurf"
            is ShowMessage -> if (requireConfirmation) "Nachricht (mit Bestätigung): \"$message\"" else "Nachricht (${durationMs}ms): \"$message\""
            is CollectSnakeEyes -> "Schlangenauge sammeln"
        }
    }

    fun getIcon(): String {
        return when (this) {
            is MultiplyPoints -> "×$multiplier"
            is AddPoints -> "+$points"
            is SubtractPoints -> "-$points"
            is MinRollsRequired -> "🎲$rolls"
            is ResetPoints -> "↺"
            is DoublePoints -> "×2"
            is SkipTurn -> "⏭"
            is SetPoints -> "=$points"
            is EndTurn -> "⏹"
            is LoseGame -> "💀"
            is WinGame -> "🏆"
            is SetToRollValue -> "🎲"
            is ShowMessage -> "💬"
            is CollectSnakeEyes -> "🐍"
        }
    }
}
