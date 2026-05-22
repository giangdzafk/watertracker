package com.example.watertracker.ui.onboarding.language

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.watertracker.R
import com.example.watertracker.databinding.FragmentLanguageBinding
import com.example.watertracker.ui.onboarding.boarding.OnboardingViewModel
import com.example.watertracker.util.LocaleHelper
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class LanguageFragment : Fragment(R.layout.fragment_language) {

    private val viewModel: OnboardingViewModel by activityViewModels()
    private var _binding: FragmentLanguageBinding? = null
    private val binding get() = _binding!!

    data class LanguageItem(val code: String, val flag: String, val name: String)

    private val languages = listOf(
        LanguageItem(LocaleHelper.LANG_SYSTEM, "🌐", "System default"),
        LanguageItem("en",     "🇬🇧", "English"),
        LanguageItem("fr",     "🇫🇷", "Français"),
        LanguageItem("it",     "🇮🇹", "Italiano"),
        LanguageItem("de",     "🇩🇪", "Deutsch"),
        LanguageItem("es",     "🇪🇸", "Español"),
        LanguageItem("pt",     "🇵🇹", "Português"),
        LanguageItem("ru",     "🇷🇺", "Русский"),
        LanguageItem("hi",     "🇮🇳", "हिन्दी"),
        LanguageItem("ar",     "🇸🇦", "عربي"),
        LanguageItem("id",     "🇮🇩", "Indonesia"),
        LanguageItem("vi",     "🇻🇳", "Tiếng Việt"),
        LanguageItem("zh",     "🇨🇳", "中文"),
        LanguageItem("ko",     "🇰🇷", "한국어")
    )

    private var selectedCode: String = LocaleHelper.LANG_SYSTEM
    private lateinit var adapter: LanguageAdapter

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentLanguageBinding.bind(view)

        selectedCode = viewModel.language.ifEmpty { LocaleHelper.LANG_SYSTEM }

        adapter = LanguageAdapter(languages, selectedCode) { selected ->
            selectedCode = selected.code
            updateConfirmButton(true)
        }

        binding.rvLanguages.layoutManager = LinearLayoutManager(context)
        binding.rvLanguages.adapter = adapter

        // Confirm button ban đầu grayed out nếu chưa chọn
        updateConfirmButton(selectedCode.isNotEmpty())

        binding.btnConfirm.setOnClickListener {
            viewModel.language = selectedCode
            LocaleHelper.persist(requireContext(), selectedCode)
            // Apply immediately so subsequent onboarding screens use the chosen language
            LocaleHelper.applyImmediate(requireActivity(), selectedCode)
            findNavController().navigate(R.id.to_welcome)
        }
    }

    private fun updateConfirmButton(active: Boolean) {
        binding.btnConfirm.isSelected = active   // drawable bg_confirm_button sẽ đổi màu
    }

    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}