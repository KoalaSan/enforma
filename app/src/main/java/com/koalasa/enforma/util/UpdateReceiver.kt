package com.koalasa.enforma.util

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log

class UpdateReceiver : BroadcastReceiver() {
    companion object {
        private const val TAG = "UpdateReceiver"
    }

    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action == Intent.ACTION_MY_PACKAGE_REPLACED) {
            Log.d(TAG, "App updated via MY_PACKAGE_REPLACED")
            // The app was updated - could show a changelog or release notes
        }
    }
}