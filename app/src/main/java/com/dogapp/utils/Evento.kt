package com.dogapp.utils

class Evento<out T>(private val contenido: T) {
    private var manejado = false

    fun obtenerSiNoManejado(): T? {
        return if (manejado) {
            null
        } else {
            manejado = true
            contenido
        }
    }
}
