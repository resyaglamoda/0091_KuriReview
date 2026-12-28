package com.example.kurireview.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.kurireview.ui.screens.auth.LoginScreen
import com.example.kurireview.ui.screens.auth.RegisterScreen
import com.example.kurireview.viewmodel.AuthUiState
import com.example.kurireview.viewmodel.AuthViewModel

@Composable
fun AuthNavGraph(
    state: AuthUiState,
    viewModel: AuthViewModel
) {
    val navController = rememberNavController()

    LaunchedEffect(state.registrationSuccess) {
        if (state.registrationSuccess) {
            navController.navigate("login") {
                popUpTo(
                    navController.graph.findStartDestination().id
                ) {
                    inclusive = true
                }
                launchSingleTop = true
            }
            viewModel.clearMessages()
        }
    }

    NavHost(
        navController = navController,
        startDestination = "login"
    ) {
        composable("login") {
            LoginScreen(
                state = state,
                onLogin = viewModel::login,
                onRegister = {
                    viewModel.clearMessages()
                    navController.navigate("register") {
                        launchSingleTop = true
                    }
                }
            )
        }

        composable("register") {
            RegisterScreen(
                state = state,
                onRegister = viewModel::register,
                onLogin = {
                    viewModel.clearMessages()
                    navController.navigate("login") {
                        popUpTo("login") {
                            inclusive = true
                        }
                        launchSingleTop = true
                    }
                }
            )
        }
    }
}