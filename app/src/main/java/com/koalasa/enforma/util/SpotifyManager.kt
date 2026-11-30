package com.koalasa.enforma.util

import android.content.Context
import android.content.Intent
import android.net.Uri

object SpotifyManager {
    private const val SPOTIFY_PACKAGE = "com.spotify.music"

    fun isInstalled(context: Context): Boolean = try {
        context.packageManager.getLaunchIntentForPackage(SPOTIFY_PACKAGE) != null
    } catch (_: Exception) {
        false
    }

    private fun spotifyTarget(query: String): Uri {
        val value = query.trim()
        return when {
            value.startsWith("spotify:", ignoreCase = true) -> Uri.parse(value)
            value.startsWith("https://", ignoreCase = true) || value.startsWith("http://", ignoreCase = true) -> Uri.parse(value)
            value.startsWith("open.spotify.com/", ignoreCase = true) -> Uri.parse("https://$value")
            else -> Uri.parse("https://open.spotify.com/search/${Uri.encode(value)}")
        }
    }

    private fun openApp(context: Context): Boolean = try {
        val intent = context.packageManager.getLaunchIntentForPackage(SPOTIFY_PACKAGE)
        if (intent == null) {
            false
        } else {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
            true
        }
    } catch (_: Exception) {
        false
    }

    fun open(context: Context, playlist: String): Boolean {
        if (!isInstalled(context)) return false
        val query = playlist.trim()
        if (query.isEmpty()) return openApp(context)
        val intent = Intent(Intent.ACTION_VIEW, spotifyTarget(query)).apply {
            setPackage(SPOTIFY_PACKAGE)
            addCategory(Intent.CATEGORY_BROWSABLE)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return try {
            context.startActivity(intent)
            true
        } catch (_: Exception) {
            openApp(context)
        }
    }
}
