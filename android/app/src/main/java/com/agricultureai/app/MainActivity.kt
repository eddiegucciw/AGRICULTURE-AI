
package com.agricultureai.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.agricultureai.app.ui.AgricultureApp
import com.agricultureai.app.ui.SplashScreen
import com.agricultureai.app.ui.theme.AgricultureTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            AgricultureTheme {
                var splashFinished by remember {
                    mutableStateOf(false)
                }

                Surface(
                    modifier = Modifier.fillMaxSize()
                ) {
                    if (splashFinished) {
                        AgricultureApp()
                    } else {
                        SplashScreen(
                            onFinished = {
                                splashFinished = true
                            }
                        )
                    }
                }
            }
        }
    }
}
