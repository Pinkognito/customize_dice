package com.example.hundertspiel.data.rules

import kotlinx.serialization.Serializable

@Serializable
sealed class ActionTarget {
    @Serializable
    object CurrentRoll : ActionTarget()

    @Serializable
    data class NextRoll(val applyToTriggeringRoll: Boolean = false) : ActionTarget()

    @Serializable
    object CurrentPlayer : ActionTarget()

    @Serializable
    object NextPlayer : ActionTarget()

    @Serializable
    object AllPlayers : ActionTarget()

    fun getDisplayName(): String {
        return when (this) {
            is CurrentRoll -> "Bei diesem Wurf"
            is NextRoll -> if (applyToTriggeringRoll)
                "Beim nächsten Wurf (inkl. diesem)"
            else
                "Beim nächsten Wurf"
            is CurrentPlayer -> "Bei aktuellem Spieler"
            is NextPlayer -> "Beim nächsten Spieler"
            is AllPlayers -> "Bei allen Spielern"
        }
    }
}
