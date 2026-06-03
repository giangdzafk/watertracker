package com.example.watertracker.ui.reminder

import android.app.AlertDialog
import android.app.TimePickerDialog
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.watertracker.R
import com.example.watertracker.databinding.FrReminderBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@AndroidEntryPoint
class ReminderFragment : Fragment(R.layout.fr_reminder) {

    private val vm: ReminderViewModel by viewModels()
    private var _b: FrReminderBinding? = null
    private val b get() = _b!!

    private lateinit var timeAdapter: ReminderTimeAdapter

    // ── Cached colours ────────────────────────────────────────────────
    private val teal    by lazy { Color.parseColor("#00B9CA") }
    private val gray    by lazy { Color.parseColor("#F0F0F0") }
    private val textOn  by lazy { Color.WHITE }
    private val textOff by lazy { Color.parseColor("#9E9E9E") }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _b = FrReminderBinding.bind(view)

        setupRecyclerView()
        setupClicks()
        observe()
    }

    override fun onResume() {
        super.onResume()
        vm.refreshPermission()
    }

    // ── RecyclerView ──────────────────────────────────────────────────

    private fun setupRecyclerView() {
        timeAdapter = ReminderTimeAdapter(
            onTimeEdit = { time -> showTimePicker(time) },
            onToggle   = { time, checked ->
                vm.updateStandardTime(time.copy(isEnabled = checked))
            }
        )
        b.rvStandardTimes.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = timeAdapter
            isNestedScrollingEnabled = false
        }
    }

    // ── Clicks ────────────────────────────────────────────────────────

    private fun setupClicks() {
        b.btnBack.setOnClickListener { findNavController().popBackStack() }

        b.switchReminder.setOnCheckedChangeListener { _, checked ->
            vm.setEnabled(checked)
        }

        // Mode selection via bottom sheet
        b.rowReminderMode.setOnClickListener {
            ReminderModeSheet(vm.mode.value) { mode ->
                vm.setMode(mode)
            }.show(childFragmentManager, ReminderModeSheet.TAG)
        }

        // "Can't receive reminders?" → open notification settings
        b.tvCantReceive.setOnClickListener { openNotifSettings() }

        // Permission overlay "Go to Setting" button
        b.btnGoToSetting.setOnClickListener { openNotifSettings() }

        b.switchWeekend.setOnCheckedChangeListener { _, checked ->
            vm.setWeekendMode(checked)
        }

        b.switchStopOnGoal.setOnCheckedChangeListener { _, checked ->
            vm.setStopOnGoal(checked)
        }

        b.switchSmartSkip.setOnCheckedChangeListener { _, checked ->
            vm.setSmartSkip(checked)
        }

        b.btnEditSmartSkip.setOnClickListener { showSmartSkipPicker() }

        // Interval mode controls
        b.btnEditInterval.setOnClickListener { showIntervalPicker() }
        b.tvBedtimeStart.setOnClickListener  { showBedtimePicker(isStart = true) }
        b.tvBedtimeEnd.setOnClickListener    { showBedtimePicker(isStart = false) }
    }

    // ── Observe ───────────────────────────────────────────────────────

    private fun observe() {

        // 1. Subtitle (locale-aware via sealed class → Fragment resolves string)
        viewLifecycleOwner.lifecycleScope.launch {
            vm.subtitle.collectLatest { state ->
                b.tvSubtitle.text = when (state) {
                    ReminderSubtitle.Off              -> getString(R.string.reminder_off)
                    ReminderSubtitle.PermissionNeeded -> getString(R.string.reminder_permission_needed)
                    ReminderSubtitle.On               -> getString(R.string.reminder_on)
                    is ReminderSubtitle.Next          ->
                        getString(R.string.reminder_next, state.timeStr, timeLeftStr(state.diffMin))
                }
            }
        }

        // 2. Permission overlay
        viewLifecycleOwner.lifecycleScope.launch {
            vm.notifGranted.collectLatest { granted ->
                b.permissionOverlay.visibility = if (granted) View.GONE else View.VISIBLE
            }
        }

        // 3. Reminder settings
        viewLifecycleOwner.lifecycleScope.launch {
            vm.reminder.collectLatest { r ->
                b.switchReminder.setOnCheckedChangeListener(null)
                b.switchReminder.isChecked = r.isEnabled
                b.switchReminder.setOnCheckedChangeListener { _, c -> vm.setEnabled(c) }

                b.switchWeekend.setOnCheckedChangeListener(null)
                b.switchWeekend.isChecked = r.isWeekendMode
                b.switchWeekend.setOnCheckedChangeListener { _, c -> vm.setWeekendMode(c) }

                b.switchStopOnGoal.setOnCheckedChangeListener(null)
                b.switchStopOnGoal.isChecked = r.stopOnGoal
                b.switchStopOnGoal.setOnCheckedChangeListener { _, c -> vm.setStopOnGoal(c) }

                b.switchSmartSkip.setOnCheckedChangeListener(null)
                b.switchSmartSkip.isChecked = r.isSmartSkip
                b.switchSmartSkip.setOnCheckedChangeListener { _, c -> vm.setSmartSkip(c) }

                val skipLabel = vm.intervalLabel(r.smartSkipMinutes)
                b.tvSmartSkipInterval.text = skipLabel
                b.tvSmartSkipDesc.text =
                    getString(R.string.reminder_smart_skip_desc, skipLabel)

                b.tvIntervalValue.text = getString(R.string.reminder_every, vm.intervalLabel(r.intervalMinutes))
                b.tvBedtimeStart.text  = vm.toDisplay12h(r.startTime)
                b.tvBedtimeEnd.text    = vm.toDisplay12h(r.endTime)

                val preview = vm.intervalPreviewTimes(r.startTime, r.endTime, r.intervalMinutes)
                b.tvIntervalPreview.text = preview.joinToString("  ·  ")
            }
        }

        // 4. Mode → show/hide containers + weekend custom grid
        viewLifecycleOwner.lifecycleScope.launch {
            vm.mode.collectLatest { mode ->
                b.tvModeLabel.text = getString(mode.displayNameRes)
                b.containerStandard.visibility =
                    if (mode == ReminderMode.STANDARD) View.VISIBLE else View.GONE
                b.containerInterval.visibility =
                    if (mode == ReminderMode.INTERVAL) View.VISIBLE else View.GONE
                b.containerCustom.visibility =
                    if (mode == ReminderMode.CUSTOM)   View.VISIBLE else View.GONE
                updateWeekendCustomVisibility()
            }
        }

        // 5. Standard times
        viewLifecycleOwner.lifecycleScope.launch {
            vm.standardTimes.collectLatest { timeAdapter.submitList(it) }
        }

        // 6. Custom times → rebuild chip grids
        viewLifecycleOwner.lifecycleScope.launch {
            vm.customTimes.collectLatest { times ->
                rebuildChipGrid(b.customChipContainer, times, editable = true)
                rebuildChipGrid(b.weekendChipContainer, times, editable = true)
                val total    = times.size
                val selected = times.count { it.isEnabled }
                b.tvCustomCount.text     = getString(R.string.reminder_time_count, total)
                b.tvCustomSelected.text  = getString(R.string.reminder_selected, selected)
                b.tvWeekendCount.text    = getString(R.string.reminder_time_count, total)
                b.tvWeekendSelected.text = getString(R.string.reminder_selected, selected)
                updateWeekendCustomVisibility()
            }
        }
    }

    private fun updateWeekendCustomVisibility() {
        val show = vm.mode.value == ReminderMode.CUSTOM && vm.reminder.value.isWeekendMode
        b.containerWeekendCustom.visibility = if (show) View.VISIBLE else View.GONE
    }

    // ── Chip grid builder ─────────────────────────────────────────────

    private fun rebuildChipGrid(
        container: LinearLayout,
        times: List<StandardTime>,
        editable: Boolean
    ) {
        container.removeAllViews()

        // Flatten: time chips + add button sentinel (null)
        val items: List<StandardTime?> = times + null

        items.chunked(3).forEach { rowItems ->
            val row = LinearLayout(requireContext()).apply {
                orientation = LinearLayout.HORIZONTAL
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
            }

            rowItems.forEach { time ->
                val chip = buildChip(time, editable)
                val lp = LinearLayout.LayoutParams(0, dp(44), 1f).apply {
                    setMargins(dp(4), dp(4), dp(4), dp(4))
                }
                row.addView(chip, lp)
            }

            // Fill empty slots in the last row so columns stay aligned
            repeat(3 - rowItems.size) {
                val spacer = View(requireContext())
                row.addView(spacer, LinearLayout.LayoutParams(0, dp(44), 1f).apply {
                    setMargins(dp(4), dp(4), dp(4), dp(4))
                })
            }

            container.addView(row)
        }
    }

    private fun buildChip(time: StandardTime?, editable: Boolean): View {
        return TextView(requireContext()).apply {
            gravity = Gravity.CENTER
            textSize = 13f
            setTypeface(typeface, Typeface.BOLD)
            includeFontPadding = false

            if (time == null) {
                // "+" add button
                text = "+"
                textSize = 20f
                setTextColor(textOff)
                background = chipDrawable(gray)
                setOnClickListener { showAddCustomTimePicker() }
            } else {
                text = time.toDisplayString()
                if (time.isEnabled) {
                    setTextColor(textOn)
                    background = chipDrawable(teal)
                } else {
                    setTextColor(textOff)
                    background = chipDrawable(gray)
                }

                if (editable) {
                    // Tap → toggle selected state
                    setOnClickListener { vm.toggleCustomTime(time.id) }
                    // Long-press → edit or remove
                    setOnLongClickListener {
                        showChipOptions(time)
                        true
                    }
                }
            }
        }
    }

    private fun chipDrawable(fillColor: Int) = GradientDrawable().apply {
        shape = GradientDrawable.RECTANGLE
        cornerRadius = dp(100).toFloat()
        setColor(fillColor)
    }

    // ── Chip dialogs ──────────────────────────────────────────────────

    private fun showAddCustomTimePicker() {
        if (vm.customTimes.value.size >= 30) return
        TimePickerDialog(requireContext(), { _, hour, minute ->
            if (!vm.addCustomTime(hour, minute)) {
                android.widget.Toast.makeText(
                    requireContext(),
                    getString(R.string.reminder_duplicate_time),
                    android.widget.Toast.LENGTH_SHORT
                ).show()
            }
        }, 8, 0, false).show()
    }

    private fun showChipOptions(time: StandardTime) {
        AlertDialog.Builder(requireContext())
            .setTitle(time.toDisplayString())
            .setItems(arrayOf(getString(R.string.reminder_edit_time), getString(R.string.reminder_remove))) { _, which ->
                when (which) {
                    0 -> TimePickerDialog(requireContext(), { _, h, m ->
                        if (!vm.editCustomTime(time.id, h, m)) {
                            android.widget.Toast.makeText(
                                requireContext(),
                                getString(R.string.reminder_duplicate_time),
                                android.widget.Toast.LENGTH_SHORT
                            ).show()
                        }
                    }, time.hour, time.minute, false).show()
                    1 -> vm.removeCustomTime(time.id)
                }
            }
            .show()
    }

    // ── Other dialogs ─────────────────────────────────────────────────

    private fun showTimePicker(time: StandardTime) {
        TimePickerDialog(requireContext(), { _, hour, minute ->
            vm.updateStandardTime(time.copy(hour = hour, minute = minute))
        }, time.hour, time.minute, false).show()
    }

    private fun showIntervalPicker() {
        val current = vm.reminder.value.intervalMinutes
        val items   = arrayOf(
            getString(R.string.reminder_dur_30min),
            getString(R.string.reminder_dur_1h),
            getString(R.string.reminder_dur_1_5h),
            getString(R.string.reminder_dur_2h),
            getString(R.string.reminder_dur_3h),
            getString(R.string.reminder_dur_4h)
        )
        val minutes = intArrayOf(30, 60, 90, 120, 180, 240)
        val sel     = minutes.indexOfFirst { it == current }.coerceAtLeast(0)
        AlertDialog.Builder(requireContext())
            .setTitle(getString(R.string.reminder_interval_title))
            .setSingleChoiceItems(items, sel) { d, w -> vm.setInterval(minutes[w]); d.dismiss() }
            .show()
    }

    private fun showBedtimePicker(isStart: Boolean) {
        val hhmm = if (isStart) vm.reminder.value.startTime else vm.reminder.value.endTime
        val h    = hhmm.substringBefore(":").toIntOrNull() ?: 7
        val m    = hhmm.substringAfter(":").toIntOrNull()  ?: 0
        TimePickerDialog(requireContext(), { _, hour, minute ->
            val fmt = "%02d:%02d".format(hour, minute)
            if (isStart) vm.setStartTime(fmt) else vm.setEndTime(fmt)
        }, h, m, false).show()
    }

    private fun showSmartSkipPicker() {
        val items   = arrayOf(
            getString(R.string.reminder_dur_30min),
            getString(R.string.reminder_dur_1h),
            getString(R.string.reminder_dur_2h)
        )
        val minutes = intArrayOf(30, 60, 120)
        val current = vm.reminder.value.smartSkipMinutes
        val sel     = minutes.indexOfFirst { it == current }.coerceAtLeast(0)
        AlertDialog.Builder(requireContext())
            .setTitle(getString(R.string.reminder_smart_skip_title))
            .setSingleChoiceItems(items, sel) { d, w ->
                vm.setSmartSkipMinutes(minutes[w]); d.dismiss()
            }
            .show()
    }

    private fun timeLeftStr(diffMin: Int): String {
        val h = diffMin / 60
        val m = diffMin % 60
        return when {
            h == 0 -> getString(R.string.reminder_min_left, m)
            m == 0 -> getString(R.string.reminder_h_left, h)
            else   -> getString(R.string.reminder_hm_left, h, m)
        }
    }

    // ── Helpers ───────────────────────────────────────────────────────

    private fun openNotifSettings() {
        startActivity(Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
            putExtra(Settings.EXTRA_APP_PACKAGE, requireContext().packageName)
        })
    }

    private fun dp(value: Int) =
        (value * resources.displayMetrics.density).toInt()

    override fun onDestroyView() {
        super.onDestroyView()
        _b = null
    }
}
