package de.derteufel.lib.slimadapter.viewinjector

import android.graphics.Typeface
import android.graphics.drawable.Drawable
import android.util.TypedValue
import android.view.View
import android.view.View.OnLongClickListener
import android.view.ViewGroup
import android.widget.Adapter
import android.widget.AdapterView
import android.widget.Checkable
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import de.derteufel.lib.slimadapter.SlimViewHolder


class DefaultViewInjector(private val viewHolder: SlimViewHolder<*>) :
    IViewInjector<DefaultViewInjector> {
    override fun <T : View?> findViewById(id: Int): T? {
        return viewHolder.id(id) as T?
    }

    override fun tag(id: Int, `object`: Any?): DefaultViewInjector {
        findViewById<View?>(id)!!.setTag(`object`)
        return this
    }

    override fun text(id: Int, res: Int): DefaultViewInjector {
        val view: TextView = findViewById<TextView?>(id)!!
        view.setText(res)
        return this
    }

    override fun text(id: Int, charSequence: CharSequence?): DefaultViewInjector {
        val view: TextView = findViewById<TextView?>(id)!!
        view.setText(charSequence)
        return this
    }

    override fun typeface(id: Int, typeface: Typeface?, style: Int): DefaultViewInjector {
        val view: TextView = findViewById<TextView?>(id)!!
        view.setTypeface(typeface, style)
        return this
    }

    override fun typeface(id: Int, typeface: Typeface?): DefaultViewInjector {
        val view: TextView = findViewById<TextView?>(id)!!
        view.setTypeface(typeface)
        return this
    }

    override fun textColor(id: Int, color: Int): DefaultViewInjector {
        val view: TextView = findViewById<TextView?>(id)!!
        view.setTextColor(color)
        return this
    }

    override fun textSize(id: Int, sp: Int): DefaultViewInjector {
        val view: TextView = findViewById<TextView?>(id)!!
        view.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp.toFloat())
        return this
    }

    override fun alpha(id: Int, alpha: Float): DefaultViewInjector {
        val view: View = findViewById<View?>(id)!!
        view.setAlpha(alpha)
        return this
    }

    override fun image(id: Int, res: Int): DefaultViewInjector {
        val view: ImageView = findViewById<ImageView?>(id)!!
        view.setImageResource(res)
        return this
    }

    override fun image(id: Int, drawable: Drawable?): DefaultViewInjector {
        val view: ImageView = findViewById<ImageView?>(id)!!
        view.setImageDrawable(drawable)
        return this
    }

    override fun background(id: Int, res: Int): DefaultViewInjector {
        val view: View = findViewById<View?>(id)!!
        view.setBackgroundResource(res)
        return this
    }

    @Suppress("deprecation")
    override fun background(id: Int, drawable: Drawable?): DefaultViewInjector {
        val view: View = findViewById<View?>(id)!!
        view.setBackground(drawable)
        return this
    }

    override fun visible(id: Int): DefaultViewInjector {
        findViewById<View?>(id)!!.setVisibility(View.VISIBLE)
        return this
    }


    override fun invisible(id: Int): DefaultViewInjector {
        findViewById<View?>(id)!!.setVisibility(View.INVISIBLE)
        return this
    }

    override fun gone(id: Int): DefaultViewInjector {
        findViewById<View?>(id)!!.setVisibility(View.GONE)
        return this
    }

    override fun visibility(id: Int, visibility: Int): DefaultViewInjector {
        findViewById<View?>(id)!!.setVisibility(visibility)
        return this
    }

    override fun <V : View?> with(
        id: Int,
        action: IViewInjector.Action<V?>?
    ): DefaultViewInjector? {
        action?.action(findViewById<View?>(id) as V)
        return this
    }

    override fun clicked(id: Int, listener: View.OnClickListener?): DefaultViewInjector {
        findViewById<View?>(id)!!.setOnClickListener(listener)
        return this
    }

    override fun longClicked(id: Int, listener: OnLongClickListener?): DefaultViewInjector {
        findViewById<View?>(id)!!.setOnLongClickListener(listener)
        return this
    }

    override fun enable(id: Int, enable: Boolean): DefaultViewInjector {
        findViewById<View?>(id)!!.setEnabled(enable)
        return this
    }

    override fun enable(id: Int): DefaultViewInjector {
        findViewById<View?>(id)!!.setEnabled(true)
        return this
    }

    override fun disable(id: Int): DefaultViewInjector {
        findViewById<View?>(id)!!.setEnabled(false)
        return this
    }

    override fun checked(id: Int, checked: Boolean): DefaultViewInjector {
        val view: Checkable = findViewById<View>(id) as Checkable
        view.setChecked(checked)
        return this
    }

    override fun selected(id: Int, selected: Boolean): DefaultViewInjector {
        findViewById<View?>(id)!!.setSelected(selected)
        return this
    }

    override fun activated(id: Int, activated: Boolean): DefaultViewInjector {
        findViewById<View?>(id)!!.setSelected(activated)
        return this
    }

    override fun pressed(id: Int, pressed: Boolean): DefaultViewInjector {
        findViewById<View?>(id)!!.setPressed(pressed)
        return this
    }

    override fun adapter(id: Int, adapter: RecyclerView.Adapter<*>?): DefaultViewInjector {
        val view: RecyclerView = findViewById(id)!!
        view.setAdapter(adapter)
        return this
    }

    override fun adapter(
        id: Int,
        adapter: Adapter?
    ): DefaultViewInjector? {
        val view = findViewById<AdapterView<Adapter>>(id)!!
        view.setAdapter(adapter)
        return this
    }

    override fun layoutManager(
        id: Int,
        layoutManager: RecyclerView.LayoutManager?
    ): DefaultViewInjector {
        val view: RecyclerView = findViewById<RecyclerView?>(id)!!
        view.setLayoutManager(layoutManager)
        return this
    }

    override fun addView(id: Int, vararg views: View?): DefaultViewInjector {
        val viewGroup: ViewGroup = findViewById<ViewGroup?>(id)!!
        for (view in views) {
            viewGroup.addView(view)
        }
        return this
    }

    override fun addView(
        id: Int,
        view: View?,
        params: ViewGroup.LayoutParams?
    ): DefaultViewInjector {
        val viewGroup: ViewGroup = findViewById<ViewGroup?>(id)!!
        viewGroup.addView(view, params)
        return this
    }

    override fun removeAllViews(id: Int): DefaultViewInjector {
        val viewGroup: ViewGroup = findViewById<ViewGroup?>(id)!!
        viewGroup.removeAllViews()
        return this
    }

    override fun removeView(id: Int, view: View?): DefaultViewInjector {
        val viewGroup: ViewGroup = findViewById<ViewGroup?>(id)!!
        viewGroup.removeView(view)
        return this
    }
}
