package com.dogapp

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.dogapp.model.Cita
import com.dogapp.model.Raza
import com.dogapp.repository.CitaRepository
import com.dogapp.viewmodel.CitaViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.doThrow
import org.mockito.kotlin.mock
import org.mockito.kotlin.never
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

@OptIn(ExperimentalCoroutinesApi::class)
class CitaViewModelTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    private val dispatcher = StandardTestDispatcher()
    private lateinit var citaRepository: CitaRepository
    private lateinit var viewModel: CitaViewModel

    private val listaCitas = mutableListOf(
        Cita(id = "a1", turno = 1, nombreMascota = "Rex", sintoma = "No come"),
        Cita(id = "b2", turno = 2, nombreMascota = "Luna", sintoma = "Tiene pulgas")
    )

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
        citaRepository = mock()
        viewModel = CitaViewModel(citaRepository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun getListCitas_exitoso_publicaLaLista() = runTest(dispatcher) {
        whenever(citaRepository.getListCita()).thenReturn(listaCitas)

        viewModel.getListCitas()
        advanceUntilIdle()

        assertEquals(listaCitas, viewModel.listCitas.value)
        assertEquals(false, viewModel.progressState.value)
        assertNull(viewModel.mensaje.value)
    }

    @Test
    fun guardarCitaNueva_exitoso_guardaConLaImagenDeLaRazaYPublicaCitaGuardada() = runTest(dispatcher) {
        val cita = Cita(nombreMascota = "Rex", raza = "akita", sintoma = "No come")
        whenever(citaRepository.getImagenRaza("akita")).thenReturn("https://dog.ceo/akita.jpg")

        viewModel.guardarCitaNueva(cita, "akita")
        advanceUntilIdle()

        verify(citaRepository).saveCita(cita.copy(imagen = "https://dog.ceo/akita.jpg"))
        assertEquals(true, viewModel.citaGuardada.value)
        assertEquals(false, viewModel.progressState.value)
        assertNull(viewModel.mensaje.value)
    }

    @Test
    fun guardarCitaNueva_sinImagen_noGuardaYPublicaMensajeDeError() = runTest(dispatcher) {
        val cita = Cita(nombreMascota = "Rex", raza = "akita", sintoma = "No come")
        whenever(citaRepository.getImagenRaza("akita")).doThrow(IllegalStateException("sin imagen"))

        viewModel.guardarCitaNueva(cita, "akita")
        advanceUntilIdle()

        verify(citaRepository, never()).saveCita(any())
        assertNull(viewModel.citaGuardada.value)
        assertEquals(R.string.error_guardar, viewModel.mensaje.value)
        assertEquals(false, viewModel.progressState.value)
    }

    @Test
    fun guardarCitaNueva_siFallaFirestore_publicaMensajeDeError() = runTest(dispatcher) {
        val cita = Cita(nombreMascota = "Rex", raza = "akita", sintoma = "No come")
        whenever(citaRepository.getImagenRaza("akita")).thenReturn("https://dog.ceo/akita.jpg")
        whenever(citaRepository.saveCita(any())).doThrow(RuntimeException("sin permiso"))

        viewModel.guardarCitaNueva(cita, "akita")
        advanceUntilIdle()

        assertNull(viewModel.citaGuardada.value)
        assertEquals(R.string.error_guardar, viewModel.mensaje.value)
    }

    @Test
    fun getRazas_exitoso_publicaLaListaDeRazas() = runTest(dispatcher) {
        val razas = mutableListOf(Raza("akita", "akita"), Raza("boston bulldog", "bulldog/boston"))
        whenever(citaRepository.getRazas()).thenReturn(razas)

        viewModel.getRazas()
        advanceUntilIdle()

        assertEquals(razas, viewModel.listRazas.value)
        assertEquals(false, viewModel.progressState.value)
    }

    @Test
    fun getRazas_conError_apagaElProgressSinPublicarLista() = runTest(dispatcher) {
        whenever(citaRepository.getRazas()).doThrow(RuntimeException("sin red"))

        viewModel.getRazas()
        advanceUntilIdle()

        assertNull(viewModel.listRazas.value)
        assertEquals(false, viewModel.progressState.value)
    }

    @Test
    fun getListCitas_conError_publicaMensajeYApagaElProgress() = runTest(dispatcher) {
        whenever(citaRepository.getListCita()).doThrow(RuntimeException("sin red"))

        viewModel.getListCitas()
        advanceUntilIdle()

        assertNull(viewModel.listCitas.value)
        assertEquals(R.string.error_listar, viewModel.mensaje.value)
        assertEquals(false, viewModel.progressState.value)
    }
}
