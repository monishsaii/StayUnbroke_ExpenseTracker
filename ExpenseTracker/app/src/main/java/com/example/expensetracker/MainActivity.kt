package com.example.expensetracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.expensetracker.data.repository.AuthRepository
import com.example.expensetracker.navigation.ExpenseTrackerRoot
import com.example.expensetracker.navigation.Screen
import com.example.expensetracker.ui.theme.CurrencyViewModel
import com.example.expensetracker.ui.theme.ExpenseTrackerTheme
import com.example.expensetracker.ui.theme.LocalCurrencyCode
import com.example.expensetracker.ui.theme.ThemeViewModel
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
            // Single Activity-scoped instances — read here, mutated via callbacks
            // threaded down through NavGraph/SettingsScreen (see each ViewModel's doc comment).
            val themeViewModel: ThemeViewModel = hiltViewModel()
            val darkModeEnabled by themeViewModel.darkModeEnabled.collectAsStateWithLifecycle()

            val currencyViewModel: CurrencyViewModel = hiltViewModel()
            val currencyCode by currencyViewModel.currencyCode.collectAsStateWithLifecycle()

            ExpenseTrackerTheme(darkTheme = darkModeEnabled) {
                CompositionLocalProvider(LocalCurrencyCode provides currencyCode) {
                    ExpenseTrackerRoot(
                        postSplashDestination = postSplashDestination,
                        darkModeEnabled = darkModeEnabled,
                        onToggleDarkMode = themeViewModel::setDarkModeEnabled,
                        currencyCode = currencyCode,
                        onChangeCurrency = currencyViewModel::setCurrencyCode
                    )
                }
            }
        }
    }
}
