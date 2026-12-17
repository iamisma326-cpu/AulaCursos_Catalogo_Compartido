package pe.aulacursos

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.*
import androidx.compose.ui.graphics.Color
import pe.aulacursos.navegar.Navegacion

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val tonos =
                lightColorScheme(
                    primary = Color(0xFF116657),
                    secondary = Color(0xFF8B4D21),
                    background = Color(0xFFF8F5EC),
                    surface = Color(0xFFFFFBF2),
                    primaryContainer = Color(0xFFD6EBDC),
                )
            MaterialTheme(colorScheme = tonos) { Navegacion() }
        }
    }
}
