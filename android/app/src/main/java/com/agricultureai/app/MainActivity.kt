package com.agricultureai.app
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.agricultureai.app.ui.AgricultureApp
import com.agricultureai.app.ui.theme.AgricultureTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { AgricultureTheme { Surface(Modifier.fillMaxSize()) { AgricultureApp() } } }
    }
}
