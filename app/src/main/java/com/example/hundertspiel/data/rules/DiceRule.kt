package com.example.hundertspiel.data.rules

import kotlinx.serialization.Serializable
import java.util.UUID

@Serializable
data class DiceRule(
    val id: String = UUID.randomUUID().toString(),
    val name: String = "",
    val trigger: DiceTrigger,
    val actions: List<RuleAction>,
    val enabled: Boolean = true,
    val priority: Int = 0  // Höhere Priorität wird zuerst ausgeführt
) {
    fun getDisplayName(): String {
        return if (name.isNotBlank()) name else trigger.getDisplayName()
    }
}

fun getDefaultRules(): List<DiceRule> {
    return listOf(
        DiceRule(
            id = "snake_eyes",
            name = "Schlangenauge",
            trigger = DiceTrigger.Combination(listOf(1, 1)),
            actions = listOf(
                RuleAction(
                    target = ActionTarget.CurrentRoll,
                    effect = ActionEffect.ResetPoints
                ),
                RuleAction(
                    target = ActionTarget.CurrentRoll,
                    effect = ActionEffect.EndTurn
                )
            ),
            priority = 100
        ),
        DiceRule(
            id = "single_one",
            name = "Einzelne 1",
            trigger = DiceTrigger.SingleDice(1),
            actions = listOf(
                RuleAction(
                    target = ActionTarget.CurrentRoll,
                    effect = ActionEffect.ResetPoints
                ),
                RuleAction(
                    target = ActionTarget.CurrentRoll,
                    effect = ActionEffect.EndTurn
                )
            ),
            priority = 90
        )
    )
}
