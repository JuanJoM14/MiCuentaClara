package com.micuentaclara

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.room.Room
import com.micuentaclara.data.database.AppDatabase
import com.micuentaclara.data.repository.MovementRepository
import com.micuentaclara.presentation.navigation.MiCuentaClaraApp
import com.micuentaclara.presentation.viewmodel.MainViewModel
import com.micuentaclara.presentation.viewmodel.MainViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val database = Room.databaseBuilder(
            applicationContext,
            AppDatabase::class.java,
            "mi_cuenta_clara.db"
        ).build()

        val factory = MainViewModelFactory(MovementRepository(database.movementDao()))

        setContent {
            val viewModel: MainViewModel = viewModel(factory = factory)
            Surface(color = MaterialTheme.colorScheme.background) {
                MiCuentaClaraApp(viewModel = viewModel)
            }
        }
    }
}
