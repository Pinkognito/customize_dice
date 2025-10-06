package com.example.hundertspiel.data.rules

import com.example.hundertspiel.data.ActiveModifier

class RuleEngine(private val rules: List<DiceRule>) {

    fun findMatchingRules(dice: List<Int>, currentTotalScore: Int = 0, currentRoundScore: Int = 0): List<DiceRule> {
        // Finde alle passenden Regeln und sortiere nach Priorität (höchste zuerst)
        return rules
            .filter { it.enabled }
            .filter { it.trigger.matches(dice, currentTotalScore, currentRoundScore) }
            .sortedByDescending { it.priority }
    }

    fun collectActions(matchingRules: List<DiceRule>): List<RuleAction> {
        val actions = mutableListOf<RuleAction>()
        for (rule in matchingRules) {
            actions.addAll(rule.actions)
        }
        return actions
    }

    // Separate Aktionen nach ihrem Ziel (Target)
    fun separateActionsByTarget(
        actions: List<RuleAction>,
        currentPlayerId: Int,
        nextPlayerId: Int
    ): ActionGroups {
        val currentRollActions = mutableListOf<ActionEffect>()
        val nextRollModifiers = mutableListOf<ActiveModifier>()
        val currentPlayerActions = mutableListOf<ActionEffect>()
        val nextPlayerModifiers = mutableListOf<ActiveModifier>()
        val allPlayersActions = mutableListOf<ActionEffect>()

        for (action in actions) {
            when (action.target) {
                is ActionTarget.CurrentRoll -> currentRollActions.add(action.effect)
                is ActionTarget.NextRoll -> nextRollModifiers.add(
                    ActiveModifier(action.target, action.effect, currentPlayerId)
                )
                is ActionTarget.CurrentPlayer -> currentPlayerActions.add(action.effect)
                is ActionTarget.NextPlayer -> nextPlayerModifiers.add(
                    ActiveModifier(action.target, action.effect, nextPlayerId)
                )
                is ActionTarget.AllPlayers -> allPlayersActions.add(action.effect)
            }
        }

        return ActionGroups(
            currentRoll = currentRollActions,
            nextRollModifiers = nextRollModifiers,
            currentPlayer = currentPlayerActions,
            nextPlayerModifiers = nextPlayerModifiers,
            allPlayers = allPlayersActions
        )
    }
}

data class ActionGroups(
    val currentRoll: List<ActionEffect>,
    val nextRollModifiers: List<ActiveModifier>,
    val currentPlayer: List<ActionEffect>,
    val nextPlayerModifiers: List<ActiveModifier>,
    val allPlayers: List<ActionEffect>
)
