package edu.oregonstate.cs492.assignment4.ui

import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.util.Log
import android.view.Menu
import android.view.MenuInflater
import android.view.MenuItem
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.content.res.AppCompatResources
import androidx.core.view.MenuHost
import androidx.core.view.MenuProvider
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import androidx.preference.PreferenceManager
import com.bumptech.glide.Glide
import com.google.android.material.progressindicator.CircularProgressIndicator
import edu.oregonstate.cs492.assignment4.R
import edu.oregonstate.cs492.assignment4.data.ForecastLocation
import edu.oregonstate.cs492.assignment4.data.ForecastPeriod
import edu.oregonstate.cs492.assignment4.util.openWeatherEpochToDate

class CurrentWeatherFragment : Fragment(R.layout.fragment_current_weather) {
    private val viewModel: CurrentWeatherViewModel by viewModels()

    /*
     * Shared ViewModel scoped to the activity so MainActivity can also observe it for the
     * navigation drawer city list.
     */
    private val savedLocationsViewModel: SavedLocationsViewModel by activityViewModels()

    private val args: CurrentWeatherFragmentArgs by navArgs()

    private var currentWeather: ForecastPeriod? = null

    private lateinit var prefs: SharedPreferences

    private lateinit var weatherInfoView: View
    private lateinit var loadingErrorTV: TextView
    private lateinit var loadingIndicator: CircularProgressIndicator

    private lateinit var iconIV: ImageView
    private lateinit var cityTV: TextView
    private lateinit var dateTV: TextView
    private lateinit var tempTV: TextView
    private lateinit var cloudsTV: TextView
    private lateinit var windTV: TextView
    private lateinit var windDirIV: ImageView
    private lateinit var descriptionTV: TextView

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        weatherInfoView = view.findViewById(R.id.weather_info)
        loadingErrorTV = view.findViewById(R.id.tv_loading_error)
        loadingIndicator = view.findViewById(R.id.loading_indicator)

        iconIV = weatherInfoView.findViewById(R.id.iv_icon)
        cityTV = weatherInfoView.findViewById(R.id.tv_city)
        dateTV = weatherInfoView.findViewById(R.id.tv_date)
        tempTV = weatherInfoView.findViewById(R.id.tv_temp)
        cloudsTV = weatherInfoView.findViewById(R.id.tv_clouds)
        windTV = weatherInfoView.findViewById(R.id.tv_wind)
        windDirIV = weatherInfoView.findViewById(R.id.iv_wind_dir)
        descriptionTV = weatherInfoView.findViewById(R.id.tv_description)

        Log.d(tag, "Args: ${args}")

        prefs = PreferenceManager.getDefaultSharedPreferences(requireContext())

        /*
         * Observe weather data.  When a successful result arrives, bind it to the UI and persist
         * the city to the Room database using the current prefs lat/lon + city name from the API
         * response.  Using REPLACE conflict strategy on the DAO means no duplicates are stored.
         */
        viewModel.weather.observe(viewLifecycleOwner) { weather ->
            if (weather != null) {
                bind(weather)
                weatherInfoView.visibility = View.VISIBLE
                currentWeather = weather

                val latStr = prefs.getString(getString(R.string.pref_lat_key), "44.569722")
                val lonStr = prefs.getString(getString(R.string.pref_lon_key), "-123.278333")
                val lat = latStr?.toDoubleOrNull()
                val lon = lonStr?.toDoubleOrNull()
                val cityName = weather.name
                if (lat != null && lon != null && !cityName.isNullOrBlank()) {
                    savedLocationsViewModel.saveLocation(
                        ForecastLocation(
                            name = cityName,
                            lat = lat,
                            lon = lon,
                            lastViewed = System.currentTimeMillis()
                        )
                    )
                }
            }
        }

        viewModel.error.observe(viewLifecycleOwner) { error ->
            if (error != null) {
                loadingErrorTV.text = getString(R.string.loading_error, error.message)
                loadingErrorTV.visibility = View.VISIBLE
                Log.e(tag, "Error fetching forecast: ${error.message}")
                error.printStackTrace()
            }
        }

        viewModel.loading.observe(viewLifecycleOwner) { loading ->
            if (loading) {
                loadingIndicator.visibility = View.VISIBLE
                loadingErrorTV.visibility = View.INVISIBLE
                weatherInfoView.visibility = View.INVISIBLE
            } else {
                loadingIndicator.visibility = View.INVISIBLE
            }
        }

        val menuHost = requireActivity() as MenuHost
        menuHost.addMenuProvider(
            object : MenuProvider {
                override fun onCreateMenu(menu: Menu, menuInflater: MenuInflater) {
                    menuInflater.inflate(R.menu.current_weather_menu, menu)
                }

                override fun onMenuItemSelected(menuItem: MenuItem): Boolean {
                    return when (menuItem.itemId) {
                        R.id.action_five_day_forecast -> {
                            val directions = CurrentWeatherFragmentDirections.navigateToFiveDayForecast()
                            findNavController().navigate(directions)
                            true
                        }
                        R.id.action_share -> {
                            if (currentWeather != null) {
                                share(currentWeather!!)
                            }
                            true
                        }
                        else -> false
                    }
                }

            },
            viewLifecycleOwner,
            Lifecycle.State.STARTED
        )
    }

    override fun onResume() {
        super.onResume()
        val lat = prefs.getString(getString(R.string.pref_lat_key), "44.569722")
        val lon = prefs.getString(getString(R.string.pref_lon_key), "-123.278333")
        val units = prefs.getString(
            getString(R.string.pref_units_key),
            getString(R.string.pref_units_default_value)
        )
        viewModel.loadCurrentWeather(lat, lon, units, getString(R.string.openweather_api_key))
    }

    private fun bind(weather: ForecastPeriod) {
        Glide.with(this)
            .load(weather.iconUrl)
            .into(requireView().findViewById(R.id.iv_icon))

        cityTV.text = weather.name

        dateTV.text = getString(
            R.string.forecast_date_time,
            openWeatherEpochToDate(weather.epoch, weather.tzOffsetSec)
        )

        tempTV.text = getString(R.string.forecast_temp, weather.temp)

        cloudsTV.text = getString(R.string.forecast_clouds, weather.cloudCover)
        val cloudsIcon = AppCompatResources.getDrawable(requireContext(), R.drawable.ic_outline_cloud_24)
        val cloudsIconSize = (cloudsTV.lineHeight * 0.75).toInt()
        cloudsIcon?.setBounds(0, 0, cloudsIconSize, cloudsIconSize)
        cloudsTV.setCompoundDrawables(cloudsIcon, null, null, null)

        windTV.text = getString(R.string.forecast_wind, weather.windSpeed, "")
        val windIcon = AppCompatResources.getDrawable(requireContext(), R.drawable.ic_baseline_air_24)
        val windIconSize = (windTV.lineHeight * 0.75).toInt()
        windIcon?.setBounds(0, 0, windIconSize, windIconSize)
        windTV.setCompoundDrawables(windIcon, null, null, null)

        windDirIV.rotation = weather.windDirDeg.toFloat()

        descriptionTV.text = weather.description
    }

    private fun share(weather: ForecastPeriod) {
        val shareText = getString(
            R.string.share_weather_text,
            weather.name,
            getString(R.string.forecast_temp, weather.temp),
            weather.description
        )
        val intent: Intent = Intent().apply {
            action = Intent.ACTION_SEND
            putExtra(Intent.EXTRA_TEXT, shareText)
            type = "text/plain"
        }
        startActivity(Intent.createChooser(intent, null))
    }
}
