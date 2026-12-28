package com.altvlauncher.ui.home

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.leanback.widget.FocusHighlight
import androidx.leanback.widget.GridItemPresenter
import androidx.leanback.widget.Presenter
import androidx.leanback.widget.VerticalGridView
import com.altvlauncher.AlTvApplication
import com.altvlauncher.R
import com.altvlauncher.domain.model.AppInfo
import com.altvlauncher.manager.AppManager

private const val TAG = "HomeFragment"

/**
 * Home fragment: main launcher screen with a VerticalGridView of app cards.
 * Provides native Leanback D-pad navigation, focus highlighting and card focus.
 */
class HomeFragment : Fragment() {

    private lateinit var viewModel: HomeViewModel
    private lateinit var appManager: AppManager
    private lateinit var gridView: VerticalGridView

    private val appAdapter = androidx.leanback.widget.ArrayObjectAdapter(AppCardPresenter())

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val root = FrameLayout(requireContext())
        gridView = VerticalGridView(requireContext()).apply {
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
            setHorizontalGridSpacing(resources.getDimensionPixelSize(R.dimen.card_spacing_horizontal))
            setVerticalGridSpacing(resources.getDimensionPixelSize(R.dimen.card_spacing_vertical))
            setNumColumns(4) // adjusted per profile in onViewCreated
            isFocusable = true
            isFocusedByDefault = true
            focusHighlight = FocusHighlight()
        }
        root.addView(gridView)
        return root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val appContainer = (requireActivity().application as AlTvApplication).container
        appManager = appContainer.appManager

        viewModel = ViewModelProvider(this, HomeViewModelFactory(appContainer.appRepository)).get(
            HomeViewModel::class.java
        )

        gridView.adapter = appAdapter

        viewModel.apps.observe(viewLifecycleOwner) { apps ->
            Log.d(TAG, "Received ${apps.size} apps")
            appAdapter.clear()
            apps.forEach { app ->
                appAdapter.add(app)
            }
        }

        viewModel.loading.observe(viewLifecycleOwner) { loading ->
            // loading indicator could go here
        }
    }

    override fun onDestroyView() {
        gridView.adapter = null
        super.onDestroyView()
    }

    /** Presenter for a single app card in the grid. */
    private class AppCardPresenter : Presenter() {
        override fun onCreateViewHolder(parent: ViewGroup): Presenter.ViewHolder {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_app_card, parent, false)
            return ViewHolder(view)
        }

        override fun onBindViewHolder(viewHolder: Presenter.ViewHolder, item: Any) {
            (viewHolder as ViewHolder).bind(item as AppInfo)
        }

        override fun onUnbindViewHolder(viewHolder: Presenter.ViewHolder) {
            (viewHolder as ViewHolder).icon.setImageDrawable(null)
        }

        class ViewHolder(view: View) : Presenter.ViewHolder(view) {
            val icon: ImageView = view.findViewById(R.id.app_icon)
            val name: TextView = view.findViewById(R.id.app_name)

            fun bind(app: AppInfo) {
                name.text = app.displayName
                app.iconBytes?.let { bytes ->
                    val bitmap = android.graphics.BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                    if (bitmap != null) {
                        icon.setImageBitmap(bitmap)
                        return
                    }
                }
                icon.setImageResource(R.mipmap.ic_launcher)
            }
        }
    }
}

/** Factory for HomeViewModel. */
class HomeViewModelFactory(private val appRepository: com.altvlauncher.domain.repository.AppRepository) :
    androidx.lifecycle.ViewModelProvider.Factory {
    override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
        return HomeViewModel(appRepository) as T
    }
}