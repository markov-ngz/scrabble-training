package scrabble.ui.localization

import android.content.res.Configuration
import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalContext
import scrabble.model.LanguagePreference
import java.time.LocalDate
import java.time.format.DateTimeFormatter

/** Currently selected application display language. */
val LocalAppLanguage = staticCompositionLocalOf { LanguagePreference.FRENCH }

/** String resource translated in the currently selected application language. */
@Composable
fun translatedString(
    @StringRes stringResId: Int,
    vararg formatArguments: Any,
): String {
    val languagePreference = LocalAppLanguage.current
    val context = LocalContext.current
    return remember(stringResId, languagePreference, formatArguments) {
        val localizedConfiguration = Configuration(context.resources.configuration)
        localizedConfiguration.setLocale(languagePreference.locale)
        val localizedContext = context.createConfigurationContext(localizedConfiguration)
        localizedContext.getString(stringResId, *formatArguments)
    }
}

/** Date formatted with the locale of the currently selected application language. */
@Composable
fun localizedDate(
    date: LocalDate,
    datePattern: String,
): String {
    val languagePreference = LocalAppLanguage.current
    return remember(date, languagePreference) {
        date.format(DateTimeFormatter.ofPattern(datePattern, languagePreference.locale))
    }
}
