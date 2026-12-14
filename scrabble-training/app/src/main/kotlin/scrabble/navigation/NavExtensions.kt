package scrabble.navigation

import androidx.navigation.NavHostController

/** Navigates to the given route without piling up duplicate destinations. */
fun NavHostController.navigateSingleTop(route: String) {
    navigate(route) {
        launchSingleTop = true
        popUpTo(route) {
            inclusive = false
        }
    }
}
