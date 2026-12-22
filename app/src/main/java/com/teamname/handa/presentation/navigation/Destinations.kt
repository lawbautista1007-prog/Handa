package com.teamname.handa.presentation.navigation

/** Route constants for the Handa navigation graph. */
sealed class Destination(val route: String) {
    data object Splash : Destination("splash")
    data object Home : Destination("home")
    data object Hotlines : Destination("hotlines")
    data object Alerts : Destination("alerts")
    data object AlertDetail : Destination("alert/{alertId}") {
        fun create(alertId: String) = "alert/$alertId"
        const val ARG_ALERT_ID = "alertId"
    }
    data object Checklist : Destination("checklist")
}
