package de.derteufel.lib.slimadapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import de.derteufel.lib.slimadapter.diff.SlimDiffUtil
import de.derteufel.lib.slimadapter.viewinjector.IViewInjector

class SlimAdapterEx protected constructor() : SlimAdapter() {
    private val headerItems: MutableList<SlimExViewHolder?>
    private val footerItems: MutableList<SlimExViewHolder?>


    private var emptyView: View? = null


    init {
        headerItems = ArrayList<SlimExViewHolder?>()
        footerItems = ArrayList<SlimExViewHolder?>()
    }

    fun addHeader(view: View): SlimAdapterEx {
        val params = ViewGroup.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
        view.setLayoutParams(params)
        headerItems.add(SlimExViewHolder(view))
        notifyDataSetChanged()
        return this
    }

    fun addFooter(view: View): SlimAdapterEx {
        val params = ViewGroup.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
        view.setLayoutParams(params)
        footerItems.add(SlimExViewHolder(view))
        notifyDataSetChanged()
        return this
    }

    fun addHeader(context: Context?, layoutRes: Int): SlimAdapterEx {
        return addHeader(LayoutInflater.from(context).inflate(layoutRes, null))
    }

    fun addFooter(context: Context?, layoutRes: Int): SlimAdapterEx {
        return addFooter(LayoutInflater.from(context).inflate(layoutRes, null))
    }

    fun enableEmptyView(context: Context?, layoutRes: Int): SlimAdapterEx {
        return enableEmptyView(LayoutInflater.from(context).inflate(layoutRes, null))
    }

    fun enableEmptyView(emptyView: View): SlimAdapterEx {
        val params = ViewGroup.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT
        )
        emptyView.setLayoutParams(params)
        this.emptyView = emptyView
        return this
    }


    private fun getExItem(position: Int): Any? {
        var position = position
        if (position < headerItems.size) {
            return headerItems.get(position)
        } else {
            position -= headerItems.size
            if (position < footerItems.size) {
                return footerItems.get(position)
                //            } else {
//                return moreLoader;
            }
        }
        return null
    }


    override fun getItemViewType(position: Int): Int {
        var position = position
        if (emptyView != null && (super.data == null || super.data!!.size == 0)) {
            return TYPE_EMPTY
        }
        if (position < headerItems.size) {
            return TYPE_EX - position
        } else {
            position -= headerItems.size
            if (position < super.getItemCount()) {
                return super.getItemViewType(position)
            } else {
                position -= super.getItemCount()
                if (position < footerItems.size) {
                    return TYPE_EX - position - headerItems.size
                } else {
                    return TYPE_EX - headerItems.size - footerItems.size
                }
            }
        }
    }

    public override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SlimViewHolder<*> {
        val viewHolder: SlimViewHolder<*>
        if (viewType == TYPE_EMPTY) {
            viewHolder = SlimExViewHolder(emptyView!!)
        } else if (viewType <= TYPE_EX) {
            val item = getExItem(TYPE_EX - viewType)
            viewHolder = item as SlimViewHolder<*>
        } else {
            viewHolder = super.onCreateViewHolder(parent, viewType)
        }
        return viewHolder
    }

    public override fun getItemCount(): Int {
        if (emptyView != null && (data == null || data!!.size == 0)) {
            return 1
        }
        return footerItems.size + headerItems.size + super.getItemCount()
    }

    override fun getItem(position: Int): Any? {
        var position = position
        if (emptyView != null && (data == null || data!!.size == 0) && position == 0) {
            return emptyView
        }
        if (position < headerItems.size) {
            return headerItems.get(position)
        } else {
            position -= headerItems.size
            if (position < super.getItemCount()) {
                return super.getItem(position)
            } else {
                position -= super.getItemCount()
                if (position < footerItems.size) {
                    return footerItems.get(position)
                } else {
                    return null
                }
            }
        }
    }

    override fun enableDiff(): SlimAdapterEx {
        return super.enableDiff() as SlimAdapterEx
    }

    override fun enableDiff(diffCallback: SlimDiffUtil.Callback?): SlimAdapterEx {
        return super.enableDiff(diffCallback) as SlimAdapterEx
    }

    override fun registerDefault(
        layoutRes: Int,
        slimInjector: SlimInjector<Any?>
    ): SlimAdapterEx {
        return super.registerDefault(layoutRes, slimInjector) as SlimAdapterEx
    }

    override fun <T> register(
        layoutRes: Int,
        slimInjector: SlimInjector<T?>
    ): SlimAdapterEx {
        return super.register<T?>(layoutRes, slimInjector) as SlimAdapterEx
    }

    override fun attachTo(vararg recyclerViews: RecyclerView): SlimAdapterEx {
        return super.attachTo(*recyclerViews) as SlimAdapterEx
    }

    private class SlimExViewHolder(itemView: View) : SlimViewHolder<Any?>(itemView) {
        override fun onBind(data: Any?, injector: IViewInjector<*>?) {
        }
    }

    companion object {
        private val TYPE_EX = -100
        private val TYPE_EMPTY = -90
        private const val WHAT_NOTIFY_DATA_SET_CHANGED = 1
        private val TYPE_LOAD_MORE = -10

        // Add this method to allow SlimAdapterEx.create()
        fun create(): SlimAdapterEx {
            return SlimAdapterEx()
        }

        // Keep your generic creator if you need it
        fun <T : SlimAdapter?> create(clazz: Class<T?>): T? {
            return try {
                clazz.newInstance()
            } catch (e: Exception) {
                e.printStackTrace()
                null
            }
        }
    }
}