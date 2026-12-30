package com.pebblify.tg

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pebblify.tg.core.SettingsStore
import com.pebblify.tg.tg.Td
import com.pebblify.tg.ui.PebbleTgRoot
import com.pebblify.tg.ui.theme.PebbleTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        if (Build.VERSION.SDK_INT >= 33 &&
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 1)
        }

        val settings = SettingsStore(this)

        setContent {
            val theme by settings.theme.collectAsStateWithLifecycle(initialValue = SettingsStore.THEME_SYSTEM)
            val apiId by settings.apiId.collectAsStateWithLifecycle(initialValue = 0)
            val apiHash by settings.apiHash.collectAsStateWithLifecycle(initialValue = "")
            val stage by Td.auth.collectAsStateWithLifecycle()
            val me by Td.me.collectAsStateWithLifecycle()
            val error by Td.error.collectAsStateWithLifecycle()
            val scope = rememberCoroutineScope()

            LaunchedEffect(apiId, apiHash) {
                if (apiId != 0 && apiHash.isNotBlank()) Td.start(applicationContext, apiId, apiHash)
            }

            val dark =
                when (theme) {
                    SettingsStore.THEME_LIGHT -> false
                    SettingsStore.THEME_DARK -> true
                    else -> isSystemInDarkTheme()
                }

            PebbleTheme(darkTheme = dark) {
                PebbleTgRoot(
                    stage = stage,
                    me = me,
                    error = error,
                    hasCredentials = apiId != 0,
                    theme = theme,
                    onSaveCredentials = { id, hash -> scope.launch { settings.saveCredentials(id, hash) } },
                    onPhone = Td::submitPhone,
                    onCode = Td::submitCode,
                    onPassword = Td::submitPassword,
                    onSetTheme = { value -> scope.launch { settings.setTheme(value) } },
                    onLogout = { Td.logOut() },
                )
            }
        }
    }
}
