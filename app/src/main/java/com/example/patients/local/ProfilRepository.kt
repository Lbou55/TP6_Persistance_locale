package com.example.patients.data.local

import androidx.datastore.core.DataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import java.io.IOException

class ProfilRepository(private val dataStore: DataStore<ProfilSoignant>) {

    // Lecture : un Flow du profil complet
    val profil: Flow<ProfilSoignant> = dataStore.data
        .catch { e ->
            if (e is IOException) emit(ProfilSoignant()) else throw e
        }

    // Écriture : on copie l'objet en changeant seulement un champ
    suspend fun changerSpecialite(s: String) {
        dataStore.updateData { it.copy(specialite = s) }
    }

    // Ajout par rapport à l'énoncé : sans nom, l'en-tête afficherait « Dr  — ... »
    suspend fun changerNom(n: String) {
        dataStore.updateData { it.copy(nom = n) }
    }
}