package com.example.hundertspiel.data

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.*
import kotlinx.serialization.KSerializer
import kotlinx.serialization.descriptors.*
import kotlinx.serialization.encoding.*

@Serializable(with = DiceRoll.Companion.Serializer::class)
data class DiceRoll(
    val dice: List<Int>,
    val playerName: String
) {
    val total: Int get() = dice.sum()
    val isSnakeEyes: Boolean get() = dice.size == 2 && dice.all { it == 1 }
    val hasOne: Boolean get() = dice.contains(1)

    // Abwärtskompatibilität für bestehenden Code
    val dice1: Int get() = dice.getOrElse(0) { 0 }
    val dice2: Int get() = dice.getOrElse(1) { 0 }

    companion object {
        // Custom serializer to handle backward compatibility
        object Serializer : KSerializer<DiceRoll> {
            override val descriptor: SerialDescriptor = buildClassSerialDescriptor("DiceRoll") {
                element<List<Int>>("dice")
                element<String>("playerName")
            }

            override fun serialize(encoder: Encoder, value: DiceRoll) {
                require(encoder is JsonEncoder)
                val obj = buildJsonObject {
                    put("dice", JsonArray(value.dice.map { JsonPrimitive(it) }))
                    put("playerName", JsonPrimitive(value.playerName))
                }
                encoder.encodeJsonElement(obj)
            }

            override fun deserialize(decoder: Decoder): DiceRoll {
                require(decoder is JsonDecoder)
                val element = decoder.decodeJsonElement().jsonObject

                val playerName = element["playerName"]?.jsonPrimitive?.content ?: ""

                // Check if old format (dice1, dice2) or new format (dice)
                val dice = if (element.containsKey("dice")) {
                    // New format: dice is a list
                    element["dice"]?.jsonArray?.map { it.jsonPrimitive.int } ?: emptyList()
                } else if (element.containsKey("dice1") && element.containsKey("dice2")) {
                    // Old format: convert dice1 and dice2 to list
                    val dice1 = element["dice1"]?.jsonPrimitive?.int ?: 0
                    val dice2 = element["dice2"]?.jsonPrimitive?.int ?: 0
                    listOf(dice1, dice2)
                } else {
                    emptyList()
                }

                return DiceRoll(dice, playerName)
            }
        }
    }
}

@Serializable
data class RoundResult(
    val points: Int,
    val lostByOne: Boolean = false,
    val lostBySnakeEyes: Boolean = false
) {
    // Abwärtskompatibilität
    @Deprecated("Use lostByOne instead", ReplaceWith("lostByOne"))
    val isOne: Boolean get() = lostByOne

    @Deprecated("Use lostBySnakeEyes instead", ReplaceWith("lostBySnakeEyes"))
    val isSnakeEyes: Boolean get() = lostBySnakeEyes
}

data class Player(
    val id: Int,
    val name: String,
    val dbId: Long? = null,  // Referenz zur Datenbank-Entity
    var totalScore: Int = 0,
    var currentRoundScore: Int = 0,
    var isActive: Boolean = false,
    var roundHistory: MutableList<RoundResult> = mutableListOf(),
    var snakeEyesCount: Int = 0,
    var allDiceRolls: MutableList<DiceRoll> = mutableListOf(),
    var roundsToPlay: Int = 0,  // Für Spieler die mitten im Spiel hinzukommen
    var winningRound: Int? = null,  // Runde in der 100+ erreicht wurde
    var winningScore: Int? = null,  // Punktzahl mit der 100+ erreicht wurde
    var isEliminated: Boolean = false  // Spieler ist ausgeschieden (LoseGame)
) {
    val displayScore: Int
        get() = totalScore + currentRoundScore
}
