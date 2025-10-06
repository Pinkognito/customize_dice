package com.example.hundertspiel.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.hundertspiel.R
import kotlinx.coroutines.delay

@Composable
fun SnakeEyesDialog(
    playerName: String,
    onDismiss: () -> Unit
) {
    // Auto-Close nach 1 Sekunde
    LaunchedEffect(Unit) {
        delay(1000)
        onDismiss()
    }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.errorContainer
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Pixel-Art Schlangenauge Bild
                Image(
                    painter = painterResource(id = R.drawable.snake_eyes),
                    contentDescription = "Schlangenauge",
                    modifier = Modifier.size(120.dp)
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "SCHLANGENAUGE!",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.error,
                    textAlign = TextAlign.Center
                )

                Text(
                    text = "Alle Punkte verloren!",
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onErrorContainer
                )
            }
        }
    }
}

@Composable
fun SnakeEyeDisplay() {
    Box(
        modifier = Modifier
            .size(100.dp)
            .background(
                color = Color(0xFF1B5E20), // Dunkelgrün für Schlange
                shape = MaterialTheme.shapes.medium
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Auge
            Box(
                modifier = Modifier
                    .size(60.dp)
                    .background(
                        color = Color(0xFFFFEB3B), // Gelb für Schlangenauge
                        shape = MaterialTheme.shapes.extraLarge
                    ),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(20.dp)
                        .background(
                            color = Color.Black,
                            shape = MaterialTheme.shapes.extraSmall
                        )
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "⚀",
                fontSize = 32.sp,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
