package ariel.hinova.oficinas.data.repository

import ariel.hinova.oficinas.data.api.HinovaApiService
import ariel.hinova.oficinas.domain.model.Oficina
import ariel.hinova.oficinas.domain.repository.OficinasRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class OficinasRepositoryImpl @Inject constructor(
    private val api: HinovaApiService
) : OficinasRepository {

    override suspend fun listarOficinas(): Result<List<Oficina>> {
        return try {
            val response = api.listarOficinas()
            val erro = response.retornoErro?.mensagem
            if (!erro.isNullOrBlank()) {
                return Result.failure(Exception(erro))
            }

            val lista = response.listaOficinas
                ?.map { it.toDomain() }
                ?: emptyList()

            Result.success(lista)

        } catch (e: java.net.UnknownHostException) {
            Result.failure(Exception("Sem conexão com a internet"))
        } catch (e: java.net.SocketTimeoutException) {
            Result.failure(Exception("Tempo de conexão esgotado. Tente novamente"))
        } catch (e: retrofit2.HttpException) {
            Result.failure(Exception("Erro no servidor (${e.code()})"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
