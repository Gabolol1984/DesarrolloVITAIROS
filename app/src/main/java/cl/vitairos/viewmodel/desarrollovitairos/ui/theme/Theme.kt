package cl.vitairos.viewmodel.desarrollovitairos.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val Claro = lightColorScheme(
    primary = Color(0xFF163D34), onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFDFEBDC), onPrimaryContainer = Color(0xFF193C31),
    secondary = Color(0xFF43634D), onSecondary = Color.White,
    secondaryContainer = Color(0xFFD8E7D3), onSecondaryContainer = Color(0xFF203E2C),
    tertiary = Color(0xFF76523D), onTertiary = Color.White,
    tertiaryContainer = Color(0xFFF6E3D1), onTertiaryContainer = Color(0xFF432B1D),
    background = Color(0xFFFAF7EE), onBackground = Color(0xFF1A251E),
    surface = Color(0xFFFAF7EE), onSurface = Color(0xFF1A251E),
    surfaceVariant = Color(0xFFE3E9DC), onSurfaceVariant = Color(0xFF454E43),
    surfaceContainer = Color(0xFFF2EFE4), surfaceContainerHigh = Color(0xFFEAEDE2),
    outline = Color(0xFF68756A), outlineVariant = Color(0xFFC4CFC0)
)

private val Oscuro = darkColorScheme(
    primary = Color(0xFFA7D3BD), onPrimary = Color(0xFF17392D),
    primaryContainer = Color(0xFF2B4C3E), onPrimaryContainer = Color(0xFFDCEDE0),
    secondary = Color(0xFFB1CDB6), onSecondary = Color(0xFF24382A),
    secondaryContainer = Color(0xFF324637), onSecondaryContainer = Color(0xFFD7E9D9),
    tertiary = Color(0xFFF0BEA0), onTertiary = Color(0xFF492C1D),
    tertiaryContainer = Color(0xFF543C2D), onTertiaryContainer = Color(0xFFFFDFCD),
    background = Color(0xFF151E19), onBackground = Color(0xFFEDF3EA),
    surface = Color(0xFF151E19), onSurface = Color(0xFFEDF3EA),
    surfaceVariant = Color(0xFF37443A), onSurfaceVariant = Color(0xFFC5D2C7),
    surfaceContainer = Color(0xFF202B24), surfaceContainerHigh = Color(0xFF2A362E),
    outline = Color(0xFF9AAA9E), outlineVariant = Color(0xFF495B50)
)

@Composable
fun VitairosTheme(darkTheme: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (darkTheme) Oscuro else Claro,
        typography = Typography,
        shapes = Shapes(small = RoundedCornerShape(12.dp), medium = RoundedCornerShape(20.dp),
            large = RoundedCornerShape(28.dp)),
        content = content
    )
}
