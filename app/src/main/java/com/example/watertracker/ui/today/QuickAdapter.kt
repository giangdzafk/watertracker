package com.example.watertracker.ui.today

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.watertracker.databinding.ItemQuickAddBinding

data class QuickAddItem(
    val amountMl: Int,
    val count: Int = 0
)

class QuickAddAdapter(
    private val onItemClick: (amountMl: Int) -> Unit
) : ListAdapter<QuickAddItem, QuickAddAdapter.ViewHolder>(DIFF) {

    inner class ViewHolder(
        private val binding: ItemQuickAddBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: QuickAddItem) {
            binding.tvAmount.text = "+${item.amountMl} ml"

            // Badge: hiện khi count > 0
            if (item.count > 0) {
                binding.tvBadge.visibility = View.VISIBLE
                binding.tvBadge.text = item.count.toString()
            } else {
                binding.tvBadge.visibility = View.GONE
            }

            binding.root.setOnClickListener { onItemClick(item.amountMl) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemQuickAddBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    companion object {
        val DIFF = object : DiffUtil.ItemCallback<QuickAddItem>() {
            override fun areItemsTheSame(a: QuickAddItem, b: QuickAddItem) =
                a.amountMl == b.amountMl

            override fun areContentsTheSame(a: QuickAddItem, b: QuickAddItem) =
                a == b
        }
    }
}