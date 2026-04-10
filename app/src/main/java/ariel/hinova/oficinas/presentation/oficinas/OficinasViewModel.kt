package ariel.hinova.oficinas.presentation.oficinas

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ariel.hinova.oficinas.domain.model.Oficina
import ariel.hinova.oficinas.domain.repository.OficinasRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class FiltroStatus { TODAS, ATIVAS }

data class OficinasUiState(
    val isLoading: Boolean = false,
    val oficinas: List<Oficina> = emptyList(),
    val filtro: FiltroStatus = FiltroStatus.ATIVAS,
    val error: String? = null
) {
    // Lista ja filtrada
    val oficinasExibidas: List<Oficina>
        get() = when (filtro) {
            FiltroStatus.TODAS -> oficinas
            FiltroStatus.ATIVAS -> oficinas.filter { it.isAtiva }
        }
}

@HiltViewModel
class OficinasViewModel @Inject constructor(
    private val repository: OficinasRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(OficinasUiState())
    val uiState = _uiState.asStateFlow()

    init {
        carregarOficinas()
    }

    fun carregarOficinas() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            repository.listarOficinas()
                .onSuccess { lista ->
                    _uiState.update { it.copy(isLoading = false, oficinas = lista) }
                }
                .onFailure { e ->
                    _uiState.update { it.copy(isLoading = false, error = e.message) }
                }
        }
    }

    fun onFiltroChange(filtro: FiltroStatus) {
        _uiState.update { it.copy(filtro = filtro) }
    }

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing = _isRefreshing.asStateFlow()

    fun recargar() {
        viewModelScope.launch {
            _isRefreshing.value = true
            carregarOficinas()
            _isRefreshing.value = false
        }
    }
}

