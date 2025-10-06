package com.example.hundertspiel.data.database

import androidx.room.*
import com.example.hundertspiel.data.GameConfiguration
import com.example.hundertspiel.data.rules.DiceRule
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.serialization.decodeFromString

@Entity(tableName = "game_configurations")
@TypeConverters(ConfigurationConverters::class)
data class ConfigurationEntity(
    @PrimaryKey
    val id: Int = 1, // Immer nur eine Konfiguration
    val diceCount: Int,
    val winningScore: Int,
    val minDiceValue: Int,
    val maxDiceValue: Int,
    val rules: List<DiceRule>,
    val allowUndo: Boolean
)

class ConfigurationConverters {
    private val json = Json { ignoreUnknownKeys = true }

    @TypeConverter
    fun fromRuleList(value: List<DiceRule>): String {
        return json.encodeToString(value)
    }

    @TypeConverter
    fun toRuleList(value: String): List<DiceRule> {
        return try {
            json.decodeFromString(value)
        } catch (e: Exception) {
            emptyList()
        }
    }
}

fun GameConfiguration.toEntity() = ConfigurationEntity(
    diceCount = diceCount,
    winningScore = winningScore,
    minDiceValue = minDiceValue,
    maxDiceValue = maxDiceValue,
    rules = rules,
    allowUndo = allowUndo
)

fun ConfigurationEntity.toConfiguration() = GameConfiguration(
    diceCount = diceCount,
    winningScore = winningScore,
    minDiceValue = minDiceValue,
    maxDiceValue = maxDiceValue,
    rules = rules,
    allowUndo = allowUndo
)
