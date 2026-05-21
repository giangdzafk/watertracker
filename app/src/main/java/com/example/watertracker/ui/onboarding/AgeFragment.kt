package com.example.watertracker.ui.onboarding

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.example.watertracker.R
import com.example.watertracker.databinding.FrQuestion2Binding
import com.example.watertracker.ui.onboarding.boarding.OnboardingViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class AgeFragment : Fragment(R.layout.fr_question2) {

    private val viewModel: OnboardingViewModel by activityViewModels()
    private var _binding: FrQuestion2Binding? = null
    private val binding get() = _binding!!

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FrQuestion2Binding.bind(view)


        val currentAge = if (viewModel.age > 0) viewModel.age else 25
        binding.npAge.value = currentAge

        // Lắng nghe mỗi khi user scroll picker
        binding.npAge.setOnValueChangedListener { _, _, newValue ->
            viewModel.age = newValue
        }

        binding.btnNext.setOnClickListener {
            // Lấy giá trị hiện tại của picker (phòng trường hợp user không scroll)
            viewModel.age = binding.npAge.value
            findNavController().navigate(R.id.to_weight)
        }
        binding.btnBack.setOnClickListener {
            findNavController().popBackStack()  // Quay lại màn trước
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}