package ariel.hinova.oficinas.core.di

import ariel.hinova.oficinas.data.repository.OficinasRepositoryImpl
import ariel.hinova.oficinas.domain.repository.OficinasRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton



@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindOficinasRepository(
        impl: OficinasRepositoryImpl
    ): OficinasRepository
}
