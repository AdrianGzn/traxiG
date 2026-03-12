package com.adriwebicu.deliverygirls.features.panic.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.adriwebicu.deliverygirls.core.auth.TokenManager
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
    private val tokenManager: TokenManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(PanicUIState())
    val uiState: StateFlow<PanicUIState> = _uiState.asStateFlow()

    private val _showPanicConfirmation = MutableStateFlow(false)
    val showPanicConfirmation: StateFlow<Boolean> = _showPanicConfirmation.asStateFlow()

    private val _newPanicAlert = MutableSharedFlow<PanicAlert?>()
    val newPanicAlert = _newPanicAlert.asSharedFlow()

    private var observeJob: kotlinx.coroutines.Job? = null

    init {
        checkUserRoleAndObserve()
    }

    private fun checkUserRoleAndObserve() {
        val role = tokenManager.getRoleFromToken()
        if (role == "admin") {
            startObservingAlerts()
        }
    }

    fun startObservingAlerts() {
        observeJob?.cancel()
        observeJob = observePanicAlertsUseCase()
            .onEach { alert ->
                _newPanicAlert.emit(alert)
                _uiState.update { currentState ->
                    val updatedList = currentState.myPanics.toMutableList()
                    val existingIndex = updatedList.indexOfFirst { it.id == alert.id }
                    if (existingIndex >= 0) {
                        updatedList[existingIndex] = alert
                    } else {
                        updatedList.add(0, alert)
                    }
                    currentState.copy(
                        myPanics = updatedList.sortedByDescending { it.id },
                        lastPanicAlert = alert
                    )
                }
                Timber.d("New panic alert received: ${alert.id}")
            }
            .launchIn(viewModelScope)
    }

    fun stopObservingAlerts() {
        observeJob?.cancel()
        observeJob = null
    }

    fun showPanicConfirmation() {
        _showPanicConfirmation.value = true
    }

    fun hidePanicConfirmation() {
        _showPanicConfirmation.value = false
    }

    fun loadAllPanics() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            try {
                val result = getAllPanicsUseCase()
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
                        it.copy(
                            isLoading = false,
                            error = exception.message ?: "Error al cargar alertas"
                        )
                    }
                }
            } catch (e: Exception) {
                Timber.e(e, "Error loading panics")
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = e.message ?: "Error al cargar alertas"
                    )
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
                        it.copy(
                            isLoading = false,
                            error = exception.message ?: "Error al cargar mis alertas"
                        )
                    }
                }
            } catch (e: Exception) {
                Timber.e(e, "Error loading my panics")
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = e.message ?: "Error al cargar mis alertas"
                    )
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
                    driverLatitude = driverLatitude,
                    driverLongitude = driverLongitude,
                    passengerLatitude = passengerLatitude,
                    passengerLongitude = passengerLongitude
                )
                result.onSuccess { alert ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            lastPanicAlert = alert,
                            error = null
                        )
                    }
                    val role = tokenManager.getRoleFromToken()
                    if (role == "driver" || role == "passenger") {
                        loadMyPanics()
                    }
                }.onFailure { exception ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = exception.message ?: "Error al enviar alerta"
                        )
                    }
                }
            } catch (e: Exception) {
                Timber.e(e, "Error sending panic alert")
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = e.message ?: "Error al enviar alerta"
                    )
                }
            }
        }
    }

    fun updatePanicStatus(panicId: Int, status: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            try {
                val result = updatePanicStatusUseCase(panicId, status)
                result.onSuccess { updatedAlert ->
                    _uiState.update { state ->
                        val updatedList = state.myPanics.map {
                            if (it.id == panicId) updatedAlert else it
                        }
                        state.copy(
                            isLoading = false,
                            myPanics = updatedList.sortedByDescending { it.id },
                            error = null
                        )
                    }
                }.onFailure { exception ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = exception.message ?: "Error al actualizar estado"
                        )
                    }
                }
            } catch (e: Exception) {
                Timber.e(e, "Error updating panic status")
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = e.message ?: "Error al actualizar estado"
                    )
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
    }
}