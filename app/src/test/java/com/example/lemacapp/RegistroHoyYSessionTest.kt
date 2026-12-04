package com.example.lemacapp

import android.app.Application
import com.example.lemacapp.data.AppDatabase
import com.example.lemacapp.model.Usuario
import com.example.lemacapp.ui.checkin.CheckInPaso
import com.example.lemacapp.util.SessionManager
import com.example.lemacapp.viewmodel.HomeViewModel
import com.example.lemacapp.viewmodel.RegistroHoyViewModel
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.unmockkAll
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

class RegistroHoyYSessionTest {

    @Before
    fun setup() {
        mockkObject(AppDatabase)
        every { AppDatabase.getInstance(any()) } returns mockk(relaxed = true)
    }

    @After
    fun tearDown() {
        SessionManager.cerrarSesion()
        unmockkAll()
    }

    @Test
    fun `SessionManager aisla correctamente el idUsuario al iniciar y cerrar sesion`() {
        val usuarioAlex = Usuario(
            idUsuario = "usr_001",
            alias = "alex",
            password = "123",
            consentimientoAceptado = true
        )

        SessionManager.iniciarSesion(usuarioAlex)
        assertEquals("usr_001", SessionManager.idUsuarioActual)
        assertEquals("alex", SessionManager.usuarioActual?.alias)

        SessionManager.cerrarSesion()
        assertEquals("", SessionManager.idUsuarioActual)
        assertNull(SessionManager.usuarioActual)
    }

    @Test
    fun `RegistroHoyViewModel avanza pasos continuos permitiendo omitir ambitos`() {
        val appMock = mockk<Application>(relaxed = true)
        val viewModel = RegistroHoyViewModel(appMock)

        // Paso 1: Ánimo (completado) -> pasa a DBT
        assertEquals(CheckInPaso.ANIMO, viewModel.uiState.value.pasoActual)
        viewModel.avanzarSiguientePaso(pasoOmitido = false)
        assertTrue(viewModel.uiState.value.animoCompletado)
        assertEquals(CheckInPaso.DBT, viewModel.uiState.value.pasoActual)

        // Paso 2: DBT (omitido) -> pasa a ADICCIONES
        viewModel.avanzarSiguientePaso(pasoOmitido = true)
        assertFalse(viewModel.uiState.value.dbtCompletado)
        assertEquals(CheckInPaso.ADICCIONES, viewModel.uiState.value.pasoActual)

        // Paso 3: Adicciones (completado) -> pasa a NEURODESARROLLO
        viewModel.avanzarSiguientePaso(pasoOmitido = false)
        assertTrue(viewModel.uiState.value.adiccionesCompletado)
        assertEquals(CheckInPaso.NEURODESARROLLO, viewModel.uiState.value.pasoActual)

        // Paso 4: Neurodesarrollo (omitido) -> pasa a RESUMEN
        viewModel.avanzarSiguientePaso(pasoOmitido = true)
        assertFalse(viewModel.uiState.value.neuroCompletado)
        assertEquals(CheckInPaso.RESUMEN, viewModel.uiState.value.pasoActual)
    }

    @Test
    fun `HomeViewModel inicializa el nombre de usuario y fecha formateada`() {
        val homeViewModel = HomeViewModel()
        homeViewModel.initUser("Alex")

        assertEquals("Alex", homeViewModel.uiState.value.userName)
        assertTrue(homeViewModel.uiState.value.formattedDate.isNotBlank())
    }
}