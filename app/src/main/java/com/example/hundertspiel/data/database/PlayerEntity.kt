package com.example.hundertspiel.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "players")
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

    // Timestamp
    var lastPlayed: Long = System.currentTimeMillis()
)
