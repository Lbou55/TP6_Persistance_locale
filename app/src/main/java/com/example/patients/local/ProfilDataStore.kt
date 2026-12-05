package com.example.patients.data.local

import android.content.Context
import androidx.datastore.core.CorruptionException
import androidx.datastore.core.DataStore
import androidx.datastore.core.Serializer
import androidx.datastore.dataStore
import kotlinx.serialization.SerializationException
import kotlinx.serialization.Serializable
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.InputStream
import java.io.OutputStream

@Serializable
data class ProfilSoignant(
    val nom: String = "",
    val specialite: String = "",
    val numeroOrdre: String = ""
)

object ProfilSerializer : Serializer<ProfilSoignant> {

    // Valeur utilisée quand le fichier n'existe pas encore
    override val defaultValue = ProfilSoignant()

    override suspend fun readFrom(input: InputStream): ProfilSoignant =
        try {
            Json.decodeFromString<ProfilSoignant>(input.readBytes().decodeToString())
        } catch (e: SerializationException) {
            throw CorruptionException("Profil illisible", e)
        }

    override suspend fun writeTo(t: ProfilSoignant, output: OutputStream) {
        output.write(Json.encodeToString(t).encodeToByteArray())
    }
}

// Une seule instance, au niveau du fichier (top-level), comme pour les préférences
val Context.profilDataStore: DataStore<ProfilSoignant> by dataStore(
    fileName = "profil.json",
    serializer = ProfilSerializer
)