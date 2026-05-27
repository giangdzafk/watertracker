package com.example.watertracker.ui.today

import android.app.AlertDialog
import android.os.Bundle
import android.text.Spannable
import android.text.SpannableString
import android.text.style.ForegroundColorSpan
import android.view.View
import android.widget.EditText
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.example.watertracker.R
import com.example.watertracker.databinding.FrDrinkBinding
import com.example.watertracker.databinding.DialogCupSizesBinding
import com.example.watertracker.databinding.DialogRecentBinding
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class DrinkFragment : Fragment(R.layout.fr_drink) {

    private val viewModel: TodayViewModel by viewModels()
    private var _binding: FrDrinkBinding? = null
    private val binding get() = _binding!!

    // Max ml tương ứng với container đầy 100%
    private val MAX_ML = 500
    private val MIN_ML = 10

    private var currentMl = 200

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FrDrinkBinding.bind(view)

        setupTipBanner()
        setupTutorial()
        setupContainerDrag()
        setupClicks()

        updateMlDisplay(currentMl)
    }

    // ── Setup ─────────────────────────────────────────────────────────

    /** Tô màu "200-300ml of water" trong banner */
    private fun setupTipBanner() {
        val fullText = "Drink 200-300ml of water per time to stay hydrated."
        val spannable = SpannableString(fullText)
        val start = fullText.indexOf("200-300ml of water")
        val end   = start + "200-300ml of water".length
        spannable.setSpan(
            ForegroundColorSpan(0xFF00B9CA.toInt()),
            start, end, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
        )
        binding.tvTip.text = spannable
    }

    /** Hiện tutorial hint lần đầu dùng */
    private fun setupTutorial() {
        val prefs = requireContext().getSharedPreferences("app_prefs", 0)
        val isFirstTime = prefs.getBoolean("drink_tutorial_shown", true)
        if (isFirstTime) {
            binding.tvTutorial.visibility = View.VISIBLE
            // Ẩn sau khi user chạm container
            binding.drinkContainerView.setOnTouchListener { v, event ->
                binding.tvTutorial.visibility = View.GONE
                prefs.edit().putBoolean("drink_tutorial_shown", false).apply()
                v.onTouchEvent(event)  // pass event về ContainerView
                false
            }
        }
    }

    /** Kéo container → cập nhật ml */
    private fun setupContainerDrag() {
        // Set level ban đầu (200ml / 500ml = 40%)
        binding.drinkContainerView.setLevel(currentMl.toFloat() / MAX_ML)

        binding.drinkContainerView.onLevelChanged = { level ->
            val ml = (level * MAX_ML).toInt().coerceIn(MIN_ML, MAX_ML)
            currentMl = ml
            updateMlDisplay(ml)
        }
    }

    private fun setupClicks() {
        // X close
        binding.btnClose.setOnClickListener {
            findNavController().popBackStack()
        }

        // Pencil — nhập tay
        binding.btnEditAmount.setOnClickListener {
            showEditAmountDialog()
        }

        // Glass icon → Common Cup Sizes popup (200 / 400 / 600 ml)
        binding.btnCupSizes.setOnClickListener {
            showCupSizesDialog()
        }

        // Clock icon → Recent drinks popup (last 2 logs today)
        binding.btnRecent.setOnClickListener {
            showRecentDialog()
        }

        // DRINK confirm
        binding.btnDrinkConfirm.setOnClickListener {
            if (currentMl in MIN_ML..MAX_ML) {
                viewModel.addWater(currentMl)
                findNavController().popBackStack()
            }
        }
    }

    // ── UI update ─────────────────────────────────────────────────────

    private fun updateMlDisplay(ml: Int) {
        binding.tvMlAmount.text = ml.toString()

        // Cập nhật container level
        binding.drinkContainerView.setLevel(ml.toFloat() / MAX_ML)

        // Warning ngoài range
        val isOutOfRange = ml < MIN_ML || ml > MAX_ML
        binding.tvWarning.visibility = if (isOutOfRange) View.VISIBLE else View.GONE
        binding.btnDrinkConfirm.isEnabled = !isOutOfRange
    }

    // ── Dialogs ───────────────────────────────────────────────────────

    /** Dialog nhập ml bằng tay */
    private fun showEditAmountDialog() {
        val editText = EditText(requireContext()).apply {
            inputType = android.text.InputType.TYPE_CLASS_NUMBER
            setText(currentMl.toString())
            setSelection(text.length)
        }

        AlertDialog.Builder(requireContext())
            .setTitle("Enter amount (ml)")
            .setView(editText)
            .setPositiveButton("OK") { _, _ ->
                val input = editText.text.toString().toIntOrNull()
                if (input != null) {
                    currentMl = input.coerceIn(MIN_ML, MAX_ML)
                    updateMlDisplay(currentMl)
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    /**
     * Popup "Cup Size" — 3 preset sizes: 200 ml, 400 ml, 600 ml.
     * Layout: dialog_cup_sizes.xml
     */
    private fun showCupSizesDialog() {
        val dialog = android.app.Dialog(requireContext())
        dialog.requestWindowFeature(android.view.Window.FEATURE_NO_TITLE)
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        val db = DialogCupSizesBinding.inflate(layoutInflater)
        dialog.setContentView(db.root)

        fun pick(ml: Int) {
            currentMl = ml.coerceIn(MIN_ML, MAX_ML)
            updateMlDisplay(currentMl)
            dialog.dismiss()
        }

        db.cardCup200.setOnClickListener { pick(200) }
        db.cardCup400.setOnClickListener { pick(400) }
        db.cardCup600.setOnClickListener { pick(500) }
        db.btnClose.setOnClickListener { dialog.dismiss() }

        dialog.show()
        dialog.window?.setLayout(
            (resources.displayMetrics.widthPixels * 0.85).toInt(),
            android.view.WindowManager.LayoutParams.WRAP_CONTENT
        )
    }

    /**
     * Popup "Recent" — last 2 water amounts consumed today.
     * Layout: dialog_recent.xml
     */
    private fun showRecentDialog() {
        val recentAmounts = viewModel.recentTodayMls.value
        if (recentAmounts.isEmpty()) return  // nothing recorded today → skip

        val dialog = android.app.Dialog(requireContext())
        dialog.requestWindowFeature(android.view.Window.FEATURE_NO_TITLE)
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        val db = DialogRecentBinding.inflate(layoutInflater)
        dialog.setContentView(db.root)

        // Card 1 — always shown
        db.tvAmount1.text = "+${recentAmounts[0]} ml"
        db.cardRecent1.setOnClickListener {
            currentMl = recentAmounts[0].coerceIn(MIN_ML, MAX_ML)
            updateMlDisplay(currentMl)
            dialog.dismiss()
        }

        // Card 2 — shown only when a second log exists
        if (recentAmounts.size >= 2) {
            db.tvAmount2.text = "+${recentAmounts[1]} ml"
            db.cardRecent2.visibility = View.VISIBLE
            db.cardRecent2.setOnClickListener {
                currentMl = recentAmounts[1].coerceIn(MIN_ML, MAX_ML)
                updateMlDisplay(currentMl)
                dialog.dismiss()
            }
        } else {
            db.cardRecent2.visibility = View.GONE
        }

        db.btnClose.setOnClickListener { dialog.dismiss() }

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