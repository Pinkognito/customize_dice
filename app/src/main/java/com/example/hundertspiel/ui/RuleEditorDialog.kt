package com.example.hundertspiel.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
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
fun RuleEditorDialog(
    rule: DiceRule?,
    onDismiss: () -> Unit,
    onSave: (DiceRule) -> Unit
) {
    var name by remember { mutableStateOf(rule?.name ?: "") }
    var trigger by remember { mutableStateOf<DiceTrigger>(rule?.trigger ?: DiceTrigger.SingleDice(2)) }
    var actions by remember { mutableStateOf(rule?.actions ?: emptyList()) }
    var priority by remember { mutableStateOf(rule?.priority ?: 0) }
    var showTriggerPicker by remember { mutableStateOf(false) }
    var showActionPicker by remember { mutableStateOf(false) }
    var editingActionIndex by remember { mutableStateOf<Int?>(null) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.9f)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                Text(
                    text = if (rule != null) "Regel bearbeiten" else "Neue Regel",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Name
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Regelname (optional)") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Priority
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Priorität:",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = { priority = (priority - 10).coerceAtLeast(0) }
                        ) {
                            Text("-10", fontSize = 16.sp)
                        }
                        IconButton(
                            onClick = { priority = (priority - 1).coerceAtLeast(0) }
                        ) {
                            Text("-1", fontSize = 16.sp)
                        }
                        Text(
                            text = priority.toString(),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.widthIn(min = 50.dp)
                        )
                        IconButton(
                            onClick = { priority = (priority + 1).coerceAtMost(999) }
                        ) {
                            Text("+1", fontSize = 16.sp)
                        }
                        IconButton(
                            onClick = { priority = (priority + 10).coerceAtMost(999) }
                        ) {
                            Text("+10", fontSize = 16.sp)
                        }
                    }
                }
                Text(
                    text = "Höhere Priorität wird zuerst ausgeführt (0-999)",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Trigger
                Text(
                    text = "Auslöser:",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedButton(
                    onClick = { showTriggerPicker = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(trigger.getDisplayName())
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Actions
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Aktionen:",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                    IconButton(onClick = { showActionPicker = true }) {
                        Icon(Icons.Default.Add, "Aktion hinzufügen")
                    }
                }

                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(actions.withIndex().toList()) { (index, action) ->
                        ActionCard(
                            action = action,
                            onEdit = {
                                editingActionIndex = index
                            },
                            onDelete = {
                                actions = actions.filterIndexed { i, _ -> i != index }
                            },
                            onMoveUp = if (index > 0) {
                                {
                                    val mutableActions = actions.toMutableList()
                                    val temp = mutableActions[index]
                                    mutableActions[index] = mutableActions[index - 1]
                                    mutableActions[index - 1] = temp
                                    actions = mutableActions
                                }
                            } else null,
                            onMoveDown = if (index < actions.size - 1) {
                                {
                                    val mutableActions = actions.toMutableList()
                                    val temp = mutableActions[index]
                                    mutableActions[index] = mutableActions[index + 1]
                                    mutableActions[index + 1] = temp
                                    actions = mutableActions
                                }
                            } else null
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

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
                            val newRule = DiceRule(
                                id = rule?.id ?: java.util.UUID.randomUUID().toString(),
                                name = name,
                                trigger = trigger,
                                actions = actions,
                                enabled = rule?.enabled ?: true,
                                priority = priority
                            )
                            onSave(newRule)
                        },
                        enabled = actions.isNotEmpty()
                    ) {
                        Text("Speichern")
                    }
                }
            }
        }
    }

    if (showTriggerPicker) {
        TriggerPickerDialog(
            onDismiss = { showTriggerPicker = false },
            onSelect = { newTrigger ->
                trigger = newTrigger
                showTriggerPicker = false
            }
        )
    }

    if (showActionPicker) {
        NewActionPickerDialog(
            onDismiss = { showActionPicker = false },
            onSelect = { newAction ->
                actions = actions + newAction
                showActionPicker = false
            }
        )
    }

    editingActionIndex?.let { index ->
        ActionEditorDialog(
            action = actions[index],
            onDismiss = { editingActionIndex = null },
            onSave = { editedAction ->
                val mutableActions = actions.toMutableList()
                mutableActions[index] = editedAction
                actions = mutableActions
                editingActionIndex = null
            }
        )
    }
}

@Composable
fun ActionCard(
    action: RuleAction,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onMoveUp: (() -> Unit)? = null,
    onMoveDown: (() -> Unit)? = null
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Move buttons
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                IconButton(
                    onClick = { onMoveUp?.invoke() },
                    enabled = onMoveUp != null,
                    modifier = Modifier.size(32.dp)
                ) {
                    Text("▲", fontSize = 16.sp)
                }
                IconButton(
                    onClick = { onMoveDown?.invoke() },
                    enabled = onMoveDown != null,
                    modifier = Modifier.size(32.dp)
                ) {
                    Text("▼", fontSize = 16.sp)
                }
            }

            Row(
                modifier = Modifier.weight(1f).padding(start = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Icon
                Text(
                    text = action.getIcon(),
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
                Column {
                    Text(
                        text = action.getDisplayName(),
                        fontWeight = FontWeight.Medium
                    )
                }
            }
            Row {
                IconButton(onClick = onEdit) {
                    Icon(Icons.Default.Edit, "Bearbeiten")
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, "Löschen", tint = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}

@Composable
fun TriggerPickerDialog(
    onDismiss: () -> Unit,
    onSelect: (DiceTrigger) -> Unit
) {
    var combinationInput by remember { mutableStateOf("") }
    var totalScoreInput by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.7f)
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Text(
                    text = "Auslöser wählen",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(16.dp))

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Gesamtpunkte erreicht
                    item {
                        Text("Gesamtpunkte erreicht:", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Spacer(modifier = Modifier.height(4.dp))
                        OutlinedTextField(
                            value = totalScoreInput,
                            onValueChange = { totalScoreInput = it },
                            label = { Text("z.B. 88 oder 100") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Button(
                            onClick = {
                                val score = totalScoreInput.toIntOrNull()
                                if (score != null && score > 0) {
                                    onSelect(DiceTrigger.TotalScoreReached(score))
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            enabled = totalScoreInput.isNotBlank()
                        ) {
                            Text("Trigger erstellen")
                        }
                    }

                    // Manuelle Kombinations-Eingabe
                    item {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Manuelle Kombination:", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Spacer(modifier = Modifier.height(4.dp))
                        OutlinedTextField(
                            value = combinationInput,
                            onValueChange = { combinationInput = it },
                            label = { Text("z.B. 1/2 oder 1/2/3") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Button(
                            onClick = {
                                val values = combinationInput.split("/")
                                    .mapNotNull { it.trim().toIntOrNull() }
                                    .filter { it in 1..6 }
                                if (values.isNotEmpty()) {
                                    onSelect(DiceTrigger.Combination(values))
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            enabled = combinationInput.isNotBlank()
                        ) {
                            Text("Kombination erstellen")
                        }
                    }

                    // Einzelne Würfel
                    item {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Einzelne Würfel:", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                    items(listOf(1, 2, 3, 4, 5, 6)) { value ->
                        OutlinedButton(
                            onClick = { onSelect(DiceTrigger.SingleDice(value)) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Würfel: $value")
                        }
                    }

                    // Summen
                    item {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Summen:", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                    items((2..36).toList()) { sum ->
                        OutlinedButton(
                            onClick = { onSelect(DiceTrigger.Sum(sum)) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Summe: $sum")
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.align(Alignment.End)
                ) {
                    Text("Abbrechen")
                }
            }
        }
    }
}

@Composable
fun ActionEditorDialog(
    action: RuleAction,
    onDismiss: () -> Unit,
    onSave: (RuleAction) -> Unit
) {
    var parameterValue by remember {
        mutableStateOf(
            when (val effect = action.effect) {
                is ActionEffect.MultiplyPoints -> effect.multiplier.toString()
                is ActionEffect.AddPoints -> effect.points.toString()
                is ActionEffect.SubtractPoints -> effect.points.toString()
                is ActionEffect.MinRollsRequired -> effect.rolls.toString()
                is ActionEffect.SetPoints -> effect.points.toString()
                else -> "0"
            }
        )
    }

    var messageText by remember {
        mutableStateOf(
            if (action.effect is ActionEffect.ShowMessage) {
                (action.effect as ActionEffect.ShowMessage).message
            } else ""
        )
    }

    var messageDuration by remember {
        mutableStateOf(
            if (action.effect is ActionEffect.ShowMessage) {
                (action.effect as ActionEffect.ShowMessage).durationMs.toString()
            } else "500"
        )
    }

    var requireConfirmation by remember {
        mutableStateOf(
            if (action.effect is ActionEffect.ShowMessage) {
                (action.effect as ActionEffect.ShowMessage).requireConfirmation
            } else false
        )
    }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.6f)
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Text(
                    text = "Aktion bearbeiten",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Ziel: ${action.target.getDisplayName()}",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Effekt: ${action.effect.getIcon()} ${getEffectTypeName(action.effect)}",
                    fontSize = 14.sp
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Parameter-Eingabefelder
                when (action.effect) {
                    is ActionEffect.MultiplyPoints -> {
                        OutlinedTextField(
                            value = parameterValue,
                            onValueChange = { parameterValue = it },
                            label = { Text("Multiplikator") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    is ActionEffect.AddPoints -> {
                        OutlinedTextField(
                            value = parameterValue,
                            onValueChange = { parameterValue = it },
                            label = { Text("Punkte hinzufügen") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    is ActionEffect.SubtractPoints -> {
                        OutlinedTextField(
                            value = parameterValue,
                            onValueChange = { parameterValue = it },
                            label = { Text("Punkte abziehen") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    is ActionEffect.MinRollsRequired -> {
                        OutlinedTextField(
                            value = parameterValue,
                            onValueChange = { parameterValue = it },
                            label = { Text("Mindest-Würfe") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    is ActionEffect.SetPoints -> {
                        OutlinedTextField(
                            value = parameterValue,
                            onValueChange = { parameterValue = it },
                            label = { Text("Punktwert") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    is ActionEffect.ShowMessage -> {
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
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedTextField(
                                value = messageDuration,
                                onValueChange = { messageDuration = it },
                                label = { Text("Dauer (ms)") },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                    else -> {
                        Text(
                            text = "Dieser Effekt hat keine konfigurierbaren Parameter.",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )
                    }
                }

                Spacer(modifier = Modifier.weight(1f))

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
                            val newEffect = when (val effect = action.effect) {
                                is ActionEffect.MultiplyPoints -> ActionEffect.MultiplyPoints(parameterValue.toIntOrNull() ?: effect.multiplier)
                                is ActionEffect.AddPoints -> ActionEffect.AddPoints(parameterValue.toIntOrNull() ?: effect.points)
                                is ActionEffect.SubtractPoints -> ActionEffect.SubtractPoints(parameterValue.toIntOrNull() ?: effect.points)
                                is ActionEffect.MinRollsRequired -> ActionEffect.MinRollsRequired(parameterValue.toIntOrNull() ?: effect.rolls)
                                is ActionEffect.SetPoints -> ActionEffect.SetPoints(parameterValue.toIntOrNull() ?: effect.points)
                                is ActionEffect.ShowMessage -> ActionEffect.ShowMessage(
                                    message = messageText,
                                    durationMs = if (requireConfirmation) 0 else (messageDuration.toIntOrNull() ?: 500),
                                    requireConfirmation = requireConfirmation
                                )
                                else -> effect
                            }
                            onSave(RuleAction(action.target, newEffect))
                        }
                    ) {
                        Text("Speichern")
                    }
                }
            }
        }
    }
}

fun getEffectTypeName(effect: ActionEffect): String {
    return when (effect) {
        is ActionEffect.MultiplyPoints -> "Multiplizieren"
        is ActionEffect.AddPoints -> "Addieren"
        is ActionEffect.SubtractPoints -> "Subtrahieren"
        is ActionEffect.MinRollsRequired -> "Mindest-Würfe"
        is ActionEffect.ResetPoints -> "Zurücksetzen"
        is ActionEffect.DoublePoints -> "Verdoppeln"
        is ActionEffect.SkipTurn -> "Zug überspringen"
        is ActionEffect.SetPoints -> "Setzen"
        is ActionEffect.EndTurn -> "Zug beenden"
        is ActionEffect.LoseGame -> "Spiel verlieren"
        is ActionEffect.WinGame -> "Spiel gewinnen"
        is ActionEffect.SetToRollValue -> "Punkte = Wurf"
        is ActionEffect.ShowMessage -> "Nachricht anzeigen"
        is ActionEffect.CollectSnakeEyes -> "Schlangenauge sammeln"
    }
}

// Alte ActionPickerDialog entfernt - verwende NewActionPickerDialog
