package com.example.hundertspiel.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.hundertspiel.data.rules.*

@Composable
fun NewActionPickerDialog(
    onDismiss: () -> Unit,
    onSelect: (RuleAction) -> Unit
) {
    var selectedTarget by remember { mutableStateOf<ActionTarget?>(null) }
    var selectedEffect by remember { mutableStateOf<ActionEffect?>(null) }
    var parameterValue by remember { mutableStateOf("10") }
    var applyToTriggeringRoll by remember { mutableStateOf(false) }

    // Für ShowMessage
    var messageText by remember { mutableStateOf("") }
    var messageDuration by remember { mutableStateOf("500") }
    var requireConfirmation by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.8f)
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Text(
                    text = "Neue Aktion erstellen",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Step 1: Target auswählen
                Text(
                    text = "1. Wann/Wo soll die Aktion wirken?",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TargetButton(
                        text = "Jetzt",
                        selected = selectedTarget is ActionTarget.CurrentRoll,
                        onClick = { selectedTarget = ActionTarget.CurrentRoll }
                    )
                    TargetButton(
                        text = "Nächster Wurf",
                        selected = selectedTarget is ActionTarget.NextRoll,
                        onClick = {
                            selectedTarget = ActionTarget.NextRoll()
                            applyToTriggeringRoll = false
                        }
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TargetButton(
                        text = "Aktueller Spieler",
                        selected = selectedTarget is ActionTarget.CurrentPlayer,
                        onClick = { selectedTarget = ActionTarget.CurrentPlayer }
                    )
                    TargetButton(
                        text = "Nächster Spieler",
                        selected = selectedTarget is ActionTarget.NextPlayer,
                        onClick = { selectedTarget = ActionTarget.NextPlayer }
                    )
                }

                // Option für NextRoll: applyToTriggeringRoll
                if (selectedTarget is ActionTarget.NextRoll) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Checkbox(
                            checked = applyToTriggeringRoll,
                            onCheckedChange = { applyToTriggeringRoll = it }
                        )
                        Text(
                            text = "Auch auf auslösenden Wurf anwenden (Stacking)",
                            fontSize = 12.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Step 2: Effect auswählen (nur wenn Target gewählt)
                if (selectedTarget != null) {
                    Text(
                        text = "2. Was soll passieren?",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    LazyColumn(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Punkt-Effekte
                        item {
                            Text("Punkte:", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                        item {
                            EffectButton(
                                text = "Multiplizieren ×...",
                                selected = selectedEffect is ActionEffect.MultiplyPoints,
                                onClick = { selectedEffect = ActionEffect.MultiplyPoints(0) }
                            )
                        }
                        item {
                            EffectButton(
                                text = "Addieren +...",
                                selected = selectedEffect is ActionEffect.AddPoints,
                                onClick = { selectedEffect = ActionEffect.AddPoints(0) }
                            )
                        }
                        item {
                            EffectButton(
                                text = "Subtrahieren -...",
                                selected = selectedEffect is ActionEffect.SubtractPoints,
                                onClick = { selectedEffect = ActionEffect.SubtractPoints(0) }
                            )
                        }
                        item {
                            EffectButton(
                                text = "Verdoppeln ×2",
                                selected = selectedEffect is ActionEffect.DoublePoints,
                                onClick = { selectedEffect = ActionEffect.DoublePoints }
                            )
                        }
                        item {
                            EffectButton(
                                text = "Zurücksetzen",
                                selected = selectedEffect is ActionEffect.ResetPoints,
                                onClick = { selectedEffect = ActionEffect.ResetPoints }
                            )
                        }
                        item {
                            EffectButton(
                                text = "Setzen auf...",
                                selected = selectedEffect is ActionEffect.SetPoints,
                                onClick = { selectedEffect = ActionEffect.SetPoints(0) }
                            )
                        }

                        // Sonstige Effekte
                        item {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Sonstiges:", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                        item {
                            EffectButton(
                                text = "Min. Würfe erzwingen",
                                selected = selectedEffect is ActionEffect.MinRollsRequired,
                                onClick = { selectedEffect = ActionEffect.MinRollsRequired(0) }
                            )
                        }
                        item {
                            EffectButton(
                                text = "Zug beenden",
                                selected = selectedEffect is ActionEffect.EndTurn,
                                onClick = { selectedEffect = ActionEffect.EndTurn }
                            )
                        }
                        item {
                            EffectButton(
                                text = "Zug überspringen",
                                selected = selectedEffect is ActionEffect.SkipTurn,
                                onClick = { selectedEffect = ActionEffect.SkipTurn }
                            )
                        }
                        item {
                            EffectButton(
                                text = "Spiel verlieren 💀",
                                selected = selectedEffect is ActionEffect.LoseGame,
                                onClick = { selectedEffect = ActionEffect.LoseGame }
                            )
                        }
                        item {
                            EffectButton(
                                text = "Spiel gewinnen 🏆",
                                selected = selectedEffect is ActionEffect.WinGame,
                                onClick = { selectedEffect = ActionEffect.WinGame }
                            )
                        }
                        item {
                            EffectButton(
                                text = "Punkte = Würfelwert",
                                selected = selectedEffect is ActionEffect.SetToRollValue,
                                onClick = { selectedEffect = ActionEffect.SetToRollValue }
                            )
                        }
                        item {
                            EffectButton(
                                text = "Nachricht anzeigen 💬",
                                selected = selectedEffect is ActionEffect.ShowMessage,
                                onClick = { selectedEffect = ActionEffect.ShowMessage("") }
                            )
                        }
                        item {
                            EffectButton(
                                text = "Schlangenauge sammeln 🐍",
                                selected = selectedEffect is ActionEffect.CollectSnakeEyes,
                                onClick = { selectedEffect = ActionEffect.CollectSnakeEyes }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Parameter eingeben (falls benötigt)
                    if (selectedEffect != null && requiresParameter(selectedEffect!!)) {
                        OutlinedTextField(
                            value = parameterValue,
                            onValueChange = { parameterValue = it },
                            label = { Text("Wert") },
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(8.dp))
                    }

                    // ShowMessage Parameter
                    if (selectedEffect is ActionEffect.ShowMessage) {
                        OutlinedTextField(
                            value = messageText,
                            onValueChange = { messageText = it },
                            label = { Text("Nachricht") },
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = requireConfirmation,
                                onCheckedChange = { requireConfirmation = it }
                            )
                            Text("Bestätigung erforderlich", fontSize = 12.sp)
                        }

                        if (!requireConfirmation) {
                            OutlinedTextField(
                                value = messageDuration,
                                onValueChange = { messageDuration = it },
                                label = { Text("Dauer (ms)") },
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                        }
                    }
                }

                // Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Abbrechen")
                    }
                    Button(
                        onClick = {
                            if (selectedTarget != null && selectedEffect != null) {
                                val finalEffect = when (val effect = selectedEffect!!) {
                                    is ActionEffect.MultiplyPoints -> ActionEffect.MultiplyPoints(parameterValue.toIntOrNull() ?: 2)
                                    is ActionEffect.AddPoints -> ActionEffect.AddPoints(parameterValue.toIntOrNull() ?: 10)
                                    is ActionEffect.SubtractPoints -> ActionEffect.SubtractPoints(parameterValue.toIntOrNull() ?: 10)
                                    is ActionEffect.MinRollsRequired -> ActionEffect.MinRollsRequired(parameterValue.toIntOrNull() ?: 2)
                                    is ActionEffect.SetPoints -> ActionEffect.SetPoints(parameterValue.toIntOrNull() ?: 0)
                                    is ActionEffect.ShowMessage -> ActionEffect.ShowMessage(
                                        message = messageText.ifBlank { "Nachricht" },
                                        durationMs = if (requireConfirmation) 0 else (messageDuration.toIntOrNull() ?: 500),
                                        requireConfirmation = requireConfirmation
                                    )
                                    else -> effect
                                }
                                // Erstelle finalen Target mit applyToTriggeringRoll Option
                                val finalTarget = if (selectedTarget is ActionTarget.NextRoll) {
                                    ActionTarget.NextRoll(applyToTriggeringRoll)
                                } else {
                                    selectedTarget!!
                                }
                                val action = RuleAction(finalTarget, finalEffect)
                                onSelect(action)
                            }
                        },
                        enabled = selectedTarget != null && selectedEffect != null
                    ) {
                        Text("Hinzufügen")
                    }
                }
            }
        }
    }
}

@Composable
fun RowScope.TargetButton(
    text: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    OutlinedButton(
        onClick = onClick,
        modifier = Modifier.weight(1f),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
        )
    ) {
        Text(text, fontSize = 12.sp)
    }
}

@Composable
fun EffectButton(
    text: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    OutlinedButton(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = if (selected) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surface
        )
    ) {
        Text(text, fontSize = 14.sp)
    }
}

fun requiresParameter(effect: ActionEffect): Boolean {
    return when (effect) {
        is ActionEffect.MultiplyPoints,
        is ActionEffect.AddPoints,
        is ActionEffect.SubtractPoints,
        is ActionEffect.MinRollsRequired,
        is ActionEffect.SetPoints -> true
        else -> false
    }
}
