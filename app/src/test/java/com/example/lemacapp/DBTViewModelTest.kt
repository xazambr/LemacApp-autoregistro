package com.example.lemacapp

import com.example.lemacapp.repository.RegistroRepository
import com.example.lemacapp.viewmodel.DBTViewModel
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class DBTViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var repository: RegistroRepository
    private lateinit var viewModel: DBTViewModel

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        repository = mockk(relaxed = true)
        viewModel = DBTViewModel(repository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `guardarOActualizarRegistro con habilidad vacia muestra error y no guarda`() = runTest {
        viewModel.onHabilidadChanged("")
        viewModel.onSituacionChanged("Discusión laboral")

        viewModel.guardarOActualizarRegistro()
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals("Por favor ingresa la habilidad practicada", viewModel.uiState.value.mensajeError)
        assertFalse(viewModel.uiState.value.guardadoExitoso)
        coVerify(exactly = 0) { repository.guardarRegistroDBT(any(), any()) }
    }

    @Test
    fun `guardarOActualizarRegistro con intensidad moderada guarda con exito sin alerta critica`() = runTest {
        coEvery { repository.guardarRegistroDBT(any(), any()) } returns Unit

        viewModel.onHabilidadChanged("Mente Sabia")
        viewModel.onSituacionChanged("Estrés previo a examen")
        viewModel.onIntensidadChanged(2f)
        viewModel.onUtilidadChanged("Ayudó a mantener la calma")

        viewModel.guardarOActualizarRegistro()
        testDispatcher.scheduler.advanceUntilIdle()

        assertTrue(viewModel.uiState.value.guardadoExitoso)
        assertFalse(viewModel.uiState.value.mostrarAlertaCritica)
        assertNull(viewModel.uiState.value.mensajeError)
        coVerify(exactly = 1) { repository.guardarRegistroDBT(any(), any()) }
    }

    @Test
    fun `guardarOActualizarRegistro con intensidad severa 4 activa alerta critica de seguridad`() = runTest {
        coEvery { repository.guardarRegistroDBT(any(), any()) } returns Unit

        viewModel.onHabilidadChanged("TIPP")
        viewModel.onSituacionChanged("Crisis emocional aguda")
        viewModel.onIntensidadChanged(4f)
        viewModel.onUtilidadChanged("Redujo activación física")

        viewModel.guardarOActualizarRegistro()
        testDispatcher.scheduler.advanceUntilIdle()

        assertTrue(viewModel.uiState.value.mostrarAlertaCritica)
        assertFalse(viewModel.uiState.value.guardadoExitoso)
        coVerify(exactly = 1) { repository.guardarRegistroDBT(any(), any()) }
    }
}