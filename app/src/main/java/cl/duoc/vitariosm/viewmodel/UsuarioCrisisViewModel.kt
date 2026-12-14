package cl.duoc.vitariosm.viewmodel

import android.app.Application
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import cl.duoc.vitariosm.data.VitariosDatabase
import cl.duoc.vitariosm.model.Usuario
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream
import cl.duoc.vitariosm.data.remote.ConexionRetrofit

class UsuarioCrisisViewModel(application: Application) : AndroidViewModel(application) {

    private val dao = VitariosDatabase.getDatabase(application).vitariosDao()
    private val archivoFoto = File(application.filesDir, "foto_perfil_vitairos.jpg")

    val usuario: StateFlow<Usuario?> = dao.obtenerUsuario()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val alertaCrisisActiva = MutableStateFlow(false)
    val fotoPerfil = MutableStateFlow<Bitmap?>(null)
    val mensajePerfil = MutableStateFlow<String?>(null)

    private val palabrasCriticas = listOf(
        "suicidio", "suicidarme", "matarme", "morir", "no quiero vivir",
        "hacerme daño", "autolesion", "crisis", "desesperado"
    )

    private val dominiosPermitidos = listOf(
        "@gmail.com", "@hotmail.com", "@outlook.com", "@yahoo.com",
        "@duocuc.cl", "@profesor.duoc.cl", "@vitairos.cl", "@icloud.com"
    )

    private val regexTelefonoChile = Regex("^(\\+?56)?9\\d{8}$")

    init {
        cargarFotoGuardada()
    }

    fun validarAlias(alias: String): String? =
        if (alias.trim().count { it.isLetter() } <= 3) "El nombre debe tener más de 3 letras." else null

    fun validarCorreo(correo: String): String? {
        val limpio = correo.trim().lowercase()
        val tieneUsuario = limpio.substringBefore("@", "").length >= 2
        val dominioValido = dominiosPermitidos.any { limpio.endsWith(it) }
        return if (!tieneUsuario || !dominioValido) {
            "Ingresa un correo válido (ej. usuario@duocuc.cl o @gmail.com)."
        } else null
    }

    fun validarTelefono(fono: String): String? {
        val sinEspacios = fono.trim().replace(" ", "")
        return if (!regexTelefonoChile.matches(sinEspacios)) {
            "Debe ser un número válido (ej. +56912345678)."
        } else null
    }

    fun contieneSenalCritica(texto: String): Boolean {
        val detectado = palabrasCriticas.any { texto.lowercase().contains(it) }
        if (detectado) {
            alertaCrisisActiva.value = true
        }
        return detectado
    }

    fun activarAlertaManual() {
        alertaCrisisActiva.value = true
    }

    fun cerrarAlertaCrisis() {
        alertaCrisisActiva.value = false
    }

    fun ingresarComoDemo(rol: String, alias: String, correo: String, telefonoConfianza: String) {
        viewModelScope.launch {
            val nuevo = Usuario(
                id = 1,
                alias = alias.ifBlank { "Usuario Demo" },
                emailSimulado = correo.ifBlank { "usuario.demo@gmail.com" },
                rol = rol,
                telefonoContactoConfianza = telefonoConfianza.ifBlank { "+56912345678" },
                aceptoDisclaimerOnboarding = true
            )
            dao.guardarUsuario(nuevo)
            try {
                ConexionRetrofit.backend.postUsuario(nuevo)
            } catch (_: Exception) {
            }
        }
    }

    fun actualizarPerfil(alias: String, correo: String, telefonoConfianza: String): Boolean {
        if (validarAlias(alias) != null || validarCorreo(correo) != null || validarTelefono(telefonoConfianza) != null) {
            mensajePerfil.value = "Revisa los campos marcados antes de guardar."
            return false
        }
        val actual = usuario.value ?: return false
        viewModelScope.launch {
            try {
                val actualizado = actual.copy(
                    alias = alias.trim(),
                    emailSimulado = correo.trim().lowercase(),
                    telefonoContactoConfianza = telefonoConfianza.trim().replace(" ", "")
                )
                dao.guardarUsuario(actualizado)
                try {
                    ConexionRetrofit.backend.postUsuario(actualizado)
                } catch (_: Exception) { }
                mensajePerfil.value = "Perfil guardado y sincronizado."
            } catch (e: Exception) {
                mensajePerfil.value = "Error al guardar perfil: ${e.localizedMessage}"
            }
        }
        return true
    }

    fun guardarFotoPerfil(bitmap: Bitmap) {
        fotoPerfil.value = bitmap
        viewModelScope.launch(Dispatchers.IO) {
            try {
                FileOutputStream(archivoFoto).use { out ->
                    bitmap.compress(Bitmap.CompressFormat.JPEG, 90, out)
                }
                mensajePerfil.value = "Foto de perfil actualizada."
            } catch (e: Exception) {
                mensajePerfil.value = "No se pudo guardar la imagen localmente."
            }
        }
    }

    fun reportarErrorPermiso(mensaje: String) {
        mensajePerfil.value = mensaje
    }

    fun limpiarMensajePerfil() {
        mensajePerfil.value = null
    }

    private fun cargarFotoGuardada() {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                if (archivoFoto.exists()) {
                    fotoPerfil.value = BitmapFactory.decodeFile(archivoFoto.absolutePath)
                }
            } catch (_: Exception) {
                fotoPerfil.value = null
            }
        }
    }

    fun cerrarSesion() {
        viewModelScope.launch {
            dao.cerrarSesionUsuario()
        }
    }
}