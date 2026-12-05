package com.example.patients.ui.consultations

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.patients.PatientsApplication
import com.example.patients.data.model.ConsultationRequest
import com.example.patients.data.repository.ConsultationRepository
import com.example.patients.data.repository.PatientRepository
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AllConsultationsViewModel(
    private val patientRepository: PatientRepository,
    private val consultationRepository: ConsultationRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<AllConsultationsUiState>(AllConsultationsUiState.Loading)
    val uiState: StateFlow<AllConsultationsUiState> = _uiState.asStateFlow()

    private val _messages = MutableSharedFlow<String>()
    val messages: SharedFlow<String> = _messages.asSharedFlow()



    fun load() {
        _uiState.value = AllConsultationsUiState.Loading
        viewModelScope.launch {
            val patientsDeferred = async { patientRepository.getPatients() }
            val consultationsDeferred = async { consultationRepository.getConsultations() }
            val patientsResult = patientsDeferred.await()
            val consultationsResult = consultationsDeferred.await()

            val error = patientsResult.exceptionOrNull() ?: consultationsResult.exceptionOrNull()
            if (error != null) {
                _uiState.value = AllConsultationsUiState.Error(error.message ?: "Erreur inconnue")
                return@launch
            }

            val patients = patientsResult.getOrThrow()
            val noms = patients.associate { p -> p.id to "${p.prenom} ${p.nom}" }

            val items = consultationsResult.getOrThrow()
                .sortedByDescending { c -> c.date ?: "" }
                .map { c ->
                    ConsultationItem(c, c.patientId?.let { id -> noms[id] } ?: "Patient inconnu")
                }
            _uiState.value = AllConsultationsUiState.Success(items, patients)
        }
    }

    fun addConsultation(request: ConsultationRequest) {
        viewModelScope.launch {
            consultationRepository.addConsultation(request)
                .onSuccess {
                    _messages.emit("Consultation ajoutée")
                    load()
                }
                .onFailure { e -> _messages.emit(e.message ?: "Erreur inconnue") }
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as PatientsApplication
                AllConsultationsViewModel(
                    app.container.patientRepository,
                    app.container.consultationRepository
                )
            }
        }
    }
}