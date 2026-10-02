package com.happiguest

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.compose.rememberNavController
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import com.happiguest.core.designsystem.theme.IvoryBackground
import com.happiguest.core.designsystem.theme.HappiGuestTheme
import com.happiguest.navigation.AppNavHost

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val app = application as HappiGuestApplication
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    app.container.authRepository.observeCurrentUser().collectLatest { user ->
                        if (user == null) {
                            app.container.eventContextRepository.clear()
                        } else {
                            app.container.eventContextRepository.refresh()
                        }
                    }
                }
                launch {
                    combine(
                        app.container.authRepository.observeCurrentUser(),
                        app.container.eventContextRepository.observeSelectedEventId(),
                    ) { user, eventId -> if (user != null) eventId else null }
                        .collectLatest { eventId ->
                            if (eventId != null) {
                                app.container.dataRefreshCoordinator.runWhileActive()
                            }
                        }
                    }
            }
        }
        setContent {
            HappiGuestTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = IvoryBackground
                ) {
                    val navController = rememberNavController()
                    AppNavHost(navController = navController)
                }
            }
        }
    }
}

