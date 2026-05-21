package com.example.watertracker.ui.history

import android.graphics.Color
import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.watertracker.R
import com.example.watertracker.data.local.entity.DailySummary
import com.example.watertracker.databinding.FrHistoryBinding
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.BarData
import com.github.mikephil.charting.data.BarDataSet
import com.github.mikephil.charting.data.BarEntry
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

@AndroidEntryPoint
class HistoryFragment : Fragment(R.layout.fr_history) {

    private val viewModel: HistoryViewModel by viewModels()
    private var _binding: FrHistoryBinding? = null
    private val binding get() = _binding!!

    private lateinit var logAdapter: WaterLogAdapter
    private val displaySdf = SimpleDateFormat("EEE, MMM d", Locale.getDefault())
    private val keySdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    private val dayLetters = arrayOf("M", "T", "W", "T", "F", "S", "S")

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FrHistoryBinding.bind(view)

        setupRecyclerView()
        setupChart()
        setupClicks()
        observeState()
    }

    private fun setupRecyclerView() {
        logAdapter = WaterLogAdapter { log -> viewModel.deleteLog(log) }
        binding.rvLogs.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = logAdapter
        }
    }

    private fun setupChart() {
        binding.barChart.apply {
            description.isEnabled = false
            legend.isEnabled = false
            setDrawGridBackground(false)
            setDrawBarShadow(false)
            setFitBars(true)
            setTouchEnabled(false)
            animateY(600)

            xAxis.apply {
                position = XAxis.XAxisPosition.BOTTOM
                setDrawGridLines(false)
                setDrawAxisLine(false)
                granularity = 1f
                textColor = Color.parseColor("#8C929C")
                textSize = 11f
                valueFormatter = IndexAxisValueFormatter(dayLetters)
            }
            axisLeft.apply {
                setDrawGridLines(true)
                gridColor = Color.parseColor("#F0F0F0")
                setDrawAxisLine(false)
                textColor = Color.parseColor("#8C929C")
                textSize = 10f
                axisMinimum = 0f
            }
            axisRight.isEnabled = false
        }
    }

    private fun setupClicks() {
        binding.btnPrevDay.setOnClickListener { viewModel.prevDay() }
        binding.btnNextDay.setOnClickListener { viewModel.nextDay() }
    }

    private fun observeState() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.selectedDateMs.collectLatest { dateMs ->
                val date = Date(dateMs)
                val today = keySdf.format(Date())
                val selected = keySdf.format(date)
                binding.tvDate.text = when (selected) {
                    today -> "Today"
                    else -> displaySdf.format(date)
                }
                binding.btnNextDay.alpha = if (viewModel.isToday()) 0.3f else 1f
                binding.btnNextDay.isEnabled = !viewModel.isToday()
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.logs.collectLatest { logs ->
                logAdapter.submitList(logs)
                if (logs.isEmpty()) {
                    binding.rvLogs.visibility = View.GONE
                    binding.layoutEmpty.visibility = View.VISIBLE
                } else {
                    binding.rvLogs.visibility = View.VISIBLE
                    binding.layoutEmpty.visibility = View.GONE
                }
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            combine(viewModel.dailySummary, viewModel.goalMl) { summary, goal ->
                Pair(summary, goal)
            }.collectLatest { (summary, goal) ->
                val total = summary?.totalMl ?: 0
                val pct = if (goal > 0) (total * 100 / goal) else 0
                binding.tvTotalMl.text = "$total ml"
                binding.tvGoalInfo.text = "/ $goal ml goal"
                binding.tvPercentage.text = "$pct%"
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            combine(viewModel.weeklySummaries, viewModel.goalMl) { summaries, goal ->
                Pair(summaries, goal)
            }.collectLatest { (summaries, goal) ->
                updateBarChart(summaries, goal)
            }
        }
    }

    private fun updateBarChart(summaries: List<DailySummary>, goalMl: Int) {
        val summaryMap = summaries.associateBy { it.date }
        val today = keySdf.format(Date())
        val selectedDate = keySdf.format(Date(viewModel.selectedDateMs.value))

        // Build 7 entries Mon–Sun
        val entries = mutableListOf<BarEntry>()
        val colors = mutableListOf<Int>()
        val cal = Calendar.getInstance().apply {
            timeInMillis = viewModel.selectedDateMs.value
            val dow = get(Calendar.DAY_OF_WEEK)
            val daysFromMon = if (dow == Calendar.SUNDAY) 6 else dow - Calendar.MONDAY
            add(Calendar.DAY_OF_MONTH, -daysFromMon)
        }

        for (i in 0..6) {
            val dateKey = keySdf.format(cal.time)
            val ml = summaryMap[dateKey]?.totalMl?.toFloat() ?: 0f
            entries.add(BarEntry(i.toFloat(), ml))
            colors.add(
                when {
                    dateKey == selectedDate -> Color.parseColor("#00B9CA")
                    dateKey == today -> Color.parseColor("#4DD8E4")
                    else -> Color.parseColor("#D4EEF7")
                }
            )
            cal.add(Calendar.DAY_OF_MONTH, 1)
        }

        val dataSet = BarDataSet(entries, "").apply {
            setColors(colors)
            setDrawValues(false)
        }

        binding.barChart.apply {
            data = BarData(dataSet).apply { barWidth = 0.55f }
            axisLeft.axisMaximum = (goalMl * 1.2f).coerceAtLeast(500f)
            invalidate()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
