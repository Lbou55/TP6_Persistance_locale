package com.example.patients.ui.patients

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun BandeauHorsLigne(
    derniereSynchro: Long?,
    onActualiser: () -> Unit,
    modifier: Modifier = Modifier
) {
    // null = aucune synchro réussie pour l'instant
    val date = derniereSynchro?.let {
        SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.FRANCE).format(Date(it))
    } ?: "jamais"

    Surface(
        color = Color(0xFFFFB74D),          // orange
        contentColor = Color.Black,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Hors ligne — dernière synchro : $date",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.weight(1f)
            )
            TextButton(onClick = onActualiser) {
                Text("Actualiser", color = Color.Black)
            }
        }
    }
}