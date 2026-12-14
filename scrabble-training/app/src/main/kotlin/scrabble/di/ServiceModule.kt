package scrabble.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import scrabble.repository.ScrabbleWordRepository
import scrabble.service.SearchWordsService
import scrabble.service.TrainingDrawService
import java.time.Clock
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object ServiceModule {
    @Provides
    @Singleton
    fun provideSearchWordsService(scrabbleWordRepository: ScrabbleWordRepository): SearchWordsService =
        SearchWordsService(scrabbleWordRepository)

    @Provides
    @Singleton
    fun provideTrainingDrawService(scrabbleWordRepository: ScrabbleWordRepository): TrainingDrawService =
        TrainingDrawService(scrabbleWordRepository)

    @Provides
    @Singleton
    fun provideClock(): Clock = Clock.systemDefaultZone()
}
