package de.derteufel.lib.slimadapter

import android.os.Handler
import android.os.Looper
import android.os.Message
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import de.derteufel.lib.slimadapter.diff.DefaultDiffCallback
import de.derteufel.lib.slimadapter.diff.SlimDiffUtil
import de.derteufel.lib.slimadapter.ex.loadmore.SlimExLoadMoreViewHolder
import de.derteufel.lib.slimadapter.ex.loadmore.SlimMoreLoader
import de.derteufel.lib.slimadapter.viewinjector.IViewInjector
import java.lang.reflect.ParameterizedType
import java.lang.reflect.Type

/**
 * Created by linshuaibin on 10/02/2017.
 */
open class SlimAdapter protected constructor() : AbstractSlimAdapter() {
    private var moreLoader: SlimMoreLoader? = null

    var data: MutableList<*>? = null
        private set

    private val uiHandler: Handler = object : Handler(Looper.getMainLooper()) {
        override fun dispatchMessage(msg: Message) {
            when (msg.what) {
                WHAT_NOTIFY_DATA_SET_CHANGED -> notifyDataSetChanged()
            }
            super.dispatchMessage(msg)
        }
    }

    fun updateData(data: MutableList<*>?): SlimAdapter {
        if (moreLoader != null) {
            moreLoader!!.reset()
        }
        if (diffCallback == null || this.itemCount == 0 || data == null || data.size == 0) {
            this.data = data
            if (Looper.myLooper() == Looper.getMainLooper()) {
                notifyDataSetChanged()
            } else {
                uiHandler.removeMessages(WHAT_NOTIFY_DATA_SET_CHANGED)
                uiHandler.sendEmptyMessage(WHAT_NOTIFY_DATA_SET_CHANGED)
            }
        } else {
            val diffResult = DiffUtil.calculateDiff(SlimDiffUtil(this.data, data, diffCallback!!))
            this.data = data
            if (Looper.myLooper() == Looper.getMainLooper()) {
                diffResult.dispatchUpdatesTo(this)
            } else {
                uiHandler.removeMessages(WHAT_NOTIFY_DATA_SET_CHANGED)
                uiHandler.sendEmptyMessage(WHAT_NOTIFY_DATA_SET_CHANGED)
            }
        }
        return this
    }

    public override fun getItem(position: Int): Any? {
        if (moreLoader != null && position == data!!.size) {
            return moreLoader
        }
        return if (data == null || data!!.size <= position) null else data!!.get(position)
    }
/*
    val itemCount: Int
        get() = if (data == null) 0 else data!!.size + (if (moreLoader == null) 0 else 1)
*/
    private val dataTypes: MutableList<Type?> = ArrayList<Type?>()

    private val creators: MutableMap<Type?, IViewHolderCreator<*>?> =
        HashMap<Type?, IViewHolderCreator<*>?>()

    private var defaultCreator: IViewHolderCreator<*>? = null

    private var diffCallback: SlimDiffUtil.Callback? = null

    open fun enableDiff(): SlimAdapter {
        enableDiff(DefaultDiffCallback())
        return this
    }

    open fun enableDiff(diffCallback: SlimDiffUtil.Callback?): SlimAdapter {
        this.diffCallback = diffCallback
        return this
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): SlimViewHolder<*> {
        if (viewType == TYPE_LOAD_MORE) {
            return SlimExLoadMoreViewHolder(moreLoader?.loadMoreView!!)
        }
        val dataType = dataTypes.get(viewType)
        var creator = creators.get(dataType)
        if (creator == null) {
            for (t in creators.keys) {
                if (isTypeMatch(t, dataType)) {
                    creator = creators.get(t)
                    break
                }
            }
        }
        if (creator == null) {
            requireNotNull(defaultCreator) {
                String.format(
                    "Neither the TYPE: %s not The DEFAULT injector found...",
                    dataType
                )
            }
            creator = defaultCreator
        }
        return creator!!.create(parent) as SlimViewHolder<*>
    }

    private fun isTypeMatch(type: Type?, targetType: Type?): Boolean {
        if (type is Class<*> && targetType is Class<*>) {
            if (type.isAssignableFrom(targetType)) {
                return true
            }
        } else if (type is ParameterizedType && targetType is ParameterizedType) {
            val parameterizedType = type
            val parameterizedTargetType = targetType
            if (isTypeMatch(parameterizedType.getRawType(), targetType.getRawType())) {
                val types = parameterizedType.getActualTypeArguments()
                val targetTypes = parameterizedTargetType.getActualTypeArguments()
                if (types == null || targetTypes == null || types.size != targetTypes.size) {
                    return false
                }
                val len = types.size
                for (i in 0..<len) {
                    if (!isTypeMatch(types[i], targetTypes[i])) {
                        return false
                    }
                }
                return true
            }
        }
        return false
    }


    open fun registerDefault(layoutRes: Int, slimInjector: SlimInjector<Any?>): SlimAdapter {
        // 1. Ensure the interface and method use Any?
        defaultCreator = object : IViewHolderCreator<Any?> {
            override fun create(parent: ViewGroup?): SlimTypeViewHolder<Any?> {
                // 2. Return the matching generic type
                return object : SlimTypeViewHolder<Any?>(parent, layoutRes) {
                    override fun onBind(
                        data: Any?,
                        injector: IViewInjector<*>?
                    ) {
                        slimInjector.onInject(data, injector)
                    }
                }
            }
        }
        return this
    }

    open fun <T> register(layoutRes: Int, slimInjector: SlimInjector<T?>): SlimAdapter {
        val type = getSlimInjectorActualTypeArguments<T?>(slimInjector)

        requireNotNull(type) { "Could not find generic type" }

        val creator = object : IViewHolderCreator<T?> {
            override fun create(parent: ViewGroup?): SlimTypeViewHolder<T?> {
                return object : SlimTypeViewHolder<T?>(parent, layoutRes) {
                    override fun onBind(data: T?, injector: IViewInjector<*>?) {
                        slimInjector.onInject(data, injector)
                    }
                }
            }
        }

        // Cast to the star-projected type to match the Map's signature
        creators[type] = creator as IViewHolderCreator<*>

        return this
    }

    private fun <T> getSlimInjectorActualTypeArguments(slimInjector: SlimInjector<T?>): Type? {
        // Use .javaClass instead of .getClass()
        val interfaces: Array<Type> = slimInjector.javaClass.genericInterfaces

        for (type in interfaces) {
            if (type is ParameterizedType) {
                // Use .rawType instead of .getRawType()
                if (type.rawType == SlimInjector::class.java) {
                    // Use .actualTypeArguments instead of .getActualTypeArguments()
                    val actualType = type.actualTypeArguments[0]
                    if (actualType is Class<*>) {
                        return actualType
                    } else {
                        throw IllegalArgumentException("The generic type argument of SlimInjector is NOT support Generic Parameterized Type now, Please using a WRAPPER class install of it directly.")
                    }
                }
            }
        }
        return null
    }

    open fun attachTo(vararg recyclerViews: RecyclerView): SlimAdapter {
        for (recyclerView in recyclerViews) {
            recyclerView.setAdapter(this)
        }
        return this
    }

    public override fun getItemViewType(position: Int): Int {
        if (moreLoader != null && position == data!!.size) {
            return TYPE_LOAD_MORE
        }
        val item: Any = data!!.get(position)!!
        var index = dataTypes.indexOf(item.javaClass)
        if (index == -1) {
            dataTypes.add(item.javaClass)
        }
        index = dataTypes.indexOf(item.javaClass)
        return index
    }

    override fun getItemCount(): Int {
        return if (data == null) 0 else data!!.size + (if (moreLoader == null) 0 else 1)
    }

    private interface IViewHolderCreator<T> {
        fun create(parent: ViewGroup?): SlimTypeViewHolder<T?>?
    }

    fun enableLoadMore(slimMoreLoader: SlimMoreLoader): SlimAdapter {
        this.moreLoader = slimMoreLoader
        slimMoreLoader.setSlimAdapter(this)
        notifyDataSetChanged()
        return this
    }

    public override fun onAttachedToRecyclerView(recyclerView: RecyclerView) {
        super.onAttachedToRecyclerView(recyclerView)
        if (moreLoader != null) {
            recyclerView.addOnScrollListener(moreLoader!!)
        }
    }

    public override fun onDetachedFromRecyclerView(recyclerView: RecyclerView) {
        if (moreLoader != null) {
            recyclerView.removeOnScrollListener(moreLoader!!)
        }
        super.onDetachedFromRecyclerView(recyclerView)
    }

    private abstract class SlimTypeViewHolder<T>(parent: ViewGroup?, itemLayoutRes: Int) :
        SlimViewHolder<T?>(parent!!, itemLayoutRes)

    companion object {
        private const val WHAT_NOTIFY_DATA_SET_CHANGED = 1
        private val TYPE_LOAD_MORE = -10

        fun create(): SlimAdapter {
            return SlimAdapter()
        }

        fun <T : SlimAdapter?> create(clazz: Class<T?>): T? {
            try {
                return clazz.newInstance()
            } catch (e: InstantiationException) {
                e.printStackTrace()
            } catch (e: IllegalAccessException) {
                e.printStackTrace()
            }
            return null
        }
    }
}
