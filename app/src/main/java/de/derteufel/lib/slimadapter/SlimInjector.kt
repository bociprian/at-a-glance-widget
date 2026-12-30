package de.derteufel.lib.slimadapter

import de.derteufel.lib.slimadapter.viewinjector.IViewInjector


interface SlimInjector<T> {
    fun onInject(data: T?, injector: IViewInjector<*>?)
}
