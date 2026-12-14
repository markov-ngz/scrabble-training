package scrabble.feature.training.viewmodel

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import scrabble.data.datastore.DailyTrainingProgressStore
import scrabble.data.datastore.LanguagePreferenceStore
import scrabble.feature.training.state.DailyDrawUiState
import scrabble.model.LanguagePreference
import scrabble.repository.OrderByType
import scrabble.repository.ScrabbleWordRepository
import scrabble.repository.SearchType
import scrabble.service.TrainingDrawService
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.util.concurrent.atomic.AtomicReference

@OptIn(ExperimentalCoroutinesApi::class)
class DailyDrawViewModelTest {
    private class FakeScrabbleWordRepository : ScrabbleWordRepository {
        var isDictionaryAvailable = true

        override suspend fun findMatchingByDraw(draw: List<String>): List<String> = listOf(draw.joinToString(""))

        override suspend fun existsWord(word: String): Boolean = word.isNotEmpty() && word.all { it == 'A' }

        override suspend fun findByDraw(
            draw: List<String>,
            searchType: SearchType,
            orderBy: OrderByType,
        ): List<String> = emptyList()

        override suspend fun findByRankAndSize(
            rank: Int,
            size: Int,
        ): String = "A".repeat(size)

        override suspend fun countBySize(size: Int): Long = if (isDictionaryAvailable) 1 else 0
    }

    private class FakeDailyTrainingProgressStore : DailyTrainingProgressStore {
        private val mutableFoundWordsByLanguageAndDate =
            AtomicReference(mutableMapOf<Pair<LanguagePreference, LocalDate>, Map<Int, List<String>>>())

        var lastSavedDate: LocalDate? = null
            private set

        var lastSavedLanguagePreference: LanguagePreference? = null
            private set

        override suspend fun readFoundWords(
            today: LocalDate,
            languagePreference: LanguagePreference,
        ): Map<Int, List<String>> {
            val foundWordsByLanguageAndDate = mutableFoundWordsByLanguageAndDate.get()
            val progressKey = languagePreference to today
            if (!foundWordsByLanguageAndDate.containsKey(progressKey)) {
                mutableFoundWordsByLanguageAndDate.set((foundWordsByLanguageAndDate - progressKey).toMutableMap())
                return emptyMap()
            }
            return foundWordsByLanguageAndDate[progressKey] ?: emptyMap()
        }

        override suspend fun saveFoundWords(
            date: LocalDate,
            languagePreference: LanguagePreference,
            foundWordsByDrawIndex: Map<Int, List<String>>,
        ) {
            lastSavedDate = date
            lastSavedLanguagePreference = languagePreference
            val foundWordsByLanguageAndDate = mutableFoundWordsByLanguageAndDate.get()
            mutableFoundWordsByLanguageAndDate.set(
                (foundWordsByLanguageAndDate + ((languagePreference to date) to foundWordsByDrawIndex)).toMutableMap(),
            )
        }
    }

    private class FakeLanguagePreferenceStore(
        var languagePreference: LanguagePreference = LanguagePreference.FRENCH,
    ) : LanguagePreferenceStore {
        override suspend fun readLanguagePreference(): LanguagePreference = languagePreference

        override suspend fun saveLanguagePreference(languagePreference: LanguagePreference) {
            this.languagePreference = languagePreference
        }
    }

    private val testDispatcher = StandardTestDispatcher()

    private val fixedDate: LocalDate = LocalDate.of(2026, 12, 10)

    private val fixedClock: Clock = Clock.fixed(Instant.parse("2026-12-10T10:00:00Z"), ZoneId.of("UTC"))

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun dailyDrawViewModelWith(
        fakeScrabbleWordRepository: FakeScrabbleWordRepository,
        fakeDailyTrainingProgressStore: FakeDailyTrainingProgressStore,
        fakeLanguagePreferenceStore: FakeLanguagePreferenceStore = FakeLanguagePreferenceStore(),
    ): DailyDrawViewModel {
        val dailyDrawViewModel =
            DailyDrawViewModel(
                trainingDrawService = TrainingDrawService(fakeScrabbleWordRepository),
                dailyTrainingProgressStore = fakeDailyTrainingProgressStore,
                languagePreferenceStore = fakeLanguagePreferenceStore,
                clock = fixedClock,
            )
        dailyDrawViewModel.loadDailyDraws()
        return dailyDrawViewModel
    }

    @Test
    fun `daily draws load with the five configured tile numbers`() =
        runTest(testDispatcher) {
            val dailyDrawViewModel = dailyDrawViewModelWith(FakeScrabbleWordRepository(), FakeDailyTrainingProgressStore())
            advanceUntilIdle()

            assertEquals(DailyDrawUiState.Ready, dailyDrawViewModel.dailyUiState.value.dailyDrawUiState)
            val trainingDrawUiModels = dailyDrawViewModel.trainingDrawUiModels.value
            assertEquals(5, trainingDrawUiModels.size)
            assertEquals(listOf(3, 4, 5, 6, 7), trainingDrawUiModels.map { it.draw.size })
            assertEquals(fixedDate, dailyDrawViewModel.dailyUiState.value.date)
        }

    @Test
    fun `same fixed clock produces the same daily draws`() =
        runTest(testDispatcher) {
            val firstDailyDrawViewModel = dailyDrawViewModelWith(FakeScrabbleWordRepository(), FakeDailyTrainingProgressStore())
            advanceUntilIdle()
            val secondDailyDrawViewModel = dailyDrawViewModelWith(FakeScrabbleWordRepository(), FakeDailyTrainingProgressStore())
            advanceUntilIdle()

            assertEquals(
                firstDailyDrawViewModel.trainingDrawUiModels.value.map { it.draw },
                secondDailyDrawViewModel.trainingDrawUiModels.value.map { it.draw },
            )
        }

    @Test
    fun `dictionary failure displays the error state with retry`() =
        runTest(testDispatcher) {
            val fakeScrabbleWordRepository = FakeScrabbleWordRepository()
            fakeScrabbleWordRepository.isDictionaryAvailable = false
            val dailyDrawViewModel = dailyDrawViewModelWith(fakeScrabbleWordRepository, FakeDailyTrainingProgressStore())
            advanceUntilIdle()

            assertEquals(DailyDrawUiState.Error, dailyDrawViewModel.dailyUiState.value.dailyDrawUiState)

            fakeScrabbleWordRepository.isDictionaryAvailable = true
            dailyDrawViewModel.loadDailyDraws()
            advanceUntilIdle()

            assertEquals(DailyDrawUiState.Ready, dailyDrawViewModel.dailyUiState.value.dailyDrawUiState)
        }

    @Test
    fun `persisted answers of the day are restored`() =
        runTest(testDispatcher) {
            val fakeDailyTrainingProgressStore = FakeDailyTrainingProgressStore()
            fakeDailyTrainingProgressStore.saveFoundWords(
                fixedDate,
                LanguagePreference.FRENCH,
                mapOf(
                    0 to listOf("AAA"),
                    1 to listOf("AAAA"),
                ),
            )
            val dailyDrawViewModel = dailyDrawViewModelWith(FakeScrabbleWordRepository(), fakeDailyTrainingProgressStore)
            advanceUntilIdle()

            val trainingDrawUiModels = dailyDrawViewModel.trainingDrawUiModels.value
            assertEquals(listOf("AAA"), trainingDrawUiModels[0].foundWords)
            assertEquals(listOf("AAAA"), trainingDrawUiModels[1].foundWords)
            assertEquals(emptyList<String>(), trainingDrawUiModels[2].foundWords)
        }

    @Test
    fun `progress of one language is not displayed for the other language`() =
        runTest(testDispatcher) {
            val fakeDailyTrainingProgressStore = FakeDailyTrainingProgressStore()
            fakeDailyTrainingProgressStore.saveFoundWords(fixedDate, LanguagePreference.FRENCH, mapOf(0 to listOf("AAA")))
            val fakeLanguagePreferenceStore = FakeLanguagePreferenceStore(LanguagePreference.ENGLISH)
            val dailyDrawViewModel =
                dailyDrawViewModelWith(FakeScrabbleWordRepository(), fakeDailyTrainingProgressStore, fakeLanguagePreferenceStore)
            advanceUntilIdle()

            assertTrue(dailyDrawViewModel.trainingDrawUiModels.value.all { it.foundWords.isEmpty() })
        }

    @Test
    fun `resetting the english progress keeps the french progress`() =
        runTest(testDispatcher) {
            val fakeDailyTrainingProgressStore = FakeDailyTrainingProgressStore()
            fakeDailyTrainingProgressStore.saveFoundWords(fixedDate, LanguagePreference.FRENCH, mapOf(0 to listOf("AAA")))
            val fakeLanguagePreferenceStore = FakeLanguagePreferenceStore(LanguagePreference.ENGLISH)
            val dailyDrawViewModel =
                dailyDrawViewModelWith(FakeScrabbleWordRepository(), fakeDailyTrainingProgressStore, fakeLanguagePreferenceStore)
            advanceUntilIdle()

            dailyDrawViewModel.resetAnswers()
            advanceUntilIdle()

            assertEquals(LanguagePreference.ENGLISH, fakeDailyTrainingProgressStore.lastSavedLanguagePreference)
            assertEquals(
                listOf("AAA"),
                fakeDailyTrainingProgressStore.readFoundWords(fixedDate, LanguagePreference.FRENCH)[0],
            )
        }

    @Test
    fun `valid answer is persisted for the day and the preferred language`() =
        runTest(testDispatcher) {
            val fakeScrabbleWordRepository = FakeScrabbleWordRepository()
            val fakeDailyTrainingProgressStore = FakeDailyTrainingProgressStore()
            val dailyDrawViewModel = dailyDrawViewModelWith(fakeScrabbleWordRepository, fakeDailyTrainingProgressStore)
            advanceUntilIdle()

            dailyDrawViewModel.onAnswerInputChange(0, "aaa")
            dailyDrawViewModel.submitAnswer(0)
            advanceUntilIdle()

            assertEquals(listOf("AAA"), dailyDrawViewModel.trainingDrawUiModels.value[0].foundWords)
            assertEquals(fixedDate, fakeDailyTrainingProgressStore.lastSavedDate)
            assertEquals(LanguagePreference.FRENCH, fakeDailyTrainingProgressStore.lastSavedLanguagePreference)
        }

    @Test
    fun `resetAnswers clears every draw and persists the empty progress`() =
        runTest(testDispatcher) {
            val fakeDailyTrainingProgressStore = FakeDailyTrainingProgressStore()
            val dailyDrawViewModel = dailyDrawViewModelWith(FakeScrabbleWordRepository(), fakeDailyTrainingProgressStore)
            advanceUntilIdle()
            dailyDrawViewModel.onAnswerInputChange(0, "aaa")
            dailyDrawViewModel.submitAnswer(0)
            advanceUntilIdle()

            dailyDrawViewModel.resetAnswers()

            assertEquals(fixedDate, fakeDailyTrainingProgressStore.lastSavedDate)
            assertTrue(dailyDrawViewModel.trainingDrawUiModels.value.all { it.foundWords.isEmpty() })
        }
}
