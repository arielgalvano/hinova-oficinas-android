package ariel.hinova.oficinas

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import ariel.hinova.oficinas.core.navigation.AppNavGraph
import ariel.hinova.oficinas.ui.theme.OficinasTheme
import dagger.hilt.android.AndroidEntryPoint


@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            OficinasTheme {
                AppNavGraph()
            }
        }
    }
}









