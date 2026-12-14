package scrabble.navigation

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import ngz.markov.scrabbletraining.R

/** Typed navigation destinations of the main application sections. */
sealed class Screen(
    val route: String,
    @StringRes val labelRes: Int,
    @DrawableRes val iconRes: Int,
) {
    data object Home : Screen(route = "home", labelRes = R.string.nav_home, iconRes = R.drawable.ic_green_home)

    data object Search : Screen(route = "search", labelRes = R.string.nav_search, iconRes = R.drawable.ic_green_loop)

    data object DailyTraining : Screen(route = "daily_training", labelRes = R.string.nav_daily, iconRes = R.drawable.ic_green_calendar)

    data object Training : Screen(route = "training", labelRes = R.string.nav_training, iconRes = R.drawable.ic_green_dumbell)

    companion object {
        val bottomBarScreens: List<Screen> = listOf(Home, Search, DailyTraining, Training)
    }
}
