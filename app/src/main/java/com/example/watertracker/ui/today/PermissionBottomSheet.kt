package com.example.watertracker.ui.today

import android.Manifest
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.contract.ActivityResultContracts
import com.example.watertracker.databinding.BottomSheetPermissionBinding
import com.google.android.material.bottomsheet.BottomSheetDialogFragment

/**
 * Two-step permission bottom sheet:
 * 1. Request POST_NOTIFICATIONS (Android 13+).
 * 2. After result → call [onPermissionHandled] with granted flag
 *    so the host can show [BatteryGuideSheet].
 */
class PermissionBottomSheet : BottomSheetDialogFragment() {

    private var _binding: BottomSheetPermissionBinding? = null
    private val binding get() = _binding!!

    /**
     * Called after the notification permission dialog is answered.
     * [granted] = true if POST_NOTIFICATIONS was granted (or API < 33).
     */
    var onPermissionHandled: ((granted: Boolean) -> Unit)? = null

    private val requestPermission =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            onPermissionHandled?.invoke(granted)
            dismiss()
        }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = BottomSheetPermissionBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnAllow.setOnClickListener {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                // Runtime permission required on Android 13+
                requestPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
            } else {
                // Pre-13: notifications need no runtime grant; treat as granted
                onPermissionHandled?.invoke(true)
                dismiss()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        const val TAG = "PermissionBottomSheet"
    }
}
