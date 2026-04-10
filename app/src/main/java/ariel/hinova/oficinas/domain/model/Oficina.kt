package ariel.hinova.oficinas.domain.model

data class Oficina(
    val id: String,
    val nome: String,
    val descricaoCurta: String,
    val descricaoCompleta: String,
    val telefone: String,
    val email: String,
    val endereco: String,
    val avaliacao: Float,
    val status: String,
    val fotoBas64: String
) {
    val isAtiva: Boolean get() = status.uppercase() == "ATIVO"
}
