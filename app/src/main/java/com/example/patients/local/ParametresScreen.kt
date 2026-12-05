package com.example.patients.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.patients.data.local.Tri

@Composable
fun ParametresScreen(
    vm: ParametresViewModel = viewModel(factory = ParametresViewModel.Factory)
) {
    val p by vm.parametres.collectAsStateWithLifecycle()
    val profil by vm.profil.collectAsStateWithLifecycle()

    // Texte en cours de saisie : réinitialisé quand le profil enregistré change
    var nom by remember(profil.nom) { mutableStateOf(profil.nom) }
    var specialite by remember(profil.specialite) { mutableStateOf(profil.specialite) }

    Column(Modifier.padding(16.dp)) {

        // --- Profil du soignant (Partie 3) ---
        Text(
            text = "Dr ${profil.nom} — ${profil.specialite}",
            style = MaterialTheme.typography.titleMedium
        )
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = nom,
            onValueChange = { nom = it },
            label = { Text("Nom") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = specialite,
            onValueChange = { specialite = it },
            label = { Text("Spécialité") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))
        Button(onClick = { vm.enregistrerProfil(nom, specialite) }) {
            Text("Enregistrer le profil")
        }

        Spacer(Modifier.height(16.dp))
        HorizontalDivider()
        Spacer(Modifier.height(16.dp))

        // --- Préférences (Partie 2) ---
        Text("Trier les patients par")
        Row {
            Tri.entries.forEach { t ->
                FilterChip(
                    selected = p.tri == t,
                    onClick = { vm.choisirTri(t) },
                    label = { Text(t.name) },
                    modifier = Modifier.padding(end = 8.dp)
                )
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Thème sombre", Modifier.weight(1f))
            Switch(
                checked = p.themeSombre,
                onCheckedChange = vm::basculerTheme
            )
        }
    }
}