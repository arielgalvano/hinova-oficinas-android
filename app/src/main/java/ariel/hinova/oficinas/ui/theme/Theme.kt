package ariel.hinova.oficinas.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = Preto,
    secondary = Preto,
    tertiary = Preto
)

private val LightColorScheme = lightColorScheme(
    primary = AzulCorp,
    secondary = AzulCorp,
    tertiary = AzulCorp
)

@Composable
fun OficinasTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        typography = Typography,
        content = content
    )
}