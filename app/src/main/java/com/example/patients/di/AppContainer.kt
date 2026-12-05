package com.example.patients.di

import android.content.Context
import androidx.room.Room
import com.example.patients.data.local.AppDatabase
import com.example.patients.data.local.ProfilRepository
import com.example.patients.data.local.UserPreferencesRepository
import com.example.patients.data.local.dataStore
import com.example.patients.data.local.profilDataStore
import com.example.patients.data.remote.ConsultationApi
import com.example.patients.data.repository.ConsultationRepository
import com.example.patients.data.remote.PatientApi
import com.example.patients.data.repository.OfflinePatientRepository
import com.example.patients.data.repository.PatientRepository
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.util.concurrent.TimeUnit

// Téléphone réel : IP du PC sur le réseau Wi-Fi (port 5000 par défaut)
private const val BASE_URL = "http://192.168.0.190:5000/api/"

class AppContainer(private val context: Context) {

    // Ignore les champs JSON absents de nos classes (createdAt, updatedAt...)
    private val json = Json { ignoreUnknownKeys = true }

    // Affiche chaque requête et réponse dans Logcat (filtre : okhttp)
    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        })
        .connectTimeout(10, TimeUnit.SECONDS)
        .build()

    private val retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()

    private val patientApi: PatientApi = retrofit.create(PatientApi::class.java)

    val patientRepository = PatientRepository(patientApi, json)
    private val consultationApi: ConsultationApi = retrofit.create(ConsultationApi::class.java)

    val consultationRepository = ConsultationRepository(consultationApi, json)

    // --- Ch.5 : persistance locale ---
    val userPreferencesRepository by lazy {
        UserPreferencesRepository(context.dataStore)
    }

    val profilRepository by lazy {
        ProfilRepository(context.profilDataStore)
    }

    // Base Room créée une seule fois (Partie 4)
    private val database by lazy {
        Room.databaseBuilder(context, AppDatabase::class.java, "patients.db").build()
    }

    // Repository offline first (Partie 5) : Room = source unique de vérité
    val offlinePatientRepository by lazy {
        OfflinePatientRepository(patientRepository, database.patientDao(), userPreferencesRepository)
    }
}