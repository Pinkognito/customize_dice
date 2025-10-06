package com.example.hundertspiel.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import com.example.hundertspiel.data.DiceRoll
import com.example.hundertspiel.data.RoundResult
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.serialization.decodeFromString

@Serializable
data class SessionPlayer(
    val id: Int,
    val name: String,
    val dbId: Long? = null,
    val totalScore: Int = 0,
    val currentRoundScore: Int = 0,
    val isActive: Boolean = false,
    val roundHistory: List<RoundResult> = emptyList(),
    val snakeEyesCount: Int = 0,
    val allDiceRolls: List<DiceRoll> = emptyList(),
    val roundsToPlay: Int = 0,
    val winningRound: Int? = null,
    val winningScore: Int? = null,
    val isEliminated: Boolean = false
)

@Entity(tableName = "game_sessions")
@TypeConverters(GameSessionConverters::class)
data class GameSessionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val players: List<SessionPlayer> = emptyList(),
    val currentPlayerIndex: Int = 0,
    val isGameStarted: Boolean = false,
    val completedPlayerIds: Set<Int> = emptySet(),
    val lastModified: Long = System.currentTimeMillis()
)

class GameSessionConverters {
    private val json = Json { ignoreUnknownKeys = true }

    @TypeConverter
    fun fromPlayerList(value: List<SessionPlayer>): String {
        return json.encodeToString(value)
    }

    @TypeConverter
    fun toPlayerList(value: String): List<SessionPlayer> {
        return json.decodeFromString(value)
    }

    @TypeConverter
    fun fromIntSet(value: Set<Int>): String {
        return json.encodeToString(value)
    }

    @TypeConverter
    fun toIntSet(value: String): Set<Int> {
        return try {
            json.decodeFromString(value)
        } catch (e: Exception) {
            emptySet()
        }
    }
}
