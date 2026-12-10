package com.dogapp.view.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.view.isVisible
import androidx.core.widget.addTextChangedListener
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.dogapp.R
import com.dogapp.databinding.FragmentLoginBinding
import com.dogapp.viewmodel.ErrorAuth
import com.dogapp.viewmodel.LoginViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class LoginFragment : Fragment() {
    private lateinit var binding: FragmentLoginBinding
    private val loginViewModel: LoginViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentLoginBinding.inflate(inflater)
        binding.lifecycleOwner = this
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        controladores()
        observadorViewModel()
    }

    private fun controladores() {
        validarDatos()
        binding.btnLogin.setOnClickListener {
            loginViewModel.login(correo(), contrasena())
        }
        binding.tvRegistrate.setOnClickListener {
            loginViewModel.registrar(correo(), contrasena())
        }
    }

    private fun correo(): String {
        return binding.etEmail.text.toString()
    }

    private fun contrasena(): String {
        return binding.etPassword.text.toString()
    }

    private fun validarDatos() {
        val campos = listOf(binding.etEmail, binding.etPassword)
        for (campo in campos) {
            campo.addTextChangedListener {
                val validos = loginViewModel.camposValidos(correo(), contrasena())
                binding.btnLogin.isEnabled = validos
                binding.tvRegistrate.isEnabled = validos
            }
        }
    }

    private fun observadorViewModel() {
        observerLogin()
        observerRegistro()
        observerError()
        observerProgress()
    }

    private fun observerLogin() {
        loginViewModel.loginExitoso.observe(viewLifecycleOwner) { evento ->
            if (evento.obtenerSiNoManejado() == true) {
                irAlHome()
            }
        }
    }

    private fun observerRegistro() {
        loginViewModel.registroExitoso.observe(viewLifecycleOwner) { evento ->
            if (evento.obtenerSiNoManejado() == true) {
                irAlHome()
            }
        }
    }

    private fun observerError() {
        loginViewModel.mensajeError.observe(viewLifecycleOwner) { evento ->
            val error = evento.obtenerSiNoManejado() ?: return@observe
            val mensaje = when (error) {
                ErrorAuth.LOGIN -> R.string.login_incorrecto
                ErrorAuth.REGISTRO -> R.string.error_registro
            }
            Toast.makeText(context, getString(mensaje), Toast.LENGTH_SHORT).show()
        }
    }

    private fun observerProgress() {
        loginViewModel.progressState.observe(viewLifecycleOwner) { status ->
            binding.progress.isVisible = status
            val validos = loginViewModel.camposValidos(correo(), contrasena())
            binding.btnLogin.isEnabled = validos && !status
            binding.tvRegistrate.isEnabled = validos && !status
        }
    }

    private fun irAlHome() {
        findNavController().navigate(R.id.action_loginFragment_to_homeFragment)
    }
}
