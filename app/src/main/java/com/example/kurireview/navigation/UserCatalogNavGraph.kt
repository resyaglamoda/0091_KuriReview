package com.example.kurireview.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.example.kurireview.data.model.User
import com.example.kurireview.data.repository.CatalogRepository
import com.example.kurireview.data.repository.WatchlistRepository
import com.example.kurireview.data.repository.ReviewRepository
import com.example.kurireview.data.model.ApiResult
import com.example.kurireview.ui.screens.user.AnimeDetailScreen
import com.example.kurireview.ui.screens.user.CatalogScreen
import com.example.kurireview.ui.screens.user.WatchlistScreen
import com.example.kurireview.ui.screens.user.ReviewScreen
import com.example.kurireview.ui.theme.*
import com.example.kurireview.viewmodel.AnimeDetailViewModel
import com.example.kurireview.viewmodel.CatalogViewModel
import com.example.kurireview.viewmodel.WatchlistViewModel
import com.example.kurireview.viewmodel.ReviewViewModel
import kotlinx.coroutines.launch

private data class UserTab(
    val route: String,
    val title: String,
    val symbol: String
)

private val userTabs = listOf(
    UserTab("catalog", "Home", "⌂"),
    UserTab("watchlist", "Watchlist", "▤"),
    UserTab("reviews", "Reviews", "✎"),
    UserTab("profile", "Profile", "●")
)

@Composable
fun UserCatalogNavGraph(
    repository: CatalogRepository,
    watchlistRepository: WatchlistRepository,
    reviewRepository: ReviewRepository,
    user: User,
    isLoggingOut: Boolean,
    onLogout: () -> Unit
) {
    val navController = rememberNavController()
    val backStack by navController.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route

    Scaffold(
        containerColor = KuriBackground,
        bottomBar = {
            if (userTabs.any { it.route == currentRoute }) {
                NavigationBar(
                    containerColor = KuriSurface,
                    tonalElevation = 0.dp
                ) {
                    userTabs.forEach { tab ->
                        NavigationBarItem(
                            selected = currentRoute == tab.route,
                            onClick = {
                                navController.navigate(tab.route) {
                                    popUpTo("catalog") {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = {
                                Text(
                                    text = tab.symbol,
                                    style = MaterialTheme.typography.titleLarge
                                )
                            },
                            label = {
                                Text(tab.title)
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = KuriLavender,
                                selectedTextColor = KuriLavender,
                                indicatorColor = KuriSurfaceVariant,
                                unselectedIconColor = KuriTextMuted,
                                unselectedTextColor = KuriTextMuted
                            )
                        )
                    }
                }
            }
        }
    ) { contentPadding ->
        NavHost(
            navController = navController,
            startDestination = "catalog",
            modifier = Modifier.padding(contentPadding)
        ) {
            composable("catalog") { entry ->
                val vm: CatalogViewModel = viewModel(
                    viewModelStoreOwner = entry,
                    factory = CatalogViewModel.Factory(repository)
                )
                val state by vm.uiState.collectAsState()

                CatalogScreen(
                    state = state,
                    onSearchChange = vm::onSearchChange,
                    onGenreSelected = vm::onGenreSelected,
                    onClearFilters = vm::clearFilters,
                    onRefresh = {
                        vm.refreshCatalog()
                        vm.loadGenres()
                    },
                    onAnimeClick = { id ->
                        navController.navigate("anime/$id")
                    }
                )
            }

            composable(
                route = "anime/{animeId}",
                arguments = listOf(
                    navArgument("animeId") {
                        type = NavType.StringType
                    }
                )
            ) { entry ->
                val animeId =
                    entry.arguments?.getString("animeId").orEmpty()

                val vm: AnimeDetailViewModel = viewModel(
                    viewModelStoreOwner = entry,
                    factory = AnimeDetailViewModel.Factory(repository)
                )
                val state by vm.uiState.collectAsState()

                LaunchedEffect(animeId) {
                    if (animeId.isNotBlank()) {
                        vm.loadAnime(animeId)
                    }
                }

                val addScope = rememberCoroutineScope()
                var isAdding by remember(entry) {
                    mutableStateOf(false)
                }
                var addMessage by remember(entry) {
                    mutableStateOf<String?>(null)
                }

                AnimeDetailScreen(
                    state = state,
                    onBack = { navController.popBackStack() },
                    onRetry = vm::retry,
                    isAddingToWatchlist = isAdding,
                    watchlistMessage = addMessage,
                    reviewRepository = reviewRepository,
                    onAddToWatchlist = {
                        if (!isAdding && animeId.isNotBlank()) {
                            isAdding = true
                            addMessage = null

                            addScope.launch {
                                try {
                                    when (
                                        val result =
                                            watchlistRepository.addAnime(
                                                animeId
                                            )
                                    ) {
                                        is ApiResult.Success -> {
                                            addMessage =
                                                "Added to your Watchlist!"
                                        }
                                        is ApiResult.Error -> {
                                            addMessage = result.message
                                        }
                                    }
                                } finally {
                                    isAdding = false
                                }
                            }
                        }
                    }
                )
            }

            composable("watchlist") { entry ->
                val vm: WatchlistViewModel = viewModel(
                    viewModelStoreOwner = entry,
                    factory = WatchlistViewModel.Factory(
                        watchlistRepository
                    )
                )

                val state by vm.uiState.collectAsState()

                LaunchedEffect(entry) {
                    vm.refresh()
                }

                WatchlistScreen(
                    state = state,
                    onSearchChange = vm::onSearchChange,
                    onStatusFilter = vm::onStatusChange,
                    onRefresh = vm::refresh,
                    onUpdateStatus = vm::changeStatus,
                    onDelete = vm::deleteItem,
                    onAnimeClick = { animeId ->
                        navController.navigate("anime/$animeId")
                    }
                )
            }

            composable("reviews") { entry ->
                val vm: ReviewViewModel = viewModel(
                    viewModelStoreOwner = entry,
                    factory = ReviewViewModel.Factory(
                        reviewRepository
                    )
                )

                val state by vm.uiState.collectAsState()

                ReviewScreen(
                    state = state,
                    onSearchChange = vm::onSearchChange,
                    onRefresh = vm::refresh,
                    onUpdate = vm::updateReview,
                    onDelete = vm::deleteReview,
                    onAnimeClick = { animeId ->
                        navController.navigate("anime/$animeId")
                    }
                )
            }

            composable("profile") {
                UserProfileScreen(
                    user = user,
                    isLoggingOut = isLoggingOut,
                    onLogout = onLogout
                )
            }
        }
    }
}

@Composable
private fun UpcomingUserScreen(
    title: String,
    subtitle: String,
    message: String
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(KuriBackground)
            .safeDrawingPadding()
            .padding(22.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = KuriTextPrimary
        )

        Text(
            text = subtitle,
            color = KuriTextSecondary
        )

        Spacer(Modifier.height(30.dp))

        Surface(
            color = KuriSurface,
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = message,
                color = KuriTextSecondary,
                modifier = Modifier.padding(24.dp)
            )
        }
    }
}

@Composable
private fun UserProfileScreen(
    user: User,
    isLoggingOut: Boolean,
    onLogout: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(KuriBackground)
            .safeDrawingPadding()
            .padding(22.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Text(
            text = "My Profile",
            color = KuriTextPrimary,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = KuriSurface,
            shape = RoundedCornerShape(20.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = user.name,
                    color = KuriTextPrimary,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = user.email,
                    color = KuriTextSecondary
                )

                Text(
                    text = user.role,
                    color = KuriLavender
                )
            }
        }

        Button(
            onClick = onLogout,
            enabled = !isLoggingOut,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = KuriPrimary
            ),
            shape = RoundedCornerShape(14.dp)
        ) {
            if (isLoggingOut) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.dp
                )
            } else {
                Text("Logout")
            }
        }
    }
}