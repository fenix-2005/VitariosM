package cl.duoc.vitariosm.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.duoc.vitariosm.model.Citas
import cl.duoc.vitariosm.model.Recoradatorio
import cl.duoc.vitariosm.repository.RepoCitas
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

class CitasViewModel(
    private val repo: RepoCitas = RepoCitas()
) : ViewModel() {

    private val _citas = MutableStateFlow<List<Citas>>(emptyList())
    val citas: StateFlow<List<Citas>> = _citas.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    init {
        cargarCitas()
    }

    fun cargarCitas() {
        viewModelScope.launch {
            try {
                _error.value = null
                _citas.value = repo.listar()
            } catch (e: IOException) {
                _error.value = "Sin conexion al servidor"
            } catch (e: HttpException) {
                _error.value = "Error HTTP: ${e.code()}"
            }
        }
    }

    fun agendarCitaFicticia(
        professionalId: Int,
        professionalName: String,
        specialty: String,
        dateTimeSlot: String,
        reason: String,
        authorizeContextGuide: Boolean,
        ultimoCheckIn: Recoradatorio?
    ) {
        viewModelScope.launch {
            try {
                val sintesis = if (authorizeContextGuide) {
                    "Síntesis autorizada: Último ánimo '${ultimoCheckIn?.moodLevel ?: "3 · Estable"}' en '${ultimoCheckIn?.category ?: "Estudios"}'. Nota previa: ${ultimoCheckIn?.note?.ifBlank { "Sin nota" } ?: "Sin registros"}"
                } else {
                    "Privado: El usuario no autorizó compartir su guía de contexto."
                }

                val nueva = Citas(
                    professionalId = professionalId,
                    professionalName = professionalName,
                    specialty = specialty,
                    dateTimeSlot = dateTimeSlot,
                    reason = reason,
                    authorizeContextGuide = authorizeContextGuide,
                    contextSummary = sintesis,
                    status = "Solicitada"
                )
                val creada = repo.guardar(nueva)
                _citas.value = listOf(creada) + _citas.value
                _error.value = null
            } catch (e: Exception) {
                _error.value = "Error al agendar cita"
            }
        }
    }

    fun cambiarEstadoCita(cita: Citas, nuevoEstado: String, nuevoHorario: String = cita.dateTimeSlot) {
        viewModelScope.launch {
            try {
                val editada = cita.copy(status = nuevoEstado, dateTimeSlot = nuevoHorario)
                val actualizada = repo.actualizar(editada)
                _citas.value = _citas.value.map {
                    if (it.id == actualizada.id) actualizada else it
                }
            } catch (e: Exception) {
                _error.value = "Error al actualizar cita"
            }
        }
    }

    fun eliminarCita(cita: Citas) {
        viewModelScope.launch {
            try {
                repo.borrar(cita.id)
                _citas.value = _citas.value.filter { it.id != cita.id }
            } catch (e: Exception) {
                _error.value = "Error al borrar cita"
            }
        }
    }
}