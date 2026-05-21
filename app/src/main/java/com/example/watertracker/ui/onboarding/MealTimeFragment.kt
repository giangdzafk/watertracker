package com.example.watertracker.ui.onboarding

import android.os.Bundle
import android.view.View
import com.shawnlin.numberpicker.NumberPicker
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.example.watertracker.R
import com.example.watertracker.databinding.FrQuestion7Binding
import com.example.watertracker.ui.onboarding.boarding.OnboardingViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MealTimeFragment : Fragment(R.layout.fr_question7) {

    private val viewModel: OnboardingViewModel by activityViewModels()
    private var _binding: FrQuestion7Binding? = null
    private val binding get() = _binding!!

    private var currentTab = Tab.BREAKFAST

    enum class Tab { BREAKFAST, LUNCH, DINNER }

    private var breakfastTime = "08:00"
    private var lunchTime     = "12:00"
    private var dinnerTime    = "19:00"
    private var skipBreakfast = false
    private var skipLunch     = false
    private var skipDinner    = false

    private val amPmValues = arrayOf("AM", "PM")

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FrQuestion7Binding.bind(view)

        breakfastTime = viewModel.breakfastTime
        lunchTime     = viewModel.lunchTime
        dinnerTime    = viewModel.dinnerTime

        setupAmPmPicker()
        setupTabClicks()
        selectTab(Tab.BREAKFAST)
        setupPickerListeners()

        // FIX 1: cbSkip là AppCompatImageView → dùng setOnClickListener + isSelected
        binding.cbSkip.setOnClickListener {
            val newState = !binding.cbSkip.isSelected
            binding.cbSkip.isSelected = newState
            when (currentTab) {
                Tab.BREAKFAST -> skipBreakfast = newState
                Tab.LUNCH     -> skipLunch     = newState
                Tab.DINNER    -> skipDinner    = newState
            }
        }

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

    private fun setupTabClicks() {
        binding.tabBreakfast.setOnClickListener { selectTab(Tab.BREAKFAST) }
        binding.tabLunch.setOnClickListener     { selectTab(Tab.LUNCH) }
        binding.tabDinner.setOnClickListener    { selectTab(Tab.DINNER) }
    }

    private fun selectTab(tab: Tab) {
        if (currentTab != tab) saveCurrentPickerToMeal()

        currentTab = tab

        binding.tabBreakfast.isSelected = tab == Tab.BREAKFAST
        binding.tabLunch.isSelected     = tab == Tab.LUNCH
        binding.tabDinner.isSelected    = tab == Tab.DINNER

        val time = when (tab) {
            Tab.BREAKFAST -> breakfastTime
            Tab.LUNCH     -> lunchTime
            Tab.DINNER    -> dinnerTime
        }
        loadTimeToPicker(time)

        binding.tvSkipLabel.text = when (tab) {
            Tab.BREAKFAST -> "I don't eat breakfast"
            Tab.LUNCH     -> "I don't eat lunch"
            Tab.DINNER    -> "I don't eat dinner"
        }

        // FIX 2: dùng isSelected thay isChecked
        binding.cbSkip.isSelected = when (tab) {
            Tab.BREAKFAST -> skipBreakfast
            Tab.LUNCH     -> skipLunch
            Tab.DINNER    -> skipDinner
        }
    }

    private fun loadTimeToPicker(timeStr: String) {
        val parts  = timeStr.split(":")
        val hour24 = parts.getOrNull(0)?.toIntOrNull() ?: 8
        val minute = parts.getOrNull(1)?.toIntOrNull() ?: 0
        val (hour12, amPm) = convert24To12(hour24)

        binding.npHour.value   = hour12
        binding.npMinute.value = minute
        binding.npAm.value     = amPm
    }

    private fun saveCurrentPickerToMeal() {
        val timeStr = getPickerTimeAs24h()
        // FIX 3: đúng ID binding — time / timeLunch / timeDinner
        when (currentTab) {
            Tab.BREAKFAST -> {
                breakfastTime = timeStr
                binding.time.text = formatDisplayTime(timeStr)
            }
            Tab.LUNCH -> {
                lunchTime = timeStr
                binding.timeLunch.text = formatDisplayTime(timeStr)
            }
            Tab.DINNER -> {
                dinnerTime = timeStr
                binding.timeDinner.text = formatDisplayTime(timeStr)
            }
        }
    }

    private fun setupPickerListeners() {
        val listener = NumberPicker.OnValueChangeListener { _, _, _ ->
            val timeStr = getPickerTimeAs24h()
            // FIX 4: đúng ID binding — time / timeLunch / timeDinner
            when (currentTab) {
                Tab.BREAKFAST -> binding.time.text      = formatDisplayTime(timeStr)
                Tab.LUNCH     -> binding.timeLunch.text = formatDisplayTime(timeStr)
                Tab.DINNER    -> binding.timeDinner.text = formatDisplayTime(timeStr)
            }
        }
        binding.npHour.setOnValueChangedListener(listener)
        binding.npMinute.setOnValueChangedListener(listener)
        binding.npAm.setOnValueChangedListener(listener)
    }

    private fun getPickerTimeAs24h(): String {
        val hour12 = binding.npHour.value
        val minute = binding.npMinute.value
        val isAm   = binding.npAm.value == 0
        val hour24 = convert12To24(hour12, isAm)
        return String.format("%02d:%02d", hour24, minute)
    }

    private fun formatDisplayTime(time24h: String): String {
        val parts  = time24h.split(":")
        val hour24 = parts[0].toInt()
        val minute = parts[1].toInt()
        val (hour12, amPm) = convert24To12(hour24)
        val suffix = if (amPm == 0) "AM" else "PM"
        return String.format("%02d:%02d %s", hour12, minute, suffix)
    }

    private fun saveToViewModel() {
        saveCurrentPickerToMeal()
        viewModel.breakfastTime = if (skipBreakfast) "" else breakfastTime
        viewModel.lunchTime     = if (skipLunch)     "" else lunchTime
        viewModel.dinnerTime    = if (skipDinner)    "" else dinnerTime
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