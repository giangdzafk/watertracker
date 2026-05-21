package com.example.watertracker.ui.onboarding.language

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.watertracker.databinding.ItemLanguageBinding

class LanguageAdapter(
    private val items: List<LanguageFragment.LanguageItem>,
    private var selectedCode: String,
    private val onSelect: (LanguageFragment.LanguageItem) -> Unit
) : RecyclerView.Adapter<LanguageAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: ItemLanguageBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        ViewHolder(ItemLanguageBinding.inflate(
            LayoutInflater.from(parent.context), parent, false))

    override fun getItemCount() = items.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]
        holder.binding.tvFlag.text = item.flag
        holder.binding.tvLanguageName.text = item.name

        // Cập nhật trạng thái selected — cả container lẫn radio icon
        val isSelected = item.code == selectedCode
        holder.binding.root.isSelected = isSelected
        holder.binding.radioBtn.isSelected = isSelected

        holder.binding.root.setOnClickListener {
            val previous = selectedCode
            selectedCode = item.code
            // Chỉ notify 2 item đổi — không redraw toàn bộ list
            notifyItemChanged(items.indexOfFirst { it.code == previous })
            notifyItemChanged(position)
            onSelect(item)
        }
    }
}