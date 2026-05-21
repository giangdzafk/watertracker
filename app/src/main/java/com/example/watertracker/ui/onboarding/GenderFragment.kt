package com.example.watertracker.ui.onboarding

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.example.watertracker.R
import com.example.watertracker.databinding.FrQuestion1Binding
import com.example.watertracker.ui.onboarding.boarding.OnboardingViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint

class GenderFragment : Fragment(R.layout.fr_question1) {

    private val viewModel: OnboardingViewModel by activityViewModels()
    private var _binding: FrQuestion1Binding? = null
    private val binding get() = _binding!!

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FrQuestion1Binding.bind(view)

        // Map view → giá trị gender
        val optionMap = mapOf(
            binding.male         to "male",
            binding.female       to "female",
            binding.pregnant     to "pregnant",
            binding.breastfeeding to "breastfeeding",
            binding.other        to "other"
        )

        // Khôi phục lựa chọn cũ nếu user quay lại
        if (viewModel.gender.isNotEmpty()) {
            optionMap.entries
                .firstOrNull { it.value == viewModel.gender }
                ?.key?.isSelected = true
        }

        // Gán click
        optionMap.forEach { (optionView, genderValue) ->
            optionView.setOnClickListener {
                // Reset tất cả
                optionMap.keys.forEach { it.isSelected = false }
                // Bật cái được chọn
                optionView.isSelected = true
                // Lưu vào ViewModel
                viewModel.gender = genderValue
            }
        }

        // Nút next (btn_next trong XML của bạn)
        binding.btnNext.setOnClickListener {
            if (viewModel.gender.isEmpty()) {
                Toast.makeText(context, "Vui lòng chọn giới tính", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            findNavController().navigate(R.id.to_age)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}