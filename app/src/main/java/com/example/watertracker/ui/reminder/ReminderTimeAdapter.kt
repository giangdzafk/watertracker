package com.example.watertracker.ui.reminder

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.watertracker.databinding.ItemReminderTimeBinding

class ReminderTimeAdapter(
    private val onTimeEdit:   (StandardTime) -> Unit,
    private val onToggle:     (StandardTime, Boolean) -> Unit
) : ListAdapter<StandardTime, ReminderTimeAdapter.VH>(Diff) {

    inner class VH(private val b: ItemReminderTimeBinding) : RecyclerView.ViewHolder(b.root) {
        fun bind(item: StandardTime) {
            b.tvLabel.text = item.localizedLabel(b.root.context)
            b.tvTime.text  = item.toDisplayString()

            // Suppress listener before setting checked to avoid loop
            b.switchTime.setOnCheckedChangeListener(null)
            b.switchTime.isChecked = item.isEnabled

            b.switchTime.setOnCheckedChangeListener { _, checked ->
                onToggle(item, checked)
            }
            b.btnEdit.setOnClickListener { onTimeEdit(item) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val b = ItemReminderTimeBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(b)
    }

    override fun onBindViewHolder(holder: VH, position: Int) = holder.bind(getItem(position))

    companion object Diff : DiffUtil.ItemCallback<StandardTime>() {
        override fun areItemsTheSame(a: StandardTime, b: StandardTime) = a.id == b.id
        override fun areContentsTheSame(a: StandardTime, b: StandardTime) = a == b
    }
}
