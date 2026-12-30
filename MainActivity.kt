package ir.forsat.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import ir.forsat.app.ui.ForsatApp
import ir.forsat.app.ui.theme.ForsatTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ForsatTheme {
                ForsatApp()
            }
        }
    }
}
