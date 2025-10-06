package com.example.hundertspiel.data

import com.example.hundertspiel.data.rules.ActionEffect
import com.example.hundertspiel.data.rules.ActionTarget

data class ActiveModifier(
    val target: ActionTarget,
    val effect: ActionEffect,
    val targetPlayerId: Int? = null  // Für "next player" Effekte
) {
    fun getDisplayText(): String {
        return effect.getIcon()
    }
}

data class RollHistoryEntry(
    val dice1: Int,
    val dice2: Int,
    val pointsAdded: Int,
    val modifiersApplied: List<ActiveModifier> = emptyList(),
    val modifiersCreated: List<ActiveModifier> = emptyList()
)
