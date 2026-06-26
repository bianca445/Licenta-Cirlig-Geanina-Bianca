package com.gymapp.mobile.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.gymapp.mobile.data.SessionManager
import com.gymapp.mobile.ui.screen.HomeScreen
import com.gymapp.mobile.ui.screen.LoginScreen
import com.gymapp.mobile.ui.screen.ProfileScreen
import com.gymapp.mobile.ui.screen.RegisterScreen
import com.gymapp.mobile.ui.screen.StatsScreen
import com.gymapp.mobile.ui.screen.SubscriptionScreen
import com.gymapp.mobile.ui.screen.WorkoutSessionScreen
import com.gymapp.mobile.ui.screen.WorkoutsScreen
import com.gymapp.mobile.ui.screen.admin.AdminHomeScreen
import com.gymapp.mobile.ui.screen.admin.AdminSubscriptionListScreen
import com.gymapp.mobile.ui.screen.admin.TrainersScreen
import com.gymapp.mobile.ui.screen.clientTrainer.ClientTrainerScreen
import com.gymapp.mobile.ui.screen.clientTrainer.TrainerClientsScreen
import com.gymapp.mobile.ui.viewmodel.ClientTrainerViewModel
import com.gymapp.mobile.ui.viewmodel.StatsViewModel
import com.gymapp.mobile.ui.viewmodel.SubscriptionViewModel
import com.gymapp.mobile.ui.viewmodel.UiState

import com.gymapp.mobile.ui.viewmodel.UserViewModel
import com.gymapp.mobile.ui.viewmodel.WorkoutSessionViewModel
import com.gymapp.mobile.ui.viewmodel.WorkoutViewModel
import com.gymapp.mobile.ui.viewmodel.admin.AdminViewModel
import com.stripe.android.core.networking.AnalyticsRequestFactory.Companion.sessionId

@Composable
fun AppNavigation(
    sessionManager: SessionManager
) {
    val viewModel: UserViewModel = viewModel(factory = UserViewModel.provideFactory(sessionManager))
    val adminViewModel: AdminViewModel = viewModel(factory = AdminViewModel.provideFactory())
    val subscriptionViewModel: SubscriptionViewModel = viewModel(factory = SubscriptionViewModel.provideFactory(sessionManager))
    val workoutViewModel: WorkoutViewModel = viewModel(factory = WorkoutViewModel.provideFactory())
    val statsViewModel: StatsViewModel = viewModel(factory = StatsViewModel.provideFactory())
    val clientTrainerViewModel: ClientTrainerViewModel = viewModel(factory = ClientTrainerViewModel.provideFactory())

    val navController = rememberNavController()
    val state by viewModel.loginState.collectAsState()

    val startDestination = when {
        sessionManager.getToken() == null -> "login"
        sessionManager.getRole() == "ADMIN" -> "admin_home"
        sessionManager.getRole() == "TRAINER" -> "home"
        sessionManager.isActive() == "ACTIVE" -> "home"
        else -> "subscription"
    }

    LaunchedEffect(state) {
        if (sessionManager.getToken() == null) return@LaunchedEffect
        if (state is UiState.SuccessLogin) {
            val user = (state as UiState.SuccessLogin).user
            val route = when (user.role.toString()) {
                "ADMIN" -> "admin_home"
                "TRAINER" -> "home"
                else -> if ((state as UiState.SuccessLogin).isActive == "ACTIVE") "home" else "subscription"
            }

            if (navController.currentDestination?.route != route) {
                navController.navigate(route) {
                    popUpTo(0) { inclusive = true }
                    launchSingleTop = true
                }
            }
            viewModel.resetLoginState()
        }
    }

    NavHost(navController = navController, startDestination = startDestination) {
        composable("login") {
            LoginScreen(
                viewModel = viewModel,
                onNavigateToRegister = { navController.navigate("register") },
                onLoginSuccess = { route ->
                    navController.navigate(route) {
                        popUpTo(0) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            )
        }
        composable("register") {
            RegisterScreen(
                navController = navController,
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable("home") {
            val currentRole = sessionManager.getRole()
            HomeScreen(
                userRole = currentRole,
                onNavigateToProfile = { navController.navigate("profile") },
                onNavigateToWorkouts = { navController.navigate("workouts") },
                onNavigateToStats = { navController.navigate("stats") },
                onNavigateToClientTrainer = { navController.navigate("client_trainer") },
                onNavigateToTrainerClients = { navController.navigate("trainer_clients") }
            )
        }
        composable("workouts") {
            WorkoutsScreen(
                viewModel = workoutViewModel,
                userRole = sessionManager.getRole(),
                onNavigateBack = { navController.popBackStack() },
                onNavigateToSession = { sessionId ->
                    navController.navigate("workout_session/$sessionId")
                }
            )
        }
        composable("profile") {
            val currentRole = sessionManager.getRole()
            LaunchedEffect(Unit) {
                viewModel.fetchCurrentUser()
            }
            ProfileScreen(
                userRole = currentRole,
                viewModel = viewModel,
                onLogout = {
                    viewModel.performLogout()
                    navController.navigate("login") { popUpTo(0) { inclusive = true } }
                },
                onNavigateBack = { navController.popBackStack() },
                onUpdateProfile = { request ->
                    viewModel.currentUser.value?.let { user ->
                        viewModel.updateUser(user.id, request)
                    }
                }
            )
        }
        composable("subscription") {
                SubscriptionScreen(
                    viewModel = subscriptionViewModel,
                    onNavigateBack = {
                        sessionManager.clearSession()
                        navController.navigate("login") {
                            popUpTo("subscription") { inclusive = true }}
                    },
                    onPaymentSuccess = {
                        sessionManager.saveIsActive("ACTIVE")
                        navController.navigate("home") {
                            popUpTo("subscription") { inclusive = true } }
                    },
                    onLogout = {
                        sessionManager.clearSession()
                        viewModel.performLogout()
                        navController.navigate("login") { popUpTo(0) { inclusive = true } }
                    }

                )


        }
        composable(
            "workout_session/{sessionId}",
            arguments = listOf(navArgument("sessionId") { type = NavType.LongType })
            ){backStackEntry ->
            val sessionId = backStackEntry.arguments?.getLong("sessionId") ?: 0L
            val workoutSessionViewModel: WorkoutSessionViewModel = viewModel(
                factory = WorkoutSessionViewModel.provideFactory(sessionId)
            )
            WorkoutSessionScreen(
                viewModel = workoutSessionViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable("stats") {
            LaunchedEffect(Unit) {
                statsViewModel.refresh()
            }
            StatsScreen(
                viewModel = statsViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable("client_trainer") {
            ClientTrainerScreen(
                viewModel = clientTrainerViewModel,
                onNavigateBack = { navController.popBackStack() }
                )
        }
        composable("trainer_clients") {
            TrainerClientsScreen(
                viewModel = clientTrainerViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable("admin_home") {
            AdminHomeScreen(
                onNavigateToSubscriptions = { navController.navigate("admin_subscriptions_list") },
                onNavigateToTrainers = { navController.navigate("trainers") },
                onLogout = {
                    sessionManager.clearSession()
                    viewModel.resetLoginState()
                    navController.navigate("login") { popUpTo(0) { inclusive = true } }
                }
            )
        }

        composable("admin_subscriptions_list") {
            AdminSubscriptionListScreen(
                viewModel = adminViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable("trainers") {
            TrainersScreen(
                viewModel = adminViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}