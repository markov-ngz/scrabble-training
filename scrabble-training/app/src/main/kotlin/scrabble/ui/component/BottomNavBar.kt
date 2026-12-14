package scrabble.ui.component

import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.painterResource
import androidx.navigation.NavHostController
import scrabble.navigation.Screen
import scrabble.navigation.navigateSingleTop
import scrabble.ui.localization.translatedString

/** Persistent bottom navigation bar between the four main application sections. */
@Composable
fun BottomNavBar(
    navController: NavHostController,
    currentRoute: String?,
) {
    NavigationBar {
        Screen.bottomBarScreens.forEach { screen ->
            NavigationBarItem(
                selected = currentRoute == screen.route,
                onClick = { navController.navigateSingleTop(screen.route) },
                icon = {
                    Icon(
                        painter = painterResource(screen.iconRes),
                        contentDescription = translatedString(screen.labelRes),
                    )
                },
                label = { Text(text = translatedString(screen.labelRes)) },
            )
        }
    }
}
