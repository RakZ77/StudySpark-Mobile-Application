package kh.edu.rupp.studyspark.core.storage

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

data class Session(
    val accessToken: String,
    val refreshToken: String,
    val displayName: String,
    /** False when the user did not tick "Remember me": the session then lives only in memory. */
    val persist: Boolean
)

sealed interface SessionState {
    data object Loading : SessionState
    data object LoggedOut : SessionState
    data class LoggedIn(val session: Session) : SessionState
}

private val Context.sessionDataStore by preferencesDataStore(name = "session")

private val ACCESS_TOKEN = stringPreferencesKey("access_token")
private val REFRESH_TOKEN = stringPreferencesKey("refresh_token")
private val DISPLAY_NAME = stringPreferencesKey("display_name")

@Singleton
class SessionStore @Inject constructor(
    @ApplicationContext context: Context
){
    private val dataStore = context.sessionDataStore
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val _state = MutableStateFlow<SessionState>(SessionState.Loading)
    val state: StateFlow<SessionState> = _state.asStateFlow()

    init {
        // Load any saved session once, at startup.
        scope.launch {
            val prefs = dataStore.data.first()
            val access = prefs[ACCESS_TOKEN]
            val refresh = prefs[REFRESH_TOKEN]

            val loaded = if (access != null && refresh != null) {
                SessionState.LoggedIn(Session(access, refresh, prefs[DISPLAY_NAME]?: "Student", persist = true))
            } else {
                SessionState.LoggedOut
            }
            // Only if nothing else (such as a very fast login) has set the state in the meantime.
            _state.compareAndSet(SessionState.Loading, loaded)
        }
    }

    /** Read synchronously by the network layer, which runs on background threads. */
    fun currentSession(): Session? = (_state.value as? SessionState.LoggedIn)?.session

    suspend fun save(session: Session) {
        _state.value = SessionState.LoggedIn(session)
        dataStore.edit { prefs ->
            if (session.persist) {
                prefs[ACCESS_TOKEN] = session.accessToken
                prefs[REFRESH_TOKEN] = session.refreshToken
                prefs[DISPLAY_NAME] = session.displayName
            } else {
                prefs.clear()
            }
        }
    }

    suspend fun clear() {
        _state.value = SessionState.LoggedOut
        dataStore.edit { it.clear() }
    }

}