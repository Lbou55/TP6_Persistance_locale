package com.example.patients.data.model

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonPrimitive

@Serializable
data class Consultation(
    val id: String,
    val date: String? = null,
    val motif: String? = null,
    val traitement: String? = null,
    val notes: String? = null,
    // Selon l'API : un id (String) ou un objet patient complet
    val patient: JsonElement? = null
) {
    // Id du patient, que `patient` soit une chaîne ou un objet
    val patientId: String?
        get() = when (val p = patient) {
            is JsonPrimitive -> p.contentOrNull
            is JsonObject -> (p["id"] ?: p["_id"])?.jsonPrimitive?.contentOrNull
            else -> null
        }
}