package com.example.patients

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Button
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.patients.ui.ParametresScreen
import com.example.patients.ui.ParametresViewModel
import com.example.patients.ui.consultations.AllConsultationsScreen
import com.example.patients.ui.consultations.ConsultationsScreen
import com.example.patients.ui.home.HomeScreen
import com.example.patients.ui.patients.PatientsScreen
import com.example.patients.ui.theme.PatientsTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            // Ch.5 : le thème suit le réglage enregistré dans le DataStore
            val parametresVm: ParametresViewModel = viewModel(factory = ParametresViewModel.Factory)
            val parametres by parametresVm.parametres.collectAsStateWithLifecycle()

            PatientsTheme(darkTheme = parametres.themeSombre) {
                // "home", "patients", "consultations" ou "parametres"
                var screen by rememberSaveable { mutableStateOf("home") }
                // Si non nul : consultations d'un patient (par-dessus la liste des patients)
                var selectedId by rememberSaveable { mutableStateOf<String?>(null) }
                var selectedName by rememberSaveable { mutableStateOf("") }

                val patientId = selectedId
                when {
                    patientId != null -> {
                        BackHandler { selectedId = null }
                        ConsultationsScreen(
                            patientId = patientId,
                            patientName = selectedName,
                            onBack = { selectedId = null }
                        )
                    }

                    screen == "patients" -> {
                        BackHandler { screen = "home" }
                        PatientsScreen(
                            onBack = { screen = "home" },
                            onShowConsultations = { patient ->
                                selectedId = patient.id
                                selectedName = "${patient.prenom} ${patient.nom}"
                            }
                        )
                    }

                    screen == "consultations" -> {
                        BackHandler { screen = "home" }
                        AllConsultationsScreen(onBack = { screen = "home" })
                    }

                    screen == "parametres" -> {
                        BackHandler { screen = "home" }
                        Surface(modifier = Modifier.fillMaxSize()) {
                            Box(modifier = Modifier.statusBarsPadding()) {
                                ParametresScreen()
                            }
                        }
                    }

                    else -> Box(modifier = Modifier.fillMaxSize()) {
                        HomeScreen(
                            onShowPatients = { screen = "patients" },
                            onShowConsultations = { screen = "consultations" }
                        )
                        // Accès aux paramètres, posé par-dessus l'accueil
                        Button(
                            onClick = { screen = "parametres" },
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .navigationBarsPadding()
                                .padding(bottom = 16.dp)
                        ) {
                            Text("Paramètres")
                        }
                    }
                }
            }
        }
    }
}