package com.adriwebicu.deliverygirls.features.panic.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.adriwebicu.deliverygirls.core.auth.TokenManager
import com.adriwebicu.deliverygirls.core.firebase.FirebaseRealtimeManager
import com.adriwebicu.deliverygirls.core.hardware.domain.GpsManager
import com.adriwebicu.deliverygirls.core.hardware.domain.SoundManager
import com.adriwebicu.deliverygirls.core.hardware.domain.VibratorManager
import com.adriwebicu.deliverygirls.features.panic.data.datasourses.local.dao.PanicDao
import com.adriwebicu.deliverygirls.features.panic.data.datasourses.local.entity.PanicEntity
import com.adriwebicu.deliverygirls.features.panic.domain.entities.PanicAlert
import com.adriwebicu.deliverygirls.features.panic.domain.usecases.*
import com.adriwebicu.deliverygirls.features.panic.presentation.screens.PanicUIState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

@HiltViewModel
class PanicViewModel @Inject constructor(
    private val createPanicAlertUseCase: CreatePanicAlertUseCase,
    private val getPanicsUseCase: GetPanicsUseCase,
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

    private val _newPanicAlert = MutableStateFlow<PanicAlert?>(null)
    val newPanicAlert: StateFlow<PanicAlert?> = _newPanicAlert.asStateFlow()

    private var firebaseObserverJob: Job? = null
    private var lastKnownTopId: Int? = null

    val allPanicsFlow: StateFlow<List<PanicAlert>> =
        panicDao.getAllPanics()
            .map { entities -> entities.map { it.toDomain() } }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        Timber.d("PanicViewModel initialized")
        startObservingFirebase()
        startObservingRoom()
    }

    private fun startObservingRoom() {
        viewModelScope.launch {
            panicDao.getAllPanics()
                .distinctUntilChanged()
                .collect { entities ->
                    Timber.d("Room update received: ${entities.size} panics")

                    val panics = entities.map { it.toDomain() }
                    val newestPanic = panics.firstOrNull()

                    if (newestPanic != null &&
                        lastKnownTopId != null &&
                        newestPanic.id != lastKnownTopId &&
                        newestPanic.status.equals("PENDING", ignoreCase = true)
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

    fun startObservingFirebase() {
        Timber.d("PanicViewModel - Starting Firebase observer")
        firebaseObserverJob?.cancel()

        firebaseObserverJob = viewModelScope.launch {
            observePanicAlertsUseCase().collect { pendingPanics ->
                Timber.d("Firebase - Received ${pendingPanics.size} pending panics")
                pendingPanics.forEach { panicData ->
                    val existingPanic = panicDao.getPanicById(panicData.id)
                    if (existingPanic == null) {
                        Timber.d("Firebase - New panic: ID=${panicData.id}, saving to Room")
                        panicDao.insertPanic(panicData.toEntity())
                    }
                }
            }
        }
    }

    fun stopObservingFirebase() {
        firebaseObserverJob?.cancel()
        firebaseObserverJob = null
        soundManager.stopSound()
    }

    fun loadAllPanics() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            try {
                getPanicsUseCase().collect { panics ->
                    if (panics.isNotEmpty()) {
                        val entities = panics.map { it.toEntity() }
                        panicDao.insertPanics(entities)
                    }
                    _uiState.update { it.copy(isLoading = false, error = null) }
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isLoading = false, error = e.message ?: "Error al cargar alertas")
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
                result.onSuccess { panicData ->
                    vibratorManager.vibratePattern(longArrayOf(0, 300, 200, 300))
                    soundManager.playAlertSound()
                    launch {
                        delay(2000)
                        soundManager.stopSound()
                    }
                    panicDao.insertPanic(panicData.toEntity())
                    _uiState.update { it.copy(isLoading = false, error = null) }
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
                result.onSuccess {
                    val updatedPanic = panicDao.getPanicById(panicId)?.copy(status = status.uppercase())
                    if (updatedPanic != null) {
                        panicDao.insertPanic(updatedPanic)
                    }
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
        stopObservingFirebase()
        soundManager.stopSound()
    }
}

private fun PanicEntity.toDomain(): PanicAlert {
    return PanicAlert(
        id = id,
        date = date,
        status = status,
        driverId = driverId,
        driverLatitude = driverLatitude,
        driverLongitude = driverLongitude,
        driverEmail = driverEmail,
        driverPhone = driverPhone,
        driverName = driverName,
        passengerId = passengerId,
        passengerLatitude = passengerLatitude,
        passengerLongitude = passengerLongitude,
        passengerEmail = passengerEmail,
        passengerPhone = passengerPhone,
        passengerName = passengerName,
        tripId = tripId
    )
}

private fun PanicAlert.toEntity(): PanicEntity {
    return PanicEntity(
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
}

private fun FirebaseRealtimeManager.PanicData.toEntity(): PanicEntity {
    return PanicEntity(
        id = id,
        date = date,
        status = status,
        driverId = driver_id,
        driverName = "",
        driverEmail = "",
        driverPhone = "",
        driverLatitude = driver_latitude,
        driverLongitude = driver_longitude,
        passengerId = passenger_id,
        passengerName = "",
        passengerEmail = "",
        passengerPhone = "",
        passengerLatitude = passenger_latitude,
        passengerLongitude = passenger_longitude,
        tripId = trip_id,
        timestamp = System.currentTimeMillis()
    )
}