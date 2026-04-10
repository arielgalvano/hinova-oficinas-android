package ariel.hinova.oficinas.presentation.splash

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ariel.hinova.oficinas.core.data.SessionDataStore
import ariel.hinova.oficinas.domain.model.Usuario
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject


 // null  → ainda carregando
 // true  → tem sessão → vai pra Home
 // false → sem sessão → vai pro Login


@HiltViewModel
class SplashViewModel @Inject constructor(
    sessionDataStore: SessionDataStore
) : ViewModel() {

    val isLoggedIn: StateFlow<Boolean?> = sessionDataStore.isLoggedIn
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val currentUser: StateFlow<Usuario?> = sessionDataStore.usuarioLogado
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)
}
