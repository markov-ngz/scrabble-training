package scrabble.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import scrabble.feature.home.state.HomeUiState
import scrabble.feature.home.ui.HomeScreen
import scrabble.feature.training.model.TrainingDrawUiModel
import scrabble.feature.training.state.DailyUiState
import scrabble.feature.training.state.TrainingUiState
import scrabble.feature.training.ui.DailyDrawScreen
import scrabble.feature.training.ui.TrainingDrawScreen
import scrabble.feature.words.state.SearchUiState
import scrabble.feature.words.ui.WordSearchScreen
import scrabble.model.LanguagePreference
import scrabble.repository.OrderByType
import scrabble.repository.SearchType

/** Application navigation graph hosting all main screen destinations. */
@Composable
fun NavGraph(
    languagePreference: LanguagePreference,
    onLanguageChange: (LanguagePreference) -> Unit,
    homeUiState: HomeUiState,
    onWordInputChange: (String) -> Unit,
    onClearWordInput: () -> Unit,
    onSubmitWord: () -> Unit,
    searchUiState: SearchUiState,
    onSearchInputChange: (String) -> Unit,
    onSearchTypeChange: (SearchType) -> Unit,
    onOrderByChange: (OrderByType) -> Unit,
    onSearch: () -> Unit,
    onResetSearch: () -> Unit,
    trainingUiState: TrainingUiState,
    trainingDrawUiModels: List<TrainingDrawUiModel>,
    onIncrementTileNumber: () -> Unit,
    onDecrementTileNumber: () -> Unit,
    onIncrementDrawCount: () -> Unit,
    onDecrementDrawCount: () -> Unit,
    onGenerateDraws: () -> Unit,
    onAnswerInputChange: (drawIndex: Int, answerInput: String) -> Unit,
    onSubmitAnswer: (drawIndex: Int) -> Unit,
    onRevealSolutions: (drawIndex: Int) -> Unit,
    dailyUiState: DailyUiState,
    dailyTrainingDrawUiModels: List<TrainingDrawUiModel>,
    onReloadDailyDraws: () -> Unit,
    onResetDailyAnswers: () -> Unit,
    onDailyAnswerInputChange: (drawIndex: Int, answerInput: String) -> Unit,
    onDailySubmitAnswer: (drawIndex: Int) -> Unit,
    onDailyRevealSolutions: (drawIndex: Int) -> Unit,
    navController: NavHostController = rememberNavController(),
    modifier: Modifier = Modifier,
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Home.route,
        modifier = modifier,
    ) {
        composable(Screen.Home.route) {
            HomeScreen(
                languagePreference = languagePreference,
                onLanguageChange = onLanguageChange,
                homeUiState = homeUiState,
                navController = navController,
                onWordInputChange = onWordInputChange,
                onClearWordInput = onClearWordInput,
                onSubmitWord = onSubmitWord,
            )
        }
        composable(Screen.Search.route) {
            WordSearchScreen(
                searchUiState = searchUiState,
                onSearchInputChange = onSearchInputChange,
                onSearchTypeChange = onSearchTypeChange,
                onOrderByChange = onOrderByChange,
                onSearch = onSearch,
                onReset = onResetSearch,
            )
        }
        composable(Screen.Training.route) {
            TrainingDrawScreen(
                trainingUiState = trainingUiState,
                trainingDrawUiModels = trainingDrawUiModels,
                onIncrementTileNumber = onIncrementTileNumber,
                onDecrementTileNumber = onDecrementTileNumber,
                onIncrementDrawCount = onIncrementDrawCount,
                onDecrementDrawCount = onDecrementDrawCount,
                onGenerateDraws = onGenerateDraws,
                onAnswerInputChange = onAnswerInputChange,
                onSubmitAnswer = onSubmitAnswer,
                onRevealSolutions = onRevealSolutions,
            )
        }
        composable(Screen.DailyTraining.route) {
            DailyDrawScreen(
                dailyUiState = dailyUiState,
                trainingDrawUiModels = dailyTrainingDrawUiModels,
                onReloadDailyDraws = onReloadDailyDraws,
                onResetAnswers = onResetDailyAnswers,
                onAnswerInputChange = onDailyAnswerInputChange,
                onSubmitAnswer = onDailySubmitAnswer,
                onRevealSolutions = onDailyRevealSolutions,
            )
        }
    }
}

/** Route of the currently displayed destination. */
@Composable
fun currentRoute(navController: NavHostController): String? =
    navController
        .currentBackStackEntryAsState()
        .value
        ?.destination
        ?.route
