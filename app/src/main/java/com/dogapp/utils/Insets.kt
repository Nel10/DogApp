package com.dogapp.utils

import android.view.View
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding

fun ajustarBarras(raiz: View, encabezado: View, contenido: View) {
    ViewCompat.setOnApplyWindowInsetsListener(raiz) { _, insets ->
        val barras = insets.getInsets(WindowInsetsCompat.Type.systemBars())
        val teclado = insets.getInsets(WindowInsetsCompat.Type.ime())
        encabezado.updatePadding(top = barras.top)
        contenido.updatePadding(bottom = maxOf(barras.bottom, teclado.bottom))
        insets
    }
}
