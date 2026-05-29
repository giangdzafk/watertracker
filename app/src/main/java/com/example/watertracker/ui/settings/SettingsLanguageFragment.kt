package com.example.watertracker.ui.settings

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.watertracker.R
import com.example.watertracker.databinding.FrSettingsLanguageBinding
import com.example.watertracker.databinding.ItemLanguageBinding
import com.example.watertracker.util.LocaleHelper
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class SettingsLanguageFragment : Fragment(R.layout.fr_settings_language) {

    private val vm: SettingsViewModel by viewModels()
    private var _b: FrSettingsLanguageBinding? = null
    private val b get() = _b!!

    data class LangItem(val code: String, val flag: String, val name: String)

    private val languages = listOf(
        LangItem(LocaleHelper.LANG_SYSTEM, "🌐", "System default"),
        LangItem("en",  "🇬🇧", "English"),
        LangItem("fr",  "🇫🇷", "Français"),
        LangItem("it",  "🇮🇹", "Italiano"),
        LangItem("de",  "🇩🇪", "Deutsch"),
        LangItem("es",  "🇪🇸", "Español"),
        LangItem("pt",  "🇵🇹", "Português"),
        LangItem("ru",  "🇷🇺", "Русский"),
        LangItem("hi",  "🇮🇳", "हिन्दी"),
        LangItem("ar",  "🇸🇦", "عربي"),
        LangItem("id",  "🇮🇩", "Indonesia"),
        LangItem("vi",  "🇻🇳", "Tiếng Việt"),
        LangItem("zh",  "🇨🇳", "中文"),
        LangItem("ko",  "🇰🇷", "한국어")
    )

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _b = FrSettingsLanguageBinding.bind(view)

        val currentCode = LocaleHelper.getLanguage(requireContext())

        // Tapping a row only marks the pending selection; nothing is applied
        // until the user confirms with the Done button.
        var pendingCode = currentCode

        val adapter = LangAdapter(languages, currentCode) { item ->
            pendingCode = item.code
        }

        b.rvLanguages.layoutManager = LinearLayoutManager(requireContext())
        b.rvLanguages.adapter = adapter

        b.btnBack.setOnClickListener { findNavController().popBackStack() }

        b.btnDone.setOnClickListener {
            if (pendingCode == LocaleHelper.getLanguage(requireContext())) {
                findNavController().popBackStack()
                return@setOnClickListener
            }
            // 1. Persist to SharedPreferences (sync, read before next attachBaseContext)
            LocaleHelper.persist(requireContext(), pendingCode)
            // 2. Persist language code to DB
            vm.setLanguage(pendingCode)
            // 3. Apply locale to the running Activity resources
            LocaleHelper.applyImmediate(requireActivity(), pendingCode)
            // 4. Recreate Activity so all strings reload with the new locale
            requireActivity().recreate()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _b = null
    }

    // ── Inner adapter (reuses item_language.xml / ItemLanguageBinding) ─

    private inner class LangAdapter(
        private val items: List<LangItem>,
        private var selectedCode: String,
        private val onSelect: (LangItem) -> Unit
    ) : RecyclerView.Adapter<LangAdapter.VH>() {

        inner class VH(val b: ItemLanguageBinding) : RecyclerView.ViewHolder(b.root)

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
            VH(ItemLanguageBinding.inflate(LayoutInflater.from(parent.context), parent, false))

        override fun getItemCount() = items.size

        override fun onBindViewHolder(holder: VH, position: Int) {
            val item = items[position]
            holder.b.tvFlag.text = item.flag
            holder.b.tvLanguageName.text = item.name

            val isSelected = item.code == selectedCode
            holder.b.root.isSelected = isSelected
            holder.b.radioBtn.isSelected = isSelected

            holder.b.root.setOnClickListener {
                val prev = selectedCode
                selectedCode = item.code
                notifyItemChanged(items.indexOfFirst { it.code == prev })
                notifyItemChanged(position)
                onSelect(item)
            }
        }
    }
}
