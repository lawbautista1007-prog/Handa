package com.teamname.handa.presentation.navigation

/** Route constants. Later weeks add Auth, Register, Report, AlertDetail (deep link handa://alert/{id}). */
sealed class Destination(val route: String) {
    data object Splash : Destination("splash")
    data object Home : Destination("home")
}
