package ec.edu.epn.policomedor

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import ec.edu.epn.policomedor.ui.navigation.PoliApp
import ec.edu.epn.policomedor.ui.theme.PoliTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PoliTheme { PoliApp() }
        }
    }
}
