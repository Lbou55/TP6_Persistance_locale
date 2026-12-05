package com.example.patients.ui.consultations

import com.example.patients.data.model.Consultation
import com.example.patients.data.model.Patient

data class ConsultationItem(val consultation: Consultation, val patientName: String)

sealed interface AllConsultationsUiState {
    data object Loading : AllConsultationsUiState
    data class Success(
        val items: List<ConsultationItem>,
        val patients: List<Patient>
    ) : AllConsultationsUiState
    data class Error(val message: String) : AllConsultationsUiState
}