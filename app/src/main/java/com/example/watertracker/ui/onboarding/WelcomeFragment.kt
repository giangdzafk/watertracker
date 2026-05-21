package com.example.watertracker.ui.onboarding

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.watertracker.R
import com.example.watertracker.databinding.WelcomeBinding
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class WelcomeFragment : Fragment(R.layout.welcome) {

    private var _binding: WelcomeBinding? = null
    private val binding get() = _binding!!

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = WelcomeBinding.bind(view)

        binding.btnNext.setOnClickListener {
            findNavController().navigate(R.id.to_gender)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}