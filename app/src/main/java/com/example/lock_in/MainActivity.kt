package com.example.lock_in

import android.content.ComponentName
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.lock_in.ui.theme.Lock_inTheme

class MainActivity : ComponentActivity() {
    private var accessibilityEnabled by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Lock_inTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .padding(24.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Text("Bible focus", style = MaterialTheme.typography.headlineMedium)
                        Text(
                            "At 10:00pm, YouVersion is the only app allowed for 15 minutes. " +
                                "The first phone unlock from 6:00am to noon opens YouVersion " +
                                "and keeps other apps blocked for 15 minutes."
                        )

                        val bibleInstalled = packageManager
                            .getLaunchIntentForPackage(Prefs.YOUVERSION_PACKAGE) != null
                        Text(
                            if (bibleInstalled) {
                                "YouVersion is installed."
                            } else {
                                "YouVersion is not installed. Install it before enabling the lock."
                            }
                        )
                        Text(
                            if (accessibilityEnabled) {
                                "App redirection is enabled."
                            } else {
                                "Enable the accessibility service so Android can redirect other apps during a lock."
                            }
                        )
                        Text(
                            "For reliable tracking, allow Bible Focus to run without battery optimization."
                        )
                        Button(onClick = {
                            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
                        }) {
                            Text("Open accessibility settings")
                        }
                        Button(
                            enabled = bibleInstalled,
                            onClick = {
                                packageManager.getLaunchIntentForPackage(Prefs.YOUVERSION_PACKAGE)
                                    ?.let(::startActivity)
                            }
                        ) {
                            Text("Open YouVersion")
                        }
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        accessibilityEnabled = isLockServiceEnabled()
    }

    private fun isLockServiceEnabled(): Boolean {
        val service = ComponentName(this, BibleLockAccessibilityService::class.java)
            .flattenToString()
        return Settings.Secure.getString(
            contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        )
            ?.split(':')
            ?.any { it.equals(service, ignoreCase = true) }
            ?: false
    }
}
