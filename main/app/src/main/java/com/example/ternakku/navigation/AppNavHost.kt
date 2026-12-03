package com.example.ternakku.navigation

import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ternakku.AppContainer
import com.example.ternakku.ui.screens.DetailScreen
import com.example.ternakku.ui.screens.FormScreen
import com.example.ternakku.ui.screens.HomeScreen
import com.example.ternakku.ui.screens.LoginScreen
import com.example.ternakku.ui.screens.RegisterScreen
import com.example.ternakku.ui.screens.SplashScreen
import com.example.ternakku.ui.viewmodel.AuthViewModel
import com.example.ternakku.ui.viewmodel.HewanDetailViewModel
import com.example.ternakku.ui.viewmodel.HewanFormViewModel
import com.example.ternakku.ui.viewmodel.HewanListViewModel
import com.example.ternakku.ui.viewmodel.ViewModelFactory
import kotlinx.coroutines.flow.distinctUntilChanged

@Composable
fun AppNavHost(container: AppContainer) {
    val navController = rememberNavController()
    val factory = remember { ViewModelFactory(container) }
    val context = LocalContext.current

    // Penjaga sesi: bila token hilang (logout / token ditolak backend) paksa kembali ke Login.
    LaunchedEffect(Unit) {
        container.tokenManager.token.distinctUntilChanged().collect { token ->
            val current = navController.currentDestination?.route
            val publicRoutes = listOf(Screen.Login.route, Screen.Register.route, Screen.Splash.route)
            if (token == null && current != null && current !in publicRoutes) {
                navController.navigate(Screen.Login.route) {
                    popUpTo(0) { inclusive = true }
                    launchSingleTop = true
                }
            }
        }
    }

    NavHost(navController = navController, startDestination = Screen.Splash.route) {

        composable(Screen.Splash.route) {
            SplashScreen(
                tokenFlow = container.tokenManager.token,
                onResolved = { loggedIn ->
                    val target = if (loggedIn) Screen.Home.route else Screen.Login.route
                    navController.navigate(target) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Login.route) {
            val vm: AuthViewModel = viewModel(factory = factory)
            LoginScreen(
                viewModel = vm,
                onLoginSuccess = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                },
                onNavigateRegister = { navController.navigate(Screen.Register.route) }
            )
        }

        composable(Screen.Register.route) {
            val vm: AuthViewModel = viewModel(factory = factory)
            RegisterScreen(
                viewModel = vm,
                onRegisterSuccess = { message ->
                    Toast.makeText(context, message, Toast.LENGTH_LONG).show()
                    navController.popBackStack()
                },
                onBack = { navController.popBackStack() }
            )
        }

        composable(Screen.Home.route) {
            val listVm: HewanListViewModel = viewModel(factory = factory)
            val authVm: AuthViewModel = viewModel(factory = factory)
            HomeScreen(
                viewModel = listVm,
                onAdd = { navController.navigate(Screen.Form.create()) },
                onItemClick = { id -> navController.navigate(Screen.Detail.create(id)) },
                onEdit = { id -> navController.navigate(Screen.Form.create(id)) },
                onLogout = { authVm.logout() } // penjaga sesi di atas yang mengarahkan ke Login
            )
        }

        composable(
            route = Screen.Detail.route,
            arguments = listOf(navArgument(Screen.Detail.ARG_ID) { type = NavType.IntType })
        ) { entry ->
            val id = entry.arguments?.getInt(Screen.Detail.ARG_ID) ?: -1
            val vm: HewanDetailViewModel = viewModel(factory = factory)
            DetailScreen(
                id = id,
                viewModel = vm,
                onBack = { navController.popBackStack() },
                onEdit = { navController.navigate(Screen.Form.create(id)) }
            )
        }

        composable(
            route = Screen.Form.route,
            arguments = listOf(navArgument(Screen.Form.ARG_ID) {
                type = NavType.IntType
                defaultValue = -1
            })
        ) { entry ->
            val id = entry.arguments?.getInt(Screen.Form.ARG_ID) ?: -1
            val vm: HewanFormViewModel = viewModel(factory = factory)
            FormScreen(
                id = id,
                viewModel = vm,
                onBack = { navController.popBackStack() },
                onSaved = { navController.popBackStack() }
            )
        }
    }
}
