package ariel.hinova.oficinas.data.repository

import android.os.Build
import androidx.annotation.RequiresApi
import ariel.hinova.oficinas.core.data.SessionDataStore
import ariel.hinova.oficinas.data.api.HinovaApiService
import ariel.hinova.oficinas.data.model.ClasseIndicacao
import ariel.hinova.oficinas.data.model.IndicacaoRequest
import ariel.hinova.oficinas.domain.repository.IndicacaoRepository
import kotlinx.coroutines.flow.firstOrNull
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class IndicacaoRepositoryImpl @Inject constructor(
    private val api: HinovaApiService,
    private val sessionDataStore: SessionDataStore
) : IndicacaoRepository {

    @RequiresApi(Build.VERSION_CODES.O)
    override suspend fun enviarIndicacao(
        nome: String,
        telefone: String,
        email: String,
        obsservacao: String,
        placa: String
    ): Result<Unit> {
        return try {
            // Recupera os dados do usuario logado desde DataStore
            val usuario = sessionDataStore.usuarioLogado.firstOrNull()

            val body = IndicacaoRequest(
                indicacao = ClasseIndicacao(
                    dataCriacao          = LocalDate.now().toString(),
                    cpfAssociado         = usuario?.cpf.orEmpty(),
                    emailAssociado       = usuario?.email.orEmpty(),
                    nomeAssociado        = usuario?.nome.orEmpty(),
                    telefoneAssociado    = usuario?.telefone.orEmpty(),
                    nomeAmigo            = nome,
                    telefoneAmigo        = telefone,
                    emailAmigo           = email,
                    observacao           = obsservacao,
                    placaVeiculoAssociado = placa
                )
            )

            val response = api.enviarIndicacao(body)

            if (response.retornoErro?.mensagem == null) {
                Result.success(Unit)
            } else {
                Result.failure(Exception(response.retornoErro.mensagem))
            }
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
