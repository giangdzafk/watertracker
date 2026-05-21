package com.example.watertracker.ui.reminder

import android.app.TimePickerDialog
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.view.View
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.watertracker.R
import com.example.watertracker.databinding.FrReminderBinding
import com.google.android.material.chip.Chip
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@AndroidEntryPoint
class ReminderFragment : Fragment(R.layout.fr_reminder) {

    private val vm: ReminderViewModel by viewModels()
    private var _b: FrReminderBinding? = null
    private val b get() = _b!!

    private lateinit var timeAdapter: ReminderTimeAdapter

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _b = FrReminderBinding.bind(view)

        setupRecyclerView()
        setupClicks()
        observe()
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

        b.rowReminderMode.setOnClickListener {
            ReminderModeSheet(vm.mode.value) { mode ->
                vm.setMode(mode)
            }.show(childFragmentManager, ReminderModeSheet.TAG)
        }

        b.tvCantReceive.setOnClickListener {
            startActivity(Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                putExtra(Settings.EXTRA_APP_PACKAGE, requireContext().packageName)
            })
        }

        b.switchWeekend.setOnCheckedChangeListener { _, checked ->
            vm.setWeekendMode(checked)
        }

        b.switchStopOnGoal.setOnCheckedChangeListener { _, checked ->
            vm.setStopOnGoal(checked)
        }

        b.switchSmartSkip.setOnCheckedChangeListener { _, checked ->
            vm.setSmartSkip(checked)
        }

        b.btnEditSmartSkip.setOnClickListener {
            showSmartSkipPicker()
        }

        // Interval mode controls
        b.btnEditInterval.setOnClickListener { showIntervalPicker() }
        b.tvBedtimeStart.setOnClickListener  { showBedtimePicker(isStart = true) }
        b.tvBedtimeEnd.setOnClickListener    { showBedtimePicker(isStart = false) }

        // Custom mode
        b.btnAddCustomTime.setOnClickListener { showCustomTimePicker() }
    }

    // ── Observe ───────────────────────────────────────────────────────

    private fun observe() {
        viewLifecycleOwner.lifecycleScope.launch {
            vm.reminder.collectLatest { r ->
                // Main toggle (suppress listener to avoid re-triggering)
                b.switchReminder.setOnCheckedChangeListener(null)
                b.switchReminder.isChecked = r.isEnabled
                b.switchReminder.setOnCheckedChangeListener { _, c -> vm.setEnabled(c) }

                b.tvNextReminder.visibility = if (r.isEnabled) View.VISIBLE else View.GONE

                // Weekend / Stop / Smart Skip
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
                    "After recording a drink, the next $skipLabel reminder will be canceled."

                // Interval mode values
                b.tvIntervalValue.text = "Every ${vm.intervalLabel(r.intervalMinutes)}"
                b.tvBedtimeStart.text  = vm.toDisplay12h(r.startTime)
                b.tvBedtimeEnd.text    = vm.toDisplay12h(r.endTime)

                val preview = vm.intervalPreviewTimes(r.startTime, r.endTime, r.intervalMinutes)
                b.tvIntervalPreview.text = preview.joinToString("  ·  ")
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            vm.mode.collectLatest { mode ->
                b.tvModeLabel.text = mode.displayName
                b.containerStandard.visibility = if (mode == ReminderMode.STANDARD) View.VISIBLE else View.GONE
                b.containerInterval.visibility  = if (mode == ReminderMode.INTERVAL) View.VISIBLE else View.GONE
                b.containerCustom.visibility    = if (mode == ReminderMode.CUSTOM)   View.VISIBLE else View.GONE
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            vm.standardTimes.collectLatest { times ->
                timeAdapter.submitList(times)
            }
        }
    }

    // ── Dialogs ───────────────────────────────────────────────────────

    private fun showTimePicker(time: StandardTime) {
        TimePickerDialog(requireContext(), { _, hour, minute ->
            vm.updateStandardTime(time.copy(hour = hour, minute = minute))
        }, time.hour, time.minute, false).show()
    }

    private fun showIntervalPicker() {
        val current = vm.reminder.value.intervalMinutes
        val items = arrayOf("30 min", "1 hour", "1.5 hours", "2 hours", "3 hours", "4 hours")
        val minutes = intArrayOf(30, 60, 90, 120, 180, 240)
        val selected = minutes.indexOfFirst { it == current }.coerceAtLeast(0)

        androidx.appcompat.app.AlertDialog.Builder(requireContext())
            .setTitle("Reminder Interval")
            .setSingleChoiceItems(items, selected) { dialog, which ->
                vm.setInterval(minutes[which])
                dialog.dismiss()
            }
            .show()
    }

    private fun showBedtimePicker(isStart: Boolean) {
        val hhmm = if (isStart) vm.reminder.value.startTime else vm.reminder.value.endTime
        val h = hhmm.substringBefore(":").toIntOrNull() ?: 7
        val m = hhmm.substringAfter(":").toIntOrNull()  ?: 0
        TimePickerDialog(requireContext(), { _, hour, minute ->
            val formatted = "%02d:%02d".format(hour, minute)
            if (isStart) vm.setStartTime(formatted) else vm.setEndTime(formatted)
        }, h, m, false).show()
    }

    private fun showSmartSkipPicker() {
        val items = arrayOf("30 min", "1 hour", "2 hours")
        val minutes = intArrayOf(30, 60, 120)
        val current = vm.reminder.value.smartSkipMinutes
        val selected = minutes.indexOfFirst { it == current }.coerceAtLeast(0)

        androidx.appcompat.app.AlertDialog.Builder(requireContext())
            .setTitle("Smart Skip Duration")
            .setSingleChoiceItems(items, selected) { dialog, which ->
                vm.setSmartSkipMinutes(minutes[which])
                dialog.dismiss()
            }
            .show()
    }

    private fun showCustomTimePicker() {
        TimePickerDialog(requireContext(), { _, hour, minute ->
            val chip = Chip(requireContext()).apply {
                val st = StandardTime("custom_${System.currentTimeMillis()}",
                    "%02d:%02d".format(hour, minute), hour, minute)
                text = st.toDisplayString()
                isCloseIconVisible = true
                setOnCloseIconClickListener { b.chipGroupCustom.removeView(this) }
            }
            b.chipGroupCustom.addView(chip)
        }, 8, 0, false).show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _b = null
    }
}
