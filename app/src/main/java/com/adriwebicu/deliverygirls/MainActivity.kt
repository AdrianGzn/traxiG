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
import com.adriwebicu.deliverygirls.features.trips.di.TripsModule
import com.adriwebicu.deliverygirls.ui.lazy.AppNavigation
import com.adriwebicu.deliverygirls.ui.theme.DeliveryGirlsTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val appContainer = AppContainer(applicationContext)
        val tripsModule = TripsModule(appContainer)

        setContent {
            DeliveryGirlsTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AppNavigation(
                        tripsViewModelFactory = tripsModule.provideTripsViewModelFactory(),
                        tripDetailViewModelFactory = tripsModule.provideTripDetailViewModelFactory(),
                        createTripViewModelFactory = tripsModule.provideCreateTripViewModelFactory()
                    )
                }
            }
        }
    }
}