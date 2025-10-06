package com.example.hundertspiel.data

import com.example.hundertspiel.data.rules.DiceRule
import com.example.hundertspiel.data.rules.getDefaultRules
import kotlinx.serialization.Serializable

@Serializable
data class GameConfiguration(
    val diceCount: Int = 2,
    val winningScore: Int = 100,
    val minDiceValue: Int = 1,
    val maxDiceValue: Int = 6,
    val rules: List<DiceRule> = getDefaultRules(),
    val allowUndo: Boolean = true
) {
    companion object {
        fun default() = GameConfiguration()
    }
}
