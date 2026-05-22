package com.example.watertracker.ui.settings

import android.app.TimePickerDialog
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.text.InputType
import android.view.View
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.TextView
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.watertracker.R
import com.example.watertracker.databinding.FrSettingsBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@AndroidEntryPoint
class SettingsFragment : Fragment(R.layout.fr_settings) {

    private val vm: SettingsViewModel by viewModels()
    private var _b: FrSettingsBinding? = null
    private val b get() = _b!!

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _b = FrSettingsBinding.bind(view)

        setupClicks()
        observe()
        setVersion()
    }

    // ── Clicks ────────────────────────────────────────────────────────

    private fun setupClicks() {
        b.btnBack.setOnClickListener { findNavController().popBackStack() }

        // Personalize
        b.rowReminders.setOnClickListener {
            findNavController().navigate(R.id.to_reminder_from_settings)
        }

        b.rowDailyGoal.setOnClickListener { showDailyGoalDialog() }

        b.rowGenderWeight.setOnClickListener { showGenderWeightDialog() }

        // App Settings
        b.rowLanguage.setOnClickListener { showLanguageDialog() }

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
            vm.appSetting.collectLatest { setting ->
                b.tvLanguageValue.text = vm.languageDisplayName(setting.language)
                b.tvVolumeUnitValue.text = setting.volumeUnit
                b.tvTimeFormatValue.text = vm.timeFormatDisplayName(setting.timeFormat)
                b.tvFirstDayValue.text = vm.firstDayDisplayName(setting.firstDayOfWeek)
                b.tvDayStartsAtValue.text = setting.dayStartsAt
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            vm.userProfile.collectLatest { profile ->
                val setting = vm.appSetting.value
                val genderStr = vm.genderDisplayName(profile.gender)
                val weightStr = vm.weightDisplay(profile, setting.weightUnit)
                b.tvGenderWeightValue.text = if (profile.gender.isEmpty()) "Not set"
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
            hint = "e.g. 2000"
        }
        val container = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.VERTICAL
            val pad = (20 * resources.displayMetrics.density).toInt()
            setPadding(pad, pad / 2, pad, 0)
            addView(editText)
        }

        androidx.appcompat.app.AlertDialog.Builder(requireContext())
            .setTitle("Daily Goal (ml)")
            .setView(container)
            .setPositiveButton("Save") { _, _ ->
                val ml = editText.text.toString().toIntOrNull()
                if (ml != null && ml in 500..5000) {
                    vm.setCustomGoal(ml)
                }
            }
            .setNeutralButton("Reset to recommended") { _, _ ->
                vm.clearCustomGoal()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showGenderWeightDialog() {
        val profile = vm.userProfile.value
        val setting = vm.appSetting.value

        val genders = arrayOf("Male", "Female", "Pregnant", "Breastfeeding")
        val genderKeys = arrayOf("male", "female", "pregnant", "breastfeeding")
        val currentGenderIdx = genderKeys.indexOfFirst {
            it.equals(profile.gender, ignoreCase = true)
        }.coerceAtLeast(0)

        val weightInUnit = if (setting.weightUnit == "lbs") {
            if (profile.weight > 0f) "%.1f".format(profile.weight * 2.20462f) else ""
        } else {
            if (profile.weight > 0f) "%.1f".format(profile.weight) else ""
        }

        // Build a simple dialog with gender radio + weight input
        val dialogView = layoutInflater.inflate(android.R.layout.activity_list_item, null)

        // Use AlertDialog with single choice for gender first, then weight
        var selectedGenderIdx = currentGenderIdx

        val radioGroup = RadioGroup(requireContext()).apply {
            orientation = RadioGroup.VERTICAL
            genders.forEachIndexed { i, label ->
                addView(RadioButton(requireContext()).apply {
                    text = label
                    id = i
                    isChecked = i == currentGenderIdx
                })
            }
        }

        val weightLabel = TextView(requireContext()).apply {
            text = "Weight (${setting.weightUnit})"
            textSize = 14f
            setTextColor(0xFF1A1A2E.toInt())
        }

        val weightInput = EditText(requireContext()).apply {
            inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL
            setText(weightInUnit)
            hint = "e.g. 65"
        }

        val container = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.VERTICAL
            val pad = (20 * resources.displayMetrics.density).toInt()
            val half = pad / 2
            setPadding(pad, half, pad, 0)
            addView(radioGroup)
            addView(weightLabel.also {
                val lp = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
                lp.topMargin = half
                it.layoutParams = lp
            })
            addView(weightInput)
        }

        radioGroup.setOnCheckedChangeListener { _, id -> selectedGenderIdx = id }

        androidx.appcompat.app.AlertDialog.Builder(requireContext())
            .setTitle("Gender & Weight")
            .setView(container)
            .setPositiveButton("Save") { _, _ ->
                val genderKey = genderKeys.getOrElse(selectedGenderIdx) { "male" }
                val rawWeight = weightInput.text.toString().toFloatOrNull() ?: 0f
                val weightKg = if (setting.weightUnit == "lbs") rawWeight / 2.20462f else rawWeight
                vm.setGenderWeight(genderKey, weightKg)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showLanguageDialog() {
        // Language names always shown in their native script (regardless of current locale)
        val displayNames = arrayOf("English", "Tiếng Việt")
        val langCodes    = arrayOf("en",       "vi")

        // Detect current active locale from AppCompatDelegate (source of truth)
        val activeLang = AppCompatDelegate.getApplicationLocales()
            .toLanguageTags()
            .split(",").firstOrNull()
            ?.substringBefore("-")
            ?.trim()
            ?.ifEmpty { "en" }
            ?: run {
                // Fallback: read from DB
                vm.appSetting.value.language.ifEmpty { "en" }
            }

        val selected = langCodes.indexOfFirst { it == activeLang }.coerceAtLeast(0)

        androidx.appcompat.app.AlertDialog.Builder(requireContext())
            .setTitle("Language / Ngôn ngữ")
            .setSingleChoiceItems(displayNames, selected) { dialog, which ->
                val chosenCode = langCodes[which]
                // 1. Persist to DB
                vm.setLanguage(chosenCode)
                // 2. Apply locale — AppCompat persists this and recreates Activity automatically
                AppCompatDelegate.setApplicationLocales(
                    LocaleListCompat.forLanguageTags(chosenCode)
                )
                dialog.dismiss()
            }
            .setNegativeButton("Cancel / Huỷ", null)
            .show()
    }

    private fun showVolumeUnitDialog() {
        val current = vm.appSetting.value.volumeUnit
        val items = arrayOf("ml", "oz (fl oz)")
        val keys = arrayOf("ml", "oz")
        val selected = keys.indexOfFirst { it == current }.coerceAtLeast(0)

        androidx.appcompat.app.AlertDialog.Builder(requireContext())
            .setTitle("Volume Unit")
            .setSingleChoiceItems(items, selected) { dialog, which ->
                vm.setVolumeUnit(keys[which])
                dialog.dismiss()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showTimeFormatDialog() {
        val current = vm.appSetting.value.timeFormat
        val items = arrayOf("System default", "12-hour", "24-hour")
        val keys = arrayOf("system", "12h", "24h")
        val selected = keys.indexOfFirst { it == current }.coerceAtLeast(0)

        androidx.appcompat.app.AlertDialog.Builder(requireContext())
            .setTitle("Time Format")
            .setSingleChoiceItems(items, selected) { dialog, which ->
                vm.setTimeFormat(keys[which])
                dialog.dismiss()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showFirstDayOfWeekDialog() {
        val current = vm.appSetting.value.firstDayOfWeek
        val items = arrayOf("Sunday", "Monday", "Saturday")
        val days = intArrayOf(1, 2, 7)
        val selected = days.indexOfFirst { it == current }.coerceAtLeast(0)

        androidx.appcompat.app.AlertDialog.Builder(requireContext())
            .setTitle("First Day of Week")
            .setSingleChoiceItems(items, selected) { dialog, which ->
                vm.setFirstDayOfWeek(days[which])
                dialog.dismiss()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showDayStartsAtPicker() {
        val current = vm.appSetting.value.dayStartsAt
        val h = current.substringBefore(":").toIntOrNull() ?: 0
        val m = current.substringAfter(":").toIntOrNull() ?: 0

        TimePickerDialog(requireContext(), { _, hour, minute ->
            vm.setDayStartsAt("%02d:%02d".format(hour, minute))
        }, h, m, true).show()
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
