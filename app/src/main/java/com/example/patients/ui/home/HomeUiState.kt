package com.example.patients.ui.home

sealed interface HomeUiState {
    data object Loading : HomeUiState
    data class Success(val patientsCount: Int, val consultationsCount: Int) : HomeUiState
    data class Error(val message: String) : HomeUiState
}