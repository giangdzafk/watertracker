package com.example.watertracker.ui.today

import android.app.Dialog
import android.os.Bundle
import android.view.View
import android.view.Window
import androidx.core.view.doOnLayout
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

        // Re-position percent label once layout dimensions are known
        binding.root.doOnLayout {
            updatePercentLabel(viewModel.percentage.value)
        }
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
        // 1. Tổng lượng nước hiển thị theo đơn vị đã chọn
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.displayAmount.collectLatest { (value, unit) ->
                binding.number.text = value
                binding.tvUnit.text = unit
            }
        }

        // 2. Percentage → cập nhật wave + label vị trí
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.percentage.collectLatest { pct ->
                // Map pct so wave bottom = btnDrink.bottom, wave top = btnSettings.top
                binding.waterLevelView.setWaterLevel(pctToMappedLevel(pct))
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

    /**
     * Tính vị trí pixel Y của đường sóng trong tọa độ màn hình.
     * pct=0   → waveY = đáy btnDrink
     * pct=100 → waveY = đỉnh btnSettings
     */
    private fun computeWaveY(pct: Float): Float {
        val minY = binding.btnDrink.y + binding.btnDrink.height   // bottom of btnDrink  (0%)
        val maxY = binding.btnSettings.y                           // top of btnSettings  (100%)
        return minY + (pct / 100f) * (maxY - minY)
        // maxY < minY nên khi pct tăng waveY giảm (sóng dâng lên)
    }

    /**
     * Chuyển pct thành giá trị level 0-1 cho WaterLevelView.
     * WaterLevelView vẽ toàn màn hình: level=0 → waveY=h (đáy), level=1 → waveY=0 (đỉnh).
     */
    private fun pctToMappedLevel(pct: Float): Float {
        val h = binding.waterLevelView.height.toFloat()
        if (h == 0f) return (pct / 100f).coerceIn(0f, 1.05f)
        return (1f - computeWaveY(pct) / h).coerceIn(0f, 1.05f)
    }

    private fun updatePercentLabel(pct: Float) {
        binding.tvCurrentPercent.text = "${pct.toInt()}%"

        if (binding.waterLevelView.height == 0) return

        val waveY   = computeWaveY(pct)
        val labelH  = binding.tvCurrentPercent.height.toFloat()
        val topBound    = binding.btnSettings.y                              // không vượt quá đỉnh
        val bottomBound = binding.btnDrink.y + binding.btnDrink.height - labelH  // không xuống quá đáy

        binding.tvCurrentPercent.y = (waveY - labelH / 2f).coerceIn(topBound, bottomBound)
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

    override fun onResume() {
        super.onResume()
        // Re-check actual permission status each time screen becomes visible
        // (e.g. after user returns from system Settings)
        viewModel.refreshReminderStatus()
    }

    /**
     * Bottom sheet xin quyền notification.
     * After result: refresh status + show battery guide if notifications were granted.
     */
    private fun showPermissionSheet() {
        val sheet = PermissionBottomSheet()
        sheet.onPermissionHandled = { granted ->
            viewModel.refreshReminderStatus()
            if (granted) {
                BatteryGuideSheet().show(childFragmentManager, BatteryGuideSheet.TAG)
            }
        }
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