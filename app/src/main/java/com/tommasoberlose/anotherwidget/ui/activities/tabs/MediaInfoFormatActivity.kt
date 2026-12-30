package com.tommasoberlose.anotherwidget.ui.activities.tabs

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.chibatching.kotpref.blockingBulk
import com.tommasoberlose.anotherwidget.R
import com.tommasoberlose.anotherwidget.databinding.ActivityMediaInfoFormatBinding
import com.tommasoberlose.anotherwidget.global.Preferences
import com.tommasoberlose.anotherwidget.helpers.MediaPlayerHelper
import com.tommasoberlose.anotherwidget.ui.viewmodels.tabs.MediaInfoFormatViewModel
import de.derteufel.lib.slimadapter.SlimAdapter
import de.derteufel.lib.slimadapter.SlimInjector
import de.derteufel.lib.slimadapter.viewinjector.IViewInjector
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MediaInfoFormatActivity : AppCompatActivity() {

    private lateinit var adapter: SlimAdapter
    private lateinit var viewModel: MediaInfoFormatViewModel
    private lateinit var binding: ActivityMediaInfoFormatBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        viewModel = ViewModelProvider(this).get(MediaInfoFormatViewModel::class.java)
        binding = ActivityMediaInfoFormatBinding.inflate(layoutInflater)

        binding.listView.setHasFixedSize(true)
        binding.listView.layoutManager = LinearLayoutManager(this)

        adapter = SlimAdapter.create()

        // Explicit implementation for the String-based Media Info formats
        adapter.register<String>(R.layout.custom_date_example_item, object : SlimInjector<String?> {
            override fun onInject(data: String?, injector: IViewInjector<*>?) {
                val formatKey = data ?: return

                // Generate the preview text using the helper
                val previewValue = MediaPlayerHelper.getMediaInfo(
                    formatKey,
                    EXAMPLE_TITLE,
                    EXAMPLE_ARTIST,
                    EXAMPLE_ALBUM
                )

                injector?.text(R.id.custom_date_example_format, formatKey)
                    ?.text(R.id.custom_date_example_value, previewValue)
            }
        }).attachTo(binding.listView)

        // Convert the read-only list to a MutableList for the SlimAdapter
        adapter.updateData(
            mutableListOf(
                MediaPlayerHelper.MEDIA_INFO_TITLE,
                MediaPlayerHelper.MEDIA_INFO_ARTIST,
                MediaPlayerHelper.MEDIA_INFO_ALBUM
            )
        )

        setupListener()
        subscribeUi(binding, viewModel)

        binding.mediaInfoFormatInput.requestFocus()
        setContentView(binding.root)
    }

    private var formatJob: Job? = null

    private fun subscribeUi(binding: ActivityMediaInfoFormatBinding, viewModel: MediaInfoFormatViewModel) {
        binding.viewModel = viewModel
        binding.lifecycleOwner = this

        viewModel.mediaInfoFormatInput.observe(this) { mediaInfoFormatInput ->
            formatJob?.cancel()
            formatJob = lifecycleScope.launch(Dispatchers.IO) {
                withContext(Dispatchers.Main) {
                    binding.loader.visibility = View.VISIBLE
                }

                delay(200)
                val text = MediaPlayerHelper.getMediaInfo(mediaInfoFormatInput, EXAMPLE_TITLE, EXAMPLE_ARTIST, EXAMPLE_ALBUM)

                withContext(Dispatchers.Main) {
                    binding.loader.visibility = View.INVISIBLE
                    binding.mediaInfoFormatInputValue.text = text
                }

            }
        }
    }

    private fun setupListener() {
        binding.actionBack.setOnClickListener {
            onBackPressed()
        }
    }

    override fun onBackPressed() {
        Preferences.blockingBulk {
            mediaInfoFormat = viewModel.mediaInfoFormatInput.value ?: ""
        }
        super.onBackPressed()
    }

    companion object {
        const val EXAMPLE_TITLE = "Thunderstruck"
        const val EXAMPLE_ARTIST = "AC/DC"
        const val EXAMPLE_ALBUM = "The Razors Edge"
    }
}
