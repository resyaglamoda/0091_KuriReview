package com.example.kurireview.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.kurireview.data.model.User
import com.example.kurireview.data.repository.AdminAnimeRepository
import com.example.kurireview.data.repository.AdminAnimeOptionsRepository
import com.example.kurireview.data.remote.AdminOtherApiService
import com.example.kurireview.ui.screens.admin.AdminOtherScreen
import com.example.kurireview.ui.screens.admin.AdminAnimeScreen
import com.example.kurireview.viewmodel.AdminAnimeViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.runtime.*
import com.example.kurireview.ui.screens.admin.AdminDashboardScreen
import com.example.kurireview.ui.theme.*

private val adminPages = listOf(
    "anime" to "Manage Anime",
    "genres" to "Manage Genres",
    "studios" to "Studios",
    "users" to "Manage Users",
    "reviews" to "Moderate Reviews",
    "watchlists" to "User Watchlists"
)

@Composable
fun AdminNavGraph(
    user: User,
    adminAnimeRepository: AdminAnimeRepository,
    adminAnimeOptionsRepository: AdminAnimeOptionsRepository,
    adminOtherApi: AdminOtherApiService,
    onLogout: () -> Unit
) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "dashboard"
    ) {
        composable("dashboard") {
            AdminDashboardScreen(
                user = user,
                onOpenMenu = { route ->
                    if (adminPages.any { it.first == route }) {
                        navController.navigate(route) {
                            launchSingleTop = true
                        }
                    }
                },
                onLogout = onLogout
            )
        }

        composable("anime") { entry ->
            val vm: AdminAnimeViewModel = viewModel(
                viewModelStoreOwner = entry,
                factory = AdminAnimeViewModel.Factory(
                    repository = adminAnimeRepository,
                    optionsRepository = adminAnimeOptionsRepository
                )
            )

            val state by vm.uiState.collectAsState()

            AdminAnimeScreen(
                state = state,
                posterApi = adminOtherApi,
                onBack = {
                    navController.popBackStack()
                },
                onSearch = vm::updateSearch,
                onRefresh = vm::refresh,
                onCreate = vm::createAnime,
                onUpdate = vm::updateAnime,
                onDelete = vm::deleteAnime
            )
        }

        adminPages.filter { it.first != "anime" }.forEach { (route, title) ->
            composable(route) {
                AdminOtherScreen(
                    section = route,
                    api = adminOtherApi,
                    onBack = {
                        navController.popBackStack()
                    }
                )
            }
        }
    }
}

@Composable
private fun AdminSectionScreen(
    title: String,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(KuriBackground)
            .safeDrawingPadding()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        TextButton(onClick = onBack) {
            Text(
                text = "Back to Dashboard",
                color = KuriLavender
            )
        }

        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = KuriTextPrimary
        )

        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = KuriSurface,
            shape = RoundedCornerShape(18.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Management Module",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = KuriTextPrimary
                )

                Text(
                    text = "The management features for this section " +
                        "will be connected to the KuriReview API.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = KuriTextSecondary
                )
            }
        }
    }
}