package com.gymfitmanager.app.utils

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities

class NetworkMonitor(context: Context) {

    private val connectivityManager =
        context.applicationContext.getSystemService(
            Context.CONNECTIVITY_SERVICE
        ) as ConnectivityManager

    /**
     * Comprueba si existe una conexión de red validada.
     */
    fun hayConexion(): Boolean {

        val redActiva =
            connectivityManager.activeNetwork ?: return false

        val capacidades =
            connectivityManager.getNetworkCapabilities(redActiva)
                ?: return false

        return capacidades.hasCapability(
            NetworkCapabilities.NET_CAPABILITY_INTERNET
        ) && capacidades.hasCapability(
            NetworkCapabilities.NET_CAPABILITY_VALIDATED
        )
    }
}
