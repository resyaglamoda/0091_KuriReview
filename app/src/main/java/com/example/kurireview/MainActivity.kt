package com.example.kurireview

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.kurireview.data.repository.CatalogRepository
import com.example.kurireview.data.repository.WatchlistRepository
import com.example.kurireview.data.repository.ReviewRepository
import com.example.kurireview.data.repository.AdminAnimeRepository
import com.example.kurireview.data.repository.AdminAnimeOptionsRepository
import com.example.kurireview.data.remote.AdminOtherApiService
import com.example.kurireview.navigation.AuthNavGraph
import com.example.kurireview.navigation.UserCatalogNavGraph
import com.example.kurireview.navigation.AdminNavGraph
import com.example.kurireview.ui.screens.auth.SplashScreen
import com.example.kurireview.ui.theme.KuriBackground
import com.example.kurireview.ui.theme.KuriReviewTheme
import com.example.kurireview.viewmodel.AuthViewModel

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        val application =
            applicationContext as KuriReviewApplication

        setContent {
            KuriReviewTheme {
                val authViewModel: AuthViewModel = viewModel(
                    factory = AuthViewModel.Factory(
                        application.container.authRepository
                    )
                )

                KuriReviewApp(
    authViewModel,
    application.container.catalogRepository,
    application.container.watchlistRepository,
    application.container.reviewRepository,
    application.container.adminAnimeRepository,
    application.container.adminAnimeOptionsRepository,
    application.container.adminOtherApi
)
            }
        }
    }
}

@Composable
private fun KuriReviewApp(
    authViewModel: AuthViewModel,
    catalogRepository: CatalogRepository,
    watchlistRepository: WatchlistRepository,
    reviewRepository: ReviewRepository,
    adminAnimeRepository: AdminAnimeRepository,
    adminAnimeOptionsRepository: AdminAnimeOptionsRepository,
    adminOtherApi: AdminOtherApiService
) {
    var showSplash by remember {
        mutableStateOf(true)
    }

    val state by authViewModel.uiState.collectAsState()

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = KuriBackground
    ) {
        when {
            showSplash -> {
                SplashScreen(
                    onFinished = {
                        showSplash = false
                    }
                )
            }

            state.isCheckingSession -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            state.isAuthenticated -> {
                val user = requireNotNull(state.user)

                if (user.isAdmin) {
                    AdminNavGraph(
                        user = user,
                        adminAnimeRepository = adminAnimeRepository,
                        adminAnimeOptionsRepository = adminAnimeOptionsRepository,
                        adminOtherApi = adminOtherApi,
                        onLogout = authViewModel::logout
                    )
                } else {
                    UserCatalogNavGraph(
    repository = catalogRepository,
                        watchlistRepository = watchlistRepository,
                        reviewRepository = reviewRepository,
    user = user,
    isLoggingOut = state.isLoading,
    onLogout = authViewModel::logout
)
                }
            }

            state.sessionCheckFailed -> {
                SessionRetryScreen(
                    message = state.error
                        ?: "Could not verify your session.",
                    onRetry = authViewModel::checkSession,
                    onLogout = authViewModel::logout,
                    isLoading = state.isLoading
                )
            }

            else -> {
                AuthNavGraph(
                    state = state,
                    viewModel = authViewModel
                )
            }
        }
    }
}

@Composable
private fun SessionRetryScreen(
    message: String,
    onRetry: () -> Unit,
    onLogout: () -> Unit,
    isLoading: Boolean
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Session verification",
                style = MaterialTheme.typography.headlineMedium
            )

            Text(message)

            Button(
                onClick = onRetry,
                enabled = !isLoading
            ) {
                Text("Try again")
            }

            TextButton(
                onClick = onLogout,
                enabled = !isLoading
            ) {
                Text("Sign out")
            }
        }
    }
}