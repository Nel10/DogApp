package com.dogapp.repository

import com.dogapp.model.Cita
import com.dogapp.model.Raza

interface CitaRepository {
    suspend fun saveCita(cita: Cita)
    suspend fun getListCita(): MutableList<Cita>
    suspend fun deleteCita(cita: Cita)
    suspend fun updateCita(cita: Cita)
    suspend fun getRazas(): MutableList<Raza>
    suspend fun getImagenRaza(ruta: String): String
}
