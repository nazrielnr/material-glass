package com.materialglass.showcase

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.materialglass.showcase.glass.LocalGlassOpacity
import com.materialglass.showcase.motion.PushStack
import com.materialglass.showcase.motion.rememberNavigator
import com.materialglass.showcase.screens.Appearance
import com.materialglass.showcase.screens.HomeScreen
import com.materialglass.showcase.screens.PageScreen
import com.materialglass.showcase.theme.MaterialGlassTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val system = isSystemInDarkTheme()
            var dark by rememberSaveable { mutableStateOf(system) }
            LaunchedEffect(dark) {
                val style = if (dark) SystemBarStyle.dark(Color.TRANSPARENT)
                else SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                enableEdgeToEdge(style, style)
            }
            var dynamic by rememberSaveable { mutableStateOf(false) }
            var opacity by rememberSaveable { mutableFloatStateOf(0.5f) }
            val appearance = Appearance(
                dark, { dark = it },
                dynamic, { dynamic = it },
                opacity, { opacity = it }
            )
            MaterialGlassTheme(dark, dynamic) {
                CompositionLocalProvider(LocalGlassOpacity provides opacity) {
                    Surface {
                        val navigator = rememberNavigator("home")
                        PushStack(navigator) { key ->
                            if (key == "home") HomeScreen(navigator, appearance)
                            else PageScreen(key, navigator)
                        }
                    }
                }
            }
        }
    }
}
