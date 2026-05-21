package com.example.watertracker.ui.reminder

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.example.watertracker.databinding.BottomSheetReminderModeBinding
import com.google.android.material.bottomsheet.BottomSheetDialogFragment

class ReminderModeSheet(
    private val current: ReminderMode,
    private val onPick: (ReminderMode) -> Unit
) : BottomSheetDialogFragment() {

    private var _b: BottomSheetReminderModeBinding? = null
    private val b get() = _b!!

    override fun onCreateView(i: LayoutInflater, c: ViewGroup?, s: Bundle?): View {
        _b = BottomSheetReminderModeBinding.inflate(i, c, false)
        return b.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Highlight current selection
        val teal = Color.parseColor("#00B9CA")
        when (current) {
            ReminderMode.STANDARD -> { b.icStandardCheck.visibility = View.VISIBLE }
            ReminderMode.INTERVAL -> { b.icIntervalCheck.visibility = View.VISIBLE }
            ReminderMode.CUSTOM   -> { b.icCustomCheck.visibility   = View.VISIBLE }
        }

        b.rowStandard.setOnClickListener { pick(ReminderMode.STANDARD) }
        b.rowInterval.setOnClickListener { pick(ReminderMode.INTERVAL) }
        b.rowCustom.setOnClickListener   { pick(ReminderMode.CUSTOM)   }
    }

    private fun pick(mode: ReminderMode) {
        onPick(mode)
        dismiss()
    }

    override fun onDestroyView() { super.onDestroyView(); _b = null }

    companion object { const val TAG = "ReminderModeSheet" }
}
