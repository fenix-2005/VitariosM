package cl.duoc.vitariosm.viewmodel

import android.app.Application
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import cl.duoc.vitariosm.data.VitariosDao
import cl.duoc.vitariosm.data.VitariosDatabase
import cl.duoc.vitariosm.data.remote.ApiBackend
import cl.duoc.vitariosm.data.remote.ConexionRetrofit
import cl.duoc.vitariosm.model.Usuario
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.mockkStatic
import io.mockk.unmockkAll
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File

@OptIn(ExperimentalCoroutinesApi::class)
class UsuarioCrisisViewModelTest {

    @TempDir
    lateinit var tempDir: File

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var app: Application
    private lateinit var db: VitariosDatabase
    private lateinit var dao: VitariosDao
    private lateinit var api: ApiBackend

    private val usuarioDemo = Usuario(
        id = 1,
        alias = "Javier",
        emailSimulado = "javier@duocuc.cl",
        rol = "USUARIO",
        telefonoContactoConfianza = "+56987654321",
        aceptoDisclaimerOnboarding = true
    )

    @BeforeEach
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        app = mockk(relaxed = true)
        db = mockk()
        dao = mockk(relaxed = true)
        api = mockk(relaxed = true)

        every { app.filesDir } returns tempDir

        mockkObject(VitariosDatabase)
        every { VitariosDatabase.getDatabase(app) } returns db
        every { db.vitariosDao() } returns dao
        every { dao.obtenerUsuario() } returns flowOf(usuarioDemo)

        mockkObject(ConexionRetrofit)
        every { ConexionRetrofit.backend } returns api
        coEvery { api.postUsuario(any()) } returns usuarioDemo
    }

    @AfterEach
    fun tearDown() {
        Dispatchers.resetMain()
        unmockkAll()
    }

    @Test
    fun `validaciones de alias, correo y telefono aceptan datos validos y rechazan invalidos`() = runTest {
        val vm = UsuarioCrisisViewModel(app)

        assertNull(vm.validarAlias("Javier"))
        assertNotNull(vm.validarAlias("Ana"))

        assertNull(vm.validarCorreo("javier@duocuc.cl"))
        assertNotNull(vm.validarCorreo("correo@invalido.xyz"))

        assertNull(vm.validarTelefono("+56987654321"))
        assertNotNull(vm.validarTelefono("12345"))
    }

    @Test
    fun `deteccion de senales criticas y alerta manual controlan alertaCrisisActiva`() = runTest {
        val vm = UsuarioCrisisViewModel(app)

        assertFalse(vm.contieneSenalCritica("Hoy me siento tranquilo"))
        assertFalse(vm.alertaCrisisActiva.value)

        assertTrue(vm.contieneSenalCritica("Estoy en una crisis muy fuerte"))
        assertTrue(vm.alertaCrisisActiva.value)

        vm.cerrarAlertaCrisis()
        assertFalse(vm.alertaCrisisActiva.value)

        vm.activarAlertaManual()
        assertTrue(vm.alertaCrisisActiva.value)
    }

    @Test
    fun `ingresarComoDemo guarda en Room y sincroniza con el backend`() = runTest {
        val vm = UsuarioCrisisViewModel(app)

        vm.ingresarComoDemo("USUARIO", "", "", "")
        advanceUntilIdle()

        coVerify(exactly = 1) {
            dao.guardarUsuario(match { it.alias == "Usuario Demo" && it.rol == "USUARIO" })
        }
        coVerify(exactly = 1) { api.postUsuario(any()) }
    }

    @Test
    fun `actualizarPerfil guarda cambios validos y rechaza datos invalidos`() = runTest {
        val vm = UsuarioCrisisViewModel(app)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            vm.usuario.collect {}
        }
        advanceUntilIdle()

        assertFalse(vm.actualizarPerfil("Jo", "malo", "123"))
        assertEquals("Revisa los campos marcados antes de guardar.", vm.mensajePerfil.value)

        assertTrue(vm.actualizarPerfil("Javier Nuevo", "nuevo@gmail.com", "+56911223344"))
        advanceUntilIdle()

        coVerify(exactly = 1) {
            dao.guardarUsuario(match { it.alias == "Javier Nuevo" && it.emailSimulado == "nuevo@gmail.com" })
        }

        vm.reportarErrorPermiso("Permiso denegado")
        assertEquals("Permiso denegado", vm.mensajePerfil.value)

        vm.limpiarMensajePerfil()
        assertNull(vm.mensajePerfil.value)
    }

    @Test
    fun `cerrarSesion invoca cerrarSesionUsuario en el DAO`() = runTest {
        val vm = UsuarioCrisisViewModel(app)

        vm.cerrarSesion()
        advanceUntilIdle()

        coVerify(exactly = 1) { dao.cerrarSesionUsuario() }
    }

    @Test
    fun `guardarFotoPerfil y carga de foto existente actualizan el StateFlow`() = runTest {
        val bitmapMock = mockk<Bitmap>(relaxed = true)
        every { bitmapMock.compress(any(), any(), any()) } returns true

        val vm = UsuarioCrisisViewModel(app)
        vm.guardarFotoPerfil(bitmapMock)
        Thread.sleep(150)

        assertEquals(bitmapMock, vm.fotoPerfil.value)
        assertEquals("Foto de perfil actualizada.", vm.mensajePerfil.value)

        // Simula reapertura de app con foto ya guardada en disco
        mockkStatic(BitmapFactory::class)
        every { BitmapFactory.decodeFile(any()) } returns bitmapMock

        val archivo = File(tempDir, "foto_perfil_vitairos.jpg")
        archivo.writeBytes(byteArrayOf(1, 2, 3))

        val vmReabierto = UsuarioCrisisViewModel(app)
        Thread.sleep(150)

        assertEquals(bitmapMock, vmReabierto.fotoPerfil.value)
    }
}