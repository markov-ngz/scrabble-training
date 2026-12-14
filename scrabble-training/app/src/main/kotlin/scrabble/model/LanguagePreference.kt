package scrabble.model

import java.util.Locale

/** Display language selectable from the Home screen language preference. */
enum class LanguagePreference(
    val locale: Locale,
) {
    ENGLISH(Locale.ENGLISH),
    FRENCH(Locale.FRENCH),
}

/** Resolves a stored language preference name, defaulting to French. */
fun languagePreferenceFromName(name: String?): LanguagePreference =
    LanguagePreference.entries.firstOrNull { it.name == name } ?: LanguagePreference.FRENCH
