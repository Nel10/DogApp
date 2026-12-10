package com.dogapp.di

import com.dogapp.repository.AuthRepository
import com.dogapp.repository.AuthRepositoryImpl
import com.dogapp.repository.CitaRepository
import com.dogapp.repository.CitaRepositoryImpl
import com.dogapp.webservice.ApiService
import com.dogapp.webservice.ApiUtils
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideFirebaseAuth(): FirebaseAuth = FirebaseAuth.getInstance()

    @Provides
    @Singleton
    fun provideFirestore(): FirebaseFirestore = FirebaseFirestore.getInstance()

    @Provides
    @Singleton
    fun provideApiService(): ApiService = ApiUtils.getApiService()

    @Provides
    @Singleton
    fun provideCitaRepository(
        firestore: FirebaseFirestore,
        apiService: ApiService
    ): CitaRepository = CitaRepositoryImpl(firestore, apiService)

    @Provides
    @Singleton
    fun provideAuthRepository(firebaseAuth: FirebaseAuth): AuthRepository =
        AuthRepositoryImpl(firebaseAuth)
}
