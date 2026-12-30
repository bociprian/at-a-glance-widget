package de.derteufel.lib.slimadapter.ex.loadmore

import android.content.Context
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.TextView


class SimpleLoadMoreViewCreator(private val context: Context?) : LoadMoreViewCreator() {
    private var loadingHint: CharSequence? = "Loading..."
    private var noMoreHint: CharSequence? = "No MORE."
    private var pullToLoadMoreHint: CharSequence? = "Pull to load more..."
    private var errorHint: CharSequence? = "Error# Click to retry..."
    private var padding = 24

    private val params = ViewGroup.LayoutParams(
        ViewGroup.LayoutParams.MATCH_PARENT,
        ViewGroup.LayoutParams.WRAP_CONTENT
    )

    fun setLoadingHint(loadingHint: CharSequence?): SimpleLoadMoreViewCreator {
        this.loadingHint = loadingHint
        return this
    }

    fun setNoMoreHint(noMoreHint: CharSequence?): SimpleLoadMoreViewCreator {
        this.noMoreHint = noMoreHint
        return this
    }

    fun setPullToLoadMoreHint(pullToLoadMoreHint: CharSequence?): SimpleLoadMoreViewCreator {
        this.pullToLoadMoreHint = pullToLoadMoreHint
        return this
    }

    fun setErrorHint(errorHint: CharSequence?): SimpleLoadMoreViewCreator {
        this.errorHint = errorHint
        return this
    }

    fun setPadding(padding: Int): SimpleLoadMoreViewCreator {
        this.padding = padding
        return this
    }

    public override fun createLoadingView(): View {
        val textView = TextView(context)
        textView.setGravity(Gravity.CENTER)
        textView.setPadding(padding, padding, padding, padding)
        textView.setText(loadingHint)
        textView.setLayoutParams(params)
        return textView
    }

    public override fun createNoMoreView(): View {
        val textView = TextView(context)
        textView.setGravity(Gravity.CENTER)
        textView.setPadding(padding, padding, padding, padding)
        textView.setText(noMoreHint)
        textView.setLayoutParams(params)
        return textView
    }

    public override fun createPullToLoadMoreView(): View {
        val textView = TextView(context)
        textView.setGravity(Gravity.CENTER)
        textView.setPadding(padding, padding, padding, padding)
        textView.setText(pullToLoadMoreHint)
        textView.setLayoutParams(params)
        return textView
    }

    public override fun createErrorView(): View {
        val textView = TextView(context)
        textView.setGravity(Gravity.CENTER)
        textView.setPadding(padding, padding, padding, padding)
        textView.setText(errorHint)
        textView.setOnClickListener(object : View.OnClickListener {
            override fun onClick(v: View?) {
                reload()
            }
        })
        textView.setLayoutParams(params)
        return textView
    }
}
