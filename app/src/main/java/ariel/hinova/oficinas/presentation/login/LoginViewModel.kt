package ariel.hinova.oficinas.presentation.login

import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ariel.hinova.oficinas.core.data.SessionDataStore
import ariel.hinova.oficinas.core.util.CpfValidator
import ariel.hinova.oficinas.domain.model.Usuario
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class LoginUiState(
    val cpf: TextFieldValue = TextFieldValue(""),
    val senha: String = "",
    val cpfError: String? = null,
    val senhaError: String? = null,
    val isLoading: Boolean = false,
    val loginSuccess: Boolean = false
)


@HiltViewModel
class LoginViewModel @Inject constructor(
    private val sessionDataStore: SessionDataStore
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState = _uiState.asStateFlow()


    fun onCpfChange(value: TextFieldValue) {
        val formatted = CpfValidator.format(value.text)
        val newValue = value.copy(
            text = formatted,
            selection = TextRange(formatted.length)
        )
        _uiState.update { it.copy(cpf = newValue, cpfError = null) }
    }

    fun onSenhaChange(value: String) {
        _uiState.update { it.copy(senha = value, senhaError = null) }
    }

    fun onLoginClick() {
        val state = _uiState.value

        if (!CpfValidator.isValid(state.cpf.text)) {
            _uiState.update { it.copy(cpfError = "CPF inválido") }
            return
        }

        if (state.senha.length < 8) {
            _uiState.update { it.copy(senhaError = "Senha deve ter no mínimo 8 caracteres") }
            return
        }

        if (state.cpf.text != Usuario.MOCK.cpf) {
            _uiState.update { it.copy(cpfError = "Usuário desconhecido") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            sessionDataStore.salvarSessao(Usuario.MOCK)
            _uiState.update { it.copy(isLoading = false, loginSuccess = true) }
        }
    }
}