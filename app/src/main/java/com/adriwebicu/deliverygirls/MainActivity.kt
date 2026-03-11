package com.adriwebicu.deliverygirls

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.adriwebicu.deliverygirls.core.di.AppContainer
import com.adriwebicu.deliverygirls.features.auth.data.repository.AuthRepositoryImpl
import com.adriwebicu.deliverygirls.features.auth.domain.usecase.LoginUseCase
import com.adriwebicu.deliverygirls.features.auth.presentation.viewmodels.LoginViewModelFactory
import com.adriwebicu.deliverygirls.features.trips.di.TripsModule
import com.adriwebicu.deliverygirls.ui.lazy.AppNavigation
import com.adriwebicu.deliverygirls.ui.theme.DeliveryGirlsTheme
import android.Manifest
import android.content.pm.PackageManager
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
            != PackageManager.PERMISSION_GRANTED ||
            ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION)
            != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                ),
                100
            )
        }

        val appContainer = AppContainer(applicationContext)

        val authRepository = AuthRepositoryImpl(appContainer.authApi)
        val loginUseCase = LoginUseCase(authRepository)
        val loginViewModelFactory = LoginViewModelFactory(
            loginUseCase = loginUseCase,
            tokenManager = appContainer.tokenManager
        )
        val tripsModule = TripsModule(appContainer)

        setContent {
            DeliveryGirlsTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AppNavigation(
                        loginViewModelFactory = loginViewModelFactory,
                        tripsViewModelFactory = tripsModule.provideTripsViewModelFactory(),
                        tripDetailViewModelFactory = tripsModule.provideTripDetailViewModelFactory(),
                        createTripViewModelFactory = tripsModule.provideCreateTripViewModelFactory(),
                        tokenManager = appContainer.tokenManager
                    )
                }
            }
        }
    }
}