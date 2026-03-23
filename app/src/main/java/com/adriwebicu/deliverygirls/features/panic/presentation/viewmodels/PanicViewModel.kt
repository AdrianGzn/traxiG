package com.adriwebicu.deliverygirls.features.panic.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.adriwebicu.deliverygirls.core.auth.TokenManager
import com.adriwebicu.deliverygirls.core.hardware.domain.GpsManager
import com.adriwebicu.deliverygirls.core.hardware.domain.SoundManager
import com.adriwebicu.deliverygirls.core.hardware.domain.VibratorManager
import com.adriwebicu.deliverygirls.features.panic.data.datasourses.local.dao.PanicDao
import com.adriwebicu.deliverygirls.features.panic.data.datasourses.local.entity.PanicEntity
import com.adriwebicu.deliverygirls.features.panic.domain.entities.PanicAlert
import com.adriwebicu.deliverygirls.features.panic.domain.usecases.CreatePanicAlertUseCase
import com.adriwebicu.deliverygirls.features.panic.domain.usecases.GetAllPanicsUseCase
import com.adriwebicu.deliverygirls.features.panic.domain.usecases.GetMyPanicsUseCase
import com.adriwebicu.deliverygirls.features.panic.domain.usecases.ObservePanicAlertsUseCase
import com.adriwebicu.deliverygirls.features.panic.domain.usecases.UpdatePanicStatusUseCase
import com.adriwebicu.deliverygirls.features.panic.presentation.screens.PanicUIState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

@HiltViewModel
class PanicViewModel @Inject constructor(
    private val createPanicAlertUseCase: CreatePanicAlertUseCase,
    private val getAllPanicsUseCase: GetAllPanicsUseCase,
    private val getMyPanicsUseCase: GetMyPanicsUseCase,
    private val updatePanicStatusUseCase: UpdatePanicStatusUseCase,
    private val observePanicAlertsUseCase: ObservePanicAlertsUseCase,
    private val tokenManager: TokenManager,
    private val gpsManager: GpsManager,
    private val vibratorManager: VibratorManager,
    private val soundManager: SoundManager,
    private val panicDao: PanicDao
) : ViewModel() {

    private val _uiState = MutableStateFlow(PanicUIState())
    val uiState: StateFlow<PanicUIState> = _uiState.asStateFlow()

    private val _showPanicConfirmation = MutableStateFlow(false)
    val showPanicConfirmation: StateFlow<Boolean> = _showPanicConfirmation.asStateFlow()

    private val _newPanicAlert = MutableStateFlow<PanicAlert?>(null)
    val newPanicAlert: StateFlow<PanicAlert?> = _newPanicAlert.asStateFlow()

    private var sseJob: Job? = null
    private var roomObserverJob: Job? = null
    private var lastKnownTopId: Int? = null
    val allPanicsFlow: StateFlow<List<PanicAlert>> =
        panicDao.getAllPanics()
            .map { entities -> entities.map { it.toDomainModel() } }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        Timber.d("PanicViewModel initialized")
        startObservingRoom()
    }

    private fun startObservingRoom() {
        roomObserverJob?.cancel()
        roomObserverJob = viewModelScope.launch {
            panicDao.getAllPanics()
                .distinctUntilChanged()
                .collect { entities ->
                    Timber.d("Room update received: ${entities.size} panics")

                    val panics = entities.map { it.toDomainModel() }
                    val newestPanic = panics.firstOrNull()

                    if (newestPanic != null &&
                        lastKnownTopId != null &&
                        newestPanic.id != lastKnownTopId
                    ) {
                        Timber.d("New panic detected from Room: ID=${newestPanic.id}")
                        triggerNewAlertEffects(newestPanic)
                    }

                    lastKnownTopId = newestPanic?.id

                    _uiState.update { state ->
                        state.copy(
                            allPanics = panics,
                            isLoading = false
                        )
                    }
                }
        }
    }

    private fun triggerNewAlertEffects(alert: PanicAlert) {
        viewModelScope.launch {
            vibratorManager.vibratePattern(longArrayOf(0, 300, 200, 300))
            soundManager.playAlertSound()
            _newPanicAlert.value = alert
            delay(2000)
            soundManager.stopSound()
            delay(4000)
            if (_newPanicAlert.value?.id == alert.id) {
                _newPanicAlert.value = null
            }
        }
    }
    fun startObservingAlerts() {
        Timber.d("PanicViewModel - Starting SSE (saves to Room, Room updates UI)")
        sseJob?.cancel()

        sseJob = viewModelScope.launch {
            while (isActive) {
                try {
                    Timber.d("PanicViewModel - SSE: Connecting...")
                    observePanicAlertsUseCase()
                        .collect { alert ->
                            Timber.d("PanicViewModel - SSE alert received: ID=${alert.id}, saving to Room")
                            panicDao.insertPanic(alert.toEntity())
                        }
                    Timber.w("PanicViewModel - SSE stream ended, reconnecting in 3s...")
                    delay(3000)
                } catch (e: kotlinx.coroutines.CancellationException) {
                    Timber.d("PanicViewModel - SSE cancelled cleanly")
                    throw e
                } catch (e: Exception) {
                    Timber.e(e, "PanicViewModel - SSE error, reconnecting in 3s...")
                    delay(3000)
                }
            }
        }
    }

    fun stopObservingAlerts() {
        sseJob?.cancel()
        sseJob = null
        soundManager.stopSound()
    }

    fun showPanicConfirmation() { _showPanicConfirmation.value = true }
    fun hidePanicConfirmation() { _showPanicConfirmation.value = false }

    fun loadAllPanics() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            try {
                val result = getAllPanicsUseCase()
                result.onSuccess { panics ->
                    panicDao.insertPanics(panics.map { it.toEntity() })
                    _uiState.update { it.copy(isLoading = false, error = null) }
                }.onFailure { exception ->
                    _uiState.update {
                        it.copy(isLoading = false, error = exception.message ?: "Error al cargar alertas")
                    }
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isLoading = false, error = e.message ?: "Error al cargar alertas")
                }
            }
        }
    }

    fun loadMyPanics() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            try {
                val result = getMyPanicsUseCase()
                result.onSuccess { panics ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            myPanics = panics.sortedByDescending { it.id },
                            error = null
                        )
                    }
                }.onFailure { exception ->
                    _uiState.update {
                        it.copy(isLoading = false, error = exception.message ?: "Error al cargar mis alertas")
                    }
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isLoading = false, error = e.message ?: "Error al cargar mis alertas")
                }
            }
        }
    }

    fun sendPanicAlert(
        driverLatitude: Double,
        driverLongitude: Double,
        passengerLatitude: Double,
        passengerLongitude: Double
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            try {
                val result = createPanicAlertUseCase(
                    driverLatitude, driverLongitude,
                    passengerLatitude, passengerLongitude
                )
                result.onSuccess { alert ->
                    vibratorManager.vibratePattern(longArrayOf(0, 300, 200, 300))
                    soundManager.playAlertSound()
                    launch {
                        delay(2000)
                        soundManager.stopSound()
                    }
                    panicDao.insertPanic(alert.toEntity())
                    _uiState.update { it.copy(isLoading = false, lastPanicAlert = alert, error = null) }
                    val role = tokenManager.getRoleFromToken()
                    if (role == "driver" || role == "passenger") loadMyPanics()
                }.onFailure { exception ->
                    _uiState.update {
                        it.copy(isLoading = false, error = exception.message ?: "Error al enviar alerta")
                    }
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isLoading = false, error = e.message ?: "Error al enviar alerta")
                }
            }
        }
    }

    fun sendPanicAlertWithGps() {
        viewModelScope.launch {
            val location = gpsManager.getCurrentLocation()
            if (location == null) {
                _uiState.update {
                    it.copy(isLoading = false, error = "No se pudo obtener la ubicación GPS")
                }
                return@launch
            }
            val (latitude, longitude) = location
            sendPanicAlert(latitude, longitude, latitude, longitude)
        }
    }

    fun updatePanicStatus(panicId: Int, status: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            try {
                val result = updatePanicStatusUseCase(panicId, status)
                result.onSuccess { updatedAlert ->
                    panicDao.insertPanic(updatedAlert.toEntity())
                    _uiState.update { it.copy(isLoading = false, error = null) }
                }.onFailure { exception ->
                    _uiState.update {
                        it.copy(isLoading = false, error = exception.message ?: "Error al actualizar estado")
                    }
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isLoading = false, error = e.message ?: "Error al actualizar estado")
                }
            }
        }
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }

    override fun onCleared() {
        super.onCleared()
        stopObservingAlerts()
        roomObserverJob?.cancel()
        soundManager.stopSound()
    }
}

// ─── Extensiones de mapeo ────────────────────────────────────────────────────

private fun PanicEntity.toDomainModel() = PanicAlert(
    id = id,
    date = date,
    status = status,
    driverId = driverId,
    driverName = driverName,
    driverEmail = driverEmail,
    driverPhone = driverPhone,
    driverLatitude = driverLatitude,
    driverLongitude = driverLongitude,
    passengerId = passengerId,
    passengerName = passengerName,
    passengerEmail = passengerEmail,
    passengerPhone = passengerPhone,
    passengerLatitude = passengerLatitude,
    passengerLongitude = passengerLongitude,
    tripId = tripId
)

private fun PanicAlert.toEntity() = PanicEntity(
    id = id,
    date = date,
    status = status,
    driverId = driverId,
    driverName = driverName ?: "",
    driverEmail = driverEmail ?: "",
    driverPhone = driverPhone ?: "",
    driverLatitude = driverLatitude,
    driverLongitude = driverLongitude,
    passengerId = passengerId,
    passengerName = passengerName ?: "",
    passengerEmail = passengerEmail ?: "",
    passengerPhone = passengerPhone ?: "",
    passengerLatitude = passengerLatitude,
    passengerLongitude = passengerLongitude,
    tripId = tripId,
    timestamp = System.currentTimeMillis()
)