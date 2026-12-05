package com.example.patients.data.repository

import com.example.patients.data.local.PatientDao
import com.example.patients.data.local.UserPreferencesRepository
import com.example.patients.data.local.toEntity
import com.example.patients.data.local.toPatient
import com.example.patients.data.model.Patient
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class OfflinePatientRepository(
    private val remote: PatientRepository,
    private val dao: PatientDao,
    private val prefs: UserPreferencesRepository
) {

    // Lecture : toujours Room, jamais l'API
    fun observePatients(): Flow<List<Patient>> =
        dao.observerTous().map { liste -> liste.map { it.toPatient() } }

    // Écriture : API -> Room. Lève une exception si l'API est injoignable.
    suspend fun refresh() {
        val distants = remote.getPatients().getOrThrow()
        // 1) remplacer le contenu de Room
        dao.remplacerTout(distants.map { it.toEntity() })
        // 2) enregistrer la date de synchro
        prefs.setDerniereSynchro(System.currentTimeMillis())
    }
}