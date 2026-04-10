package ariel.hinova.oficinas.data.model

import com.google.gson.annotations.SerializedName

data class RetornoErro(
    @SerializedName("retornoErro") val mensagem: String?
)
