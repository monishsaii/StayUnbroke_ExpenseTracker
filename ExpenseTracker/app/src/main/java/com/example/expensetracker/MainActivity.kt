package com.example.expensetracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.expensetracker.data.repository.AuthRepository
import com.example.expensetracker.navigation.ExpenseTrackerRoot
import com.example.expensetracker.navigation.Screen
import com.example.expensetracker.ui.theme.ExpenseTrackerTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var authRepository: AuthRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val postSplashDestination = if (authRepository.isLoggedIn) Screen.Dashboard.route else Screen.Login.route

        setContent {
            ExpenseTrackerTheme {
                ExpenseTrackerRoot(postSplashDestination = postSplashDestination)
            }
        }
    }
}
