package de.derteufel.lib.slimadapter.ex.loadmore

import android.view.View


abstract class LoadMoreViewCreator {
    private var loader: SlimMoreLoader? = null

    fun attachLoader(loader: SlimMoreLoader) {
        this.loader = loader
    }

    protected fun reload() {
        loader!!.loadMore()
    }

    abstract fun createLoadingView(): View?

    abstract fun createNoMoreView(): View?

    abstract fun createPullToLoadMoreView(): View?

    abstract fun createErrorView(): View?
}
