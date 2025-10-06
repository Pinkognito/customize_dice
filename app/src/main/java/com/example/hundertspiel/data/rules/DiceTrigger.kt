package com.example.hundertspiel.data.rules

import kotlinx.serialization.Serializable

@Serializable
sealed class DiceTrigger {
    @Serializable
    data class SingleDice(val value: Int) : DiceTrigger()

    @Serializable
    data class Combination(val values: List<Int>) : DiceTrigger() {
        // Normalisiert auf sortierte Liste
        val normalized: List<Int>
            get() = values.sorted()
    }

    @Serializable
    data class Sum(val sum: Int) : DiceTrigger()

    @Serializable
    data class TotalScoreReached(val score: Int) : DiceTrigger()

    @Serializable
    object AnyRoll : DiceTrigger()

    fun matches(dice: List<Int>, currentTotalScore: Int = 0, currentRoundScore: Int = 0): Boolean {
        return when (this) {
            is SingleDice -> dice.contains(value)
            is Combination -> {
                // Prüfe ob die Kombination mindestens enthalten ist
                // Jeder Wert in values muss mindestens so oft in dice vorkommen
                values.all { requiredValue ->
                    dice.count { it == requiredValue } >= values.count { it == requiredValue }
                }
            }
            is Sum -> dice.sum() == sum
            is TotalScoreReached -> (currentTotalScore + currentRoundScore + dice.sum()) == score
            is AnyRoll -> true
        }
    }

    fun getDisplayName(): String {
        return when (this) {
            is SingleDice -> "Würfel: $value"
            is Combination -> "Kombination: ${normalized.joinToString("/")}"
            is Sum -> "Summe: $sum"
            is TotalScoreReached -> "Gesamtpunkte: $score"
            is AnyRoll -> "Jeder Wurf"
        }
    }
}
