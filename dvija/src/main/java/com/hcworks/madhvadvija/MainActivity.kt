package com.hcworks.madhvadvija

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.hcworks.madhvadvija.container.AppContainer
import com.hcworks.madhvadvija.designsystem.MadhvaDvijaTheme
import com.hcworks.madhvadvija.ui.AppRoot

class MainActivity : ComponentActivity() {
    private val container: AppContainer get() = (application as DvijaApp).container

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            // One theme for the whole app (IBM Carbon, white). There is no dark theme and no theme switch.
            MadhvaDvijaTheme {
                AppRoot(container)
            }
        }
    }
}
