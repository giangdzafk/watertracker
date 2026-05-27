package com.example.watertracker.ui.today

import android.app.Dialog
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.PowerManager
import android.provider.Settings
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import androidx.fragment.app.DialogFragment
import com.example.watertracker.databinding.BottomSheetBatteryGuideBinding

/**
 * Full-screen guide that explains how to set "No restrictions" in battery
 * settings, then opens the system's battery optimisation screen.
 *
 * Matches the "Select No restrictions" design (screenshot 2 in spec).
 */
class BatteryGuideSheet : DialogFragment() {

    private var _binding: BottomSheetBatteryGuideBinding? = null
    private val binding get() = _binding!!

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Remove default dialog frame/background; let our layout fill the full screen
        setStyle(STYLE_NO_FRAME, android.R.style.Theme_Translucent_NoTitleBar_Fullscreen)
    }

    override fun onStart() {
        super.onStart()
        dialog?.window?.apply {
            setLayout(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = BottomSheetBatteryGuideBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnClose.setOnClickListener { dismiss() }

        binding.btnGoToSetting.setOnClickListener {
            openBatterySettings()
            dismiss()
        }
    }

    private fun openBatterySettings() {
        val pkg = requireContext().packageName
        val pm  = requireContext().getSystemService(PowerManager::class.java)

        if (pm != null && !pm.isIgnoringBatteryOptimizations(pkg)) {
            // Ask Android to whitelist this app from battery optimisation
            try {
                startActivity(Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS).apply {
                    data = Uri.parse("package:$pkg")
                })
                return
            } catch (_: Exception) { /* some ROMs block this intent */ }
        }

        // Fallback: open the app's detail page in Settings
        try {
            startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.fromParts("package", pkg, null)
            })
        } catch (_: Exception) {
            startActivity(Intent(Settings.ACTION_SETTINGS))
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        const val TAG = "BatteryGuideSheet"
    }
}
