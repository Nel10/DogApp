package com.dogapp.repository

import com.dogapp.model.Cita
import com.dogapp.model.Raza
import com.dogapp.utils.Constants.COLECCION_CITAS
import com.dogapp.webservice.ApiService
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

class CitaRepositoryImpl(
    private val firestore: FirebaseFirestore,
    private val apiService: ApiService
) : CitaRepository {

    private val citas = firestore.collection(COLECCION_CITAS)

    override suspend fun saveCita(cita: Cita) {
        withContext(Dispatchers.IO) {
            val turno = siguienteTurno()
            citas.add(cita.copy(turno = turno).aMapa()).await()
        }
    }

    private suspend fun siguienteTurno(): Long {
        val ultima = citas.orderBy("turno", Query.Direction.DESCENDING).limit(1).get().await()
        val turnoMayor = ultima.documents.firstOrNull()?.getLong("turno") ?: 0
        return turnoMayor + 1
    }

    override suspend fun getListCita(): MutableList<Cita> {
        return withContext(Dispatchers.IO) {
            val resultado = citas.orderBy("turno", Query.Direction.ASCENDING).get().await()
            resultado.documents.map { it.aCita() }.toMutableList()
        }
    }

    override suspend fun deleteCita(cita: Cita) {
        withContext(Dispatchers.IO) {
            citas.document(cita.id).delete().await()
        }
    }

    override suspend fun updateCita(cita: Cita) {
        withContext(Dispatchers.IO) {
            citas.document(cita.id).set(cita.aMapa()).await()
        }
    }

    override suspend fun getRazas(): MutableList<Raza> {
        return withContext(Dispatchers.IO) {
            try {
                val response = apiService.getRazas()
                val lista = mutableListOf<Raza>()
                for ((raza, subrazas) in response.message) {
                    lista.add(Raza(nombre = raza, ruta = raza))
                    for (subraza in subrazas.orEmpty()) {
                        lista.add(Raza(nombre = "$subraza $raza", ruta = "$raza/$subraza"))
                    }
                }
                lista.sortBy { it.nombre }
                lista
            } catch (e: Exception) {
                e.printStackTrace()
                mutableListOf()
            }
        }
    }

    override suspend fun getImagenRaza(ruta: String): String {
        return withContext(Dispatchers.IO) {
            val response = apiService.getImagenRaza(ruta)
            if (response.status != "success" || response.message.isEmpty()) {
                throw IllegalStateException("sin imagen")
            }
            response.message
        }
    }

    private fun Cita.aMapa(): Map<String, Any> {
        return hashMapOf(
            "turno" to turno,
            "nombreMascota" to nombreMascota,
            "raza" to raza,
            "nombrePropietario" to nombrePropietario,
            "telefono" to telefono,
            "sintoma" to sintoma,
            "imagen" to imagen
        )
    }

    private fun DocumentSnapshot.aCita(): Cita {
        return Cita(
            id = id,
            turno = getLong("turno") ?: 0,
            nombreMascota = getString("nombreMascota").orEmpty(),
            raza = getString("raza").orEmpty(),
            nombrePropietario = getString("nombrePropietario").orEmpty(),
            telefono = getString("telefono").orEmpty(),
            sintoma = getString("sintoma").orEmpty(),
            imagen = getString("imagen").orEmpty()
        )
    }
}
