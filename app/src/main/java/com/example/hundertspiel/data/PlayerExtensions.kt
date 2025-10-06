package com.example.hundertspiel.data

import com.example.hundertspiel.data.database.SessionPlayer

fun Player.toSessionPlayer(): SessionPlayer {
    return SessionPlayer(
        id = this.id,
        name = this.name,
        dbId = this.dbId,
        totalScore = this.totalScore,
        currentRoundScore = this.currentRoundScore,
        isActive = this.isActive,
        roundHistory = this.roundHistory.toList(),
        snakeEyesCount = this.snakeEyesCount,
        allDiceRolls = this.allDiceRolls.toList(),
        roundsToPlay = this.roundsToPlay,
        winningRound = this.winningRound,
        winningScore = this.winningScore,
        isEliminated = this.isEliminated
    )
}

fun SessionPlayer.toPlayer(): Player {
    return Player(
        id = this.id,
        name = this.name,
        dbId = this.dbId,
        totalScore = this.totalScore,
        currentRoundScore = this.currentRoundScore,
        isActive = this.isActive,
        roundHistory = this.roundHistory.toMutableList(),
        snakeEyesCount = this.snakeEyesCount,
        allDiceRolls = this.allDiceRolls.toMutableList(),
        roundsToPlay = this.roundsToPlay,
        winningRound = this.winningRound,
        winningScore = this.winningScore,
        isEliminated = this.isEliminated
    )
}
