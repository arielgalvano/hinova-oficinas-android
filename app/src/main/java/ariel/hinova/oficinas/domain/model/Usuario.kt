package ariel.hinova.oficinas.domain.model

data class Usuario(
    val id: String,
    val nome: String,
    val codigoMobile: String,
    val cpf: String,
    val email: String,
    val situacao: String,
    val telefone: String
) {
    companion object {
        // Mock retornado após login válido — exatamente os dados do enunciado
        val MOCK = Usuario(
            id           = "3555",
            nome         = "Ariel Galvano",
            codigoMobile = "555",
            cpf          = "034.048.610-43",
            email        = "ariel@testehinova.com.br",
            situacao     = "ATIVO",
            telefone     = "31-9999-5555"
        )
    }
}