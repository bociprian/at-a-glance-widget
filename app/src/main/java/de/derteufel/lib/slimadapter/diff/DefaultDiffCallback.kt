package de.derteufel.lib.slimadapter.diff

open class DefaultDiffCallback : SlimDiffUtil.Callback {
    override fun areItemsTheSame(oldItem: Any?, newItem: Any?): Boolean {
        return oldItem == newItem
    }

    override fun areContentsTheSame(oldItem: Any?, newItem: Any?): Boolean {
        return true
    }
}