package com.example.patients.data.remote

import com.example.patients.data.model.Consultation
import com.example.patients.data.model.ConsultationRequest
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

interface ConsultationApi {

    @GET("consultations")
    suspend fun getConsultations(@Query("patient") patientId: String? = null): List<Consultation>

    @POST("consultations")
    suspend fun createConsultation(@Body request: ConsultationRequest): Consultation
}