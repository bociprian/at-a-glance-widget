package com.tommasoberlose.anotherwidget.ui.fragments.tabs

import android.Manifest
import android.app.Activity
import android.app.AlarmManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Canvas
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.AnimationUtils
import android.view.animation.LayoutAnimationController
import android.widget.ImageView
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInAccount
import com.google.android.gms.common.api.ApiException
import com.google.android.material.card.MaterialCardView
import com.google.android.material.transition.MaterialSharedAxis
import com.tommasoberlose.anotherwidget.R
import com.tommasoberlose.anotherwidget.components.CustomNotesDialog
import com.tommasoberlose.anotherwidget.components.GlanceSettingsDialog
import com.tommasoberlose.anotherwidget.databinding.FragmentTabGlanceBinding
import com.tommasoberlose.anotherwidget.global.Constants
import com.tommasoberlose.anotherwidget.global.Preferences
import com.tommasoberlose.anotherwidget.helpers.ActiveNotificationsHelper
import com.tommasoberlose.anotherwidget.helpers.AlarmHelper
import com.tommasoberlose.anotherwidget.helpers.GlanceProviderHelper
import com.tommasoberlose.anotherwidget.helpers.MediaPlayerHelper
import com.tommasoberlose.anotherwidget.models.GlanceProvider
import com.tommasoberlose.anotherwidget.receivers.ActivityDetectionReceiver
import com.tommasoberlose.anotherwidget.receivers.ActivityDetectionReceiver.Companion.FITNESS_OPTIONS
import com.tommasoberlose.anotherwidget.ui.activities.MainActivity
import com.tommasoberlose.anotherwidget.ui.viewmodels.MainViewModel
import com.tommasoberlose.anotherwidget.utils.*
import de.derteufel.lib.slimadapter.SlimAdapter
import de.derteufel.lib.slimadapter.SlimInjector
import de.derteufel.lib.slimadapter.viewinjector.IViewInjector
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class GlanceTabFragment : Fragment() {

    companion object {
        fun newInstance() = GlanceTabFragment()
    }

    private var dialog: GlanceSettingsDialog? = null
    private lateinit var adapter: SlimAdapter
    private lateinit var viewModel: MainViewModel
    private val list: ArrayList<Constants.GlanceProviderId> by lazy {
        GlanceProviderHelper.getGlanceProviders(requireContext())
    }
    private lateinit var binding: FragmentTabGlanceBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enterTransition = MaterialSharedAxis(MaterialSharedAxis.X, true)
        returnTransition = MaterialSharedAxis(MaterialSharedAxis.X, false)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {

        viewModel = ViewModelProvider(activity as MainActivity).get(MainViewModel::class.java)
        binding = FragmentTabGlanceBinding.inflate(inflater)

        binding.lifecycleOwner = this
        binding.viewModel = viewModel

        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // 1. Setup RecyclerView
        binding.providersList.setHasFixedSize(true)
        binding.providersList.isNestedScrollingEnabled = false
        binding.providersList.layoutManager = LinearLayoutManager(requireContext())

        adapter = SlimAdapter.create()

        // 2. Register Adapter with Explicit Injector Object
        adapter.register<GlanceProvider>(R.layout.glance_provider_item, object :
            SlimInjector<GlanceProvider?> {
            override fun onInject(data: GlanceProvider?, injector: IViewInjector<*>?) {
                val item = data ?: return
                // Safe context reference for the whole binding block
                val context = context ?: return
                val provider = Constants.GlanceProviderId.from(item.id) ?: return

                // Basic Text and Icon Setup
                injector?.text(R.id.title, item.title)
                    ?.with<ImageView>(R.id.icon, IViewInjector.Action { view ->
                        view?.setImageDrawable(ContextCompat.getDrawable(context, item.icon))
                    })
                    ?.clicked(R.id.item) {
                        if (provider == Constants.GlanceProviderId.CUSTOM_INFO) {
                            CustomNotesDialog(context) {
                                adapter.notifyItemRangeChanged(0, adapter.data?.size ?: 0)
                            }.show()
                        } else {
                            val activity = activity ?: return@clicked
                            val dialog = GlanceSettingsDialog(activity, provider) {
                                adapter.notifyItemRangeChanged(0, adapter.data?.size ?: 0)
                            }
                            dialog.setOnDismissListener { /* handle dismiss if needed */ }
                            dialog.show()
                        }
                    }

                // Visibility Logic
                var isVisible = false
                when (provider) {
                    Constants.GlanceProviderId.PLAYING_SONG -> {
                        if (ActiveNotificationsHelper.checkNotificationAccess(context)) {
                            MediaPlayerHelper.updatePlayingMediaInfo(context)
                            injector?.visibility(R.id.error_icon, View.GONE)
                                ?.visibility(R.id.info_icon, View.VISIBLE)
                                ?.text(R.id.label, if (Preferences.showMusic) context.getString(R.string.settings_visible) else context.getString(R.string.settings_not_visible))
                            isVisible = Preferences.showMusic
                        } else {
                            injector?.visibility(R.id.error_icon, if (Preferences.showMusic) View.VISIBLE else View.GONE)
                                ?.visibility(R.id.info_icon, if (Preferences.showMusic) View.GONE else View.VISIBLE)
                                ?.text(R.id.label, context.getString(R.string.settings_not_visible))
                            isVisible = false
                        }
                    }

                    Constants.GlanceProviderId.NEXT_CLOCK_ALARM -> {
                        val isWrong = AlarmHelper.isAlarmProbablyWrong(context)
                        val showAlarm = Preferences.showNextAlarm && !isWrong
                        injector?.text(R.id.label, if (showAlarm) context.getString(R.string.settings_visible) else context.getString(R.string.settings_not_visible))
                            ?.visibility(R.id.error_icon, if (Preferences.showNextAlarm && isWrong) View.VISIBLE else View.GONE)
                            ?.visibility(R.id.info_icon, if (!(Preferences.showNextAlarm && isWrong)) View.VISIBLE else View.GONE)
                        isVisible = showAlarm
                    }

                    Constants.GlanceProviderId.BATTERY_LEVEL_LOW -> {
                        injector?.text(R.id.label, if (Preferences.showBatteryCharging) context.getString(R.string.settings_visible) else context.getString(R.string.settings_not_visible))
                            ?.visibility(R.id.error_icon, View.GONE)
                            ?.visibility(R.id.info_icon, View.VISIBLE)
                        isVisible = Preferences.showBatteryCharging
                    }

                    Constants.GlanceProviderId.NOTIFICATIONS -> {
                        if (ActiveNotificationsHelper.checkNotificationAccess(context)) {
                            injector?.visibility(R.id.error_icon, View.GONE)
                                ?.visibility(R.id.info_icon, View.VISIBLE)
                                ?.text(R.id.label, if (Preferences.showNotifications) context.getString(R.string.settings_visible) else context.getString(R.string.settings_not_visible))
                            isVisible = Preferences.showNotifications
                        } else {
                            injector?.visibility(R.id.error_icon, if (Preferences.showNotifications) View.VISIBLE else View.GONE)
                                ?.visibility(R.id.info_icon, if (Preferences.showNotifications) View.GONE else View.VISIBLE)
                                ?.text(R.id.label, context.getString(R.string.settings_not_visible))
                            isVisible = false
                        }
                    }

                    Constants.GlanceProviderId.GREETINGS -> {
                        injector?.text(R.id.label, if (Preferences.showGreetings) context.getString(R.string.settings_visible) else context.getString(R.string.settings_not_visible))
                            ?.visibility(R.id.error_icon, View.GONE)
                            ?.visibility(R.id.info_icon, View.VISIBLE)
                        isVisible = Preferences.showGreetings
                    }

                    Constants.GlanceProviderId.CUSTOM_INFO -> {
                        injector?.text(R.id.label, if (Preferences.customNotes != "") context.getString(R.string.settings_visible) else context.getString(R.string.settings_not_visible))
                            ?.visibility(R.id.error_icon, View.GONE)
                            ?.visibility(R.id.info_icon, View.VISIBLE)
                        isVisible = Preferences.customNotes != ""
                    }

                    Constants.GlanceProviderId.GOOGLE_FIT_STEPS -> {
                        val account = GoogleSignIn.getLastSignedInAccount(context)
                        val hasPerms = GoogleSignIn.hasPermissions(account, FITNESS_OPTIONS) &&
                                (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q || context.checkGrantedPermission(Manifest.permission.ACTIVITY_RECOGNITION))

                        if (hasPerms) {
                            injector?.text(R.id.label, if (Preferences.showDailySteps) context.getString(R.string.settings_visible) else context.getString(R.string.settings_not_visible))
                                ?.visibility(R.id.error_icon, View.GONE)
                                ?.visibility(R.id.info_icon, View.VISIBLE)
                            isVisible = Preferences.showDailySteps
                        } else {
                            ActivityDetectionReceiver.unregisterFence(context)
                            injector?.visibility(R.id.error_icon, if (Preferences.showDailySteps) View.VISIBLE else View.GONE)
                                ?.visibility(R.id.info_icon, if (Preferences.showDailySteps) View.GONE else View.VISIBLE)
                                ?.text(R.id.label, context.getString(R.string.settings_not_visible))
                            isVisible = false
                        }
                    }

                    Constants.GlanceProviderId.EVENTS -> {
                        val showEvents = Preferences.showEventsAsGlanceProvider
                        val hasError = !Preferences.showEvents || !context.checkGrantedPermission(Manifest.permission.READ_CALENDAR)

                        injector?.text(R.id.label, if (showEvents && !hasError) context.getString(R.string.settings_visible) else context.getString(R.string.settings_not_visible))
                            ?.visibility(R.id.error_icon, if (showEvents && hasError) View.VISIBLE else View.GONE)
                            ?.visibility(R.id.info_icon, if (!(showEvents && hasError)) View.VISIBLE else View.GONE)
                        isVisible = showEvents
                    }
                    Constants.GlanceProviderId.WEATHER_ALERT -> {
                        val enabled = Preferences.showWeatherAlerts
                        val hasWeatherLocation = Preferences.showWeather && Preferences.customLocationLat.isNotBlank() && Preferences.customLocationLon.isNotBlank()
                        val hasAlert = Preferences.weatherPrecipitationType.isNotBlank()
                        injector?.text(R.id.label, if (enabled && hasWeatherLocation && hasAlert) context.getString(R.string.settings_visible) else context.getString(R.string.settings_not_visible))
                            ?.visibility(R.id.error_icon, if (enabled && !hasWeatherLocation) View.VISIBLE else View.GONE)
                            ?.visibility(R.id.info_icon, if (!(enabled && !hasWeatherLocation)) View.VISIBLE else View.GONE)
                        isVisible = enabled
                    }
                }

                // Apply Alpha based on visibility calculation
                val targetAlpha = if (isVisible) 1f else 0.25f
                injector?.alpha(R.id.title, targetAlpha)
                    ?.alpha(R.id.label, targetAlpha)
                    ?.alpha(R.id.icon, targetAlpha)
            }
        }).attachTo(binding.providersList)

        // 3. Setup ItemTouchHelper
        val mIth = ItemTouchHelper(object : ItemTouchHelper.SimpleCallback(
            ItemTouchHelper.UP or ItemTouchHelper.DOWN, 0
        ) {
            override fun onMove(
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                target: RecyclerView.ViewHolder
            ): Boolean {
                val fromPos = viewHolder.adapterPosition
                val toPos = target.adapterPosition

                // Swap items in the underlying list to keep data consistent
                if (fromPos < toPos) {
                    for (i in fromPos until toPos) {
                        java.util.Collections.swap(list, i, i + 1)
                    }
                } else {
                    for (i in fromPos downTo toPos + 1) {
                        java.util.Collections.swap(list, i, i - 1)
                    }
                }
                adapter.notifyItemMoved(fromPos, toPos)
                return true
            }

            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                // No swipe action
            }

            override fun isItemViewSwipeEnabled(): Boolean = false

            override fun clearView(recyclerView: RecyclerView, viewHolder: RecyclerView.ViewHolder) {
                super.clearView(recyclerView, viewHolder)
                GlanceProviderHelper.saveGlanceProviderOrder(list)

                // Reload data to ensure consistency
                val context = context ?: return
                val updatedList = list.mapNotNull {
                    GlanceProviderHelper.getGlanceProviderById(context, it)
                }
                adapter.updateData(updatedList.toMutableList())
            }

            override fun onChildDraw(
                c: Canvas, recyclerView: RecyclerView, viewHolder: RecyclerView.ViewHolder,
                dX: Float, dY: Float, actionState: Int, isCurrentlyActive: Boolean
            ) {
                val view = viewHolder.itemView as MaterialCardView
                val context = context ?: return

                if (isCurrentlyActive) {
                    ViewCompat.setElevation(view, 8f.convertDpToPixel(context))
                    view.setCardBackgroundColor(ContextCompat.getColor(context, R.color.cardBorder))
                } else {
                    ViewCompat.setElevation(view, 0f)
                    view.setCardBackgroundColor(ContextCompat.getColor(context, R.color.colorPrimary))
                }

                super.onChildDraw(c, recyclerView, viewHolder, dX, dY, actionState, isCurrentlyActive)
            }
        })
        mIth.attachToRecyclerView(binding.providersList)

        // 4. Scroll Listener
        binding.scrollView.viewTreeObserver.addOnScrollChangedListener {
            viewModel.fragmentScrollY.value = binding.scrollView.scrollY
        }

        // 5. Load Data asynchronously
        viewLifecycleOwner.lifecycleScope.launch(Dispatchers.IO) {
            delay(500)
            // Ensure we are attached before calling requireContext()
            if (!isAdded) return@launch

            val l = list.mapNotNull {
                GlanceProviderHelper.getGlanceProviderById(requireContext(), it)
            }

            withContext(Dispatchers.Main) {
                binding.loader.animate().scaleX(0f).scaleY(0f).alpha(0f).start()

                // Important: Convert to MutableList
                adapter.updateData(l.toMutableList())

                val controller = AnimationUtils.loadLayoutAnimation(requireContext(), R.anim.layout_animation_fall_down)
                binding.providersList.layoutAnimation = controller
                binding.providersList.scheduleLayoutAnimation()
            }
        }
    }

    private fun setupListener() {
    }

    private val nextAlarmChangeBroadcastReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            adapter.notifyItemRangeChanged(0, adapter.data?.size ?: 0)
        }
    }

    override fun onStart() {
        super.onStart()
        requireActivity().registerReceiver(
            nextAlarmChangeBroadcastReceiver,
            IntentFilter(AlarmManager.ACTION_NEXT_ALARM_CLOCK_CHANGED)
        )
        if (dialog != null) {
            dialog?.show()
        }
    }

    override fun onStop() {
        requireActivity().unregisterReceiver(nextAlarmChangeBroadcastReceiver)
        super.onStop()
    }

    override fun onActivityResult(
        requestCode: Int,
        resultCode: Int,
        data: Intent?,
    ) {
        when (requestCode) {
            1 -> {
                if (resultCode == Activity.RESULT_OK) {
                    adapter.notifyItemRangeChanged(0, adapter.data?.size ?: 0)
                } else {
                    Preferences.showDailySteps = false
                }

                if (dialog != null) {
                    dialog?.show()
                }
            }
            2 -> {
                try {
                    val account: GoogleSignInAccount? = GoogleSignIn.getSignedInAccountFromIntent(
                        data
                    ).getResult(ApiException::class.java)
                    if (!GoogleSignIn.hasPermissions(account, FITNESS_OPTIONS)) {
                        GoogleSignIn.requestPermissions(
                            requireActivity(),
                            1,
                            account,
                            FITNESS_OPTIONS
                        )
                    } else {
                        adapter.notifyItemRangeChanged(0, adapter.data?.size ?: 0)
                    }
                } catch (e: ApiException) {
                    e.printStackTrace()
                    Preferences.showDailySteps = false
                }

                if (dialog != null) {
                    dialog?.show()
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        adapter.notifyItemRangeChanged(0, adapter.data?.size ?: 0)
        if (dialog != null) {
            dialog?.show()
        }
    }
}
