package com.example.patients.data.model

import kotlinx.serialization.Serializable

@Serializable
data class ConsultationRequest(
    val patient: String,
    val date: String,
    val motif: String,
    val medecin: String,
    val traitement: String? = null,
    val notes: String? = null
)