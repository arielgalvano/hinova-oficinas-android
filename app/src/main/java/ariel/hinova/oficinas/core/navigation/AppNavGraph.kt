package ariel.hinova.oficinas.core.navigation

import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import ariel.hinova.oficinas.core.data.SessionDataStore
import ariel.hinova.oficinas.presentation.home.HomeScreen
import ariel.hinova.oficinas.presentation.login.LoginScreen
import ariel.hinova.oficinas.presentation.detalheOficina.DetalheOficinaScreen
import ariel.hinova.oficinas.presentation.splash.SplashScreen
import ariel.hinova.oficinas.presentation.splash.SplashViewModel
import kotlinx.coroutines.launch

object Routes {
    const val SPLASH  = "splash"
    const val LOGIN   = "login"
    const val HOME    = "home"
    const val DETALLE = "detalle/{oficinaId}"

    fun detalleOf(id: String) = "detalle/$id"
}

@Composable
fun AppNavGraph() {
    val navController = rememberNavController()

    val backStack by navController.currentBackStackEntryAsState()
    LaunchedEffect(backStack) {
        Log.d("NAV_STACK", backStack.toString())
    }

    NavHost(
        navController = navController,
        startDestination = Routes.SPLASH
    ) {

        composable(Routes.SPLASH) {
            val viewModel: SplashViewModel = hiltViewModel()
            val isLoggedIn by viewModel.isLoggedIn.collectAsStateWithLifecycle()
            val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()

            SplashScreen(
                isLoggedIn = isLoggedIn,
                currentUser = currentUser,

                onNavigateToHome = {
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.SPLASH) { inclusive = true }
                    }
                },
                onNavigateToLogin = {
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(Routes.SPLASH) { inclusive = true }
                    }
                }
            )
        }

        // Login
        composable(Routes.LOGIN) {
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.HOME) {
            val context = LocalContext.current
            val scope = rememberCoroutineScope()
            val sessionDataStore = remember { SessionDataStore(context) }

            HomeScreen(
                onOficinaClick = { id ->
                    navController.navigate(Routes.detalleOf(id))
                },
                onLogout = {
                    scope.launch {
                        sessionDataStore.limparSessao()
                        navController.navigate(Routes.LOGIN) {
                            popUpTo(Routes.HOME) { inclusive = true }
                        }
                    }
                }
            )
        }

        // Detalhe oficina
        composable(
            route = Routes.DETALLE,
            arguments = listOf(navArgument("oficinaId") { type = NavType.StringType })
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getString("oficinaId").orEmpty()
            DetalheOficinaScreen(
                oficinaId = id,
                onBack = { navController.navigateUp() }
            )
        }
    }
}