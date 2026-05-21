package com.example.watertracker.ui.today

import android.app.Dialog
import android.os.Bundle
import android.view.View
import android.view.Window
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.watertracker.R
import com.example.watertracker.databinding.DialogCongratsBinding
import com.example.watertracker.databinding.FrTodayBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@AndroidEntryPoint
class TodayFragment : Fragment(R.layout.fr_today) {

    private val viewModel: TodayViewModel by viewModels()
    private var _binding: FrTodayBinding? = null
    private val binding get() = _binding!!

    private lateinit var quickAddAdapter: QuickAddAdapter

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FrTodayBinding.bind(view)

        setupQuickAddRecyclerView()
        observeState()
        setupClicks()
    }

    // ── Setup ─────────────────────────────────────────────────────────

    private fun setupQuickAddRecyclerView() {
        quickAddAdapter = QuickAddAdapter { amountMl ->
            viewModel.addWater(amountMl)
        }
        binding.rvQuickAdd.apply {
            layoutManager = LinearLayoutManager(
                requireContext(), LinearLayoutManager.HORIZONTAL, false
            )
            adapter = quickAddAdapter
        }
    }

    private fun setupClicks() {
        binding.btnDrink.setOnClickListener {
            findNavController().navigate(R.id.to_drink)
        }

        binding.btnSettings.setOnClickListener {
            findNavController().navigate(R.id.to_settings)
        }

        binding.tvReminderPermission.setOnClickListener {
            showPermissionSheet()
        }

        binding.btnEditReminderOff.setOnClickListener {
            findNavController().navigate(R.id.to_reminder)
        }

        binding.btnEditReminderActive.setOnClickListener {
            findNavController().navigate(R.id.to_reminder)
        }
    }

    // ── Observe ───────────────────────────────────────────────────────

    private fun observeState() {
        // 1. Tổng ml + Wave level
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.totalMl.collectLatest { ml ->
                binding.number.text = ml.toString()
            }
        }

        // 2. Percentage → cập nhật wave + label vị trí
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.percentage.collectLatest { pct ->
                val level = pct / 100f
                binding.waterLevelView.setWaterLevel(level)
                updatePercentLabel(pct)
                updateTopPercentLabel(pct)

                // Goal reached text
                binding.txtGreatjob.visibility =
                    if (pct >= 100f) View.VISIBLE else View.GONE
            }
        }

        // 3. Reminder status
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.reminderStatus.collectLatest { status ->
                updateReminderRow(status)
            }
        }

        // 4. Quick-add chips: update badge count
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.countPerPreset.collectLatest { countMap ->
                val items = viewModel.quickAddPresets.map { amount ->
                    QuickAddItem(amountMl = amount, count = countMap[amount] ?: 0)
                }
                quickAddAdapter.submitList(items)
            }
        }

        // 5. Empty state (0ml)
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.totalMl.collectLatest { ml ->
                val isEmpty = ml == 0
                binding.tvEmptyHint.visibility = if (isEmpty) View.VISIBLE else View.GONE
                binding.rvQuickAdd.visibility  = if (isEmpty) View.GONE  else View.VISIBLE
            }
        }

        // 6. One-shot events (dialog)
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.event.collect { event ->
                when (event) {
                    is TodayViewModel.TodayEvent.FirstDrink ->
                        showCongratsDialog(isGoal = false)
                    is TodayViewModel.TodayEvent.GoalReached ->
                        showCongratsDialog(isGoal = true)
                }
            }
        }
    }
    // ── UI helpers ────────────────────────────────────────────────────

    private fun updatePercentLabel(pct: Float) {
        binding.tvCurrentPercent.text = "${pct.toInt()}%"

        val viewHeight = binding.waterLevelView.height.toFloat()
        if (viewHeight == 0f) return

        val level = (pct / 100f).coerceIn(0f, 1.05f)
        // waveY = vị trí đường sóng tính từ trên xuống
        val waveY = viewHeight * (1f - level)

        // Đặt label TẠI đường sóng, dịch lên 1 nửa chiều cao label
        val labelH = binding.tvCurrentPercent.height.toFloat()
        val targetY = waveY - labelH / 2f

        binding.tvCurrentPercent.y = targetY.coerceIn(0f, viewHeight - labelH)
    }

    /**
     * Label "-100%" phía trên đổi thành "XX%" khi vượt 100%
     */
    private fun updateTopPercentLabel(pct: Float) {
        binding.tvTopPercent.text = if (pct >= 100f) "${pct.toInt()}%" else "-100%"
    }

    /**
     * Hiện đúng row reminder theo trạng thái
     */
    private fun updateReminderRow(status: TodayViewModel.ReminderStatus) {
        binding.tvReminderPermission.visibility = View.GONE
        binding.rowReminderOff.visibility       = View.GONE
        binding.rowReminderActive.visibility    = View.GONE
        binding.tvTimeLeft.visibility           = View.GONE

        when (status) {
            is TodayViewModel.ReminderStatus.PermissionNeeded ->
                binding.tvReminderPermission.visibility = View.VISIBLE

            is TodayViewModel.ReminderStatus.Off ->
                binding.rowReminderOff.visibility = View.VISIBLE

            is TodayViewModel.ReminderStatus.Active -> {
                binding.rowReminderActive.visibility = View.VISIBLE
                binding.reminder1.text = "Next Reminder: ${status.time}"
                binding.tvTimeLeft.visibility = View.VISIBLE
                binding.tvTimeLeft.text = "(${status.timeLeft})"
            }
        }
    }

    /**
     * Bottom sheet xin quyền notification
     */
    private fun showPermissionSheet() {
        val sheet = PermissionBottomSheet()
        sheet.onPermissionHandled = { viewModel.refreshReminderStatus() }
        sheet.show(childFragmentManager, PermissionBottomSheet.TAG)
    }

    /**
     * Dialog chúc mừng: uống đầu tiên hoặc đạt goal
     */
    private fun showCongratsDialog(isGoal: Boolean) {
        val dialog = Dialog(requireContext())
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        val db = DialogCongratsBinding.inflate(layoutInflater)
        dialog.setContentView(db.root)

        if (isGoal) {
            db.ivCongratsIcon.setImageResource(R.drawable.ic_trophy)
            db.tvCongratsMessage.text = "You've successfully achieved\nyour drink goal today!"
        } else {
            db.ivCongratsIcon.setImageResource(R.drawable.ic_first_drink)
            db.tvCongratsMessage.text = "You've completed your first\ndrink today!"
        }

        db.btnGreat.setOnClickListener { dialog.dismiss() }

        dialog.show()
        dialog.window?.setLayout(
            (resources.displayMetrics.widthPixels * 0.85).toInt(),
            android.view.WindowManager.LayoutParams.WRAP_CONTENT
        )
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}