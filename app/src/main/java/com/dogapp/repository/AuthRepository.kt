package com.dogapp.repository

import com.google.firebase.auth.FirebaseUser

interface AuthRepository {
    suspend fun login(email: String, password: String): Boolean
    suspend fun registrar(email: String, password: String): Boolean
    fun usuarioActual(): FirebaseUser?
    fun logout()
}
