package br.edu.novaroma.rotadosabor

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import br.edu.novaroma.rotadosabor.navigation.AppNavigation
import br.edu.novaroma.rotadosabor.ui.theme.AppTheme

// ENTRADA DO APP — 1º código executado
// → aplica o tema (ui/theme) → abre AppNavigation (navigation/AppNavigation.kt)
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            AppTheme {
                AppNavigation()
            }
        }
    }
}
