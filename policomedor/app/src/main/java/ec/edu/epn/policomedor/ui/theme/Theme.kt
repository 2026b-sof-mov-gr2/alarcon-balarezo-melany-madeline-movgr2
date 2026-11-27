package ec.edu.epn.policomedor.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

val Verde = Color(0xFF173D2C)
val Naranja = Color(0xFFE5743A)
val Crema = Color(0xFFF7F4EC)
val Blanco = Color(0xFFFFFDF8)
val VerdeClaro = Color(0xFFE3EBE0)
val VerdeMenta = Color(0xFFB9D39B)
val Gris = Color(0xFFE9E7E1)
val Texto = Color(0xFF1B2B22)
val TextoSuave = Color(0xFF66726B)

private val PoliColors = lightColorScheme(
    primary = Verde,
    onPrimary = Crema,
    primaryContainer = VerdeClaro,
    onPrimaryContainer = Verde,
    secondary = Naranja,
    onSecondary = Texto,
    secondaryContainer = VerdeClaro,
    onSecondaryContainer = Verde,
    background = Crema,
    onBackground = Texto,
    surface = Blanco,
    onSurface = Texto,
    surfaceVariant = VerdeClaro,
    onSurfaceVariant = TextoSuave,
    surfaceContainer = Blanco,
    surfaceContainerLow = Blanco,
    surfaceContainerHigh = Blanco,
    surfaceContainerHighest = Blanco
)

private val Base = Typography()
private val PoliTypography = Base.copy(
    headlineSmall = Base.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
    titleLarge = Base.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
    titleMedium = Base.titleMedium.copy(fontWeight = FontWeight.Bold)
)

@Composable
fun PoliTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = PoliColors,
        typography = PoliTypography,
        shapes = Shapes(medium = RoundedCornerShape(20.dp)),
        content = content
    )
}
