package com.tommasoberlose.anotherwidget.ui.activities.tabs

import android.app.Activity
import android.content.Intent
import android.graphics.Typeface
import android.os.Bundle
import android.os.Handler
import android.os.HandlerThread
import android.util.Log
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.provider.FontRequest
import androidx.core.provider.FontsContractCompat
import androidx.core.view.isVisible
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.chibatching.kotpref.blockingBulk
import com.google.gson.Gson
import com.koolio.library.Font
import com.tommasoberlose.anotherwidget.R
import com.tommasoberlose.anotherwidget.components.BottomSheetMenu
import com.tommasoberlose.anotherwidget.databinding.ActivityCustomFontBinding
import com.tommasoberlose.anotherwidget.global.Constants
import com.tommasoberlose.anotherwidget.global.Preferences
import com.tommasoberlose.anotherwidget.helpers.SettingsStringHelper
import com.tommasoberlose.anotherwidget.ui.viewmodels.tabs.CustomFontViewModel
import de.derteufel.lib.slimadapter.SlimAdapter
import de.derteufel.lib.slimadapter.SlimInjector
import de.derteufel.lib.slimadapter.diff.DefaultDiffCallback
import de.derteufel.lib.slimadapter.viewinjector.IViewInjector
import kotlinx.coroutines.*


class CustomFontActivity : AppCompatActivity() {

    private lateinit var adapter: SlimAdapter
    private lateinit var viewModel: CustomFontViewModel
    private lateinit var binding: ActivityCustomFontBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        viewModel = ViewModelProvider(this).get(CustomFontViewModel::class.java)
        binding = ActivityCustomFontBinding.inflate(layoutInflater)

        binding.listView.setHasFixedSize(true)
        binding.listView.layoutManager = LinearLayoutManager(this)

        adapter = SlimAdapter.create()

        // DiffCallback Setup
        adapter.enableDiff(object: DefaultDiffCallback() {
            override fun areItemsTheSame(oldItem: Any?, newItem: Any?): Boolean {
                return oldItem is Font && newItem is Font && oldItem.fontFamily == newItem.fontFamily
            }
            override fun areContentsTheSame(oldItem: Any?, newItem: Any?): Boolean {
                return oldItem is Font && newItem is Font && oldItem.fontFamily == newItem.fontFamily
            }
        })

        adapter
            // 1. Registration for "Google Sans" (String items)
            .register<String>(R.layout.list_item, object : SlimInjector<String?> {
                override fun onInject(data: String?, injector: IViewInjector<*>?) {
                    val item = data ?: return
                    val context = this@CustomFontActivity

                    injector?.text(R.id.text, item)
                        ?.with<TextView>(R.id.text, IViewInjector.Action { textView ->
                            val fontPath = when (Preferences.customFontVariant) {
                                "100" -> "fonts/google_sans_thin.ttf"
                                "200" -> "fonts/google_sans_light.ttf"
                                "500" -> "fonts/google_sans_medium.ttf"
                                "700" -> "fonts/google_sans_bold.ttf"
                                "800" -> "fonts/google_sans_black.ttf"
                                else -> "fonts/google_sans_regular.ttf"
                            }
                            textView?.typeface = Typeface.createFromAsset(context.assets, fontPath)
                        })
                        ?.clicked(R.id.text) {
                            val dialog = BottomSheetMenu<String>(context, header = item)
                            listOf("100", "200", "regular", "500", "700", "800").forEach { s ->
                                dialog.addItem(SettingsStringHelper.getVariantLabel(context, s), s)
                            }
                            dialog.addOnSelectItemListener { value ->
                                saveGoogleSansFont(value)
                            }.show()
                        }
                }
            })
            // 2. Registration for Google Fonts (Font items)
            .register<Font>(R.layout.list_item, object : SlimInjector<Font?> {
                override fun onInject(data: Font?, injector: IViewInjector<*>?) {
                    val item = data ?: return
                    val context = this@CustomFontActivity

                    injector?.text(R.id.text, item.fontFamily)
                        ?.with<TextView>(R.id.text, IViewInjector.Action { textView ->
                            val request = FontRequest(
                                "com.google.android.gms.fonts",
                                "com.google.android.gms",
                                item.queryString,
                                R.array.com_google_android_gms_fonts_certs
                            )

                            val callback = object : FontsContractCompat.FontRequestCallback() {
                                override fun onTypefaceRetrieved(typeface: Typeface) {
                                    // Important: Check if the current view still matches the intended data
                                    textView?.typeface = typeface
                                    textView?.isVisible = true
                                }

                                override fun onTypefaceRequestFailed(reason: Int) {
                                    textView?.isVisible = false
                                }
                            }

                            val handlerThread = HandlerThread(item.fontFamily)
                            handlerThread.start()
                            FontsContractCompat.requestFont(context, request, callback, Handler(handlerThread.looper))
                        })
                        ?.clicked(R.id.text) {
                            val dialog = BottomSheetMenu<Int>(context, header = item.fontFamily)
                            if (item.fontVariants.isEmpty()) {
                                dialog.addItem(SettingsStringHelper.getVariantLabel(context, "regular"), -1)
                            } else {
                                item.fontVariants.forEachIndexed { index, s ->
                                    dialog.addItem(SettingsStringHelper.getVariantLabel(context, s), index)
                                }
                            }
                            dialog.addOnSelectItemListener { value ->
                                saveFont(item, value)
                            }.show()
                        }
                }
            })
            .attachTo(binding.listView)

        setupListener()
        subscribeUi(binding, viewModel)
        binding.search.requestFocus()
        setContentView(binding.root)
    }

    private var filterJob: Job? = null

    private fun subscribeUi(binding: ActivityCustomFontBinding, viewModel: CustomFontViewModel) {
        binding.viewModel = viewModel
        binding.lifecycleOwner = this

        viewModel.fontList.observe(this, Observer {
            updateList(list = it)
            binding.loader.visibility = View.INVISIBLE
        })

        viewModel.searchInput.observe(this, Observer { search ->
            updateList(search = search)
            binding.clearSearch.isVisible = search.isNotBlank()
        })
    }

    private fun updateList(
        list: ArrayList<Font>? = viewModel.fontList.value,
        search: String? = viewModel.searchInput.value
    ) {
        binding.loader.visibility = View.VISIBLE
        filterJob?.cancel()
        filterJob = lifecycleScope.launch(Dispatchers.IO) {
            if (list != null && list.isNotEmpty()) {
                delay(200)
                val filteredList: List<Any> = if (search == null || search == "") {
                    listOf(getString(R.string.custom_font_subtitle_1)) + list.distinctBy { it.fontFamily }
                } else {
                    (listOf(getString(R.string.custom_font_subtitle_1)) + list.distinctBy { it.fontFamily }).filter {
                        when (it) {
                            is Font -> {
                                it.fontFamily.contains(search, true)
                            }
                            is String -> {
                                it.contains(search, ignoreCase = true)
                            }
                            else -> {
                                true
                            }
                        }
                    }
                }.sortedWith { el1, el2 ->
                    if (el1 is Font && el2 is Font) {
                        el1.fontFamily.compareTo(el2.fontFamily)
                    } else if (el1 is Font && el2 is String) {
                        el1.fontFamily.compareTo(el2)
                    } else if (el1 is String && el2 is Font) {
                        el1.compareTo(el2.fontFamily)
                    } else {
                        1
                    }
                }
                withContext(Dispatchers.Main) {
                    adapter.updateData(filteredList.toMutableList())
                    binding.loader.visibility = View.INVISIBLE
                }
            }
        }
    }

    private fun setupListener() {
        binding.actionBack.setOnClickListener {
            onBackPressed()
        }

        binding.clearSearch.setOnClickListener {
            viewModel.searchInput.value = ""
        }
    }

    private fun saveFont(font: Font, variantPos: Int? = null) {
        val resultIntent = Intent()
        Preferences.blockingBulk {
            customFont = Constants.CUSTOM_FONT_DOWNLOADED
            customFontName = font.fontFamily
            customFontFile = if (variantPos != null && variantPos > -1) font.getQueryString(variantPos) else font.queryString
            customFontVariant = if (variantPos != null && variantPos > -1) font.fontVariants[variantPos] else "regular"
        }
        setResult(Activity.RESULT_OK, resultIntent)
        finish()
    }

    private fun saveGoogleSansFont(variant: String) {
        val resultIntent = Intent()
        Preferences.blockingBulk {
            customFont = Constants.CUSTOM_FONT_GOOGLE_SANS
            customFontName = ""
            customFontFile = ""
            customFontVariant = variant
        }
        setResult(Activity.RESULT_OK, resultIntent)
        finish()
    }
}
