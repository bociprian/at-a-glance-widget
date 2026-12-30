package de.derteufel.lib.slimadapter.ex.loadmore

import android.content.Context;
import android.os.HandlerThread;
import android.os.Message;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import de.derteufel.lib.slimadapter.SlimAdapter


abstract class SlimMoreLoader protected constructor(
    context: Context?,
    creator: LoadMoreViewCreator
) : RecyclerView.OnScrollListener() {
    var loadMoreView: SlimLoadMoreView? = null
        get() {
            if (field == null) {
                field = SlimLoadMoreView(context, loadMoreViewCreator)
            }
            return field
        }
        private set
    private var loading = false
    private val loadMoreViewCreator: LoadMoreViewCreator
    private val context: Context?

    private var slimAdapter: SlimAdapter? = null
    private var eventHandler: android.os.Handler? = null

    private var handler: Handler? = null


    init {
        this.context = context
        this.loadMoreViewCreator = creator
        this.loadMoreViewCreator.attachLoader(this)
        initHandler()
    }

    constructor(context: Context?) : this(context, SimpleLoadMoreViewCreator(context))

    fun setSlimAdapter(slimAdapter: SlimAdapter) {
        this.slimAdapter = slimAdapter
    }

    private fun initHandler() {
        handler = Handler()
        val eventHandlerThread =
            HandlerThread(SlimMoreLoader::class.java.getSimpleName() + ".Thread")
        eventHandlerThread.start()
        eventHandler = android.os.Handler(
            eventHandlerThread.getLooper(),
            object : android.os.Handler.Callback {
                public override fun handleMessage(msg: Message): Boolean {
                    when (msg.what) {
                        WHAT_LOAD_MORE -> {
                            onLoadMore(handler)
                            return true
                        }

                        else -> return false
                    }
                }
            })
    }

    protected abstract fun onLoadMore(handler: Handler?)

    protected abstract fun hasMore(): Boolean

    override fun onScrollStateChanged(recyclerView: RecyclerView, newState: Int) {
        super.onScrollStateChanged(recyclerView, newState)
        when (newState) {
            RecyclerView.SCROLL_STATE_IDLE -> {
                val last =
                    (recyclerView.getLayoutManager() as LinearLayoutManager).findLastCompletelyVisibleItemPosition()
                if (RecyclerView.NO_POSITION == last) {
                    return
                }
                if (slimAdapter!!.getItem(last) === this && !loading) {
                    loadMore()
                }
            }

            else -> {}
        }
    }

    fun loadMore() {
        if (hasMore()) {
            loading = true
            this.loadMoreView?.visibleLoadingView()
            eventHandler!!.removeMessages(WHAT_LOAD_MORE)
            eventHandler!!.sendEmptyMessage(WHAT_LOAD_MORE)
        } else {
            reset()
        }
    }

    fun reset() {
        loading = false
        if (hasMore()) {
            this.loadMoreView?.visiblePullToLoadMoreView()
        } else {
            this.loadMoreView?.visibleNoMoreView()
        }
    }

    protected inner class Handler internal constructor() {
        fun loadCompleted(data: MutableList<*>?) {
            if (data == null) {
                reset()
                return
            }
            if (loading) {
                val adapter = slimAdapter!!
                val currentData = adapter.data

                if (currentData == null) {
                    adapter.updateData(data)
                } else {
                    // Cast the TARGET list to MutableList<Any?>
                    // so addAll() accepts the incoming data
                    (currentData as MutableList<Any?>).addAll(data)
                    adapter.updateData(currentData)
                }
            }
        }

        fun error() {
            loading = false
            this@SlimMoreLoader.loadMoreView?.visibleErrorView()
        }
    }

    companion object {
        private const val WHAT_LOAD_MORE = 1
    }
}
