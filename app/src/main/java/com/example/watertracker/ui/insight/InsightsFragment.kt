package com.example.watertracker.ui.insight

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.watertracker.R
import com.example.watertracker.databinding.FrInsightsBinding

class InsightsFragment : Fragment(R.layout.fr_insights) {

    private var _binding: FrInsightsBinding? = null
    private val binding get() = _binding!!

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FrInsightsBinding.bind(view)

        val insights = buildInsightList()
        val adapter = InsightAdapter(insights)
        binding.rvInsights.apply {
            layoutManager = LinearLayoutManager(requireContext())
            this.adapter = adapter
        }
    }

    private fun buildInsightList() = listOf(
        InsightItem(
            emoji = "💧",
            title = "8 Glasses a Day",
            description = "Drinking at least 8 glasses (2,000 ml) of water daily helps maintain optimal body function and energy levels."
        ),
        InsightItem(
            emoji = "🌅",
            title = "Start Your Morning Right",
            description = "Drinking a glass of water first thing in the morning kick-starts your metabolism and rehydrates your body after sleep."
        ),
        InsightItem(
            emoji = "🏃",
            title = "Hydrate Before Exercise",
            description = "Drink 500 ml of water 2 hours before exercising to prevent dehydration and improve performance."
        ),
        InsightItem(
            emoji = "🍽️",
            title = "Water Before Meals",
            description = "Drinking water 30 minutes before meals can help with digestion and reduce overeating."
        ),
        InsightItem(
            emoji = "☀️",
            title = "Hot Weather Means More Water",
            description = "In hot or humid weather, you lose more water through sweat. Increase your intake by 500–1000 ml on hot days."
        ),
        InsightItem(
            emoji = "🫀",
            title = "Protect Your Heart",
            description = "Staying well-hydrated helps your heart pump blood more efficiently and reduces the risk of heart disease."
        ),
        InsightItem(
            emoji = "🧠",
            title = "Boost Brain Performance",
            description = "Even mild dehydration of 1–3% can impair memory, mood, concentration, and cognitive performance."
        ),
        InsightItem(
            emoji = "🌙",
            title = "Don't Wait for Thirst",
            description = "By the time you feel thirsty, you're already mildly dehydrated. Sip water consistently throughout the day."
        ),
        InsightItem(
            emoji = "🏋️",
            title = "Active Lifestyle Needs More",
            description = "If you exercise regularly, aim for 3,000–3,500 ml per day to replace fluids lost during physical activity."
        ),
        InsightItem(
            emoji = "🌿",
            title = "Fruits Count Too",
            description = "About 20% of daily water intake comes from food. Cucumbers, watermelon, and oranges are especially rich in water."
        )
    )

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
