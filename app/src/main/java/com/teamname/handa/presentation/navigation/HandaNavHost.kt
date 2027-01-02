package com.teamname.handa.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.teamname.handa.presentation.screens.alerts.AlertDetailScreen
import com.teamname.handa.presentation.screens.alerts.AlertsScreen
import com.teamname.handa.presentation.screens.checklist.ChecklistScreen
import com.teamname.handa.presentation.screens.home.HomeScreen
import com.teamname.handa.presentation.screens.hotlines.HotlinesScreen
import com.teamname.handa.presentation.screens.reports.ReportDetailScreen
import com.teamname.handa.presentation.screens.reports.ReportFormScreen
import com.teamname.handa.presentation.screens.reports.ReportsScreen
import com.teamname.handa.presentation.screens.splash.SplashScreen
import com.teamname.handa.presentation.screens.sync.SyncQueueScreen

@Composable
fun HandaNavHost() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = Destination.Splash.route) {
        composable(Destination.Splash.route) {
            SplashScreen(
                onFinished = {
                    // Week 3-4: route to Auth when there is no session, otherwise Home.
                    navController.navigate(Destination.Home.route) {
                        popUpTo(Destination.Splash.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Destination.Home.route) {
            HomeScreen(
                onNewReport = { navController.navigate(Destination.ReportForm.route) },
                onOpenHotlines = { navController.navigate(Destination.Hotlines.route) },
                onOpenAlerts = { navController.navigate(Destination.Alerts.route) },
                onOpenChecklist = { navController.navigate(Destination.Checklist.route) },
                onOpenReports = { navController.navigate(Destination.Reports.route) },
                onOpenSyncQueue = { navController.navigate(Destination.SyncQueue.route) }
            )
        }

        composable(Destination.Hotlines.route) {
            HotlinesScreen(onBack = { navController.popBackStack() })
        }

        composable(Destination.Alerts.route) {
            AlertsScreen(
                onBack = { navController.popBackStack() },
                onOpenAlert = { alertId -> navController.navigate(Destination.AlertDetail.create(alertId)) }
            )
        }

        composable(
            route = Destination.AlertDetail.route,
            arguments = listOf(navArgument(Destination.AlertDetail.ARG_ALERT_ID) { type = NavType.StringType })
        ) {
            AlertDetailScreen(onBack = { navController.popBackStack() })
        }

        composable(Destination.Checklist.route) {
            ChecklistScreen(onBack = { navController.popBackStack() })
        }

        composable(Destination.Reports.route) {
            ReportsScreen(
                onBack = { navController.popBackStack() },
                onNewReport = { navController.navigate(Destination.ReportForm.route) },
                onOpenReport = { reportId -> navController.navigate(Destination.ReportDetail.create(reportId)) }
            )
        }

        composable(Destination.ReportForm.route) {
            ReportFormScreen(
                onBack = { navController.popBackStack() },
                onSubmitted = { reportId ->
                    navController.navigate(Destination.ReportDetail.create(reportId)) {
                        popUpTo(Destination.ReportForm.route) { inclusive = true }
                    }
                }
            )
        }

        composable(
            route = Destination.ReportDetail.route,
            arguments = listOf(navArgument(Destination.ReportDetail.ARG_REPORT_ID) { type = NavType.StringType })
        ) {
            ReportDetailScreen(
                onBack = { navController.popBackStack() },
                onDeleted = { navController.popBackStack() }
            )
        }

        composable(Destination.SyncQueue.route) {
            SyncQueueScreen(
                onBack = { navController.popBackStack() },
                onOpenReport = { reportId -> navController.navigate(Destination.ReportDetail.create(reportId)) }
            )
        }
    }
}
