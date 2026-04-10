package ariel.hinova.oficinas.domain.repository

interface IndicacaoRepository {
    suspend fun enviarIndicacao(
        nome: String,
        telefone: String,
        email: String,
        obsservacao: String,
        placa: String
    ): Result<Unit>
}