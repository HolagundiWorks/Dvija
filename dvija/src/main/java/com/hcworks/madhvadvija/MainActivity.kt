package com.hcworks.madhvadvija

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.hcworks.madhvadvija.container.AppContainer
import com.hcworks.madhvadvija.ui.AppRoot
import com.hcworks.madhvadvija.ui.theme.MadhvaDvijaTheme
import com.hcworks.madhvadvija.ui.theme.ThemeMode

class MainActivity : ComponentActivity() {
    private val container by lazy { AppContainer(applicationContext) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MadhvaDvijaTheme(mode = ThemeMode.SYSTEM) {
                AppRoot(container)
            }
        }
    }
}
