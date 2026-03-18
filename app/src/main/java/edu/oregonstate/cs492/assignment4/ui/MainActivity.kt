package edu.oregonstate.cs492.assignment4.ui

import android.os.Bundle
import android.view.Menu
import android.view.SubMenu
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.drawerlayout.widget.DrawerLayout
import androidx.navigation.findNavController
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.navigateUp
import androidx.navigation.ui.setupActionBarWithNavController
import androidx.preference.PreferenceManager
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.navigation.NavigationView
import edu.oregonstate.cs492.assignment4.R
import edu.oregonstate.cs492.assignment4.data.ForecastLocation

class MainActivity : AppCompatActivity() {

    private lateinit var appBarConfig: AppBarConfiguration
    private lateinit var drawerLayout: DrawerLayout
    private lateinit var navView: NavigationView

    private val savedLocationsViewModel: SavedLocationsViewModel by viewModels()

    private var citiesSubMenu: SubMenu? = null

    private val CITY_ITEM_ID_BASE = 1000

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        drawerLayout = findViewById(R.id.drawer_layout)
        navView = findViewById(R.id.nav_view)

        val navHostFragment = supportFragmentManager.findFragmentById(
            R.id.nav_host_fragment
        ) as NavHostFragment
        val navController = navHostFragment.navController

        appBarConfig = AppBarConfiguration(navController.graph, drawerLayout)

        val appBar: MaterialToolbar = findViewById(R.id.top_app_bar)
        setSupportActionBar(appBar)
        setupActionBarWithNavController(navController, appBarConfig)

        // Add a sub-menu for saved cities below the static items
        citiesSubMenu = navView.menu.addSubMenu(
            Menu.NONE, Menu.NONE, Menu.NONE,
            getString(R.string.nav_drawer_cities_header)
        )

        // Observe saved locations and rebuild the cities sub-menu whenever the list changes
        savedLocationsViewModel.locations.observe(this) { locations ->
            populateCitiesSubMenu(locations)
        }

        navView.setNavigationItemSelectedListener { menuItem ->
            when (menuItem.itemId) {
                R.id.current_weather -> {
                    // Pop everything off the back stack and go to current weather
                    navController.popBackStack(R.id.current_weather, false)
                    drawerLayout.closeDrawers()
                }
                R.id.five_day_forecast -> {
                    // Always navigate fresh to five day forecast
                    navController.popBackStack(R.id.current_weather, false)
                    navController.navigate(R.id.five_day_forecast)
                    drawerLayout.closeDrawers()
                }
                R.id.settings -> {
                    // Always navigate fresh to settings
                    navController.popBackStack(R.id.current_weather, false)
                    navController.navigate(R.id.settings)
                    drawerLayout.closeDrawers()
                }
                else -> {
                    // Dynamic city items
                    val index = menuItem.itemId - CITY_ITEM_ID_BASE
                    val locations = savedLocationsViewModel.locations.value
                    if (locations != null && index >= 0 && index < locations.size) {
                        onCitySelected(locations[index])
                    }
                }
            }
            true
        }
    }

    private fun populateCitiesSubMenu(locations: List<ForecastLocation>) {
        val subMenu = citiesSubMenu ?: return
        subMenu.clear()
        locations.forEachIndexed { index, location ->
            subMenu.add(Menu.NONE, CITY_ITEM_ID_BASE + index, index, location.name)
        }
    }

    private fun onCitySelected(location: ForecastLocation) {
        // Update SharedPreferences so the weather screen fetches the right city
        val prefs = PreferenceManager.getDefaultSharedPreferences(this)
        prefs.edit()
            .putString(getString(R.string.pref_lat_key), location.lat.toString())
            .putString(getString(R.string.pref_lon_key), location.lon.toString())
            .apply()

        // Update "last viewed" timestamp in the database
        savedLocationsViewModel.updateLastViewed(location.lat, location.lon)

        // Navigate to current weather, clearing the back stack
        val navController = findNavController(R.id.nav_host_fragment)
        navController.popBackStack(R.id.current_weather, false)
        navController.navigate(R.id.current_weather)

        drawerLayout.closeDrawers()
    }

    override fun onSupportNavigateUp(): Boolean {
        val navController = findNavController(R.id.nav_host_fragment)
        return navController.navigateUp(appBarConfig) || super.onSupportNavigateUp()
    }
}