package com.example.patients.ui.patients

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.patients.PatientsApplication
import com.example.patients.data.local.Tri
import com.example.patients.data.local.UserPreferencesRepository
import com.example.patients.data.model.Patient
import com.example.patients.data.model.PatientRequest
import com.example.patients.data.repository.OfflinePatientRepository
import com.example.patients.data.repository.PatientRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class PatientViewModel(
    private val remote: PatientRepository,          // écritures : POST / PUT / DELETE
    private val offline: OfflinePatientRepository,  // lecture : Room, synchro : API -> Room
    prefs: UserPreferencesRepository
) : ViewModel() {

    // Filtre choisi : null = Tous, sinon "Actif" ou "Inactif"
    private val _filtre = MutableStateFlow<String?>(null)
    val filtre: StateFlow<String?> = _filtre.asStateFlow()

    private val _enChargement = MutableStateFlow(true)
    private val _erreur = MutableStateFlow<String?>(null)

    // true quand la dernière synchronisation avec l'API a échoué
    private val _horsLigne = MutableStateFlow(false)
    val horsLigne: StateFlow<Boolean> = _horsLigne.asStateFlow()

    // Date de la dernière synchronisation réussie (lue dans le DataStore)
    val derniereSynchro: StateFlow<Long?> = prefs.parametres
        .map { it.derniereSynchro }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    private val _messages = MutableSharedFlow<String>()
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    // L'écran observe Room ; combine recalcule l'état dès qu'une source change
    val uiState: StateFlow<PatientsUiState> = combine(
        offline.observePatients(), prefs.parametres, _filtre, _enChargement, _erreur
    ) { patients, p, filtre, enChargement, erreur ->
        when {
            // Rien en local et synchro en cours : on attend
            patients.isEmpty() && enChargement -> PatientsUiState.Loading
            // Rien en local et la synchro a échoué : on affiche l'erreur
            patients.isEmpty() && erreur != null -> PatientsUiState.Error(erreur)
            else -> {
                val filtres = if (filtre == null) patients else patients.filter { it.statut == filtre }
                val tries = when (p.tri) {
                    Tri.NOM -> filtres.sortedBy { it.nom.lowercase() }
                    Tri.AGE -> filtres.sortedBy { it.age ?: Int.MAX_VALUE }   // sans âge : en dernier
                }
                PatientsUiState.Success(tries)
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), PatientsUiState.Loading)

    init {
        loadPatients()
    }

    fun setFiltre(statut: String?) {
        _filtre.value = statut      // filtre local : pas besoin de rappeler l'API
    }

    // Appelle l'API ; si elle répond, Room est mise à jour et l'écran suit tout seul
    fun loadPatients() {
        viewModelScope.launch {
            _enChargement.value = true
            try {
                offline.refresh()
                _horsLigne.value = false
                _erreur.value = null
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                // API injoignable : on garde les données locales
                _horsLigne.value = true
                _erreur.value = e.message ?: "Erreur inconnue"
            } finally {
                _enChargement.value = false
            }
        }
    }

    fun addPatient(request: PatientRequest) {
        viewModelScope.launch {
            remote.createPatient(request)
                .onSuccess { patient ->
                    _messages.emit("${patient.prenom} ${patient.nom} ajouté")
                    loadPatients()
                }
                .onFailure { e -> _messages.emit(e.message ?: "Ajout impossible") }
        }
    }

    fun updatePatient(id: String, request: PatientRequest) {
        viewModelScope.launch {
            remote.updatePatient(id, request)
                .onSuccess { patient ->
                    _messages.emit("${patient.prenom} ${patient.nom} modifié")
                    loadPatients()
                }
                .onFailure { e -> _messages.emit(e.message ?: "Modification impossible") }
        }
    }

    fun deletePatient(patient: Patient) {
        viewModelScope.launch {
            remote.deletePatient(patient.id)
                .onSuccess {
                    _messages.emit("${patient.prenom} ${patient.nom} supprimé")
                    loadPatients()
                }
                .onFailure { e -> _messages.emit(e.message ?: "Suppression impossible") }
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as PatientsApplication
                PatientViewModel(
                    app.container.patientRepository,
                    app.container.offlinePatientRepository,
                    app.container.userPreferencesRepository
                )
            }
        }
    }
}