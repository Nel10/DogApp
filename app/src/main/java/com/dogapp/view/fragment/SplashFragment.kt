package com.dogapp.view.fragment

import android.animation.ObjectAnimator
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.AccelerateDecelerateInterpolator
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.dogapp.R
import com.dogapp.databinding.FragmentSplashBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@AndroidEntryPoint
class SplashFragment : Fragment() {
    private lateinit var binding: FragmentSplashBinding

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentSplashBinding.inflate(inflater)
        binding.lifecycleOwner = this
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        controladores()
    }

    private fun controladores() {
        animarIcono()
        viewLifecycleOwner.lifecycleScope.launch {
            delay(TIEMPO_SPLASH)
            findNavController().navigate(R.id.action_splashFragment_to_loginFragment)
        }
    }

    private fun animarIcono() {
        val animadorX = ObjectAnimator.ofFloat(binding.ivSplash, View.SCALE_X, 1f, 1.15f)
        val animadorY = ObjectAnimator.ofFloat(binding.ivSplash, View.SCALE_Y, 1f, 1.15f)
        for (animador in listOf(animadorX, animadorY)) {
            animador.duration = 700
            animador.repeatCount = ObjectAnimator.INFINITE
            animador.repeatMode = ObjectAnimator.REVERSE
            animador.interpolator = AccelerateDecelerateInterpolator()
            animador.start()
        }
    }

    companion object {
        private const val TIEMPO_SPLASH = 5000L
    }
}
