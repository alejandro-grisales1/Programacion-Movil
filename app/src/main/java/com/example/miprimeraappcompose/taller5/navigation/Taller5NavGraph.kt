package com.example.miprimeraappcompose.taller5.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.miprimeraappcompose.taller5.presentation.*

sealed class Taller5Screen(val route: String) {
    object Inicio : Taller5Screen("inicio")
    object Camera : Taller5Screen("camera")
    object Ingredientes : Taller5Screen("ingredientes")
    object RecetasIa : Taller5Screen("recetas_ia")
    object Detalle : Taller5Screen("detalle")
}

@Composable
fun Taller5NavGraph(
    onBackToMenu: () -> Unit,
    navController: NavHostController = rememberNavController()
) {
    val recetasViewModel: RecetasViewModel = hiltViewModel()
    val cameraViewModel: CameraViewModel = hiltViewModel()

    NavHost(
        navController = navController,
        startDestination = Taller5Screen.Inicio.route,
        enterTransition = {
            slideIntoContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.Left,
                animationSpec = tween(500)
            )
        },
        exitTransition = {
            slideOutOfContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.Left,
                animationSpec = tween(500)
            )
        },
        popEnterTransition = {
            slideIntoContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.Right,
                animationSpec = tween(500)
            )
        },
        popExitTransition = {
            slideOutOfContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.Right,
                animationSpec = tween(500)
            )
        }
    ) {
        composable(Taller5Screen.Inicio.route) {
            InicioRecetasScreen(
                viewModel = recetasViewModel,
                onBackToMenu = onBackToMenu,
                onNavigateToCamera = { navController.navigate(Taller5Screen.Camera.route) },
                onNavigateToDetail = { receta ->
                    recetasViewModel.seleccionarReceta(receta)
                    navController.navigate(Taller5Screen.Detalle.route)
                }
            )
        }

        composable(Taller5Screen.Camera.route) {
            CameraScreen(
                viewModel = cameraViewModel,
                onBack = { navController.popBackStack() },
                onIngredientsDetected = { ingredientes ->
                    recetasViewModel.setIngredientes(ingredientes)
                    navController.navigate(Taller5Screen.Ingredientes.route)
                }
            )
        }

        composable(Taller5Screen.Ingredientes.route) {
            IngredientesScreen(
                viewModel = recetasViewModel,
                onBack = { navController.popBackStack() },
                onNavigateToGenerating = { navController.navigate(Taller5Screen.RecetasIa.route) }
            )
        }

        composable(Taller5Screen.RecetasIa.route) {
            RecetasIaScreen(
                viewModel = recetasViewModel,
                onBack = { navController.popBackStack() },
                onNavigateToDetail = { receta ->
                    recetasViewModel.seleccionarReceta(receta)
                    navController.navigate(Taller5Screen.Detalle.route)
                }
            )
        }

        composable(Taller5Screen.Detalle.route) {
            DetalleRecetaScreen(
                viewModel = recetasViewModel,
                onBack = { navController.popBackStack() }
            )
        }
    }
}
