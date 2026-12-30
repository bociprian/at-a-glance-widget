package com.tommasoberlose.anotherwidget.components

import android.content.Context
import android.view.LayoutInflater
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.tommasoberlose.anotherwidget.R
import com.tommasoberlose.anotherwidget.databinding.BottomSheetMenuHorBinding
import com.tommasoberlose.anotherwidget.databinding.BottomSheetMenuListBinding
import de.derteufel.lib.slimadapter.SlimAdapter
import de.derteufel.lib.slimadapter.viewinjector.IViewInjector
import de.derteufel.lib.slimadapter.SlimInjector
import kotlinx.coroutines.*

class BottomSheetPicker<T>(
    context: Context,
    private val items: List<MenuItem<T>> = arrayListOf(),
    private val getSelected: (() -> T)? = null,
    private val header: String? = null,
    private val onItemSelected: ((selectedValue: T?) -> Unit)? = null,
) : BottomSheetDialog(context, R.style.BottomSheetDialogTheme) {

    private var loadingJobs: ArrayList<Job> = ArrayList()
    private lateinit var adapter: SlimAdapter

    private var binding: BottomSheetMenuHorBinding = BottomSheetMenuHorBinding.inflate(
        LayoutInflater.from(context))
    private var listBinding: BottomSheetMenuListBinding = BottomSheetMenuListBinding.inflate(
        LayoutInflater.from(context))

    override fun show() {
        window?.setDimAmount(0f)

        // Header
        binding.header.isVisible = header != null
        binding.headerText.text = header ?: ""

        // UI Cleanup
        binding.alphaSelectorContainer.isVisible = false
        binding.actionContainer.isVisible = false

        // 1. Setup RecyclerView (on Main Thread)
        adapter = SlimAdapter.create()
        listBinding.root.setHasFixedSize(true)
        listBinding.root.layoutManager = LinearLayoutManager(context)

        // 2. Register the Adapter with an explicit object
        // We register <Int> because the data is a list of indices
        adapter.register<Int>(R.layout.bottom_sheet_menu_item, object : SlimInjector<Int?> {
            override fun onInject(data: Int?, injector: IViewInjector<*>?) {
                val position = data ?: return
                val item = items.getOrNull(position) ?: return
                val isSelected = item.value == getSelected?.invoke()

                injector
                    ?.text(R.id.label, item.title)
                    ?.textColor(R.id.label, ContextCompat.getColor(context, if (isSelected) R.color.colorAccent else R.color.colorSecondaryText))
                    ?.selected(R.id.item, isSelected)
                    ?.clicked(R.id.item) {
                        val oldIdx = items.indexOfFirst { it.value == getSelected?.invoke() }
                        onItemSelected?.invoke(item.value)

                        // Notify changes to refresh the "checked" state
                        adapter.notifyItemChanged(position)
                        if (oldIdx != -1) {
                            adapter.notifyItemChanged(oldIdx)
                        }
                    }
            }
        }).attachTo(listBinding.root)

        // 3. Finalize UI
        binding.loader.isVisible = false
        if (listBinding.root.parent == null) {
            binding.listContainer.addView(listBinding.root)
        }
        binding.listContainer.isVisible = true
        this.behavior.state = BottomSheetBehavior.STATE_EXPANDED

        // 4. Load Data (Indices 0 to items.size - 1)
        val indices = items.indices.toMutableList()
        adapter.updateData(indices)

        // 5. Scroll to selection
        val currentIdx = items.indexOfFirst { it.value == getSelected?.invoke() }
        if (currentIdx != -1) {
            (listBinding.root.layoutManager as? LinearLayoutManager)?.scrollToPositionWithOffset(currentIdx, 0)
        }

        setContentView(binding.root)
        super.show()
    }

    override fun onStop() {
        loadingJobs.forEach { it.cancel() }
        super.onStop()
    }

    class MenuItem<T>(val title: String, val value: T? = null)

}