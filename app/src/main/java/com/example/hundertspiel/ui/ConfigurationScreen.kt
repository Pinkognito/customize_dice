package com.example.hundertspiel.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.hundertspiel.data.GameConfiguration
import com.example.hundertspiel.data.rules.DiceRule

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConfigurationScreen(
    configuration: GameConfiguration,
    onConfigurationChange: (GameConfiguration) -> Unit,
    onBack: () -> Unit
) {
    var showRuleEditor by remember { mutableStateOf(false) }
    var editingRule by remember { mutableStateOf<DiceRule?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Spielkonfiguration") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, "Zurück")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    editingRule = null
                    showRuleEditor = true
                }
            ) {
                Icon(Icons.Default.Add, "Neue Regel")
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Allgemeine Einstellungen
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Allgemeine Einstellungen",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )

                        // Würfelanzahl
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Würfel pro Wurf:", fontSize = 14.sp)
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconButton(
                                    onClick = {
                                        onConfigurationChange(
                                            configuration.copy(
                                                diceCount = (configuration.diceCount - 1).coerceAtLeast(1)
                                            )
                                        )
                                    }
                                ) {
                                    Text("-", fontSize = 20.sp)
                                }
                                Text(
                                    text = configuration.diceCount.toString(),
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.widthIn(min = 50.dp)
                                )
                                IconButton(
                                    onClick = {
                                        onConfigurationChange(
                                            configuration.copy(
                                                diceCount = (configuration.diceCount + 1).coerceAtMost(10)
                                            )
                                        )
                                    }
                                ) {
                                    Text("+", fontSize = 20.sp)
                                }
                            }
                        }

                        // Siegpunkte
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Siegpunkte:", fontSize = 14.sp)
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconButton(
                                    onClick = {
                                        onConfigurationChange(
                                            configuration.copy(
                                                winningScore = (configuration.winningScore - 10).coerceAtLeast(50)
                                            )
                                        )
                                    }
                                ) {
                                    Text("-", fontSize = 20.sp)
                                }
                                Text(
                                    text = configuration.winningScore.toString(),
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.widthIn(min = 50.dp)
                                )
                                IconButton(
                                    onClick = {
                                        onConfigurationChange(
                                            configuration.copy(
                                                winningScore = (configuration.winningScore + 10).coerceAtMost(500)
                                            )
                                        )
                                    }
                                ) {
                                    Text("+", fontSize = 20.sp)
                                }
                            }
                        }

                        // Undo erlauben
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Undo erlauben:", fontSize = 14.sp)
                            Switch(
                                checked = configuration.allowUndo,
                                onCheckedChange = {
                                    onConfigurationChange(configuration.copy(allowUndo = it))
                                }
                            )
                        }
                    }
                }
            }

            // Regelübersicht
            item {
                Text(
                    text = "Würfelregeln",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            items(configuration.rules) { rule ->
                RuleCard(
                    rule = rule,
                    onToggle = { enabled ->
                        onConfigurationChange(
                            configuration.copy(
                                rules = configuration.rules.map {
                                    if (it.id == rule.id) it.copy(enabled = enabled) else it
                                }
                            )
                        )
                    },
                    onEdit = {
                        editingRule = rule
                        showRuleEditor = true
                    },
                    onDelete = {
                        onConfigurationChange(
                            configuration.copy(
                                rules = configuration.rules.filter { it.id != rule.id }
                            )
                        )
                    }
                )
            }
        }
    }

    if (showRuleEditor) {
        RuleEditorDialog(
            rule = editingRule,
            onDismiss = { showRuleEditor = false },
            onSave = { newRule ->
                if (editingRule != null) {
                    // Edit existing
                    onConfigurationChange(
                        configuration.copy(
                            rules = configuration.rules.map {
                                if (it.id == editingRule?.id) newRule else it
                            }
                        )
                    )
                } else {
                    // Add new
                    onConfigurationChange(
                        configuration.copy(
                            rules = configuration.rules + newRule
                        )
                    )
                }
                showRuleEditor = false
            }
        )
    }
}

@Composable
fun RuleCard(
    rule: DiceRule,
    onToggle: (Boolean) -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (rule.enabled)
                MaterialTheme.colorScheme.surface
            else
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = rule.getDisplayName(),
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                    Text(
                        text = rule.trigger.getDisplayName(),
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Switch(
                        checked = rule.enabled,
                        onCheckedChange = onToggle,
                        modifier = Modifier.height(32.dp)
                    )
                    IconButton(onClick = onEdit) {
                        Icon(Icons.Default.Edit, "Bearbeiten", tint = MaterialTheme.colorScheme.primary)
                    }
                    IconButton(onClick = onDelete) {
                        Icon(Icons.Default.Delete, "Löschen", tint = MaterialTheme.colorScheme.error)
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Aktionen:",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
            )

            rule.actions.forEach { action ->
                Text(
                    text = "• ${action.getDisplayName()}",
                    fontSize = 12.sp,
                    modifier = Modifier.padding(start = 8.dp)
                )
            }
        }
    }
}
