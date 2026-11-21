package com.hcworks.madhvadvija

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.remember
import com.hcworks.madhvadvija.container.AppContainer
import com.hcworks.madhvadvija.ui.AppRoot
import com.hcworks.madhvadvija.designsystem.MadhvaDvijaTheme
import com.hcworks.madhvadvija.designsystem.ThemeMode

class MainActivity : ComponentActivity() {
    private val container: AppContainer get() = (application as DvijaApp).container

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            // The theme follows the stored choice (Settings). Null (not loaded yet) and "system" both follow the device.
            val stored by remember { container.settings.observeTheme() }.collectAsState(initial = null)
            val mode = when (stored) {
                "light" -> ThemeMode.LIGHT
                "dark" -> ThemeMode.DARK
                else -> ThemeMode.SYSTEM
            }
            MadhvaDvijaTheme(mode = mode) {
                AppRoot(container)
            }
        }
    }
}
