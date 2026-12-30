package com.tommasoberlose.anotherwidget.ui.activities.tabs

import android.app.Activity
import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.snackbar.Snackbar
import com.tommasoberlose.anotherwidget.R
import com.tommasoberlose.anotherwidget.components.BottomSheetWeatherProviderSettings
import com.tommasoberlose.anotherwidget.databinding.ActivityWeatherProviderBinding
import com.tommasoberlose.anotherwidget.global.Constants
import com.tommasoberlose.anotherwidget.global.Preferences
import com.tommasoberlose.anotherwidget.helpers.WeatherHelper
import com.tommasoberlose.anotherwidget.ui.fragments.MainFragment
import com.tommasoberlose.anotherwidget.ui.viewmodels.tabs.WeatherProviderViewModel
import de.derteufel.lib.slimadapter.SlimAdapter
import de.derteufel.lib.slimadapter.SlimInjector
import de.derteufel.lib.slimadapter.viewinjector.IViewInjector
import kotlinx.coroutines.launch
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode

class WeatherProviderActivity : AppCompatActivity() {

    private lateinit var adapter: SlimAdapter
    private lateinit var viewModel: WeatherProviderViewModel
    private lateinit var binding: ActivityWeatherProviderBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        viewModel = ViewModelProvider(this).get(WeatherProviderViewModel::class.java)
        binding = ActivityWeatherProviderBinding.inflate(layoutInflater)

        binding.listView.setHasFixedSize(true)
        binding.listView.layoutManager = LinearLayoutManager(this)

        adapter = SlimAdapter.create()

        // Explicit implementation for the WeatherProvider enum type
        adapter.register<Constants.WeatherProvider>(R.layout.weather_provider_list_item, object :
            SlimInjector<Constants.WeatherProvider?> {
            override fun onInject(data: Constants.WeatherProvider?, injector: IViewInjector<*>?) {
                val provider = data ?: return
                val context = this@WeatherProviderActivity

                injector?.text(R.id.text, WeatherHelper.getProviderName(context, provider))
                    ?.clicked(R.id.item) {
                        handleProviderSelection(provider)
                    }
                    ?.clicked(R.id.radioButton) {
                        handleProviderSelection(provider)
                    }
                    ?.checked(R.id.radioButton, provider.rawValue == Preferences.weatherProvider)
                    ?.with<TextView>(R.id.text2, IViewInjector.Action { textView ->
                        textView?.text = when {
                            WeatherHelper.isKeyRequired(provider) -> context.getString(R.string.api_key_required_message)
                            provider == Constants.WeatherProvider.WEATHER_GOV -> context.getString(R.string.us_only_message)
                            provider == Constants.WeatherProvider.YR -> context.getString(R.string.celsius_only_message)
                            provider == Constants.WeatherProvider.OPEN_METEO || provider == Constants.WeatherProvider.BRIGHT_SKY -> context.getString(R.string.no_account_required_message)
                            else -> ""
                        }
                        textView?.isVisible = textView?.text?.isNotEmpty() == true
                    })
                    ?.clicked(R.id.action_configure) {
                        BottomSheetWeatherProviderSettings(context) {
                            context.lifecycleScope.launch {
                                binding.loader.isVisible = true
                                WeatherHelper.updateWeather(context)
                            }
                        }.show()
                    }
                    ?.visibility(R.id.action_configure, if (provider.rawValue == Preferences.weatherProvider) View.VISIBLE else View.GONE)
                    ?.with<TextView>(R.id.provider_error, IViewInjector.Action { errorView ->
                        val isCurrent = provider.rawValue == Preferences.weatherProvider
                        when {
                            isCurrent && Preferences.weatherProviderError != "" && Preferences.weatherProviderError != "-" -> {
                                errorView?.text = Preferences.weatherProviderError
                                errorView?.isVisible = true
                            }
                            isCurrent && Preferences.weatherProviderLocationError != "" -> {
                                errorView?.text = Preferences.weatherProviderLocationError
                                errorView?.isVisible = true
                            }
                            else -> errorView?.isVisible = false
                        }
                    })
                    ?.image(R.id.action_configure, ContextCompat.getDrawable(context, if (WeatherHelper.isKeyRequired(provider)) R.drawable.round_settings_24 else R.drawable.outline_info_24))
            }

            // Extracted helper logic to keep onInject clean
            private fun handleProviderSelection(provider: Constants.WeatherProvider) {
                val context = this@WeatherProviderActivity
                if (Preferences.weatherProvider != provider.rawValue) {
                    Preferences.weatherProviderError = "-"
                    Preferences.weatherProviderLocationError = ""
                }
                val oldValue = Preferences.weatherProvider
                Preferences.weatherProvider = provider.rawValue

                // Assuming these are Activity methods
                context.updateListItem(oldValue)
                context.updateListItem()

                binding.loader.isVisible = true
                context.lifecycleScope.launch {
                    WeatherHelper.updateWeather(context)
                }
            }
        }).attachTo(binding.listView)

        // Filter and convert to MutableList for the adapter
        val providerList = Constants.WeatherProvider.values().filter {
            it != Constants.WeatherProvider.HERE && it != Constants.WeatherProvider.ACCUWEATHER
        }.toMutableList()

        adapter.updateData(providerList)

        setupListener()
        subscribeUi(viewModel)
        setContentView(binding.root)
    }

    private fun subscribeUi(viewModel: WeatherProviderViewModel) {
        viewModel.weatherProviderError.observe(this) {
            updateListItem()
        }

        viewModel.weatherProviderLocationError.observe(this) {
            updateListItem()
        }
    }

    private fun updateListItem(provider: Int = Preferences.weatherProvider) {
        (adapter.data)?.forEachIndexed { index, item ->
            if (item is Constants.WeatherProvider && item.rawValue == provider) {
                adapter.notifyItemChanged(index)
            }
        }
    }

    private fun setupListener() {
        binding.actionBack.setOnClickListener {
            onBackPressed()
        }
    }

    override fun onBackPressed() {
        super.onBackPressed()
        setResult(RESULT_OK)
        finish()
    }

    override fun onResume() {
        super.onResume()
        EventBus.getDefault().register(this)
    }

    override fun onPause() {
        EventBus.getDefault().unregister(this)
        super.onPause()
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onMessageEvent(ignore: MainFragment.UpdateUiMessageEvent?) {
        binding.loader.isVisible = Preferences.weatherProviderError == "-"
        if (Preferences.weatherProviderError == "" && Preferences.weatherProviderLocationError == "") {
            Snackbar.make(binding.listView, getString(R.string.settings_weather_provider_api_key_subtitle_all_set), Snackbar.LENGTH_LONG).show()
        }
    }
}
