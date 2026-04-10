package ariel.hinova.oficinas.presentation.detalheOficina

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ariel.hinova.oficinas.domain.model.Oficina
import ariel.hinova.oficinas.domain.repository.OficinasRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DetalheOficinaViewModel @Inject constructor(
    private val repository: OficinasRepository
) : ViewModel() {

    private val _oficina = MutableStateFlow<Oficina?>(null)
    val oficina = _oficina.asStateFlow()

    fun carregarOficina(id: String) {
        viewModelScope.launch {
            repository.listarOficinas()
                .onSuccess { lista ->
                    _oficina.value = lista.find { it.id == id }
                }
        }
    }
}
