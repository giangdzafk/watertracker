package com.example.watertracker.ui.today

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.contract.ActivityResultContracts
import com.example.watertracker.databinding.BottomSheetPermissionBinding
import com.google.android.material.bottomsheet.BottomSheetDialogFragment

class PermissionBottomSheet : BottomSheetDialogFragment() {

    private var _binding: BottomSheetPermissionBinding? = null
    private val binding get() = _binding!!

    /** Called after the user grants or explicitly dismisses permission. */
    var onPermissionHandled: (() -> Unit)? = null

    private val requestPermission =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            onPermissionHandled?.invoke()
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
                requestPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
            } else {
                // Pre-13: open app settings so user can enable notifications
                val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                    data = Uri.fromParts("package", requireContext().packageName, null)
                }
                startActivity(intent)
                onPermissionHandled?.invoke()
                dismiss()
            }
        }

        binding.tvNotNow.setOnClickListener { dismiss() }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        const val TAG = "PermissionBottomSheet"
    }
}
