package de.derteufel.lib.slimadapter

import android.util.SparseArray
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import de.derteufel.lib.slimadapter.viewinjector.DefaultViewInjector
import de.derteufel.lib.slimadapter.viewinjector.IViewInjector


abstract class SlimViewHolder<D>(itemView: View) : RecyclerView.ViewHolder(itemView) {
    private val viewMap: SparseArray<View?>

    private var injector: IViewInjector<*>? = null

    constructor(
        parent: ViewGroup,
        itemLayoutRes: Int
    ) : this(LayoutInflater.from(parent.getContext()).inflate(itemLayoutRes, parent, false))

    init {
        viewMap = SparseArray<View?>()
    }

    fun bind(data: D?) {
        if (injector == null) {
            injector = DefaultViewInjector(this)
        }
        onBind(data, injector)
    }

    protected abstract fun onBind(data: D?, injector: IViewInjector<*>?)

    fun <T : View?> id(id: Int): T? {
        var view = viewMap.get(id)
        if (view == null) {
            view = itemView.findViewById<View?>(id)
            viewMap.put(id, view)
        }
        return view as T?
    }
}
