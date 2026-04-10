package ariel.hinova.oficinas.presentation.indicacao

import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ariel.hinova.oficinas.core.util.PlacaValidator
import ariel.hinova.oficinas.core.util.TelefoneValidator
import ariel.hinova.oficinas.domain.repository.IndicacaoRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class IndicacaoUiState(
    val nome: String = "",
    val telefone: TextFieldValue = TextFieldValue(""),
    val email: String = "",
    val observacao: String = "",
    val placa: TextFieldValue = TextFieldValue(""),
    val nomeError: String? = null,
    val telefoneError: String? = null,
    val emailError: String? = null,
    val obsError: String? = null,
    val placaError: String? = null,
    val isLoading: Boolean = false,
    val enviado: Boolean = false,
    val erroEnvio: String? = null
)

@HiltViewModel
class IndicacaoViewModel @Inject constructor(
    private val repository: IndicacaoRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(IndicacaoUiState())
    val uiState = _uiState.asStateFlow()

    fun onNomeChange(value: String) =
        _uiState.update { it.copy(nome = value, nomeError = null) }



    fun onObsChange(value: String) =
        _uiState.update { it.copy(observacao = value, obsError = null) }



    fun onTelefoneChange(value: TextFieldValue) {
        val formatted = TelefoneValidator.format(value.text)
        val newValue = value.copy(
            text = formatted,
            selection = TextRange(formatted.length)
        )
        _uiState.update { it.copy(telefone = newValue, telefoneError = null) }
    }

    fun onPlacaChange(value: TextFieldValue) {
        val formatted = PlacaValidator.format(value.text)
        val newValue = value.copy(
            text = formatted,
            selection = TextRange(formatted.length)
        )
        _uiState.update { it.copy(placa = newValue, placaError = null) }
    }


    fun onEmailChange(value: String) =
        _uiState.update { it.copy(email = value, emailError = null) }


    fun onEnviarClick() {
        if (!validar()) return

        val state = _uiState.value
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, erroEnvio = null) }
            repository.enviarIndicacao(
                nome = state.nome.trim(),
                telefone = state.telefone.text,
                email = state.email.trim(),
                obsservacao = state.observacao,
                placa = state.placa.text
            ).onSuccess {
                _uiState.update { it.copy(isLoading = false, enviado = true) }
            }.onFailure { e ->
                _uiState.update {
                    it.copy(isLoading = false, erroEnvio = e.message)
                }
            }
        }
    }

    fun onDismissSuccesso() {
        // Reseta o formulário, exceto a placa, para que não precise digitá-la novamente.
        val placaAtual = _uiState.value.placa
        _uiState.value = IndicacaoUiState(placa = placaAtual)
    }

    private fun validar(): Boolean {
        var valido = true
        val state = _uiState.value

        if (state.nome.isBlank()) {
            _uiState.update { it.copy(nomeError = "Nome obrigatório") }
            valido = false
        }

        if (!TelefoneValidator.validate(state.telefone.text)) {
            _uiState.update { it.copy(telefoneError = "Telefone inválido") }
            valido = false
        }

        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(state.email).matches()) {
            _uiState.update { it.copy(emailError = "E-mail inválido") }
            valido = false
        }

        if (!PlacaValidator.validate(state.placa.text)) {
            _uiState.update { it.copy(placaError = "Placa inválida") }
            valido = false
        }

        return valido
    }
}
