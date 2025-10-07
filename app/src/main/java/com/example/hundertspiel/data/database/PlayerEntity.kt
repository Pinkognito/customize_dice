package com.example.hundertspiel.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

@Entity(tableName = "players")
@TypeConverters(Converters::class)
data class PlayerEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,

    // Statistiken über alle Spiele
    var totalGamesPlayed: Int = 0,
    var firstPlaceCount: Int = 0,
    var secondPlaceCount: Int = 0,
    var thirdPlaceCount: Int = 0,
    var eternalScore: Int = 0,  // Ewiger Score: 3 Pkt für 1., 2 Pkt für 2., 1 Pkt für 3.

    // Würfel-Statistiken
    var totalDiceRolls: Int = 0,
    var totalOnesRolled: Int = 0,
    var totalSnakeEyes: Int = 0,
    var totalDiceEyes: Int = 0,  // Summe aller Würfelaugen

    // Detaillierte Statistiken (Map: Value -> Anzahl)
    var diceDistribution: Map<Int, Int> = emptyMap(),  // 1-6 -> Anzahl
    var combinationCounts: Map<String, Int> = emptyMap(),  // "1-2" -> Anzahl

    // Ausstieg-Statistiken (Runden-Punkte beim Stop)
    var stopScores: List<Int> = emptyList(),  // Liste aller Punkte beim Ausstieg
    var stopRounds: List<Int> = emptyList(),  // Liste aller Runden-Nummern beim Ausstieg

    // Timestamp
    var lastPlayed: Long = System.currentTimeMillis()
)

class Converters {
    private val gson = Gson()

    @TypeConverter
    fun fromIntMap(value: Map<Int, Int>): String {
        return gson.toJson(value)
    }

    @TypeConverter
    fun toIntMap(value: String): Map<Int, Int> {
        val mapType = object : TypeToken<Map<Int, Int>>() {}.type
        return gson.fromJson(value, mapType) ?: emptyMap()
    }

    @TypeConverter
    fun fromStringMap(value: Map<String, Int>): String {
        return gson.toJson(value)
    }

    @TypeConverter
    fun toStringMap(value: String): Map<String, Int> {
        val mapType = object : TypeToken<Map<String, Int>>() {}.type
        return gson.fromJson(value, mapType) ?: emptyMap()
    }

    @TypeConverter
    fun fromIntList(value: List<Int>): String {
        return gson.toJson(value)
    }

    @TypeConverter
    fun toIntList(value: String): List<Int> {
        val listType = object : TypeToken<List<Int>>() {}.type
        return gson.fromJson(value, listType) ?: emptyList()
    }
}
