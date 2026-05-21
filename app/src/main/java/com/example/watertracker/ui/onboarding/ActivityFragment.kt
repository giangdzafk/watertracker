package com.example.watertracker.ui.onboarding

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.example.watertracker.R
import com.example.watertracker.databinding.FrQuestion4Binding
import com.example.watertracker.ui.onboarding.boarding.OnboardingViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class ActivityFragment : Fragment(R.layout.fr_question4) {

    private val viewModel: OnboardingViewModel by activityViewModels()
    private var _binding: FrQuestion4Binding? = null
    private val binding get() = _binding!!

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FrQuestion4Binding.bind(view)

        // Map view → giá trị activityLevel
        val optionMap = mapOf(
            binding.male         to "sedentary",    // Rare exercise
            binding.female       to "light",         // Sometimes exercise
            binding.pregnant     to "moderate",      // Regularly exercise
            binding.breastfeeding to "active"        // Often exercise
        )

        // Khôi phục lựa chọn cũ
        restoreSelection(optionMap)

        // Gán click
        optionMap.forEach { (optionView, value) ->
            optionView.setOnClickListener {
                optionMap.keys.forEach { it.isSelected = false }
                optionView.isSelected = true
                viewModel.activityLevel = value
            }
        }

        binding.btnBack.setOnClickListener {
            findNavController().popBackStack()
        }

        binding.btnNext.setOnClickListener {
            if (viewModel.activityLevel.isEmpty()) {
                Toast.makeText(context,
                    "Vui lòng chọn mức độ vận động",
                    Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            findNavController().navigate(R.id.to_climate)
        }
    }

    private fun restoreSelection(
        optionMap: Map<androidx.constraintlayout.widget.ConstraintLayout, String>
    ) {
        if (viewModel.activityLevel.isEmpty()) return
        optionMap.entries
            .firstOrNull { it.value == viewModel.activityLevel }
            ?.key?.isSelected = true
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}