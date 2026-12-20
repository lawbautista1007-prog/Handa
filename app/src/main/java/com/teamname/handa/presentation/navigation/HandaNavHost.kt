package com.teamname.handa.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.teamname.handa.presentation.screens.home.HomeScreen
import com.teamname.handa.presentation.screens.splash.SplashScreen

@Composable
fun HandaNavHost() {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = Destination.Splash.route) {
        composable(Destination.Splash.route) {
            SplashScreen(
                onFinished = {
                    // Week 3-4: route to Auth when no session, otherwise Home.
                    navController.navigate(Destination.Home.route) {
                        popUpTo(Destination.Splash.route) { inclusive = true }
                    }
                }
            )
        }
        composable(Destination.Home.route) {
            HomeScreen()
        }
    }
}
