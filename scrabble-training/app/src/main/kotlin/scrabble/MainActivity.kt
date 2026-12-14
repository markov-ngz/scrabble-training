package scrabble

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import dagger.hilt.android.AndroidEntryPoint
import scrabble.feature.home.viewmodel.HomeViewModel
import scrabble.feature.settings.viewmodel.LanguageViewModel
import scrabble.feature.training.viewmodel.DailyDrawViewModel
import scrabble.feature.training.viewmodel.TrainingDrawViewModel
import scrabble.feature.words.viewmodel.SearchViewModel
import scrabble.navigation.NavGraph
import scrabble.navigation.currentRoute
import scrabble.ui.component.BottomNavBar
import scrabble.ui.localization.LocalAppLanguage
import scrabble.ui.theme.ScrabbleTrainingTheme

/** Launch activity hosting the application navigation graph. */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    private val homeViewModel: HomeViewModel by viewModels()
    private val searchViewModel: SearchViewModel by viewModels()
    private val trainingDrawViewModel: TrainingDrawViewModel by viewModels()
    private val dailyDrawViewModel: DailyDrawViewModel by viewModels()
    private val languageViewModel: LanguageViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val homeUiState = homeViewModel.homeUiState.collectAsState().value
            val searchUiState = searchViewModel.searchUiState.collectAsState().value
            val trainingUiState = trainingDrawViewModel.trainingUiState.collectAsState().value
            val trainingDrawUiModels = trainingDrawViewModel.trainingDrawUiModels.collectAsState().value
            val dailyUiState = dailyDrawViewModel.dailyUiState.collectAsState().value
            val dailyTrainingDrawUiModels = dailyDrawViewModel.trainingDrawUiModels.collectAsState().value
            val navController = rememberNavController()
            val languagePreference = languageViewModel.languagePreference.collectAsState().value
            LaunchedEffect(languagePreference) { dailyDrawViewModel.loadDailyDraws() }
            ScrabbleTrainingTheme {
                CompositionLocalProvider(LocalAppLanguage provides languagePreference) {
                    Scaffold(
                        bottomBar = {
                            BottomNavBar(
                                navController = navController,
                                currentRoute = currentRoute(navController),
                            )
                        },
                    ) { innerPadding ->
                        NavGraph(
                            languagePreference = languagePreference,
                            onLanguageChange = languageViewModel::onLanguageChange,
                            homeUiState = homeUiState,
                            onWordInputChange = homeViewModel::onWordInputChange,
                            onClearWordInput = { homeViewModel.onWordInputChange("") },
                            onSubmitWord = homeViewModel::submitWord,
                            searchUiState = searchUiState,
                            onSearchInputChange = searchViewModel::onSearchInputChange,
                            onSearchTypeChange = searchViewModel::onSearchTypeChange,
                            onOrderByChange = searchViewModel::onOrderByChange,
                            onSearch = searchViewModel::searchWords,
                            onResetSearch = searchViewModel::resetSearch,
                            trainingUiState = trainingUiState,
                            trainingDrawUiModels = trainingDrawUiModels,
                            onIncrementTileNumber = trainingDrawViewModel::incrementTileNumber,
                            onDecrementTileNumber = trainingDrawViewModel::decrementTileNumber,
                            onIncrementDrawCount = trainingDrawViewModel::incrementDrawCount,
                            onDecrementDrawCount = trainingDrawViewModel::decrementDrawCount,
                            onGenerateDraws = trainingDrawViewModel::generateDraws,
                            onAnswerInputChange = trainingDrawViewModel::onAnswerInputChange,
                            onSubmitAnswer = trainingDrawViewModel::submitAnswer,
                            onRevealSolutions = trainingDrawViewModel::revealSolutions,
                            dailyUiState = dailyUiState,
                            dailyTrainingDrawUiModels = dailyTrainingDrawUiModels,
                            onReloadDailyDraws = dailyDrawViewModel::loadDailyDraws,
                            onResetDailyAnswers = dailyDrawViewModel::resetAnswers,
                            onDailyAnswerInputChange = dailyDrawViewModel::onAnswerInputChange,
                            onDailySubmitAnswer = dailyDrawViewModel::submitAnswer,
                            onDailyRevealSolutions = dailyDrawViewModel::revealSolutions,
                            navController = navController,
                            modifier = Modifier.padding(innerPadding),
                        )
                    }
                }
            }
        }
    }
}
