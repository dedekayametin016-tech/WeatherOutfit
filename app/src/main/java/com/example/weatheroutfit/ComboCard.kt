package com.example.weatheroutfit

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun ComboCard(combo: OutfitSuggestion, onNewCombo: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth(), colors = glassCardColors()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = "Gardırobundan kombin ✨", fontSize = 18.sp)
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = combo.text, fontSize = 16.sp)
            combo.notes.forEach { note ->
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = note, fontSize = 14.sp)
            }
            Spacer(modifier = Modifier.height(12.dp))
            Button(onClick = onNewCombo, colors = glassButtonColors()) {
                Text(text = "Başka kombin öner")
            }
        }
    }
}