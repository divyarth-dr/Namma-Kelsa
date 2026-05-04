package com.mindmatrix.nammakelsa.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.mindmatrix.nammakelsa.ui.customer.CustomerSearchScreen
import com.mindmatrix.nammakelsa.ui.welcome.WelcomeScreen
import com.mindmatrix.nammakelsa.ui.worker.WorkGalleryScreen
import com.mindmatrix.nammakelsa.ui.worker.WorkerProfileScreen
import com.mindmatrix.nammakelsa.ui.auth.LoginScreen
import com.mindmatrix.nammakelsa.ui.customer.WorkerDetailScreen
import com.mindmatrix.nammakelsa.data.AuthRepositoryImpl

/**
 * Central route table for Compose Navigation (string routes keep deep links + Firebase dynamic links easy later).
 */
object AppRoutes {
    const val LOGIN: String = "login"
    const val WELCOME: String = "welcome"
    const val WORKER_PROFILE: String = "worker_profile"
    const val WORK_GALLERY: String = "work_gallery"
    const val CUSTOMER_SEARCH: String = "customer_search"
    const val WORKER_DETAIL: String = "worker_detail/{workerId}"
    fun workerDetailRoute(workerId: String) = "worker_detail/$workerId"
}

/**
 * Single [NavHost] wiring the MVP flows: welcome hub → worker path (profile → gallery) or homeowner search.
 *
 * **ViewModel lifetimes:** each [composable] destination uses the default `viewModel()` owner (the
 * [androidx.navigation.NavBackStackEntry]), so state survives forward navigation and is restored when
 * the user pops back — no extra `rememberSaveable` is required for these screens yet.
 */
@Composable
fun AppNavigation(modifier: Modifier = Modifier) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = AppRoutes.LOGIN,
        modifier = modifier,
    ) {
        composable(AppRoutes.LOGIN) {
            LoginScreen(
                onAuthSuccess = {
                    navController.navigate(AppRoutes.WELCOME) {
                        popUpTo(AppRoutes.LOGIN) { inclusive = true }
                    }
                }
            )
        }
        composable(AppRoutes.WELCOME) {
            WelcomeScreen(
                onNavigateToWorkerProfile = { navController.navigate(AppRoutes.WORKER_PROFILE) },
                onNavigateToCustomerSearch = { navController.navigate(AppRoutes.CUSTOMER_SEARCH) },
                onSignOut = {
                    AuthRepositoryImpl().signOut()
                    navController.navigate(AppRoutes.LOGIN) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }
        composable(AppRoutes.WORKER_PROFILE) {
            WorkerProfileScreen(
                onNavigateToWorkGallery = { navController.navigate(AppRoutes.WORK_GALLERY) },
                onNavigateBack = { navController.popBackStack() },
            )
        }
        composable(AppRoutes.WORK_GALLERY) {
            WorkGalleryScreen(
                onNavigateBack = { navController.popBackStack() },
            )
        }
        composable(AppRoutes.CUSTOMER_SEARCH) {
            CustomerSearchScreen(
                onNavigateBack = { navController.popBackStack() },
                onNavigateToWorkerDetail = { workerId -> navController.navigate(AppRoutes.workerDetailRoute(workerId)) }
            )
        }
        composable(
            route = AppRoutes.WORKER_DETAIL,
            arguments = listOf(androidx.navigation.navArgument("workerId") { type = androidx.navigation.NavType.StringType })
        ) {
            WorkerDetailScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}
