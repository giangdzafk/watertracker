package com.example.watertracker.ui.history

import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.LinearLayout
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.watertracker.R
import com.example.watertracker.data.local.entity.DailySummary
import com.example.watertracker.data.local.entity.WaterLog
import com.example.watertracker.databinding.FrHistoryBinding
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.*
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter
import com.github.mikephil.charting.formatter.ValueFormatter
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
    private val keySdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    private val timeSdf = SimpleDateFormat("hh:mm a", Locale.getDefault())

    private val dayLetters = arrayOf("M", "T", "W", "T", "F", "S", "S")

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FrHistoryBinding.bind(view)

        setupRecyclerView()
        setupLineChart()
        setupBarChart()
        setupTabs()
        setupNavigation()
        observeState()
    }

    // ── RecyclerView ──────────────────────────────────────────────────

    private fun setupRecyclerView() {
        logAdapter = WaterLogAdapter { log -> viewModel.deleteLog(log) }
        binding.rvLogs.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = logAdapter
        }
    }

    // ── Chart setup ───────────────────────────────────────────────────

    private fun setupLineChart() {
        binding.lineChart.apply {
            description.isEnabled = false
            legend.isEnabled = false
            setTouchEnabled(false)
            setDrawGridBackground(false)
            animateY(500)

            xAxis.apply {
                position = XAxis.XAxisPosition.BOTTOM
                setDrawGridLines(false)
                setDrawAxisLine(false)
                granularity = 4f
                setLabelCount(7, true)
                textColor = Color.parseColor("#8C929C")
                textSize = 10f
                valueFormatter = object : ValueFormatter() {
                    override fun getFormattedValue(value: Float) = "${value.toInt()}"
                }
            }
            axisLeft.apply {
                setDrawGridLines(true)
                gridColor = Color.parseColor("#F0F0F0")
                setDrawAxisLine(false)
                textColor = Color.parseColor("#8C929C")
                textSize = 9f
                axisMinimum = 0f
            }
            axisRight.isEnabled = false
        }
    }

    private fun setupBarChart() {
        binding.barChart.apply {
            description.isEnabled = false
            legend.isEnabled = false
            setDrawGridBackground(false)
            setDrawBarShadow(false)
            setFitBars(true)
            setTouchEnabled(false)
            animateY(500)

            xAxis.apply {
                position = XAxis.XAxisPosition.BOTTOM
                setDrawGridLines(false)
                setDrawAxisLine(false)
                granularity = 1f
                textColor = Color.parseColor("#8C929C")
                textSize = 10f
            }
            axisLeft.apply {
                setDrawGridLines(true)
                gridColor = Color.parseColor("#F0F0F0")
                setDrawAxisLine(false)
                textColor = Color.parseColor("#8C929C")
                textSize = 9f
                axisMinimum = 0f
            }
            axisRight.isEnabled = false
        }
    }

    // ── Tabs ──────────────────────────────────────────────────────────

    private fun setupTabs() {
        binding.tabDay.setOnClickListener   { viewModel.setMode(ViewMode.DAY) }
        binding.tabWeek.setOnClickListener  { viewModel.setMode(ViewMode.WEEK) }
        binding.tabMonth.setOnClickListener { viewModel.setMode(ViewMode.MONTH) }
    }

    private fun applyTabSelection(mode: ViewMode) {
        val activeText  = Color.parseColor("#00B9CA")
        val inactiveText = Color.parseColor("#8C929C")
        val activeBg   = ContextCompat.getDrawable(requireContext(), R.drawable.bg_history_tab_selected)
        val inactiveBg = null

        binding.tabDay.apply {
            setTextColor(if (mode == ViewMode.DAY) activeText else inactiveText)
            background = if (mode == ViewMode.DAY) activeBg else inactiveBg
        }
        binding.tabWeek.apply {
            setTextColor(if (mode == ViewMode.WEEK) activeText else inactiveText)
            background = if (mode == ViewMode.WEEK) activeBg else inactiveBg
        }
        binding.tabMonth.apply {
            setTextColor(if (mode == ViewMode.MONTH) activeText else inactiveText)
            background = if (mode == ViewMode.MONTH) activeBg else inactiveBg
        }

        // Show correct chart
        binding.lineChart.visibility = if (mode == ViewMode.DAY) View.VISIBLE else View.GONE
        binding.barChart.visibility  = if (mode != ViewMode.DAY) View.VISIBLE else View.GONE

        // In Week/Month: hide the Drink Records section and let the bar chart
        // fill all remaining vertical space via layout_weight=1.
        // In Day: restore the bar chart to its fixed 150dp and show records.
        val showRecords = mode == ViewMode.DAY
        binding.dividerRecords.visibility      = if (showRecords) View.VISIBLE else View.GONE
        binding.layoutRecordsHeader.visibility = if (showRecords) View.VISIBLE else View.GONE

        val barParams = binding.barChart.layoutParams as LinearLayout.LayoutParams
        if (mode != ViewMode.DAY) {
            barParams.height = 0
            barParams.weight = 1f
        } else {
            barParams.height = (150 * resources.displayMetrics.density).toInt()
            barParams.weight = 0f
        }
        binding.barChart.layoutParams = barParams
    }

    // ── Navigation ────────────────────────────────────────────────────

    private fun setupNavigation() {
        binding.btnPrev.setOnClickListener { viewModel.prevPeriod() }
        binding.btnNext.setOnClickListener { viewModel.nextPeriod() }
    }

    // ── Observe ───────────────────────────────────────────────────────

    private fun observeState() {
        // Mode changes
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.viewMode.collectLatest { mode ->
                applyTabSelection(mode)
            }
        }

        // Date label + next arrow
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.dateLabel.collectLatest { label ->
                binding.tvDate.text =
                    if (label == HistoryViewModel.TODAY) getString(R.string.today) else label
                val canNext = viewModel.canGoNext()
                binding.btnNext.alpha = if (canNext) 1f else 0.3f
                binding.btnNext.isEnabled = canNext
            }
        }

        // Period stats
        viewLifecycleOwner.lifecycleScope.launch {
            combine(viewModel.periodTotalMl, viewModel.goalMl, viewModel.viewMode, viewModel.periodAverageMl)
            { total, goal, mode, avg ->
                object {
                    val t = total; val g = goal; val m = mode; val a = avg
                }
            }.collectLatest { d ->
                when (d.m) {
                    ViewMode.DAY -> {
                        val pct = if (d.g > 0) d.t * 100 / d.g else 0
                        binding.tvTotalMl.text = "${d.t} ml"
                        binding.tvGoalLabel.text = getString(R.string.hist_goal)
                        binding.tvGoalInfo.text = "/ ${d.g} ml"
                        binding.tvPercentage.text = "$pct%"
                        binding.tvPercentage.visibility = View.VISIBLE
                    }
                    ViewMode.WEEK -> {
                        val pct = if (d.g > 0) d.t * 100 / (d.g * 7) else 0
                        binding.tvTotalMl.text = "${d.t} ml"
                        binding.tvGoalLabel.text = getString(R.string.hist_goal)
                        binding.tvGoalInfo.text = "/ ${d.g} ml"
                        binding.tvPercentage.text = "$pct%"
                        binding.tvPercentage.visibility = View.VISIBLE
                    }
                    ViewMode.MONTH -> {
                        val totalL = "%.2f L".format(d.t / 1000f)
                        val avgL   = "%.2f L".format(d.a / 1000f)
                        binding.tvTotalMl.text = totalL
                        binding.tvGoalLabel.text = getString(R.string.hist_average)
                        binding.tvGoalInfo.text = avgL
                        binding.tvPercentage.visibility = View.GONE
                    }
                }
            }
        }

        // Logs list (Day mode)
        viewLifecycleOwner.lifecycleScope.launch {
            combine(viewModel.logs, viewModel.viewMode) { logs, mode ->
                Pair(logs, mode)
            }.collectLatest { (logs, mode) ->
                if (mode == ViewMode.DAY) {
                    logAdapter.submitList(logs)
                    val hasLogs = logs.isNotEmpty()
                    binding.rvLogs.visibility    = if (hasLogs) View.VISIBLE else View.GONE
                    binding.layoutEmpty.visibility = if (hasLogs) View.GONE  else View.VISIBLE
                } else {
                    // Week / Month: no list, no empty-state placeholder
                    // (the bar chart fills the remaining space instead)
                    logAdapter.submitList(emptyList())
                    binding.rvLogs.visibility     = View.GONE
                    binding.layoutEmpty.visibility = View.GONE
                }
            }
        }

        // Day line chart
        viewLifecycleOwner.lifecycleScope.launch {
            combine(viewModel.logs, viewModel.viewMode, viewModel.goalMl) { logs, mode, goal ->
                Triple(logs, mode, goal)
            }.collectLatest { (logs, mode, goal) ->
                if (mode == ViewMode.DAY) updateLineChart(logs, goal)
            }
        }

        // Week bar chart
        viewLifecycleOwner.lifecycleScope.launch {
            combine(viewModel.weeklySummaries, viewModel.goalMl, viewModel.viewMode, viewModel.selectedDateMs)
            { summaries, goal, mode, dateMs ->
                object { val s = summaries; val g = goal; val m = mode; val d = dateMs }
            }.collectLatest { x ->
                if (x.m == ViewMode.WEEK) updateWeekBarChart(x.s, x.g, x.d)
            }
        }

        // Month bar chart
        viewLifecycleOwner.lifecycleScope.launch {
            combine(viewModel.monthlySummaries, viewModel.goalMl, viewModel.viewMode)
            { summaries, goal, mode ->
                Triple(summaries, goal, mode)
            }.collectLatest { (summaries, goal, mode) ->
                if (mode == ViewMode.MONTH) updateMonthBarChart(summaries, goal)
            }
        }
    }

    // ── Chart data builders ───────────────────────────────────────────

    private fun updateLineChart(logs: List<WaterLog>, goalMl: Int) {
        // Build cumulative hourly data
        val hourlyMl = IntArray(25)
        for (log in logs) {
            val cal = Calendar.getInstance().apply { timeInMillis = log.timestamp }
            val hour = cal.get(Calendar.HOUR_OF_DAY)
            hourlyMl[hour] += log.amountMl
        }
        var cumulative = 0f
        val entries = mutableListOf(Entry(0f, 0f))
        for (h in 0..23) {
            cumulative += hourlyMl[h]
            entries.add(Entry((h + 1).toFloat(), cumulative))
        }

        val dataSet = LineDataSet(entries, "").apply {
            color = Color.parseColor("#00B9CA")
            lineWidth = 2f
            setDrawCircles(false)
            setDrawValues(false)
            mode = LineDataSet.Mode.CUBIC_BEZIER
            setDrawFilled(true)
            fillDrawable = ContextCompat.getDrawable(requireContext(), R.drawable.gradient_chart_fill)
        }

        binding.lineChart.apply {
            data = LineData(dataSet)
            axisLeft.axisMaximum = (goalMl * 1.2f).coerceAtLeast(500f)
            invalidate()
        }
    }

    private fun updateWeekBarChart(summaries: List<DailySummary>, goalMl: Int, selectedMs: Long) {
        val summaryMap = summaries.associateBy { it.date }
        val today = keySdf.format(Date())
        val selectedDate = keySdf.format(Date(selectedMs))

        val entries = mutableListOf<BarEntry>()
        val colors  = mutableListOf<Int>()
        val cal = Calendar.getInstance().apply {
            timeInMillis = selectedMs
            val dow = get(Calendar.DAY_OF_WEEK)
            val fromMon = if (dow == Calendar.SUNDAY) 6 else dow - Calendar.MONDAY
            add(Calendar.DAY_OF_MONTH, -fromMon)
        }

        for (i in 0..6) {
            val key = keySdf.format(cal.time)
            val ml  = summaryMap[key]?.totalMl?.toFloat() ?: 0f
            entries.add(BarEntry(i.toFloat(), ml))
            colors.add(
                when {
                    key == selectedDate -> Color.parseColor("#00B9CA")
                    key == today        -> Color.parseColor("#4DD8E4")
                    else                -> Color.parseColor("#D4EEF7")
                }
            )
            cal.add(Calendar.DAY_OF_MONTH, 1)
        }

        val dataSet = BarDataSet(entries, "").apply {
            setColors(colors)
            setDrawValues(false)
        }

        binding.barChart.apply {
            xAxis.valueFormatter = IndexAxisValueFormatter(dayLetters)
            data = BarData(dataSet).apply { barWidth = 0.55f }
            axisLeft.axisMaximum = (goalMl * 1.2f).coerceAtLeast(500f)
            invalidate()
        }
    }

    private fun updateMonthBarChart(summaries: List<DailySummary>, goalMl: Int) {
        val summaryMap = summaries.associateBy { it.date.takeLast(2).trimStart('0').toIntOrNull() ?: 0 }
        val daysInMonth = viewModel.getDaysInSelectedMonth()
        val today = keySdf.format(Date())

        val entries = (1..daysInMonth).map { day ->
            BarEntry(day.toFloat(), summaryMap[day]?.totalMl?.toFloat() ?: 0f)
        }
        val colors = (1..daysInMonth).map { day ->
            val dateKey = summaries.find { it.date.endsWith("-%02d".format(day)) }?.date
            when {
                dateKey == today -> Color.parseColor("#00B9CA")
                else             -> Color.parseColor("#D4EEF7")
            }
        }

        val dataSet = BarDataSet(entries, "").apply {
            setColors(colors)
            setDrawValues(false)
        }

        // Month x-axis: show labels at 5-day intervals
        val monthLabels = Array(daysInMonth + 1) { i ->
            if (i % 5 == 0 && i > 0) "$i" else ""
        }

        binding.barChart.apply {
            xAxis.valueFormatter = IndexAxisValueFormatter(monthLabels)
            xAxis.granularity = 1f
            data = BarData(dataSet).apply { barWidth = 0.7f }
            axisLeft.axisMaximum = (goalMl * 1.2f).coerceAtLeast(500f)
            invalidate()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
