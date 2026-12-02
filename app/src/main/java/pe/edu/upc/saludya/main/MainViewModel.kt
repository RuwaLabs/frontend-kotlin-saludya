package pe.edu.upc.saludya.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import pe.edu.upc.saludya.core.session.SessionProvider
import pe.edu.upc.saludya.features.iam.domain.model.PatientSessionStore
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    private val sessions: PatientSessionStore,
    sessionProvider: SessionProvider,
) : ViewModel() {

    val sessionEnded: StateFlow<Boolean> =
        combine(sessions.expired, sessionProvider.unauthorized) { expired, unauthorized ->
            expired || unauthorized
        }.stateIn(
            viewModelScope,
            SharingStarted.Eagerly,
            sessions.expired.value || sessionProvider.unauthorized.value,
        )

    fun expireSession() {
        sessions.expire()
    }
}
