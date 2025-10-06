package com.example.hundertspiel.data.rules

import kotlinx.serialization.Serializable

@Serializable
data class RuleAction(
    val target: ActionTarget,
    val effect: ActionEffect
) {
    fun getDisplayName(): String {
        return "${target.getDisplayName()}: ${effect.getDisplayName()}"
    }

    fun getIcon(): String {
        return effect.getIcon()
    }
}

// Legacy compatibility - diese Funktionen konvertieren alte Aktionen zu neuen
@Serializable
sealed class LegacyAction {
    @Serializable
    object ResetCurrentRoundPoints : LegacyAction()

    @Serializable
    object NextPlayer : LegacyAction()

    fun toRuleAction(): RuleAction {
        return when (this) {
            is ResetCurrentRoundPoints -> RuleAction(
                ActionTarget.CurrentRoll,
                ActionEffect.ResetPoints
            )
            is NextPlayer -> RuleAction(
                ActionTarget.CurrentRoll,
                ActionEffect.EndTurn
            )
        }
    }
}
