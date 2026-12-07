package com.franlop.android_firebase.utils

import android.util.Log
import com.franlop.android_firebase.R
import com.google.firebase.remoteconfig.ConfigUpdate
import com.google.firebase.remoteconfig.ConfigUpdateListener
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.google.firebase.remoteconfig.FirebaseRemoteConfigException
import com.google.firebase.remoteconfig.remoteConfigSettings
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

object RemoteConfigManager {
    const val WELCOME_MESSAGE_KEY = "welcome_message"

    private val remoteConfig = FirebaseRemoteConfig.getInstance().apply {
        setConfigSettingsAsync(remoteConfigSettings { minimumFetchIntervalInSeconds = 3600 })
        setDefaultsAsync(R.xml.remote_config_defaults)
    }

    /** Emite el valor actual y lo vuelve a emitir cuando cambia en la consola (tiempo real). */
    fun welcomeMessageFlow(): Flow<String> = callbackFlow {
        fun emitCurrent() { trySend(remoteConfig.getString(WELCOME_MESSAGE_KEY)) }
        emitCurrent()
        remoteConfig.fetchAndActivate().addOnCompleteListener { emitCurrent() }
        val registration = remoteConfig.addOnConfigUpdateListener(object : ConfigUpdateListener {
            override fun onUpdate(configUpdate: ConfigUpdate) {
                if (WELCOME_MESSAGE_KEY in configUpdate.updatedKeys) {
                    remoteConfig.activate().addOnCompleteListener { emitCurrent() }
                }
            }
            override fun onError(error: FirebaseRemoteConfigException) {
                Log.w("RemoteConfig", "Error en actualización en tiempo real", error)
            }
        })
        awaitClose { registration.remove() }
    }
}
