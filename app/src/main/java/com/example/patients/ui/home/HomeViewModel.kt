package com.example.patients.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.patients.PatientsApplication
import com.example.patients.data.repository.ConsultationRepository
import com.example.patients.data.repository.PatientRepository
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class HomeViewModel(
    private val patientRepository: PatientRepository,
    private val consultationRepository: ConsultationRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<HomeUiState>(HomeUiState.Loading)
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    // Appelée à chaque affichage de l'accueil : les compteurs restent à jour
    fun load() {
        // Si des chiffres sont déjà affichés, on les garde pendant le rechargement
        if (_uiState.value !is HomeUiState.Success) _uiState.value = HomeUiState.Loading
        viewModelScope.launch {
            // Les deux requêtes partent en parallèle
            val patients = async { patientRepository.getPatients() }
            val consultations = async { consultationRepository.getConsultations() }
            val p = patients.await()
            val c = consultations.await()

            val error = p.exceptionOrNull() ?: c.exceptionOrNull()
            _uiState.value =
                if (error != null) HomeUiState.Error(error.message ?: "Erreur inconnue")
                else HomeUiState.Success(
                    patientsCount = p.getOrThrow().size,
                    consultationsCount = c.getOrThrow().size
                )
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as PatientsApplication
                HomeViewModel(
                    app.container.patientRepository,
                    app.container.consultationRepository
                )
            }
        }
    }
}