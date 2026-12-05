package com.example.patients.data.repository

import com.example.patients.data.model.ApiError
import com.example.patients.data.model.Consultation
import com.example.patients.data.model.ConsultationRequest
import com.example.patients.data.remote.ConsultationApi
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import retrofit2.HttpException
import java.io.IOException

class ConsultationRepository(
    private val api: ConsultationApi,
    private val json: Json
) {

    // patientId = null : toutes les consultations (page d'accueil)
    suspend fun getConsultations(patientId: String? = null): Result<List<Consultation>> =
        safeCall { api.getConsultations(patientId) }

    suspend fun addConsultation(request: ConsultationRequest): Result<Consultation> =
        safeCall { api.createConsultation(request) }

    private suspend fun <T> safeCall(call: suspend () -> T): Result<T> =
        try {
            Result.success(call())
        } catch (e: HttpException) {
            Result.failure(Exception(messageFrom(e)))
        } catch (e: IOException) {
            Result.failure(Exception("Serveur injoignable. Vérifiez l'adresse et le réseau."))
        } catch (e: SerializationException) {
            Result.failure(Exception("Réponse inattendue du serveur."))
        }

    private fun messageFrom(e: HttpException): String {
        val body = e.response()?.errorBody()?.string()
        val apiError = body?.let {
            runCatching { json.decodeFromString(ApiError.serializer(), it) }.getOrNull()
        }
        return when {
            apiError == null -> "Erreur ${e.code()}"
            apiError.erreurs.isNotEmpty() -> apiError.erreurs.joinToString("\n")
            else -> apiError.message
        }
    }
}