package de.derteufel.lib.slimadapter

import androidx.recyclerview.widget.RecyclerView


abstract class AbstractSlimAdapter : RecyclerView.Adapter<SlimViewHolder<*>?>() {
    override fun onBindViewHolder(holder: SlimViewHolder<*>, position: Int) {
        bindHelper(holder, getItem(position))
    }

    private fun <T> bindHelper(holder: SlimViewHolder<T>, data: Any?) {
        holder.bind(data as T?)
    }

    protected abstract fun getItem(position: Int): Any?
}
