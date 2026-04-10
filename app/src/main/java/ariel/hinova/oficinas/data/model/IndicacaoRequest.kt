package ariel.hinova.oficinas.data.model

import com.google.gson.annotations.SerializedName

data class IndicacaoRequest(
    @SerializedName("Indicacao")  val indicacao: ClasseIndicacao,
    @SerializedName("Remetente")  val remetente: String = "ariel@testehinova.com.br",
    @SerializedName("Copias")     val copias: List<String> = emptyList()
)

data class ClasseIndicacao(
    @SerializedName("CodigoAssociacao") val codigoAssociacao: Int = 601,
    @SerializedName("DataAssociado") val dataCriacao: String,
    @SerializedName("CpfAssociado") val cpfAssociado: String,
    @SerializedName("EmailAssociado") val emailAssociado: String,
    @SerializedName("NomeAssociado") val nomeAssociado: String,
    @SerializedName("TelefoneAssociado") val telefoneAssociado: String,
    @SerializedName("PlacaVeiculoAssociado")  val placaVeiculoAssociado: String = "",
    @SerializedName("NomeAmigo") val nomeAmigo: String,
    @SerializedName("TelefoneAmigo") val telefoneAmigo: String,
    @SerializedName("EmailAmigo") val emailAmigo: String,
    @SerializedName("Observacao") val observacao: String = ""
)

// Retorno do POST
data class IndicacaoApiResponse(
    @SerializedName("RetornoErro") val retornoErro: RetornoErro?,
    @SerializedName("Sucesso")     val sucesso: String?
)

