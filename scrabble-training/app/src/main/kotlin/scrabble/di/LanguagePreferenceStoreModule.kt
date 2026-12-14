package scrabble.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import scrabble.data.datastore.DataStoreLanguagePreferenceStore
import scrabble.data.datastore.LanguagePreferenceStore
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class LanguagePreferenceStoreModule {
    @Binds
    @Singleton
    abstract fun bindLanguagePreferenceStore(dataStoreLanguagePreferenceStore: DataStoreLanguagePreferenceStore): LanguagePreferenceStore
}
