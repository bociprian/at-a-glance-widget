package de.derteufel.lib.slimadapter.viewinjector

import android.graphics.Typeface
import android.graphics.drawable.Drawable
import android.view.View
import android.view.View.OnLongClickListener
import android.view.ViewGroup
import android.widget.Adapter
import androidx.recyclerview.widget.RecyclerView


interface IViewInjector<VI : IViewInjector<VI>> {
    fun interface Action<V : View?> {
        fun action(view: V?)
    }

    fun <T : View?> findViewById(id: Int): T?

    fun tag(id: Int, `object`: Any?): VI?

    fun text(id: Int, res: Int): VI?

    fun text(id: Int, charSequence: CharSequence?): VI?

    fun typeface(id: Int, typeface: Typeface?, style: Int): VI?

    fun typeface(id: Int, typeface: Typeface?): VI?

    fun textColor(id: Int, color: Int): VI?

    fun textSize(id: Int, sp: Int): VI?

    fun alpha(id: Int, alpha: Float): VI?

    fun image(id: Int, res: Int): VI?

    fun image(id: Int, drawable: Drawable?): VI?

    fun background(id: Int, res: Int): VI?

    fun background(id: Int, drawable: Drawable?): VI?

    fun visible(id: Int): VI?

    fun invisible(id: Int): VI?

    fun gone(id: Int): VI?

    fun visibility(id: Int, visibility: Int): VI?

    fun <V : View?> with(id: Int, action: Action<V?>?): VI?

    fun clicked(id: Int, listener: View.OnClickListener?): VI?

    fun longClicked(id: Int, listener: OnLongClickListener?): VI?

    fun enable(id: Int, enable: Boolean): VI?

    fun enable(id: Int): VI?

    fun disable(id: Int): VI?

    fun checked(id: Int, checked: Boolean): VI?

    fun selected(id: Int, selected: Boolean): VI?

    fun activated(id: Int, activated: Boolean): VI?

    fun pressed(id: Int, pressed: Boolean): VI?

    fun adapter(id: Int, adapter: RecyclerView.Adapter<*>?): VI?

    fun adapter(id: Int, adapter: Adapter?): VI?

    fun layoutManager(id: Int, layoutManager: RecyclerView.LayoutManager?): VI?

    /**COMMON VIEWGROUP */
    fun addView(id: Int, vararg views: View?): VI?

    fun addView(id: Int, view: View?, params: ViewGroup.LayoutParams?): VI?

    fun removeAllViews(id: Int): VI?

    fun removeView(id: Int, view: View?): VI?
}