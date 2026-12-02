package com.elytelabs.designstudio.monetization

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import java.util.concurrent.TimeUnit

class TimedPassManager(context: Context) {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    companion object {
        private const val PREFS_NAME = "designstudio_timed_pass_prefs"
        private const val KEY_PASS_EXPIRY_MS = "key_pass_expiry_ms"
        const val DEFAULT_PASS_HOURS = 12
        const val DEFAULT_PASS_MS = 12 * 60 * 60 * 1000L
    }

    fun isPassActive(): Boolean {
        val expiry = prefs.getLong(KEY_PASS_EXPIRY_MS, 0L)
        return System.currentTimeMillis() < expiry
    }

    fun grantTimedPass(durationMillis: Long = DEFAULT_PASS_MS): Long {
        val now = System.currentTimeMillis()
        val currentExpiry = prefs.getLong(KEY_PASS_EXPIRY_MS, 0L)
        val newExpiry = if (now < currentExpiry) {
            currentExpiry + durationMillis
        } else {
            now + durationMillis
        }
        prefs.edit { putLong(KEY_PASS_EXPIRY_MS, newExpiry) }
        return newExpiry
    }

    fun grantTimedPassHours(hours: Int = DEFAULT_PASS_HOURS): Long {
        return grantTimedPass(TimeUnit.HOURS.toMillis(hours.toLong()))
    }

    fun grantTimedPassMinutes(minutes: Int): Long {
        return grantTimedPass(TimeUnit.MINUTES.toMillis(minutes.toLong()))
    }

    fun getRemainingMillis(): Long {
        val expiry = prefs.getLong(KEY_PASS_EXPIRY_MS, 0L)
        val diff = expiry - System.currentTimeMillis()
        return if (diff > 0) diff else 0L
    }

    fun getRemainingFormatted(): String {
        val remaining = getRemainingMillis()
        if (remaining <= 0) return "Expired"

        val hours = TimeUnit.MILLISECONDS.toHours(remaining)
        val minutes = TimeUnit.MILLISECONDS.toMinutes(remaining) % 60
        val seconds = TimeUnit.MILLISECONDS.toSeconds(remaining) % 60

        return when {
            hours > 0 -> "${hours}h ${minutes}m"
            minutes > 0 -> "${minutes}m ${seconds}s"
            else -> "${seconds}s"
        }
    }

    fun revokePass() {
        prefs.edit { remove(KEY_PASS_EXPIRY_MS) }
    }
}
