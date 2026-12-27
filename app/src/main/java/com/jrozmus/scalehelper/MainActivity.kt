package com.jrozmus.scalehelper

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.remember
import com.jrozmus.scalehelper.ui.ScaleHelperScreen
import com.jrozmus.scalehelper.ui.ScaleSettings
import com.jrozmus.scalehelper.ui.theme.ScaleHelperTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            // Settings persist themselves, so re-reading them after a recreate is enough
            // to land back on the scale that was on screen.
            val settings = remember { ScaleSettings(applicationContext) }
            ScaleHelperTheme {
                ScaleHelperScreen(settings)
            }
        }
    }
}
