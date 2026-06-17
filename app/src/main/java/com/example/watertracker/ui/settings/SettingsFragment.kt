package com.example.watertracker.ui.settings

import android.accounts.AccountManager
import android.app.Dialog
import android.app.TimePickerDialog
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.text.InputType
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.widget.EditText
import android.widget.GridLayout
import android.widget.LinearLayout
import android.widget.PopupMenu
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.watertracker.R
import com.example.watertracker.databinding.DialogAchievementCalendarBinding
import com.example.watertracker.databinding.FrSettingsBinding
import com.example.watertracker.databinding.ItemSoundBinding
import com.example.watertracker.databinding.SheetFirstDayBinding
import com.example.watertracker.databinding.SheetGenderWeightBinding
import com.example.watertracker.databinding.SheetSoundsBinding
import com.example.watertracker.databinding.SheetUnitsBinding
import com.example.watertracker.service.NotificationHelper
import com.example.watertracker.service.SoundPlayer
import com.google.android.material.bottomsheet.BottomSheetDialog
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@AndroidEntryPoint
class SettingsFragment : Fragment(R.layout.fr_settings) {

    private companion object {
        const val PREFS_ACCOUNT = "account_prefs"
        const val PREF_EMAIL    = "email"
        const val PREF_NAME     = "name"
        const val PREF_LAST_SYNC = "last_sync"
    }

    private val vm: SettingsViewModel by viewModels()
    private var _b: FrSettingsBinding? = null
    private val b get() = _b!!

    private val accountPrefs by lazy {
        requireContext().getSharedPreferences(PREFS_ACCOUNT, android.content.Context.MODE_PRIVATE)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _b = FrSettingsBinding.bind(view)

        setupClicks()
        observe()
        setVersion()
        updateAccountUi()
    }

    // ── Clicks ────────────────────────────────────────────────────────

    private fun setupClicks() {
        b.btnBack.setOnClickListener { findNavController().popBackStack() }

        // Sync / account
        b.rowSyncLoggedOut.setOnClickListener { launchAccountPicker() }
        b.rowProfileName.setOnClickListener { showAccountPopup() }
        b.btnSyncData.setOnClickListener { performSync() }

        // Personalize
        b.rowReminders.setOnClickListener {
            findNavController().navigate(R.id.to_reminder_from_settings)
        }

        b.cardStatsTotalDrinking.setOnClickListener {
            findNavController().navigate(R.id.to_history_from_settings)
        }

        b.cardStatsTotalAchieved.setOnClickListener {
            showAchievementCalendar()
        }

        b.rowDailyGoal.setOnClickListener { showDailyGoalDialog() }

        b.rowGenderWeight.setOnClickListener { showGenderWeightDialog() }

        // App Settings
        b.rowLanguage.setOnClickListener {
            findNavController().navigate(R.id.to_language_from_settings)
        }

        b.rowSoundsVibration.setOnClickListener { showSoundsDialog() }

        b.rowRemoveAds.setOnClickListener {
            android.widget.Toast.makeText(requireContext(), getString(R.string.st_coming_soon), android.widget.Toast.LENGTH_SHORT).show()
        }

        b.rowVolumeUnit.setOnClickListener { showVolumeUnitDialog() }

        b.rowTimeFormat.setOnClickListener { showTimeFormatDialog() }

        b.rowFirstDayOfWeek.setOnClickListener { showFirstDayOfWeekDialog() }

        b.rowDayStartsAt.setOnClickListener { showDayStartsAtPicker() }

        // About
        b.rowRateUs.setOnClickListener {
            try {
                val intent = Intent(Intent.ACTION_VIEW,
                    Uri.parse("market://details?id=${requireContext().packageName}"))
                startActivity(intent)
            } catch (e: Exception) {
                startActivity(Intent(Intent.ACTION_VIEW,
                    Uri.parse("https://play.google.com/store/apps/details?id=${requireContext().packageName}")))
            }
        }

        b.rowFeedback.setOnClickListener {
            val intent = Intent(Intent.ACTION_SENDTO).apply {
                data = Uri.parse("mailto:")
                putExtra(Intent.EXTRA_EMAIL, arrayOf("feedback@watertracker.app"))
                putExtra(Intent.EXTRA_SUBJECT, "Water Tracker Feedback")
            }
            if (intent.resolveActivity(requireContext().packageManager) != null) {
                startActivity(intent)
            }
        }

        b.rowPrivacyPolicy.setOnClickListener {
            startActivity(Intent(Intent.ACTION_VIEW,
                Uri.parse("https://watertracker.app/privacy")))
        }
    }

    // ── Observe ───────────────────────────────────────────────────────

    private fun observe() {
        viewLifecycleOwner.lifecycleScope.launch {
            vm.activeGoalMl.collectLatest { ml ->
                b.tvGoalValue.text = "$ml ml"
                b.tvProfileGoal.text = "Goal: $ml ml / day"
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            vm.totalMlAllTime.collectLatest { ml ->
                b.tvStatsTotalMl.text = vm.formatTotalLiters(ml)
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            vm.totalDaysAchieved.collectLatest { days ->
                b.tvStatsDays.text = days.toString()
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            vm.currentStreak.collectLatest { streak ->
                b.tvCurrentStreak.text = getString(R.string.st_streak_days, streak)
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            vm.appSetting.collectLatest { setting ->
                b.tvLanguageValue.text = vm.languageDisplayName(setting.language)
                b.tvVolumeUnitValue.text = setting.volumeUnit
                b.tvTimeFormatValue.text = vm.timeFormatDisplayName(requireContext(), setting.timeFormat)
                b.tvFirstDayValue.text = vm.firstDayDisplayName(requireContext(), setting.firstDayOfWeek)
                b.tvDayStartsAtValue.text = setting.dayStartsAt
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            vm.userProfile.collectLatest { profile ->
                val setting = vm.appSetting.value
                val genderStr = vm.genderDisplayName(requireContext(), profile.gender)
                val weightStr = vm.weightDisplay(requireContext(), profile, setting.weightUnit)
                b.tvGenderWeightValue.text = if (profile.gender.isEmpty()) getString(R.string.st_not_set)
                    else "$genderStr · $weightStr"
            }
        }
    }

    // ── Dialogs ───────────────────────────────────────────────────────

    private fun showDailyGoalDialog() {
        val current = vm.activeGoalMl.value
        val editText = EditText(requireContext()).apply {
            inputType = InputType.TYPE_CLASS_NUMBER
            setText(current.toString())
            selectAll()
            hint = getString(R.string.st_goal_hint)
        }
        val container = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.VERTICAL
            val pad = (20 * resources.displayMetrics.density).toInt()
            setPadding(pad, pad / 2, pad, 0)
            addView(editText)
        }

        androidx.appcompat.app.AlertDialog.Builder(requireContext())
            .setTitle(getString(R.string.st_daily_goal))
            .setView(container)
            .setPositiveButton(getString(R.string.st_save)) { _, _ ->
                val ml = editText.text.toString().toIntOrNull()
                if (ml != null && ml in 500..5000) {
                    vm.setCustomGoal(ml)
                }
            }
            .setNeutralButton(getString(R.string.st_reset_recommended)) { _, _ ->
                vm.clearCustomGoal()
            }
            .setNegativeButton(getString(R.string.st_cancel), null)
            .show()
    }

    private fun showGenderWeightDialog() {
        val profile = vm.userProfile.value
        val setting = vm.appSetting.value

        val dialog = BottomSheetDialog(requireContext())
        val sb = SheetGenderWeightBinding.inflate(layoutInflater)
        dialog.setContentView(sb.root)

        val teal = android.graphics.Color.parseColor("#00B9CA")
        val gray = android.graphics.Color.parseColor("#8C929C")
        val divider = android.graphics.Color.parseColor("#E5E7EB")

        // ── Gender wheel ──
        val genderLabels = arrayOf(
            getString(R.string.male),
            getString(R.string.female),
            getString(R.string.other)
        )
        val genderKeys = arrayOf("male", "female", "other")
        val currentGenderIdx = when (profile.gender.lowercase()) {
            "male" -> 0
            "female", "pregnant", "breastfeeding" -> 1
            else -> 0
        }
        sb.npGender.minValue = 0
        sb.npGender.maxValue = genderLabels.size - 1
        sb.npGender.displayedValues = genderLabels
        sb.npGender.value = currentGenderIdx

        // ── Weight wheels ──
        val units = arrayOf("kg", "lbs")
        var unitIdx = if (setting.weightUnit == "lbs") 1 else 0
        sb.npWeightUnit.minValue = 0
        sb.npWeightUnit.maxValue = units.size - 1
        sb.npWeightUnit.displayedValues = units
        sb.npWeightUnit.value = unitIdx

        sb.npWeightDecimal.minValue = 0
        sb.npWeightDecimal.maxValue = 9
        sb.npWeightDecimal.displayedValues = Array(10) { ".$it" }

        fun applyWholeRange(unit: String) {
            sb.npWeightWhole.minValue = 1
            sb.npWeightWhole.maxValue = if (unit == "lbs") 660 else 300
        }

        // Seed weight wheels from stored kg value, converted to the active unit.
        fun setWeightWheels(valueInUnit: Float) {
            val whole = valueInUnit.toInt().coerceIn(
                sb.npWeightWhole.minValue, sb.npWeightWhole.maxValue
            )
            val dec = ((valueInUnit - valueInUnit.toInt()) * 10).toInt().coerceIn(0, 9)
            sb.npWeightWhole.value = whole
            sb.npWeightDecimal.value = dec
        }

        applyWholeRange(units[unitIdx])
        val seedKg = if (profile.weight > 0f) profile.weight else 60f
        val seedInUnit = if (unitIdx == 1) seedKg * 2.20462f else seedKg
        setWeightWheels(seedInUnit)

        // Convert displayed weight when the unit wheel changes.
        sb.npWeightUnit.setOnValueChangedListener { _, _, newIdx ->
            val oldUnit = units[unitIdx]
            val newUnit = units[newIdx]
            if (oldUnit != newUnit) {
                val current = sb.npWeightWhole.value + sb.npWeightDecimal.value / 10f
                val converted = if (newUnit == "lbs") current * 2.20462f else current / 2.20462f
                applyWholeRange(newUnit)
                setWeightWheels(converted)
                unitIdx = newIdx
            }
        }

        // ── Tabs ──
        fun showGender() {
            sb.npGender.visibility = View.VISIBLE
            sb.weightGroup.visibility = View.GONE
            sb.tabGender.setTextColor(android.graphics.Color.parseColor("#1A1A2E"))
            sb.tabWeight.setTextColor(gray)
            sb.indicatorGender.setBackgroundColor(teal)
            sb.indicatorWeight.setBackgroundColor(divider)
        }
        fun showWeight() {
            sb.npGender.visibility = View.GONE
            sb.weightGroup.visibility = View.VISIBLE
            sb.tabWeight.setTextColor(android.graphics.Color.parseColor("#1A1A2E"))
            sb.tabGender.setTextColor(gray)
            sb.indicatorWeight.setBackgroundColor(teal)
            sb.indicatorGender.setBackgroundColor(divider)
        }
        showGender()
        sb.tabGender.setOnClickListener { showGender() }
        sb.tabWeight.setOnClickListener { showWeight() }

        sb.btnCancel.setOnClickListener { dialog.dismiss() }
        sb.btnSave.setOnClickListener {
            val genderKey = genderKeys[sb.npGender.value]
            val weightInUnit = sb.npWeightWhole.value + sb.npWeightDecimal.value / 10f
            val chosenUnit = units[sb.npWeightUnit.value]
            val weightKg = if (chosenUnit == "lbs") weightInUnit / 2.20462f else weightInUnit
            vm.setGenderWeight(genderKey, weightKg)
            vm.setUnits(setting.volumeUnit, chosenUnit)
            dialog.dismiss()
        }
        dialog.show()
    }

    private fun showVolumeUnitDialog() {
        val setting = vm.appSetting.value

        val dialog = BottomSheetDialog(requireContext())
        val sb = SheetUnitsBinding.inflate(layoutInflater)
        dialog.setContentView(sb.root)

        val volumeLabels = arrayOf("UK Oz", "US Oz", "ml", "L")
        val weightLabels = arrayOf("kg", "lbs")

        sb.npVolume.minValue = 0
        sb.npVolume.maxValue = volumeLabels.size - 1
        sb.npVolume.displayedValues = volumeLabels
        // Use the saved index directly; fall back to "ml" (index 2) only when
        // the stored value is not found in the list (indexOf returns -1).
        sb.npVolume.value = volumeLabels.indexOf(setting.volumeUnit).let { if (it >= 0) it else 2 }

        sb.npWeightUnit.minValue = 0
        sb.npWeightUnit.maxValue = weightLabels.size - 1
        sb.npWeightUnit.displayedValues = weightLabels
        sb.npWeightUnit.value = weightLabels.indexOf(setting.weightUnit).let { if (it >= 0) it else 0 }

        sb.btnCancel.setOnClickListener { dialog.dismiss() }
        sb.btnSave.setOnClickListener {
            vm.setUnits(volumeLabels[sb.npVolume.value], weightLabels[sb.npWeightUnit.value])
            dialog.dismiss()
        }
        dialog.show()
    }

    private fun showTimeFormatDialog() {
        val current = vm.appSetting.value.timeFormat
        val items = arrayOf(
            getString(R.string.st_system_default),
            getString(R.string.st_12h),
            getString(R.string.st_24h)
        )
        val keys = arrayOf("system", "12h", "24h")
        val selected = keys.indexOfFirst { it == current }.coerceAtLeast(0)

        androidx.appcompat.app.AlertDialog.Builder(requireContext())
            .setTitle(getString(R.string.st_time_format))
            .setSingleChoiceItems(items, selected) { dialog, which ->
                vm.setTimeFormat(keys[which])
                dialog.dismiss()
            }
            .setNegativeButton(getString(R.string.st_cancel), null)
            .show()
    }

    private fun showFirstDayOfWeekDialog() {
        val current = vm.appSetting.value.firstDayOfWeek

        val dialog = BottomSheetDialog(requireContext())
        val sb = SheetFirstDayBinding.inflate(layoutInflater)
        dialog.setContentView(sb.root)

        val labels = arrayOf(
            getString(R.string.st_sunday),
            getString(R.string.st_monday),
            getString(R.string.st_saturday)
        )
        val days = intArrayOf(1, 2, 7)
        sb.npFirstDay.minValue = 0
        sb.npFirstDay.maxValue = labels.size - 1
        sb.npFirstDay.displayedValues = labels
        sb.npFirstDay.value = days.indexOfFirst { it == current }.coerceAtLeast(0)

        sb.btnCancel.setOnClickListener { dialog.dismiss() }
        sb.btnSave.setOnClickListener {
            vm.setFirstDayOfWeek(days[sb.npFirstDay.value])
            dialog.dismiss()
        }
        dialog.show()
    }

    private fun showSoundsDialog() {
        val setting = vm.appSetting.value

        val dialog = BottomSheetDialog(requireContext())
        val sb = SheetSoundsBinding.inflate(layoutInflater)
        dialog.setContentView(sb.root)

        sb.switchVibration.isChecked = setting.vibrationEnabled
        sb.switchSound.isChecked = setting.soundEnabled
        sb.volumeSlider.progress = setting.soundVolume

        // Sound list: stable key (stored value, locale-independent) → display
        // resource + duration label. Keeping the key stable means the selection
        // survives a language switch.
        val sounds = listOf(
            Triple("Water drop 1", R.string.sound_drop_1, "1s"),
            Triple("Water drop 2", R.string.sound_drop_2, "3s"),
            Triple("Water flowing 1", R.string.sound_flow_1, "5s"),
            Triple("Water flowing 2", R.string.sound_flow_2, "7s"),
            Triple("Water flowing 3", R.string.sound_flow_3, "9s")
        )
        var selectedSound = setting.soundName
        if (sounds.none { it.first == selectedSound }) selectedSound = sounds[1].first

        val rows = mutableListOf<ItemSoundBinding>()
        val density = resources.displayMetrics.density

        fun refreshSelection() {
            rows.forEachIndexed { i, row ->
                row.radio.isSelected = sounds[i].first == selectedSound
            }
        }

        fun previewSound(soundName: String) {
            SoundPlayer.preview(requireContext(), soundName, sb.volumeSlider.progress / 100f)
        }

        sounds.forEachIndexed { i, (key, nameRes, duration) ->
            val row = ItemSoundBinding.inflate(layoutInflater, sb.soundListContainer, false)
            row.tvName.text = getString(nameRes)
            row.tvDuration.text = duration
            row.root.setOnClickListener {
                selectedSound = key
                refreshSelection()
                previewSound(key)
            }
            sb.soundListContainer.addView(row.root)
            rows.add(row)

            // Divider between rows (indented past the radio icon).
            if (i < sounds.size - 1) {
                val line = View(requireContext()).apply {
                    setBackgroundColor(android.graphics.Color.parseColor("#E5E7EB"))
                    layoutParams = LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        (1 * density).toInt()
                    ).apply { marginStart = (52 * density).toInt() }
                }
                sb.soundListContainer.addView(line)
            }
        }
        refreshSelection()

        fun previewVolume() {
            previewSound(selectedSound)
        }

        sb.btnVolumeMinus.setOnClickListener {
            sb.volumeSlider.progress = (sb.volumeSlider.progress - 10).coerceAtLeast(0)
            previewVolume()
        }

        sb.btnVolumePlus.setOnClickListener {
            sb.volumeSlider.progress = (sb.volumeSlider.progress + 10).coerceAtMost(100)
            previewVolume()
        }

        sb.btnSave.setOnClickListener {
            val soundEnabled  = sb.switchSound.isChecked
            val vibEnabled    = sb.switchVibration.isChecked
            val volume        = sb.volumeSlider.progress

            // 1. Persist to Room DB (for Settings display)
            vm.setSoundVibration(
                vibrationEnabled = vibEnabled,
                soundEnabled     = soundEnabled,
                soundName        = selectedSound,
                soundVolume      = volume
            )
            // 2. Persist to SharedPreferences so ReminderAlarmReceiver /
            //    SoundPlayer can read the settings without Hilt/Room.
            requireContext().getSharedPreferences(
                com.example.watertracker.service.WaterSoundGenerator.PREFS_NAME,
                android.content.Context.MODE_PRIVATE
            ).edit()
                .putBoolean(com.example.watertracker.service.WaterSoundGenerator.KEY_ENABLED, soundEnabled)
                .putBoolean(com.example.watertracker.service.WaterSoundGenerator.KEY_VIBRATE, vibEnabled)
                .putString(com.example.watertracker.service.WaterSoundGenerator.KEY_NAME, selectedSound)
                .putInt(com.example.watertracker.service.WaterSoundGenerator.KEY_VOLUME, volume)
                .apply()
            // 3. Recreate the notification channel (now always silent — sound is
            //    played by SoundPlayer directly from ReminderAlarmReceiver).
            NotificationHelper.applyReminderChannel(
                requireContext(),
                soundEnabled = soundEnabled,
                vibrationEnabled = vibEnabled
            )
            dialog.dismiss()
        }
        dialog.show()
    }

    private fun showDayStartsAtPicker() {
        val current = vm.appSetting.value.dayStartsAt
        val h = current.substringBefore(":").toIntOrNull() ?: 0
        val m = current.substringAfter(":").toIntOrNull() ?: 0

        TimePickerDialog(requireContext(), { _, hour, minute ->
            vm.setDayStartsAt("%02d:%02d".format(hour, minute))
        }, h, m, true).show()
    }

    private fun showAchievementCalendar() {
        val dialog = Dialog(requireContext())
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        val db = DialogAchievementCalendarBinding.inflate(layoutInflater)
        dialog.setContentView(db.root)

        val achievedDates = vm.achievedDates.value
        val streak = vm.currentStreak.value
        db.tvStreakLabel.text = getString(R.string.st_streak_days, streak)

        val cal = Calendar.getInstance()
        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val monthFmt = SimpleDateFormat("MMMM yyyy", Locale.getDefault())

        fun buildMonth() {
            db.tvMonthYear.text = monthFmt.format(cal.time)
            db.calendarGrid.removeAllViews()

            val dayHeaders = listOf("Su", "Mo", "Tu", "We", "Th", "Fr", "Sa")
            db.rowDayHeaders.removeAllViews()
            dayHeaders.forEach { d ->
                val tv = TextView(requireContext()).apply {
                    text = d
                    gravity = Gravity.CENTER
                    textSize = 11f
                    setTextColor(Color.parseColor("#8C929C"))
                    layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
                }
                db.rowDayHeaders.addView(tv)
            }

            val firstOfMonth = cal.clone() as Calendar
            firstOfMonth.set(Calendar.DAY_OF_MONTH, 1)
            val startDow = firstOfMonth.get(Calendar.DAY_OF_WEEK) - 1 // 0=Sun
            val daysInMonth = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
            val today = fmt.format(Calendar.getInstance().time)

            val density = resources.displayMetrics.density
            val cellSize = (40 * density).toInt()
            val yearMonth = SimpleDateFormat("yyyy-MM", Locale.getDefault()).format(cal.time)

            repeat(startDow) {
                val spec = GridLayout.spec(GridLayout.UNDEFINED)
                val lp = GridLayout.LayoutParams(spec, spec).apply {
                    width = cellSize; height = cellSize
                }
                db.calendarGrid.addView(View(requireContext()), lp)
            }

            for (day in 1..daysInMonth) {
                val dateStr = "$yearMonth-%02d".format(day)
                val isAchieved = achievedDates.contains(dateStr)
                val isToday = dateStr == today

                val tv = TextView(requireContext()).apply {
                    text = day.toString()
                    gravity = Gravity.CENTER
                    textSize = 13f
                    setTextColor(when {
                        isAchieved -> Color.WHITE
                        isToday    -> Color.parseColor("#00B9CA")
                        else       -> Color.parseColor("#1A1A2E")
                    })
                    if (isAchieved) {
                        background = GradientDrawable().apply {
                            shape = GradientDrawable.OVAL
                            setColor(Color.parseColor("#00B9CA"))
                        }
                    } else if (isToday) {
                        background = GradientDrawable().apply {
                            shape = GradientDrawable.OVAL
                            setColor(Color.TRANSPARENT)
                            setStroke((1.5f * density).toInt(), Color.parseColor("#00B9CA"))
                        }
                    }
                }

                val spec = GridLayout.spec(GridLayout.UNDEFINED)
                val lp = GridLayout.LayoutParams(spec, spec).apply {
                    width = cellSize; height = cellSize
                    setMargins(2, 2, 2, 2)
                }
                db.calendarGrid.addView(tv, lp)
            }
        }

        buildMonth()

        db.btnPrevMonth.setOnClickListener {
            cal.add(Calendar.MONTH, -1)
            buildMonth()
        }
        db.btnNextMonth.setOnClickListener {
            cal.add(Calendar.MONTH, 1)
            buildMonth()
        }
        db.btnCloseCalendar.setOnClickListener { dialog.dismiss() }

        dialog.show()
        dialog.window?.setLayout(
            (resources.displayMetrics.widthPixels * 0.92).toInt(),
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
    }

    // ── Account / Sync ────────────────────────────────────────────────

    private fun updateAccountUi() {
        val email = accountPrefs.getString(PREF_EMAIL, null)
        if (email != null) {
            b.rowSyncLoggedOut.visibility = View.GONE
            b.rowSyncLoggedIn.visibility = View.VISIBLE
            val name = accountPrefs.getString(PREF_NAME, email.substringBefore("@"))
                ?: email.substringBefore("@")
            b.tvProfileName.text = name
            b.tvAvatarInitial.text = name.firstOrNull()?.uppercaseChar()?.toString() ?: "?"
            val lastSync = accountPrefs.getString(PREF_LAST_SYNC, null)
            b.tvLastSync.text = if (lastSync != null)
                getString(R.string.sync_last, lastSync)
            else
                getString(R.string.sync_never)
        } else {
            b.rowSyncLoggedOut.visibility = View.VISIBLE
            b.rowSyncLoggedIn.visibility = View.GONE
        }
    }

    private fun launchAccountPicker() {
        val am = AccountManager.get(requireContext())
        val accounts = am.getAccountsByType("com.google")
        if (accounts.isEmpty()) {
            android.widget.Toast.makeText(
                requireContext(), getString(R.string.sync_choose_account),
                android.widget.Toast.LENGTH_SHORT
            ).show()
            return
        }
        val names = accounts.map { it.name }.toTypedArray()
        androidx.appcompat.app.AlertDialog.Builder(requireContext())
            .setTitle(getString(R.string.sync_choose_account))
            .setItems(names) { _, which ->
                val email = accounts[which].name
                val displayName = email.substringBefore("@")
                    .replaceFirstChar { it.uppercaseChar() }
                accountPrefs.edit()
                    .putString(PREF_EMAIL, email)
                    .putString(PREF_NAME, displayName)
                    .remove(PREF_LAST_SYNC)
                    .apply()
                updateAccountUi()
            }
            .setNegativeButton(getString(R.string.st_cancel), null)
            .show()
    }

    private fun showAccountPopup() {
        val email = accountPrefs.getString(PREF_EMAIL, null) ?: return
        val popup = PopupMenu(requireContext(), b.rowProfileName)
        popup.menu.add(0, 0, 0, email).isEnabled = false
        popup.menu.add(0, 1, 1, getString(R.string.sync_log_out))
        popup.setOnMenuItemClickListener { item ->
            if (item.itemId == 1) logOut()
            true
        }
        popup.show()
    }

    private fun performSync() {
        val time = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
        accountPrefs.edit().putString(PREF_LAST_SYNC, time).apply()
        b.tvLastSync.text = getString(R.string.sync_last, time)
    }

    private fun logOut() {
        accountPrefs.edit()
            .remove(PREF_EMAIL)
            .remove(PREF_NAME)
            .remove(PREF_LAST_SYNC)
            .apply()
        updateAccountUi()
    }

    // ── Helpers ───────────────────────────────────────────────────────

    private fun setVersion() {
        try {
            val pInfo = requireContext().packageManager
                .getPackageInfo(requireContext().packageName, 0)
            b.tvVersion.text = pInfo.versionName ?: "1.0.0"
        } catch (e: Exception) {
            b.tvVersion.text = "1.0.0"
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _b = null
    }
}
