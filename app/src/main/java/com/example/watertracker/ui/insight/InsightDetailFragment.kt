package com.example.watertracker.ui.insight

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.viewpager2.widget.ViewPager2
import com.example.watertracker.R
import com.example.watertracker.databinding.FrInsightDetailBinding

class InsightDetailFragment : Fragment(R.layout.fr_insight_detail) {

    private var _binding: FrInsightDetailBinding? = null
    private val binding get() = _binding!!

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FrInsightDetailBinding.bind(view)

        val title = arguments?.getString(ARG_TITLE) ?: run {
            findNavController().popBackStack()
            return
        }
        val item = InsightData.getItems(requireContext()).find { it.title == title } ?: run {
            findNavController().popBackStack()
            return
        }

        // ViewPager2 — vertical swipe
        val pagerAdapter = InsightPagerAdapter(item)
        binding.viewPager.orientation = ViewPager2.ORIENTATION_VERTICAL
        binding.viewPager.adapter     = pagerAdapter

        // Show article title in header from section pages (page 1+) onward
        binding.tvHeaderTitle.text = item.title
        binding.viewPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                binding.tvHeaderTitle.visibility =
                    if (position > 0) View.VISIBLE else View.INVISIBLE
            }
        })

        binding.btnBack.setOnClickListener { findNavController().popBackStack() }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        const val ARG_TITLE = "insightTitle"
    }
}
