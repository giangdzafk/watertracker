package com.example.watertracker.ui.onboarding

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.example.watertracker.R
import com.example.watertracker.databinding.FrQuestion5Binding
import com.example.watertracker.ui.onboarding.boarding.OnboardingViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class ClimateFragment : Fragment(R.layout.fr_question5) {

    private val viewModel: OnboardingViewModel by activityViewModels()
    private var _binding: FrQuestion5Binding? = null
    private val binding get() = _binding!!

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FrQuestion5Binding.bind(view)

        val optionMap = mapOf(
            binding.hot    to "hot",
            binding.temperate to "temperate",
            binding.cold to "cold"
        )

        // Khôi phục lựa chọn cũ
        optionMap.entries
            .firstOrNull { it.value == viewModel.climate }
            ?.key?.isSelected = true

        optionMap.forEach { (optionView, value) ->
            optionView.setOnClickListener {
                optionMap.keys.forEach { it.isSelected = false }
                optionView.isSelected = true
                viewModel.climate = value
            }
        }

        binding.btnBack.setOnClickListener {
            findNavController().popBackStack()
        }

        binding.btnNext.setOnClickListener {
            if (viewModel.climate.isEmpty()) {
                Toast.makeText(context,
                    "Vui lòng chọn khí hậu",
                    Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            findNavController().navigate(R.id.to_sleep)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}