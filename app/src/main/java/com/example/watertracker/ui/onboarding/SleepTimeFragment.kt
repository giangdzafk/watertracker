package com.example.watertracker.ui.onboarding

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.example.watertracker.R
import com.example.watertracker.databinding.FrQuestion8Binding
import com.example.watertracker.ui.onboarding.boarding.OnboardingViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class SleepTimeFragment : Fragment(R.layout.fr_question8) {

    private val viewModel: OnboardingViewModel by activityViewModels()
    private var _binding: FrQuestion8Binding? = null
    private val binding get() = _binding!!

    private val amPmValues = arrayOf("AM", "PM")

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FrQuestion8Binding.bind(view)

        setupAmPmPicker()
        loadFromViewModel()

        binding.btnBack.setOnClickListener {
            findNavController().popBackStack()
        }

        binding.btnNext.setOnClickListener {
            saveToViewModel()
            findNavController().navigate(R.id.to_goal_result)
        }
    }

    private fun setupAmPmPicker() {
        binding.npAm.minValue = 0
        binding.npAm.maxValue = 1
        binding.npAm.displayedValues = amPmValues
    }

    private fun loadFromViewModel() {
        val time24h = viewModel.bedtime.ifEmpty { "22:00" }
        val parts   = time24h.split(":")
        val hour24  = parts.getOrNull(0)?.toIntOrNull() ?: 22
        val minute  = parts.getOrNull(1)?.toIntOrNull() ?: 0
        val (hour12, amPm) = convert24To12(hour24)

        binding.npHour.value   = hour12
        binding.npMinute.value = minute
        binding.npAm.value     = amPm
    }

    private fun saveToViewModel() {
        val hour24 = convert12To24(
            hour12 = binding.npHour.value,
            isAm   = binding.npAm.value == 0
        )
        viewModel.bedtime = String.format("%02d:%02d", hour24, binding.npMinute.value)
    }

    private fun convert12To24(hour12: Int, isAm: Boolean): Int = when {
        isAm && hour12 == 12  -> 0
        isAm                  -> hour12
        !isAm && hour12 == 12 -> 12
        else                  -> hour12 + 12
    }

    private fun convert24To12(hour24: Int): Pair<Int, Int> = when {
        hour24 == 0  -> Pair(12, 0)
        hour24 < 12  -> Pair(hour24, 0)
        hour24 == 12 -> Pair(12, 1)
        else         -> Pair(hour24 - 12, 1)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}