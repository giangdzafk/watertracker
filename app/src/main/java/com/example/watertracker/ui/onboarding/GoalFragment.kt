package com.example.watertracker.ui.onboarding

import android.app.Dialog
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.Window
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import com.example.watertracker.MainActivity
import com.example.watertracker.R
import com.example.watertracker.databinding.DialogAdjustGoalBinding
import com.example.watertracker.databinding.FrGoalBinding
import com.example.watertracker.ui.onboarding.boarding.OnboardingViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class GoalFragment : Fragment(R.layout.fr_goal) {

    private val viewModel: OnboardingViewModel by activityViewModels()
    private var _binding: FrGoalBinding? = null
    private val binding get() = _binding!!

    private var goalMl: Int = 0
    private var currentUnit = Unit.ML

    enum class Unit { ML, L, US_OZ, UK_OZ }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FrGoalBinding.bind(view)

        goalMl = viewModel.calculatedGoal.value

        setupUnitSelector()
        displayGoal()

        binding.btnAdjust.setOnClickListener { showAdjustDialog() }

        binding.btnStart.setOnClickListener {
            viewModel.customGoalMl = goalMl
            viewModel.saveAndFinish()
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.onboardingComplete.collect { done ->
                if (done) {
                    startActivity(Intent(requireContext(), MainActivity::class.java))
                    requireActivity().finish()
                }
            }
        }
    }

    // ─── Unit Selector ────────────────────────────────────────────────────

    private fun setupUnitSelector() {
        binding.btnMl.setOnClickListener   { switchUnit(Unit.ML) }
        binding.btnL.setOnClickListener    { switchUnit(Unit.L) }
        binding.btnUsOz.setOnClickListener { switchUnit(Unit.US_OZ) }
        binding.btnUkOz.setOnClickListener { switchUnit(Unit.UK_OZ) }
        switchUnit(Unit.ML)
    }

    private fun switchUnit(unit: Unit) {
        currentUnit = unit
        binding.btnMl.isSelected    = unit == Unit.ML
        binding.btnL.isSelected     = unit == Unit.L
        binding.btnUsOz.isSelected  = unit == Unit.US_OZ
        binding.btnUkOz.isSelected  = unit == Unit.UK_OZ
        displayGoal()
    }

    private fun displayGoal() {
        val (value, unitLabel) = convertGoal(goalMl, currentUnit)
        binding.number.text     = value
        binding.tvGoalUnit.text = unitLabel
        updateWaterLevel()
    }

    /**
     * Fill the background water view to a height that reflects the goal amount.
     * Maps the goal (ml) onto a pleasant visible band so the screen always looks
     * like a glass filled in proportion to how much water is recommended.
     */
    private fun updateWaterLevel() {
        val level = (goalMl / GOAL_FULL_ML).coerceIn(GOAL_MIN_LEVEL, 1f)
        binding.waterLevelView.setWaterLevel(level)
    }

    // ─── Adjust Dialog ────────────────────────────────────────────────────

    private fun showAdjustDialog() {
        val dialog = Dialog(requireContext())
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        val db = DialogAdjustGoalBinding.inflate(layoutInflater)
        dialog.setContentView(db.root)

        var isRecommend = true

        // Hiển thị giá trị recommend (goal tính toán gốc)
        val (recValue, recUnit) = convertGoal(viewModel.calculatedGoal.value, currentUnit)
        db.number.text  = recValue   // TextView — dùng .text
        db.unit.text    = recUnit

        // Hiển thị giá trị hiện tại vào EditText custom
        // FIX: number2 là EditText → dùng .setText()
        val (curValue, curUnit) = convertGoal(goalMl, currentUnit)
        db.number2.setText(curValue)
        db.unit1.text = curUnit

        fun updateState() {
            db.btnRecommend.isSelected = isRecommend
            db.btnCustome.isSelected   = !isRecommend

            db.number2.isEnabled = !isRecommend
        }

        updateState()

        db.constraintLayout.setOnClickListener {
            isRecommend = true
            updateState()
        }

        db.custom.setOnClickListener {
            isRecommend = false
            updateState()
            db.number2.requestFocus()
        }

        db.btnCancel.setOnClickListener { dialog.dismiss() }

        db.btnSave.setOnClickListener {
            if (isRecommend) {

                goalMl = viewModel.calculatedGoal.value
            } else {
                // FIX: đọc từ EditText → parse → convert về ml
                val inputStr = db.number2.text.toString()
                val inputVal = inputStr.toDoubleOrNull()
                if (inputVal != null && inputVal > 0) {
                    goalMl = convertToMl(inputVal, currentUnit)
                }
                // Nếu input rỗng hoặc không hợp lệ → giữ nguyên goalMl cũ
            }
            displayGoal()
            dialog.dismiss()
        }

        dialog.show()
        dialog.window?.setLayout(
            (resources.displayMetrics.widthPixels * 0.9).toInt(),
            android.view.WindowManager.LayoutParams.WRAP_CONTENT
        )
    }

    // ─── Helpers ──────────────────────────────────────────────────────────

    // ml → giá trị hiển thị theo unit
    private fun convertGoal(ml: Int, unit: Unit): Pair<String, String> = when (unit) {
        Unit.ML    -> Pair("$ml", "ml")
        Unit.L     -> Pair("%.2f".format(ml / 1000.0), "L")
        Unit.US_OZ -> Pair("%.1f".format(ml / 29.5735), "Oz")
        Unit.UK_OZ -> Pair("%.1f".format(ml / 28.4131), "Oz")
    }

    // giá trị theo unit → ml (để lưu vào DB)
    private fun convertToMl(value: Double, unit: Unit): Int = when (unit) {
        Unit.ML    -> value.toInt()
        Unit.L     -> (value * 1000).toInt()
        Unit.US_OZ -> (value * 29.5735).toInt()
        Unit.UK_OZ -> (value * 28.4131).toInt()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        /** Goal (ml) treated as a completely full glass. */
        private const val GOAL_FULL_ML = 3500f
        /** Minimum fill so even small goals still read as "a glass of water". */
        private const val GOAL_MIN_LEVEL = 0.35f
    }
}