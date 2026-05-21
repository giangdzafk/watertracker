package com.example.watertracker.ui.onboarding

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.ValueAnimator
import android.os.Bundle
import android.view.View
import android.view.animation.LinearInterpolator
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.example.watertracker.R
import com.example.watertracker.databinding.FrGoalResultBinding
import com.example.watertracker.ui.onboarding.boarding.OnboardingViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class GoalResultFragment : Fragment(R.layout.fr_goal_result) {

    private val viewModel: OnboardingViewModel by activityViewModels()
    private var _binding: FrGoalResultBinding? = null
    private val binding get() = _binding!!

    // 4 bước hiển thị theo tiến trình
    private val steps = listOf(
        StepConfig(25,  "Calculating the basic intake for male"),
        StepConfig(50,  "Tailoring the goal based on your weight..."),
        StepConfig(75,  "Evaluating your activity level..."),
        StepConfig(100, "Creating the smart reminder schedule")
    )

    data class StepConfig(val triggerAt: Int, val label: String)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FrGoalResultBinding.bind(view)

        viewModel.calculateGoal()
        startLoadingAnimation()
    }

    private fun startLoadingAnimation() {
        val stepViews = listOf(binding.step1, binding.step2, binding.step3, binding.step4)
        val iconViews = listOf(binding.iconStep1, binding.iconStep2, binding.iconStep3, binding.iconStep4)

        // Animate progress 0 → 100 trong 3 giây
        ValueAnimator.ofInt(0, 100).apply {
            duration = 3000
            interpolator = LinearInterpolator()

            addUpdateListener { animator ->
                val progress = animator.animatedValue as Int

                // Cập nhật circular progress + text %
                binding.circularProgress.progress = progress
                binding.tvPercent.text = "$progress%"

                // Hiển thị từng step khi đến đúng mốc %
                steps.forEachIndexed { index, step ->
                    if (progress >= step.triggerAt) {
                        stepViews[index].visibility = View.VISIBLE
                    }
                    if (progress > step.triggerAt) {
                        iconViews[index].setImageResource(R.drawable.check_line)
                    }
                }
            }

            addListener(object : AnimatorListenerAdapter() {
                override fun onAnimationEnd(animation: Animator) {

                    findNavController().navigate(R.id.to_goal)
                }
            })

            start()
        }
    }

    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}