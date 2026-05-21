package com.example.watertracker.ui.insight

import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.GridLayoutManager
import com.example.watertracker.R
import com.example.watertracker.databinding.FrInsightsBinding

class InsightsFragment : Fragment(R.layout.fr_insights) {

    private var _binding: FrInsightsBinding? = null
    private val binding get() = _binding!!

    private lateinit var adapter: InsightAdapter
    private val allItems = buildInsightList()
    private var selectedCategory: InsightCategory? = null   // null = All

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FrInsightsBinding.bind(view)

        adapter = InsightAdapter()
        binding.rvInsights.apply {
            layoutManager = GridLayoutManager(requireContext(), 2)
            adapter = this@InsightsFragment.adapter
        }

        buildCategoryChips()
        applyFilter(null)
    }

    // ── Category chips ────────────────────────────────────────────────

    private fun buildCategoryChips() {
        val context = requireContext()
        val allCategories: List<InsightCategory?> = listOf(null) + InsightCategory.entries

        for (cat in allCategories) {
            val chip = TextView(context).apply {
                text = cat?.displayName ?: "All"
                textSize = 12f
                setTypeface(typeface, Typeface.BOLD)
                setPadding(dp(14), dp(6), dp(14), dp(6))
                setTextColor(Color.parseColor("#8C929C"))
                background = ContextCompat.getDrawable(context, R.drawable.bg_chip_unselected)
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).also { lp -> lp.marginEnd = dp(8) }

                setOnClickListener {
                    applyFilter(cat)
                    refreshChipStyles(cat)
                }
            }
            binding.chipGroup.addView(chip)
        }

        refreshChipStyles(null)
    }

    private fun refreshChipStyles(selected: InsightCategory?) {
        selectedCategory = selected
        val context = requireContext()
        val allCategories: List<InsightCategory?> = listOf(null) + InsightCategory.entries

        for (i in 0 until binding.chipGroup.childCount) {
            val chip = binding.chipGroup.getChildAt(i) as? TextView ?: continue
            val cat = allCategories.getOrNull(i)
            val isSelected = cat == selected
            chip.setTextColor(if (isSelected) Color.WHITE else Color.parseColor("#8C929C"))
            chip.background = ContextCompat.getDrawable(
                context,
                if (isSelected) R.drawable.bg_chip_selected else R.drawable.bg_chip_unselected
            )
        }
    }

    private fun applyFilter(category: InsightCategory?) {
        val filtered = if (category == null) allItems
                       else allItems.filter { it.category == category }
        adapter.submitList(filtered)
    }

    // ── Data ──────────────────────────────────────────────────────────

    private fun buildInsightList() = listOf(
        InsightItem("Avoid These Water Drinking Mistakes",
            "Even when drinking water you can make mistakes that affect your health.",
            InsightCategory.WATER_DRINKING),
        InsightItem("Benefits of Staying Hydrated",
            "Proper hydration boosts energy, improves skin health, and keeps organs functioning.",
            InsightCategory.WATER_DRINKING),
        InsightItem("Best Times to Drink Water",
            "Drinking water at the right times maximises its effectiveness on your body.",
            InsightCategory.WATER_DRINKING),
        InsightItem("Hydration & Skin Glow",
            "Replacing beverages with water can noticeably improve skin clarity.",
            InsightCategory.BEAUTY),
        InsightItem("Water for Healthy Hair",
            "Staying hydrated strengthens hair from within, reducing breakage and promoting growth.",
            InsightCategory.BEAUTY),
        InsightItem("Morning Hydration Ritual",
            "Starting your day with a glass of water kick-starts metabolism and mental focus.",
            InsightCategory.SELF_CARE),
        InsightItem("Mindful Drinking Habits",
            "Sipping water consistently rather than gulping supports better absorption.",
            InsightCategory.SELF_CARE),
        InsightItem("Hydration Plan for Fitness",
            "Drink 500 ml two hours before exercise and keep sipping during your workout.",
            InsightCategory.HEALTH),
        InsightItem("Drink Water on an Empty Stomach",
            "Drinking water before meals aids digestion and helps control portion sizes.",
            InsightCategory.HEALTH),
        InsightItem("Protect Your Heart",
            "Staying well-hydrated helps your heart pump blood more efficiently.",
            InsightCategory.CARDIOVASCULAR),
        InsightItem("Blood Pressure & Hydration",
            "Dehydration can raise blood pressure. Consistent water intake keeps it healthy.",
            InsightCategory.CARDIOVASCULAR),
        InsightItem("Cardiovascular Benefits",
            "Regular hydration reduces the risk of blood clots and supports healthy circulation.",
            InsightCategory.CARDIOVASCULAR),
    )

    // ── Helpers ───────────────────────────────────────────────────────

    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
