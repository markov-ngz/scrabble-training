package scrabble.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import scrabble.data.datastore.DailyTrainingProgressStore
import scrabble.data.datastore.DataStoreDailyTrainingProgressStore
import scrabble.data.datastore.DataStoreTrainingProgressStore
import scrabble.data.datastore.TrainingProgressStore
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class ProgressStoreModule {
    @Binds
    @Singleton
    abstract fun bindDailyTrainingProgressStore(
        dataStoreDailyTrainingProgressStore: DataStoreDailyTrainingProgressStore,
    ): DailyTrainingProgressStore

    @Binds
    @Singleton
    abstract fun bindTrainingProgressStore(dataStoreTrainingProgressStore: DataStoreTrainingProgressStore): TrainingProgressStore
}
