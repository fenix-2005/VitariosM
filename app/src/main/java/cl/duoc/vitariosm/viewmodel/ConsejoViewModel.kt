package cl.duoc.vitariosm.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.duoc.vitariosm.repository.RepoConsejo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ConsejoViewModel(
    private val repo: RepoConsejo = RepoConsejo()
) : ViewModel() {

    private val _consejo = MutableStateFlow("Cargando...")
    val consejo: StateFlow<String> = _consejo.asStateFlow()

    init {
        pedirConsejo()
    }

    fun pedirConsejo() {
        viewModelScope.launch {
            try {
                _consejo.value = repo.traerConsejo()
            } catch (e: Exception) {
                _consejo.value = "No se pudo cargar el consejo. Revisa tu conexion."
            }
        }
    }
}