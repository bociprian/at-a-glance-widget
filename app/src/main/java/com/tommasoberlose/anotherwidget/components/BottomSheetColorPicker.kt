package com.tommasoberlose.anotherwidget.components

import android.content.Context
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.PorterDuff
import android.view.LayoutInflater
import android.view.View
import android.widget.FrameLayout
import androidx.appcompat.widget.AppCompatImageView
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.recyclerview.widget.GridLayoutManager
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.card.MaterialCardView
import com.tommasoberlose.anotherwidget.R
import com.tommasoberlose.anotherwidget.databinding.BottomSheetMenuHorBinding
import com.tommasoberlose.anotherwidget.databinding.BottomSheetMenuListBinding
import com.tommasoberlose.anotherwidget.helpers.ColorHelper.copyToClipboard
import com.tommasoberlose.anotherwidget.helpers.ColorHelper.isClipboardColor
import com.tommasoberlose.anotherwidget.helpers.ColorHelper.isColorDark
import com.tommasoberlose.anotherwidget.helpers.ColorHelper.pasteFromClipboard
import com.tommasoberlose.anotherwidget.helpers.ColorHelper.toIntValue
import com.tommasoberlose.anotherwidget.utils.isDarkTheme
import com.warkiz.widget.IndicatorSeekBar
import com.warkiz.widget.OnSeekChangeListener
import com.warkiz.widget.SeekParams
import kotlinx.coroutines.*
import de.derteufel.lib.slimadapter.SlimAdapter
import de.derteufel.lib.slimadapter.viewinjector.IViewInjector
import de.derteufel.lib.slimadapter.SlimInjector

class BottomSheetColorPicker(
    context: Context,
    private val colors: IntArray = intArrayOf(),
    private val getSelected: (() -> Int)? = null,
    private val header: String? = null,
    private val onColorSelected: ((selectedValue: Int) -> Unit)? = null,
    private val showAlphaSelector: Boolean = false,
    private val alpha: Int = 0,
    private val onAlphaChangeListener: ((alpha: Int) -> Unit)? = null,
    private val hideCopyPaste: Boolean = false,
) : BottomSheetDialog(context, R.style.BottomSheetDialogTheme) {

    private lateinit var adapter: SlimAdapter
    private var alphaDebouncing: Job? = null
    private val uiScope = CoroutineScope(Dispatchers.Main + SupervisorJob())

    private var binding: BottomSheetMenuHorBinding = BottomSheetMenuHorBinding.inflate(LayoutInflater.from(context))
    private var listBinding: BottomSheetMenuListBinding = BottomSheetMenuListBinding.inflate(LayoutInflater.from(context))

    override fun show() {
        window?.setDimAmount(0f)

        // Header
        binding.header.isVisible = header != null
        binding.headerText.text = header ?: ""

        if (hideCopyPaste) {
            binding.actionContainer.isVisible = false
        } else {
            binding.actionContainer.isVisible = true
            binding.actionCopy.setOnClickListener {
                context.copyToClipboard(getSelected?.invoke() ?: Color.BLACK, alpha)
            }
            binding.actionPaste.setOnClickListener {
                context.pasteFromClipboard { color, alphaValue ->
                    binding.alphaSelector.setProgress(alphaValue.toIntValue().toFloat())

                    val currentSelected = getSelected?.invoke()
                    val oldIdx = adapter.data?.indexOf(currentSelected) ?: -1
                    onColorSelected?.invoke(Color.parseColor(color))

                    val newSelected = getSelected?.invoke()
                    val newIdx = colors.toList().indexOf(newSelected)

                    if (oldIdx != -1) adapter.notifyItemChanged(oldIdx)
                    if (newIdx != -1) adapter.notifyItemChanged(newIdx)

                    (listBinding.root.layoutManager as? GridLayoutManager)?.scrollToPositionWithOffset(newIdx, 0)
                }
            }
            binding.actionPaste.isVisible = context.isClipboardColor()
        }

        // Alpha
        binding.alphaSelectorContainer.isVisible = showAlphaSelector
        binding.alphaSelector.setProgress(alpha.toFloat())
        val alphaLabel = context.getString(R.string.alpha)
        binding.textAlpha.text = "$alphaLabel: $alpha%"

        binding.alphaSelector.onSeekChangeListener = object : OnSeekChangeListener {
            override fun onSeeking(seekParams: SeekParams?) {
                seekParams?.let {
                    binding.textAlpha.text = "$alphaLabel: ${it.progress}%"
                    alphaDebouncing?.cancel()
                    alphaDebouncing = uiScope.launch {
                        delay(150)
                        onAlphaChangeListener?.invoke(it.progress)
                    }
                }
            }
            override fun onStartTrackingTouch(seekBar: IndicatorSeekBar?) {}
            override fun onStopTrackingTouch(seekBar: IndicatorSeekBar?) {}
        }

        // List Setup
        adapter = SlimAdapter.create()
        listBinding.root.setHasFixedSize(true)
        listBinding.root.layoutManager = GridLayoutManager(context, 6)

        adapter.register<Int>(R.layout.color_picker_menu_item, object : SlimInjector<Int?> {
            override fun onInject(data: Int?, injector: IViewInjector<*>?) {
                // If data is null, we can't color anything, so we just stop
                val color = data ?: return

                injector?.with<MaterialCardView>(R.id.color, IViewInjector.Action { view ->
                    view?.setCardBackgroundColor(ColorStateList.valueOf(color))
                    val itemIdx = colors.indexOf(color)
                    view?.strokeWidth = if ((itemIdx == 0 && !context.isDarkTheme()) ||
                        (itemIdx == 10 && context.isDarkTheme())) 2 else 0
                })
                    ?.with<AppCompatImageView>(R.id.check, IViewInjector.Action { view ->
                        val isSelected = getSelected?.invoke() == color
                        view?.isVisible = isSelected
                        if (isSelected) {
                            val colorRes = if (color.isColorDark()) android.R.color.white else android.R.color.black
                            view?.setColorFilter(ContextCompat.getColor(context, colorRes), android.graphics.PorterDuff.Mode.MULTIPLY)
                        }
                    })
                    ?.clicked(R.id.color) {
                        val oldSelected = getSelected?.invoke()
                        onColorSelected?.invoke(color)

                        val oldPos = adapter.data?.indexOf(oldSelected) ?: -1
                        val newPos = adapter.data?.indexOf(color) ?: -1

                        if (oldPos != -1) adapter.notifyItemChanged(oldPos)
                        if (newPos != -1) adapter.notifyItemChanged(newPos)
                    }
            }
        }).attachTo(listBinding.root)

        adapter.updateData(colors.toMutableList())

        // UI Finalization
        binding.loader.isVisible = false
        if (listBinding.root.parent == null) {
            binding.listContainer.addView(listBinding.root)
        }
        binding.listContainer.isVisible = true
        this.behavior.state = BottomSheetBehavior.STATE_EXPANDED

        val initialIdx = colors.toList().indexOf(getSelected?.invoke())
        if (initialIdx != -1) {
            (listBinding.root.layoutManager as? GridLayoutManager)?.scrollToPositionWithOffset(initialIdx, 0)
        }

        setContentView(binding.root)
        super.show()
    }

    override fun onStop() {
        alphaDebouncing?.cancel()
        uiScope.cancel()
        super.onStop()
    }
}