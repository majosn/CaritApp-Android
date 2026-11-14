
package org.caritaspuebla.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge

import org.caritaspuebla.app.navigation.AppNavigation
import org.caritaspuebla.app.ui.theme.CaritappTheme
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        setContent {
            CaritappTheme {
                AppNavigation()
            }
        }
    }
}
