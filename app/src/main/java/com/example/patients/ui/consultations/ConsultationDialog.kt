package com.example.patients.ui.consultations

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.patients.data.model.ConsultationRequest
import com.example.patients.data.model.Patient
import java.time.LocalDate

// patientId fourni : patient fixe. Sinon : l'utilisateur choisit dans `patients`.
@Composable
fun ConsultationDialog(
    patientId: String? = null,
    patients: List<Patient> = emptyList(),
    onDismiss: () -> Unit,
    onConfirm: (ConsultationRequest) -> Unit
) {
    var selectedId by rememberSaveable { mutableStateOf(patientId ?: patients.firstOrNull()?.id) }
    var menuOpen by remember { mutableStateOf(false) }
    var date by rememberSaveable { mutableStateOf(LocalDate.now().toString()) }
    var motif by rememberSaveable { mutableStateOf("") }
    var medecin by rememberSaveable {
        mutableStateOf(patients.find { it.id == (patientId ?: patients.firstOrNull()?.id) }?.medecin ?: "")
    }
    var traitement by rememberSaveable { mutableStateOf("") }
    var notes by rememberSaveable { mutableStateOf("") }
    val dateValide = Regex("\\d{4}-\\d{2}-\\d{2}").matches(date)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Nouvelle consultation") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (patientId == null) {
                    Box {
                        OutlinedButton(
                            onClick = { menuOpen = true },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                patients.find { it.id == selectedId }
                                    ?.let { "${it.prenom} ${it.nom}" } ?: "Choisir un patient"
                            )
                        }
                        DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                            patients.forEach { p ->
                                DropdownMenuItem(
                                    text = { Text("${p.prenom} ${p.nom}") },
                                    onClick = {
                                        selectedId = p.id
                                        // Pré-remplit avec le médecin du patient
                                        if (medecin.isBlank()) medecin = p.medecin ?: ""
                                        menuOpen = false
                                    }
                                )
                            }
                        }
                    }
                }
                OutlinedTextField(
                    value = date, onValueChange = { date = it },
                    label = { Text("Date (AAAA-MM-JJ) *") }, singleLine = true,
                    isError = !dateValide
                )
                OutlinedTextField(
                    value = motif, onValueChange = { motif = it },
                    label = { Text("Motif *") }, singleLine = true
                )
                OutlinedTextField(
                    value = medecin, onValueChange = { medecin = it },
                    label = { Text("Médecin *") }, singleLine = true
                )
                OutlinedTextField(
                    value = traitement, onValueChange = { traitement = it },
                    label = { Text("Traitement") }, singleLine = true
                )
                OutlinedTextField(
                    value = notes, onValueChange = { notes = it },
                    label = { Text("Notes") }, minLines = 2
                )
            }
        },
        confirmButton = {
            TextButton(
                enabled = dateValide && motif.isNotBlank() && medecin.isNotBlank() && selectedId != null,
                onClick = {
                    onConfirm(
                        ConsultationRequest(
                            patient = selectedId!!,
                            date = date,
                            motif = motif.trim(),
                            medecin = medecin.trim(),
                            traitement = traitement.trim().ifBlank { null },
                            notes = notes.trim().ifBlank { null }
                        )
                    )
                }
            ) { Text("Enregistrer") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Annuler") } }
    )
}