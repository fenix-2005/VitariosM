package cl.duoc.vitariosm.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.duoc.vitariosm.model.Recoradatorio
import cl.duoc.vitariosm.repository.RepoCheckIn
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

class CheckInViewModel(
    private val repo: RepoCheckIn = RepoCheckIn()
) : ViewModel() {

    private val _checkIns = MutableStateFlow<List<Recoradatorio>>(emptyList())
    val checkIns: StateFlow<List<Recoradatorio>> = _checkIns.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    init {
        cargarLista()
    }

    fun cargarLista() {
        viewModelScope.launch {
            try {
                _error.value = null
                _checkIns.value = repo.listar()
            } catch (e: IOException) {
                _error.value = "Sin conexion al servidor"
            } catch (e: HttpException) {
                _error.value = "Error HTTP: ${e.code()}"
            }
        }
    }

    fun guardarCheckIn(
        moodLevel: String?,
        category: String?,
        emotionTags: String,
        energyLevel: Int?,
        note: String
    ) {
        viewModelScope.launch {
            try {
                val nuevo = Recoradatorio(
                    timestamp = System.currentTimeMillis(),
                    updatedAt = null,
                    moodLevel = moodLevel ?: "3 · Estable",
                    category = category ?: "Estudios/Académico",
                    emotionTags = emotionTags,
                    energyLevel = energyLevel,
                    note = note,
                    syncStatus = "Sincronizado"
                )
                val creado = repo.guardar(nuevo)
                _checkIns.value = listOf(creado) + _checkIns.value
                _error.value = null
            } catch (e: Exception) {
                _error.value = "Error al guardar"
            }
        }
    }

    fun editarCheckIn(item: Recoradatorio, nuevoMood: String?, nuevaNota: String) {
        viewModelScope.launch {
            try {
                val editado = item.copy(
                    moodLevel = nuevoMood,
                    note = nuevaNota,
                    updatedAt = System.currentTimeMillis()
                )
                val actualizado = repo.actualizar(editado)
                _checkIns.value = _checkIns.value.map {
                    if (it.id == actualizado.id) actualizado else it
                }
            } catch (e: Exception) {
                _error.value = "Error al editar"
            }
        }
    }

    fun eliminarCheckIn(item: Recoradatorio) {
        viewModelScope.launch {
            try {
                repo.borrar(item.id)
                _checkIns.value = _checkIns.value.filter { it.id != item.id }
            } catch (e: Exception) {
                _error.value = "Error al eliminar"
            }
        }
    }
}