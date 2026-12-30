package com.tommasoberlose.anotherwidget.ui.activities.tabs

import android.Manifest
import android.app.Activity
import android.location.Address
import android.location.Geocoder
import android.os.Bundle
import android.text.method.LinkMovementMethod
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.chibatching.kotpref.bulk
import com.karumi.dexter.Dexter
import com.karumi.dexter.MultiplePermissionsReport
import com.karumi.dexter.PermissionToken
import com.karumi.dexter.listener.PermissionRequest
import com.karumi.dexter.listener.multi.MultiplePermissionsListener
import com.tommasoberlose.anotherwidget.R
import com.tommasoberlose.anotherwidget.databinding.ActivityTimeZoneSelectorBinding
import com.tommasoberlose.anotherwidget.global.Preferences
import com.tommasoberlose.anotherwidget.network.TimeZonesApi
import com.tommasoberlose.anotherwidget.network.WeatherNetworkApi
import com.tommasoberlose.anotherwidget.ui.viewmodels.tabs.TimeZoneSelectorViewModel
import com.tommasoberlose.anotherwidget.ui.widgets.MainWidget
import com.tommasoberlose.anotherwidget.utils.toast
import de.derteufel.lib.slimadapter.SlimAdapter
import de.derteufel.lib.slimadapter.SlimInjector
import de.derteufel.lib.slimadapter.viewinjector.IViewInjector
import kotlinx.coroutines.*

class TimeZoneSelectorActivity : AppCompatActivity() {

    private lateinit var adapter: SlimAdapter
    private lateinit var viewModel: TimeZoneSelectorViewModel
    private lateinit var binding: ActivityTimeZoneSelectorBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        viewModel = ViewModelProvider(this).get(TimeZoneSelectorViewModel::class.java)
        binding = ActivityTimeZoneSelectorBinding.inflate(layoutInflater)

        binding.geonameCredits.movementMethod = LinkMovementMethod.getInstance()

        binding.listView.setHasFixedSize(true)
        binding.listView.layoutManager = LinearLayoutManager(this)

        adapter = SlimAdapter.create()
        adapter
            // 1. Registration for the "No Time Zone" option (String)
            .register<String>(R.layout.custom_location_item, object : SlimInjector<String?> {
                override fun onInject(data: String?, injector: IViewInjector<*>?) {
                    val context = this@TimeZoneSelectorActivity
                    injector?.text(R.id.text, context.getString(R.string.no_time_zone_label))
                        ?.clicked(R.id.text) {
                            Preferences.bulk {
                                altTimezoneId = ""
                                altTimezoneLabel = ""
                            }
                            MainWidget.updateWidget(context)
                            context.setResult(Activity.RESULT_OK)
                            context.finish()
                        }
                }
            })
            // 2. Registration for the Time Zone Search results (Address)
            .register<Address>(R.layout.custom_location_item, object : SlimInjector<Address?> {
                override fun onInject(data: Address?, injector: IViewInjector<*>?) {
                    val item = data ?: return
                    val context = this@TimeZoneSelectorActivity

                    injector?.text(R.id.text, item.getAddressLine(0))
                        ?.clicked(R.id.item) {
                            binding.loader.visibility = View.VISIBLE

                            // Use the activity's lifecycleScope for the network call
                            context.lifecycleScope.launch {
                                val id = withContext(Dispatchers.IO) {
                                    try {
                                        val networkApi = TimeZonesApi(context)
                                        networkApi.getTimeZone(item.latitude.toString(), item.longitude.toString())
                                    } catch (e: Exception) {
                                        null
                                    }
                                }

                                if (id != null) {
                                    Preferences.bulk {
                                        altTimezoneId = id
                                        altTimezoneLabel = try {
                                            item.locality ?: item.getAddressLine(0)
                                        } catch (ex: Exception) {
                                            item.getAddressLine(0)
                                        }
                                    }
                                    MainWidget.updateWidget(context)
                                    context.setResult(Activity.RESULT_OK)
                                    context.finish()
                                } else {
                                    binding.loader.visibility = View.INVISIBLE
                                    context.toast(context.getString(R.string.time_zone_search_error_message))
                                }
                            }
                        }
                }
            })
            .attachTo(binding.listView)

        // UI Observation
        viewModel.addresses.observe(this) { addresses ->
            // Combine Default string with results and convert to MutableList
            val combined = (listOf("Default") + (addresses ?: emptyList())).toMutableList()
            adapter.updateData(combined)
        }

        setupListener()
        subscribeUi(binding, viewModel)
        binding.location.requestFocus()
        setContentView(binding.root)
    }

    private var searchJob: Job? = null

    private fun subscribeUi(binding: ActivityTimeZoneSelectorBinding, viewModel: TimeZoneSelectorViewModel) {
        binding.viewModel = viewModel
        binding.lifecycleOwner = this

        viewModel.addresses.observe(this, Observer {
            adapter.updateData((listOf("Default") + it).toMutableList())
            binding.loader.visibility = View.INVISIBLE
        })

        viewModel.locationInput.observe(this, Observer { location ->
            binding.loader.visibility = View.VISIBLE
            searchJob?.cancel()
            searchJob = lifecycleScope.launch(Dispatchers.IO) {
                delay(200)
                val list = if (location == null || location == "") {
                    viewModel.addresses.value!!
                } else {
                    val coder = Geocoder(this@TimeZoneSelectorActivity)
                    try {
                        coder.getFromLocationName(location, 10) as ArrayList<Address>
                    } catch (ignored: Exception) {
                        emptyList<Address>()
                    }
                }
                withContext(Dispatchers.Main) {
                    viewModel.addresses.value = list
                    binding.loader.visibility = View.INVISIBLE
                }

            }
            binding.clearSearch.isVisible = location.isNotBlank()
        })
    }

    private fun setupListener() {
        binding.actionBack.setOnClickListener {
            onBackPressed()
        }

        binding.clearSearch.setOnClickListener {
            viewModel.locationInput.value = ""
        }
    }
}
