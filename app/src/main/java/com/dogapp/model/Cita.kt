package com.dogapp.model

import java.io.Serializable

data class Cita(
    var id: String = "",
    val turno: Long = 0,
    val nombreMascota: String = "",
    val raza: String = "",
    val nombrePropietario: String = "",
    val telefono: String = "",
    val sintoma: String = "",
    val imagen: String = ""
) : Serializable
