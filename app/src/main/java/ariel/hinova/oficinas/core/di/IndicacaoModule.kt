package ariel.hinova.oficinas.core.di

import ariel.hinova.oficinas.data.repository.IndicacaoRepositoryImpl
import ariel.hinova.oficinas.domain.repository.IndicacaoRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton


@Module
@InstallIn(SingletonComponent::class)
abstract class IndicacaoModule {

    @Binds
    @Singleton
    abstract fun bindIndicacaoRepository(
        impl: IndicacaoRepositoryImpl
    ): IndicacaoRepository
}
