package cc.martincao.yuri.ui.main

import android.util.TypedValue
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.annotation.AttrRes
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import cc.martincao.yuri.databinding.ViewEventItemBinding
import cc.martincao.yuri.model.Event
import cc.martincao.yuri.R

class EventAdapter(
    private val onItemClick: (Event) -> Unit,
    private val onItemLongPress: (Event, View) -> Unit
) : ListAdapter<Event, EventAdapter.EventViewHolder>(EventDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): EventViewHolder {
        val binding = ViewEventItemBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return EventViewHolder(binding, onItemClick, onItemLongPress)
    }

    override fun onBindViewHolder(holder: EventViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class EventViewHolder(
        private val binding: ViewEventItemBinding,
        private val onItemClick: (Event) -> Unit,
        private val onItemLongPress: (Event, View) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {
        private val dayLabel: TextView by lazy {
            val resources = binding.root.resources
            val context = binding.root.context
            val viewId = resources.getIdentifier("textview_event_day", "id", context.packageName)
            binding.root.findViewById<TextView>(viewId)
        }

        @Suppress("SetTextI18n")
        fun bind(event: Event) {
            binding.textviewEventTitle.text = event.title
            val days = event.hasDaysToNow()
            if (days == 0) {
                binding.textviewEventCount.text = "Today"
                dayLabel.visibility = View.GONE
            } else {
                binding.textviewEventCount.text = days.toString()
                dayLabel.visibility = View.VISIBLE
            }
            binding.cardEventIcon.setImageResource(event.iconResId)
            val color = resolveCardColor(binding.root, event.colorIndex)
            binding.root.setCardBackgroundColor(color)
            binding.root.setOnClickListener {
                onItemClick(event)
            }
            binding.root.setOnLongClickListener {
                onItemLongPress(event, binding.root)
                true
            }
        }
    }

    private class EventDiffCallback : DiffUtil.ItemCallback<Event>() {
        override fun areItemsTheSame(oldItem: Event, newItem: Event): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Event, newItem: Event): Boolean {
            return oldItem == newItem
        }
    }

    companion object {
        private fun resolveCardColor(view: View, colorIndex: Int): Int {
            val attr = colorAttrForIndex(colorIndex)
            val typedValue = TypedValue()
            val theme = view.context.theme
            val resolved = theme.resolveAttribute(attr, typedValue, true)
            if (!resolved) {
                return ContextCompat.getColor(view.context, android.R.color.transparent)
            }
            return if (typedValue.resourceId != 0) {
                ContextCompat.getColor(view.context, typedValue.resourceId)
            } else {
                typedValue.data
            }
        }

        @AttrRes
        private fun colorAttrForIndex(colorIndex: Int): Int {
            return when (colorIndex) {
                2 -> R.attr.cardViewColor2
                3 -> R.attr.cardViewColor3
                else -> R.attr.cardViewColor1
            }
        }
    }
}