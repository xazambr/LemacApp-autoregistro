package com.example.lemacapp

import android.app.Application
import com.example.lemacapp.data.AppDatabase
import com.example.lemacapp.data.RegistroDAO
import com.example.lemacapp.data.remote.ApiService
import com.example.lemacapp.data.remote.RetrofitClient
import com.example.lemacapp.model.Registro
import com.example.lemacapp.model.Usuario
import com.example.lemacapp.util.SessionManager
import com.example.lemacapp.viewmodel.HistorialViewModel
import com.example.lemacapp.viewmodel.LoginViewModel
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.unmockkAll
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class LoginYHistorialViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var appMock: Application
    private lateinit var daoMock: RegistroDAO
    private lateinit var apiMock: ApiService

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        appMock = mockk(relaxed = true)
        daoMock = mockk(relaxed = true)
        apiMock = mockk(relaxed = true)

        mockkObject(AppDatabase)
        every { AppDatabase.getInstance(any()).registroDao() } returns daoMock

        mockkObject(RetrofitClient)
        every { RetrofitClient.api } returns apiMock
    }

    @After
    fun tearDown() {
        SessionManager.cerrarSesion()
        Dispatchers.resetMain()
        unmockkAll()
    }

    @Test
    fun `LoginViewModel valida campos vacios antes de consultar la red`() = runTest {
        val viewModel = LoginViewModel(appMock)
        viewModel.onAliasChanged("")
        viewModel.onPasswordChanged("")

        viewModel.login()
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals("Por favor completa todos los campos", viewModel.uiState.value.errorMessage)
        assertFalse(viewModel.uiState.value.isSuccess)
    }

    @Test
    fun `LoginViewModel autentica usuario sin consentimiento y permite aceptarlo`() = runTest {
        val camila = Usuario(
            idUsuario = "usr_002",
            alias = "camila",
            password = "123",
            consentimientoAceptado = false
        )
        coEvery { apiMock.obtenerUsuarios() } returns listOf(camila)

        val viewModel = LoginViewModel(appMock)
        viewModel.onAliasChanged("camila")
        viewModel.onPasswordChanged("123")

        viewModel.login()
        testDispatcher.scheduler.advanceUntilIdle()

        assertTrue(viewModel.uiState.value.isSuccess)
        assertFalse(viewModel.uiState.value.userLoggedIn!!.consentimientoAceptado)
        assertEquals("usr_002", SessionManager.idUsuarioActual)

        // Simula aceptación del modal obligatorio de consentimiento v1.0
        viewModel.aceptarConsentimiento(camila)

        assertTrue(viewModel.uiState.value.userLoggedIn!!.consentimientoAceptado)
        assertTrue(SessionManager.usuarioActual!!.consentimientoAceptado)
    }

    @Test
    fun `HistorialViewModel carga registros del usuario activo y actualiza filtro de ambito`() = runTest {
        SessionManager.iniciarSesion(
            Usuario(idUsuario = "usr_001", alias = "alex", password = "123", consentimientoAceptado = true)
        )
        val listaPrueba = listOf(
            Registro(idRegistro = 1L, idUsuario = "usr_001", ambito = "DBT", tipoActividad = "TIPP"),
            Registro(idRegistro = 2L, idUsuario = "usr_001", ambito = "ANIMO", tipoActividad = "Check-in")
        )
        every { daoMock.obtenerRegistrosPorUsuario("usr_001") } returns flowOf(listaPrueba)
        coEvery { apiMock.obtenerRegistros("usr_001") } returns emptyList()

        val viewModel = HistorialViewModel(appMock)
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals(2, viewModel.uiState.value.registros.size)

        viewModel.seleccionarFiltro("DBT")
        assertEquals("DBT", viewModel.uiState.value.filtroAmbito)
    }

    @Test
    fun `HistorialViewModel eliminarRegistro ejecuta borrado logico y notifica exito`() = runTest {
        SessionManager.iniciarSesion(
            Usuario(idUsuario = "usr_001", alias = "alex", password = "123", consentimientoAceptado = true)
        )
        every { daoMock.obtenerRegistrosPorUsuario("usr_001") } returns flowOf(emptyList())
        coEvery { apiMock.obtenerRegistros("usr_001") } returns emptyList()

        val viewModel = HistorialViewModel(appMock)
        testDispatcher.scheduler.advanceUntilIdle()

        viewModel.eliminarRegistro(15L)
        testDispatcher.scheduler.advanceUntilIdle()

        coVerify(exactly = 1) { daoMock.marcarComoEliminado(15L, any()) }
        assertEquals("Registro eliminado con éxito.", viewModel.uiState.value.mensajeExito)
    }
}