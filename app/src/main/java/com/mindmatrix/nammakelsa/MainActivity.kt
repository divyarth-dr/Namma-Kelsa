package com.mindmatrix.nammakelsa

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import com.mindmatrix.nammakelsa.navigation.AppNavigation
import com.mindmatrix.nammakelsa.ui.theme.NammaKelsaTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            NammaKelsaTheme {
                AppNavigation(modifier = Modifier.fillMaxSize())
            }
        }
    }
}
