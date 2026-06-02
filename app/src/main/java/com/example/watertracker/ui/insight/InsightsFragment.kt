package com.example.watertracker.ui.insight

import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.GridLayoutManager
import com.example.watertracker.R
import com.example.watertracker.databinding.FrInsightsBinding

class InsightsFragment : Fragment(R.layout.fr_insights) {

    private var _binding: FrInsightsBinding? = null
    private val binding get() = _binding!!

    private lateinit var adapter: InsightAdapter
    private val allItems get() = InsightData.getItems(requireContext())
    private var selectedCategory: InsightCategory = InsightCategory.entries.first()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FrInsightsBinding.bind(view)

        adapter = InsightAdapter()
        adapter.onItemClick = { item ->
            findNavController().navigate(
                R.id.to_insight_detail,
                bundleOf(InsightDetailFragment.ARG_TITLE to item.title)
            )
        }

        binding.rvInsights.apply {
            layoutManager = GridLayoutManager(requireContext(), 2)
            adapter = this@InsightsFragment.adapter
        }

        buildCategoryChips()
        applyFilter(selectedCategory)
    }

    // ── Category chips ────────────────────────────────────────────────

    private fun buildCategoryChips() {
        val context = requireContext()

        for (cat in InsightCategory.entries) {
            val chip = TextView(context).apply {
                text = getString(cat.labelRes)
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

        refreshChipStyles(selectedCategory)
    }

    private fun refreshChipStyles(selected: InsightCategory) {
        selectedCategory = selected
        val context = requireContext()

        InsightCategory.entries.forEachIndexed { i, cat ->
            val chip = binding.chipGroup.getChildAt(i) as? TextView ?: return@forEachIndexed
            val isSelected = cat == selected
            chip.setTextColor(if (isSelected) Color.WHITE else Color.parseColor("#8C929C"))
            chip.background = ContextCompat.getDrawable(
                context,
                if (isSelected) R.drawable.bg_chip_selected else R.drawable.bg_chip_unselected
            )
        }
    }

    private fun applyFilter(category: InsightCategory) {
        adapter.submitList(allItems.filter { it.category == category })
    }

    // ── Helpers ───────────────────────────────────────────────────────

    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
