package ariel.hinova.oficinas.core.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import ariel.hinova.oficinas.domain.model.Usuario
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore by preferencesDataStore(name = "session_prefs")

@Singleton
class SessionDataStore @Inject constructor(
    @ApplicationContext private val context: Context
) {

    companion object {
        private val KEY_LOGGED_IN   = booleanPreferencesKey("is_logged_in")
        private val KEY_ID          = stringPreferencesKey("user_id")
        private val KEY_NOME        = stringPreferencesKey("user_nome")
        private val KEY_CPF         = stringPreferencesKey("user_cpf")
        private val KEY_EMAIL       = stringPreferencesKey("user_email")
        private val KEY_TELEFONE    = stringPreferencesKey("user_telefone")
        private val KEY_SITUACAO    = stringPreferencesKey("user_situacao")
        private val KEY_COD_MOBILE  = stringPreferencesKey("user_codigo_mobile")
    }

    // Fluxo que a SplashScreen vai observar pra decidir pra onde navegar
    val isLoggedIn: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[KEY_LOGGED_IN] == true
    }

    val usuarioLogado: Flow<Usuario?> = context.dataStore.data.map { prefs ->
        val id = prefs[KEY_ID] ?: return@map null
        Usuario(
            id           = id,
            nome         = prefs[KEY_NOME].orEmpty(),
            codigoMobile = prefs[KEY_COD_MOBILE].orEmpty(),
            cpf          = prefs[KEY_CPF].orEmpty(),
            email        = prefs[KEY_EMAIL].orEmpty(),
            situacao     = prefs[KEY_SITUACAO].orEmpty(),
            telefone     = prefs[KEY_TELEFONE].orEmpty()
        )
    }

    suspend fun salvarSessao(usuario: Usuario) {
        context.dataStore.edit { prefs ->
            prefs[KEY_LOGGED_IN]  = true
            prefs[KEY_ID]         = usuario.id
            prefs[KEY_NOME]       = usuario.nome
            prefs[KEY_CPF]        = usuario.cpf
            prefs[KEY_EMAIL]      = usuario.email
            prefs[KEY_TELEFONE]   = usuario.telefone
            prefs[KEY_SITUACAO]   = usuario.situacao
            prefs[KEY_COD_MOBILE] = usuario.codigoMobile
        }
    }

    suspend fun limparSessao() {
        context.dataStore.edit { prefs -> prefs.clear() }
    }
}