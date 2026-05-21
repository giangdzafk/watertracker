package com.example.watertracker.ui.onboarding

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.example.watertracker.R
import com.example.watertracker.databinding.FrQuestion3Binding
import com.example.watertracker.ui.onboarding.boarding.OnboardingViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class WeightFragment : Fragment(R.layout.fr_question3) {

    private val viewModel: OnboardingViewModel by activityViewModels()
    private var _binding: FrQuestion3Binding? = null
    private val binding get() = _binding!!

    private val units = arrayOf("kg", "lbs")

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FrQuestion3Binding.bind(view)

        setupUnitPicker()
        setupWeightPicker()

        binding.btnBack.setOnClickListener {
            findNavController().popBackStack()
        }

        binding.btnNext.setOnClickListener {
            // Lấy giá trị hiện tại của cả 2 picker khi bấm Next
            saveCurrentValues()
            findNavController().navigate(R.id.to_activity)
        }
    }

    private fun setupUnitPicker() {
        // Set String array cho unit picker
        binding.npKg.minValue = 0
        binding.npKg.maxValue = 1
        binding.npKg.displayedValues = units

        // Khôi phục unit đã chọn trước đó
        binding.npKg.value = if (viewModel.weightUnit == "lbs") 1 else 0

        // Khi đổi unit kg ↔ lbs → convert giá trị weight
        binding.npKg.setOnValueChangedListener { _, oldIndex, newIndex ->
            val currentWeight = binding.npWeigh.value

            if (oldIndex == 0 && newIndex == 1) {
                // kg → lbs: nhân 2.205
                val lbs = (currentWeight * 2.205).toInt().coerceIn(1, 660)
                binding.npWeigh.maxValue = 660
                binding.npWeigh.value = lbs
            } else if (oldIndex == 1 && newIndex == 0) {
                // lbs → kg: chia 2.205
                val kg = (currentWeight / 2.205).toInt().coerceIn(1, 300)
                binding.npWeigh.maxValue = 300
                binding.npWeigh.value = kg
            }

            viewModel.weightUnit = units[newIndex]
        }
    }

    private fun setupWeightPicker() {
        // Set max theo unit hiện tại
        val isLbs = viewModel.weightUnit == "lbs"
        binding.npWeigh.maxValue = if (isLbs) 660 else 300

        // Khôi phục giá trị cũ nếu có
        if (viewModel.weight > 0f) {
            binding.npWeigh.value = viewModel.weight.toInt()
        }
    }

    private fun saveCurrentValues() {
        val selectedUnit = units[binding.npKg.value]
        val weightValue = binding.npWeigh.value

        viewModel.weight = weightValue.toFloat()
        viewModel.weightUnit = selectedUnit
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}