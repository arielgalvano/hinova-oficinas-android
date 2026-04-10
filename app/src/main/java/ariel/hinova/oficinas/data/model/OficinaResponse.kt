package ariel.hinova.oficinas.data.model

import ariel.hinova.oficinas.domain.model.Oficina
import com.google.gson.annotations.SerializedName

data class OficinasResponse(
    @SerializedName("ListaOficinas") val listaOficinas: List<OficinaResponse>?,
    @SerializedName("RetornoErro")   val retornoErro: RetornoErro?,
    @SerializedName("Token")         val token: String?
)

data class OficinaResponse(
    @SerializedName("Id")               val id: Int?,
    @SerializedName("Nome")             val nome: String?,
    @SerializedName("Descricao")        val descricao: String?,
    @SerializedName("DescricaoCurta")   val descricaoCurta: String?,
    @SerializedName("Endereco")         val endereco: String?,
    @SerializedName("Latitude")         val latitude: String?,
    @SerializedName("Longitude")        val longitude: String?,
    @SerializedName("Foto")             val foto: String?,
    @SerializedName("AvaliacaoUsuario") val avaliacao: Float?,
    @SerializedName("CodigoAssociacao") val codigoAssociacao: Int?,
    @SerializedName("Email")            val email: String?,
    @SerializedName("Telefone1")        val telefone1: String?,
    @SerializedName("Telefone2")        val telefone2: String?,
    @SerializedName("Ativo")            val ativo: Boolean?
) {
    fun toDomain(): Oficina = Oficina(
        id                = id?.toString().orEmpty(),
        nome              = nome.orEmpty(),
        descricaoCurta    = descricaoCurta.orEmpty(),
        descricaoCompleta = descricao.orEmpty(),
        telefone          = listOfNotNull(telefone1, telefone2)
            .filter { it.isNotBlank() }
            .joinToString(" / "),
        email             = email.orEmpty(),
        endereco          = endereco.orEmpty(),
        avaliacao         = avaliacao ?: 0f,
        status            = if (ativo == true) "ATIVO" else "INATIVO",
        fotoBas64         = foto.orEmpty()
    )
}
