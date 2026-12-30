package de.derteufel.lib.slimadapter.diff

import androidx.recyclerview.widget.DiffUtil


class SlimDiffUtil(
    private val oldData: MutableList<*>?,
    private val newData: MutableList<*>?,
    private val diffCallback: Callback
) : DiffUtil.Callback() {
    override fun getOldListSize(): Int {
        return if (oldData == null) 0 else oldData.size
    }

    override fun getNewListSize(): Int {
        return if (newData == null) 0 else newData.size
    }

    override fun areItemsTheSame(oldItemPosition: Int, newItemPosition: Int): Boolean {
        return diffCallback.areItemsTheSame(
            oldData!!.get(oldItemPosition),
            newData!!.get(newItemPosition)
        )
    }

    override fun areContentsTheSame(oldItemPosition: Int, newItemPosition: Int): Boolean {
        return diffCallback.areContentsTheSame(
            oldData!!.get(oldItemPosition),
            newData!!.get(newItemPosition)
        )
    }

    interface Callback {
        fun areItemsTheSame(oldItem: Any?, newItem: Any?): Boolean

        fun areContentsTheSame(oldItem: Any?, newItem: Any?): Boolean
    }
}