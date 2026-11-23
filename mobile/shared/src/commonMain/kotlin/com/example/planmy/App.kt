package com.example.planmy

import androidx.compose.runtime.Composable
import com.example.planmy.di.appModule
import com.example.planmy.presentation.app.AppContent
import com.example.planmy.presentation.common.theme.PlanMyTheme
import org.koin.compose.KoinApplication

@Composable
fun App() {
    KoinApplication(application = { modules(appModule) }) {
        PlanMyTheme {
            AppContent()
        }
    }
}
