package com.dogapp.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dogapp.R
import com.dogapp.model.Cita
import com.dogapp.model.Raza
import com.dogapp.repository.CitaRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CitaViewModel @Inject constructor(private val citaRepository: CitaRepository) : ViewModel() {

    private val _listCitas = MutableLiveData<MutableList<Cita>>()
    val listCitas: LiveData<MutableList<Cita>> get() = _listCitas

    private val _progressState = MutableLiveData(false)
    val progressState: LiveData<Boolean> = _progressState

    private val _listRazas = MutableLiveData<MutableList<Raza>>()
    val listRazas: LiveData<MutableList<Raza>> get() = _listRazas

    private val _citaGuardada = MutableLiveData<Boolean>()
    val citaGuardada: LiveData<Boolean> get() = _citaGuardada

    private val _mensaje = MutableLiveData<Int>()
    val mensaje: LiveData<Int> get() = _mensaje

    private val _citaEliminada = MutableLiveData<Boolean>()
    val citaEliminada: LiveData<Boolean> get() = _citaEliminada

    private val _citaActualizada = MutableLiveData<Boolean>()
    val citaActualizada: LiveData<Boolean> get() = _citaActualizada

    fun getListCitas() {
        viewModelScope.launch {
            _progressState.value = true
            try {
                _listCitas.value = citaRepository.getListCita()
                _progressState.value = false
            } catch (e: Exception) {
                _progressState.value = false
                _mensaje.value = 0
                _mensaje.value = R.string.error_listar
            }
        }
    }

    fun getRazas() {
        viewModelScope.launch {
            _progressState.value = true
            try {
                _listRazas.value = citaRepository.getRazas()
                _progressState.value = false
            } catch (e: Exception) {
                _progressState.value = false
            }
        }
    }

    fun guardarCitaNueva(cita: Cita, rutaRaza: String) {
        viewModelScope.launch {
            _progressState.value = true
            try {
                val imagen = citaRepository.getImagenRaza(rutaRaza)
                citaRepository.saveCita(cita.copy(imagen = imagen))
                _progressState.value = false
                _citaGuardada.value = true
            } catch (e: Exception) {
                _progressState.value = false
                _mensaje.value = 0
                _mensaje.value = R.string.error_guardar
            }
        }
    }

    fun eliminarCita(cita: Cita) {
        viewModelScope.launch {
            _progressState.value = true
            try {
                citaRepository.deleteCita(cita)
                _progressState.value = false
                _citaEliminada.value = true
            } catch (e: Exception) {
                _progressState.value = false
                _mensaje.value = 0
                _mensaje.value = R.string.error_eliminar
            }
        }
    }

    fun actualizarCita(cita: Cita, rutaRaza: String) {
        viewModelScope.launch {
            _progressState.value = true
            try {
                val imagen = citaRepository.getImagenRaza(rutaRaza)
                citaRepository.updateCita(cita.copy(imagen = imagen))
                _progressState.value = false
                _citaActualizada.value = true
            } catch (e: Exception) {
                _progressState.value = false
                _mensaje.value = 0
                _mensaje.value = R.string.error_editar
            }
        }
    }
}
