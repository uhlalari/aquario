package com.br.aquario.di

import com.br.aquario.feature.aquarium.usecase.UpdateFishPositionsUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import kotlin.random.Random

@Module
@InstallIn(SingletonComponent::class)
object AquariumModule {

    @Provides
    @Singleton
    fun provideRandom(): Random = Random.Default

    @Provides
    @Singleton
    fun provideUpdateFishPositionsUseCase(rng: Random): UpdateFishPositionsUseCase =
        UpdateFishPositionsUseCase(rng)
}
