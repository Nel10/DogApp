package com.dogapp

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.dogapp.repository.AuthRepository
import com.dogapp.viewmodel.ErrorAuth
import com.dogapp.viewmodel.LoginViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

@OptIn(ExperimentalCoroutinesApi::class)
class LoginViewModelTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    private val dispatcher = StandardTestDispatcher()
    private lateinit var authRepository: AuthRepository
    private lateinit var viewModel: LoginViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
        authRepository = mock()
        viewModel = LoginViewModel(authRepository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun camposValidos_conAmbosLlenos_devuelveTrue() {
        assertTrue(viewModel.camposValidos("a@b.com", "123456"))
    }

    @Test
    fun camposValidos_conEmailVacio_devuelveFalse() {
        assertFalse(viewModel.camposValidos("", "123456"))
    }

    @Test
    fun camposValidos_conPasswordVacio_devuelveFalse() {
        assertFalse(viewModel.camposValidos("a@b.com", ""))
    }

    @Test
    fun login_exitoso_publicaLoginExitoso() = runTest(dispatcher) {
        whenever(authRepository.login("a@b.com", "123456")).thenReturn(true)

        viewModel.login("a@b.com", "123456")
        advanceUntilIdle()

        assertEquals(true, viewModel.loginExitoso.value?.obtenerSiNoManejado())
        assertNull(viewModel.mensajeError.value)
        assertEquals(false, viewModel.progressState.value)
    }

    @Test
    fun login_fallido_publicaErrorLogin() = runTest(dispatcher) {
        whenever(authRepository.login("a@b.com", "000000")).thenReturn(false)

        viewModel.login("a@b.com", "000000")
        advanceUntilIdle()

        assertNull(viewModel.loginExitoso.value)
        assertEquals(ErrorAuth.LOGIN, viewModel.mensajeError.value?.obtenerSiNoManejado())
        assertEquals(false, viewModel.progressState.value)
    }

    @Test
    fun registrar_exitoso_publicaRegistroExitoso() = runTest(dispatcher) {
        whenever(authRepository.registrar("a@b.com", "123456")).thenReturn(true)

        viewModel.registrar("a@b.com", "123456")
        advanceUntilIdle()

        assertEquals(true, viewModel.registroExitoso.value?.obtenerSiNoManejado())
        assertNull(viewModel.mensajeError.value)
    }

    @Test
    fun registrar_fallido_publicaErrorRegistro() = runTest(dispatcher) {
        whenever(authRepository.registrar("a@b.com", "123456")).thenReturn(false)

        viewModel.registrar("a@b.com", "123456")
        advanceUntilIdle()

        assertNull(viewModel.registroExitoso.value)
        assertEquals(ErrorAuth.REGISTRO, viewModel.mensajeError.value?.obtenerSiNoManejado())
    }

    @Test
    fun login_quitaEspaciosDelEmail() = runTest(dispatcher) {
        whenever(authRepository.login("a@b.com", "123456")).thenReturn(true)

        viewModel.login("  a@b.com ", "123456")
        advanceUntilIdle()

        verify(authRepository).login("a@b.com", "123456")
    }
}
