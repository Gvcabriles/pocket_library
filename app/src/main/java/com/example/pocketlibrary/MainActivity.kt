package com.example.pocketlibrary

import android.content.Context
import android.graphics.Color
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.os.Bundle
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.google.android.material.bottomnavigation.BottomNavigationView
import android.os.Handler
import android.widget.TextView

class MainActivity : AppCompatActivity() {
    private lateinit var connectionIndicator: ImageView
    private lateinit var connectionStatusText: TextView
    private lateinit var connectivityManager: ConnectivityManager
    private lateinit var networkCallback: ConnectivityManager.NetworkCallback
    private val handler = Handler()


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val bottomNav = findViewById<BottomNavigationView>(R.id.bottom_nav)
        bottomNav.itemIconTintList = null
        loadFragment(SearchFragment())

        bottomNav.setOnItemSelectedListener {
            when (it.itemId) {
                R.id.nav_search -> loadFragment(SearchFragment())
                R.id.nav_library -> loadFragment(LibraryFragment())
            }
            true
        }

        connectionStatusText = findViewById(R.id.connectionStatusText)
        connectionIndicator = findViewById(R.id.connection_indicator)

        connectivityManager = getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val networkRequest = NetworkRequest.Builder()
            .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            .build()

        networkCallback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network:Network) {
                runOnUiThread {
                    setIndicatorOnline(true)
                }
            }

            override fun onLost(network:Network) {
                runOnUiThread {
                    setIndicatorOnline(false)
                }
            }

            override fun onCapabilitiesChanged(
                network: Network,
                networkCapabilities: NetworkCapabilities
            ) {
                val hasInternet = networkCapabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                runOnUiThread {
                    setIndicatorOnline(hasInternet)
                }
            }
        }

        connectivityManager.registerNetworkCallback(networkRequest, networkCallback)

        val checkRunnable = object : Runnable {
            override fun run() {
                setIndicatorOnline(isNetworkAvailable())
                handler.postDelayed(this, 5000)
            }
        }
        handler.post(checkRunnable)

        val isOnline = isNetworkAvailable()
        setIndicatorOnline(isOnline)
    }

    override fun onDestroy() {
        super.onDestroy()
        connectivityManager.unregisterNetworkCallback(networkCallback)
    }

    private fun loadFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment)
            .commit()
    }

    private fun isNetworkAvailable(): Boolean {
        val network = connectivityManager.activeNetwork ?: return false
        val capabilities = connectivityManager.getNetworkCapabilities(network) ?: return false
        return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    private fun setIndicatorOnline(isOnline: Boolean) {
        if (isOnline) {
            connectionIndicator.setColorFilter(Color.GREEN)
            connectionStatusText.text = "Online"
        } else {
            connectionIndicator.setColorFilter(Color.RED)
            connectionStatusText.text = "Offline"
        }
    }
}
