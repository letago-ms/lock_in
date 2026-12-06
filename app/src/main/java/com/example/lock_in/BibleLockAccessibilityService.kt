package com.example.lock_in

import android.accessibilityservice.AccessibilityService
import android.app.KeyguardManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Handler
import android.os.Looper
import android.os.PowerManager
import android.view.accessibility.AccessibilityEvent
import androidx.core.content.ContextCompat

class BibleLockAccessibilityService : AccessibilityService() {
    private val handler = Handler(Looper.getMainLooper())
    private var receiverRegistered = false
    private var screenWasOff = false

    private val userPresentReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            when (intent.action) {
                Intent.ACTION_SCREEN_OFF -> screenWasOff = true
                Intent.ACTION_USER_PRESENT -> handleUnlock()
            }
        }
    }

    private val eveningRunnable = object : Runnable {
        override fun run() {
            val now = System.currentTimeMillis()
            if (Prefs.eveningLockUntil(now) > now) launchYouVersion()
            scheduleNextEveningLock()
        }
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        screenWasOff = !(getSystemService(POWER_SERVICE) as PowerManager).isInteractive
        ContextCompat.registerReceiver(
            this,
            userPresentReceiver,
            IntentFilter().apply {
                addAction(Intent.ACTION_SCREEN_OFF)
                addAction(Intent.ACTION_USER_PRESENT)
            },
            ContextCompat.RECEIVER_NOT_EXPORTED
        )
        receiverRegistered = true
        enforceCurrentLock()
        scheduleNextEveningLock()
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        val packageName = event?.packageName?.toString() ?: return
        val now = System.currentTimeMillis()

        if (packageName == SYSTEM_UI_PACKAGE) return

        if (screenWasOff &&
            !(getSystemService(KEYGUARD_SERVICE) as KeyguardManager).isKeyguardLocked
        ) {
            handleUnlock(now)
        }
        val activeUntil = activeLockUntil(now)
        if (now < activeUntil && packageName != Prefs.YOUVERSION_PACKAGE) {
            launchYouVersion()
        }
    }

    override fun onInterrupt() = Unit

    override fun onDestroy() {
        handler.removeCallbacks(eveningRunnable)
        if (receiverRegistered) unregisterReceiver(userPresentReceiver)
        super.onDestroy()
    }

    private fun handleUnlock() {
        handleUnlock(System.currentTimeMillis())
    }

    private fun handleUnlock(now: Long) {
        screenWasOff = false
        val preferences = getSharedPreferences(Prefs.PREFERENCES_NAME, MODE_PRIVATE)
        val lastTriggeredDay = preferences.getString(Prefs.MORNING_LOCK_DAY, null)
        val morningTriggered = Prefs.shouldTriggerMorning(now, lastTriggeredDay)

        preferences.edit().apply {
            if (morningTriggered) {
                putLong(
                    Prefs.MORNING_LOCK_UNTIL,
                    now + Prefs.LOCK_MINUTES * 60L * 1000L
                )
                putString(Prefs.MORNING_LOCK_DAY, Prefs.morningDayKey(now))
            }
        }.apply()

        if (morningTriggered || now < activeLockUntil(now)) launchYouVersion()
    }

    private fun enforceCurrentLock() {
        val now = System.currentTimeMillis()
        if (now < activeLockUntil(now)) launchYouVersion()
    }

    private fun activeLockUntil(now: Long): Long {
        val morningUntil = getSharedPreferences(Prefs.PREFERENCES_NAME, MODE_PRIVATE)
            .getLong(Prefs.MORNING_LOCK_UNTIL, 0L)
        return maxOf(morningUntil, Prefs.eveningLockUntil(now))
    }

    private fun launchYouVersion() {
        val launchIntent = packageManager
            .getLaunchIntentForPackage(Prefs.YOUVERSION_PACKAGE) ?: return
        launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
        startActivity(launchIntent)
    }

    private fun scheduleNextEveningLock() {
        handler.removeCallbacks(eveningRunnable)
        val now = System.currentTimeMillis()
        val delay = (Prefs.nextEveningStart(now) - now).coerceAtLeast(0L)
        handler.postDelayed(eveningRunnable, delay)
    }

    private companion object {
        const val SYSTEM_UI_PACKAGE = "com.android.systemui"
    }
}
