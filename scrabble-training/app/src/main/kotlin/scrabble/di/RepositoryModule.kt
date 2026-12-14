package scrabble.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import scrabble.data.repository.ScrabbleWordRepositoryImpl
import scrabble.repository.ScrabbleWordRepository
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds
    @Singleton
    abstract fun bindScrabbleWordRepository(scrabbleWordRepositoryImpl: ScrabbleWordRepositoryImpl): ScrabbleWordRepository
}
