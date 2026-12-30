package de.derteufel.lib.slimadapter.ex.loadmore

import android.content.Context;

import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout


class SlimLoadMoreView(context: Context?, creator: LoadMoreViewCreator) : FrameLayout(context!!) {
    private var loadingView: View? = null
    private var pullToLoadMoreView: View? = null
    private var noMoreView: View? = null
    private var errorView: View? = null

    init {
        setLayoutParams(
            ViewGroup.LayoutParams(
                LayoutParams.MATCH_PARENT,
                LayoutParams.WRAP_CONTENT
            )
        )
        setLoadingView(creator.createLoadingView())
        setNoMoreView(creator.createNoMoreView())
        setPullToLoadMoreView(creator.createPullToLoadMoreView())
        setErrorView(creator.createErrorView())
    }

    fun setErrorView(errorView: View?) {
        if (this.errorView != null) {
            removeView(this.errorView)
        }
        this.errorView = errorView
        addView(errorView)
    }

    fun setLoadingView(loadingView: View?) {
        if (this.loadingView != null) {
            removeView(this.loadingView)
        }
        this.loadingView = loadingView
        addView(loadingView)
    }

    fun setPullToLoadMoreView(pullToLoadMoreView: View?) {
        if (this.pullToLoadMoreView != null) {
            removeView(this.pullToLoadMoreView)
        }
        this.pullToLoadMoreView = pullToLoadMoreView
        addView(pullToLoadMoreView)
    }

    fun setNoMoreView(noMoreView: View?) {
        if (this.noMoreView != null) {
            removeView(this.noMoreView)
        }
        this.noMoreView = noMoreView
        addView(noMoreView)
    }

    fun visibleLoadingView() {
        post(object : Runnable {
            override fun run() {
                loadingView!!.setVisibility(VISIBLE)
                noMoreView!!.setVisibility(GONE)
                pullToLoadMoreView!!.setVisibility(GONE)
                errorView!!.setVisibility(GONE)
            }
        })
    }

    fun visiblePullToLoadMoreView() {
        post(object : Runnable {
            override fun run() {
                loadingView!!.setVisibility(GONE)
                noMoreView!!.setVisibility(GONE)
                pullToLoadMoreView!!.setVisibility(VISIBLE)
                errorView!!.setVisibility(GONE)
            }
        })
    }

    fun visibleNoMoreView() {
        post(object : Runnable {
            override fun run() {
                loadingView!!.setVisibility(GONE)
                noMoreView!!.setVisibility(VISIBLE)
                pullToLoadMoreView!!.setVisibility(GONE)
                errorView!!.setVisibility(GONE)
            }
        })
    }

    fun visibleErrorView() {
        post(object : Runnable {
            override fun run() {
                loadingView!!.setVisibility(GONE)
                noMoreView!!.setVisibility(GONE)
                pullToLoadMoreView!!.setVisibility(GONE)
                errorView!!.setVisibility(VISIBLE)
            }
        })
    }
}
