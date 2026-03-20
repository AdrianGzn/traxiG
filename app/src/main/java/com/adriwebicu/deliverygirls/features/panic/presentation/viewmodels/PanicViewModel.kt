package com.adriwebicu.deliverygirls.features.panic.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.adriwebicu.deliverygirls.core.auth.TokenManager
import com.adriwebicu.deliverygirls.core.hardware.domain.GpsManager
import com.adriwebicu.deliverygirls.core.hardware.domain.SoundManager
import com.adriwebicu.deliverygirls.core.hardware.domain.VibratorManager
import com.adriwebicu.deliverygirls.features.panic.domain.entities.PanicAlert
import com.adriwebicu.deliverygirls.features.panic.domain.usecases.CreatePanicAlertUseCase
import com.adriwebicu.deliverygirls.features.panic.domain.usecases.GetAllPanicsUseCase
import com.adriwebicu.deliverygirls.features.panic.domain.usecases.GetMyPanicsUseCase
import com.adriwebicu.deliverygirls.features.panic.domain.usecases.ObservePanicAlertsUseCase
import com.adriwebicu.deliverygirls.features.panic.domain.usecases.UpdatePanicStatusUseCase
import com.adriwebicu.deliverygirls.features.panic.presentation.screens.PanicUIState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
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
    private val soundManager: SoundManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(PanicUIState())
    val uiState: StateFlow<PanicUIState> = _uiState.asStateFlow()

    private val _showPanicConfirmation = MutableStateFlow(false)
    val showPanicConfirmation: StateFlow<Boolean> = _showPanicConfirmation.asStateFlow()

    private val _newPanicAlert = MutableSharedFlow<PanicAlert?>()
    val newPanicAlert = _newPanicAlert.asSharedFlow()

    private var observeJob: kotlinx.coroutines.Job? = null
    private var lastAlertId: Int? = null

    init {
        Timber.d("PanicViewModel initialized")
    }

    fun startObservingAlerts() {
        Timber.d("PanicViewModel - Starting to observe alerts")
        observeJob?.cancel()

        observeJob = observePanicAlertsUseCase()
            .onEach { alert ->
                Timber.d("PanicViewModel - ✅ SSE CONNECTED - New alert received: ID=${alert.id}, Status=${alert.status}")
                Timber.d("PanicViewModel - Alert details: Driver=${alert.driverName}, Passenger=${alert.passengerName}")

                if (lastAlertId != alert.id) {
                    lastAlertId = alert.id
                    Timber.d("PanicViewModel - New alert detected, triggering vibration and sound")
                    vibratorManager.vibratePattern(longArrayOf(0, 300, 200, 300))
                    soundManager.playAlertSound()
                    viewModelScope.launch {
                        kotlinx.coroutines.delay(2000)
                        soundManager.stopSound()
                    }
                }

                _newPanicAlert.emit(alert)
                _uiState.update { currentState ->
                    val updatedList = currentState.allPanics.toMutableList()
                    val existingIndex = updatedList.indexOfFirst { it.id == alert.id }
                    if (existingIndex >= 0) {
                        updatedList[existingIndex] = alert
                        Timber.d("PanicViewModel - Updated existing alert in list")
                    } else {
                        updatedList.add(0, alert)
                        Timber.d("PanicViewModel - Added new alert to list, total count: ${updatedList.size}")
                    }
                    currentState.copy(
                        allPanics = updatedList.sortedByDescending { it.id },
                        lastPanicAlert = alert
                    )
                }
            }
            .launchIn(viewModelScope)

        Timber.d("PanicViewModel - SSE observation job started: ${observeJob != null}")
    }

    fun stopObservingAlerts() {
        Timber.d("PanicViewModel - Stopping observation")
        observeJob?.cancel()
        observeJob = null
        soundManager.stopSound()
        Timber.d("PanicViewModel - SSE observation stopped")
    }

    fun showPanicConfirmation() {
        _showPanicConfirmation.value = true
    }

    fun hidePanicConfirmation() {
        _showPanicConfirmation.value = false
    }

    fun loadAllPanics() {
        Timber.d("PanicViewModel - Loading all panics")
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            try {
                val result = getAllPanicsUseCase()
                result.onSuccess { panics ->
                    Timber.d("PanicViewModel - Loaded ${panics.size} panics successfully")
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            allPanics = panics.sortedByDescending { it.id },
                            error = null
                        )
                    }
                }.onFailure { exception ->
                    Timber.e(exception, "PanicViewModel - Failed to load all panics")
                    _uiState.update {
                        it.copy(isLoading = false, error = exception.message ?: "Error al cargar alertas")
                    }
                }
            } catch (e: Exception) {
                Timber.e(e, "PanicViewModel - Exception loading all panics")
                _uiState.update {
                    it.copy(isLoading = false, error = e.message ?: "Error al cargar alertas")
                }
            }
        }
    }

    fun loadMyPanics() {
        Timber.d("PanicViewModel - Loading my panics")
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            try {
                val result = getMyPanicsUseCase()
                result.onSuccess { panics ->
                    Timber.d("PanicViewModel - Loaded ${panics.size} my panics successfully")
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            myPanics = panics.sortedByDescending { it.id },
                            error = null
                        )
                    }
                }.onFailure { exception ->
                    Timber.e(exception, "PanicViewModel - Failed to load my panics")
                    _uiState.update {
                        it.copy(isLoading = false, error = exception.message ?: "Error al cargar mis alertas")
                    }
                }
            } catch (e: Exception) {
                Timber.e(e, "PanicViewModel - Exception loading my panics")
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
        Timber.d("PanicViewModel - Sending panic alert at location: ($driverLatitude, $driverLongitude)")
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            try {
                val result = createPanicAlertUseCase(
                    driverLatitude = driverLatitude,
                    driverLongitude = driverLongitude,
                    passengerLatitude = passengerLatitude,
                    passengerLongitude = passengerLongitude
                )
                result.onSuccess { alert ->
                    Timber.d("PanicViewModel - Panic alert sent successfully, ID: ${alert.id}")
                    vibratorManager.vibratePattern(longArrayOf(0, 300, 200, 300))
                    soundManager.playAlertSound()
                    viewModelScope.launch {
                        kotlinx.coroutines.delay(2000)
                        soundManager.stopSound()
                    }

                    _uiState.update {
                        it.copy(isLoading = false, lastPanicAlert = alert, error = null)
                    }
                    val role = tokenManager.getRoleFromToken()
                    Timber.d("PanicViewModel - User role: $role")
                    if (role == "driver" || role == "passenger") {
                        loadMyPanics()
                    }
                }.onFailure { exception ->
                    Timber.e(exception, "PanicViewModel - Failed to send panic alert")
                    _uiState.update {
                        it.copy(isLoading = false, error = exception.message ?: "Error al enviar alerta")
                    }
                }
            } catch (e: Exception) {
                Timber.e(e, "PanicViewModel - Exception sending panic alert")
                _uiState.update {
                    it.copy(isLoading = false, error = e.message ?: "Error al enviar alerta")
                }
            }
        }
    }

    fun sendPanicAlertWithGps() {
        viewModelScope.launch {
            Timber.d("PanicViewModel - Sending panic with GPS")
            _uiState.update { it.copy(isLoading = true, error = null) }

            val location = gpsManager.getCurrentLocation()

            if (location == null) {
                Timber.w("PanicViewModel - Could not get GPS location")
                _uiState.update {
                    it.copy(isLoading = false, error = "No se pudo obtener la ubicación GPS")
                }
                return@launch
            }

            val (latitude, longitude) = location
            Timber.d("PanicViewModel - GPS location obtained: $latitude, $longitude")

            sendPanicAlert(
                driverLatitude = latitude,
                driverLongitude = longitude,
                passengerLatitude = latitude,
                passengerLongitude = longitude
            )
        }
    }

    fun updatePanicStatus(panicId: Int, status: String) {
        Timber.d("PanicViewModel - Updating panic $panicId to status: $status")
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            try {
                val result = updatePanicStatusUseCase(panicId, status)
                result.onSuccess { updatedAlert ->
                    Timber.d("PanicViewModel - Panic $panicId updated successfully")
                    _uiState.update { state ->
                        val updatedList = state.allPanics.map {
                            if (it.id == panicId) updatedAlert else it
                        }
                        state.copy(
                            isLoading = false,
                            allPanics = updatedList.sortedByDescending { it.id },
                            error = null
                        )
                    }
                }.onFailure { exception ->
                    Timber.e(exception, "PanicViewModel - Failed to update panic status")
                    _uiState.update {
                        it.copy(isLoading = false, error = exception.message ?: "Error al actualizar estado")
                    }
                }
            } catch (e: Exception) {
                Timber.e(e, "PanicViewModel - Exception updating panic status")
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
        Timber.d("PanicViewModel - onCleared")
        super.onCleared()
        stopObservingAlerts()
        soundManager.stopSound()
    }
}