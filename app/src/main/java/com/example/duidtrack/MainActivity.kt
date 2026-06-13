package com.example.duidtrack

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import com.example.duidtrack.data.auth.AuthSessionStore
import com.example.duidtrack.data.database.AppDatabase
import com.example.duidtrack.data.repository.AuthRepository
import com.example.duidtrack.ui.navigation.DuitTrackNavHost
import com.example.duidtrack.ui.theme.DuitTrackTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val database = AppDatabase.getDatabase(this)
        val authRepository = AuthRepository(
            userDao = database.userDao(),
            sessionStore = AuthSessionStore(this)
        )

        setContent {
            DuitTrackTheme(darkTheme = true) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()
                    DuitTrackNavHost(
                        navController = navController,
                        authRepository = authRepository,
                        expenseDao = database.expenseDao(),
                        categoryDao = database.categoryDao(),
                        playerStateDao = database.playerStateDao(),
                        achievementDao = database.achievementDao(),
                        questDao = database.questDao()
                    )
                }
            }
        }
    }
}
