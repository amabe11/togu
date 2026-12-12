package mercadito.app

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp

/** Paleta propia: verde de mercado como primario y naranja como secundario. */
private val coloresMercadito = lightColorScheme(
    primary = Color(0xFF2E7D32),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFC8E6C9),
    onPrimaryContainer = Color(0xFF0B3D0F),
    secondary = Color(0xFFEF6C00),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFFE0B2),
    onSecondaryContainer = Color(0xFF4A2000),
    tertiary = Color(0xFF00796B),
    onTertiary = Color.White,
    background = Color(0xFFFAFAF5),
    onBackground = Color(0xFF1B1C18),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF1B1C18),
    surfaceVariant = Color(0xFFE8EDE3),
    onSurfaceVariant = Color(0xFF43483F),
    outline = Color(0xFF74796E),
)

/** Agranda un estilo de texto un ~25 % para que se lea bien en un proyector. */
private fun TextStyle.grande(): TextStyle = copy(
    fontSize = fontSize.escalar(),
    lineHeight = lineHeight.escalar(),
)

private fun TextUnit.escalar(): TextUnit = if (this == TextUnit.Unspecified) this else (value * 1.25f).sp

private val tipografiaMercadito = Typography().let { base ->
    Typography(
        displayLarge = base.displayLarge.grande(),
        displayMedium = base.displayMedium.grande(),
        displaySmall = base.displaySmall.grande(),
        headlineLarge = base.headlineLarge.grande(),
        headlineMedium = base.headlineMedium.grande(),
        headlineSmall = base.headlineSmall.grande(),
        titleLarge = base.titleLarge.grande(),
        titleMedium = base.titleMedium.grande(),
        titleSmall = base.titleSmall.grande(),
        bodyLarge = base.bodyLarge.grande(),
        bodyMedium = base.bodyMedium.grande(),
        bodySmall = base.bodySmall.grande(),
        labelLarge = base.labelLarge.grande(),
        labelMedium = base.labelMedium.grande(),
        labelSmall = base.labelSmall.grande(),
    )
}

/** Tema Material 3 de toda la app. Todas las pantallas se dibujan dentro de él. */
@Composable
fun TemaMercadito(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = coloresMercadito,
        typography = tipografiaMercadito,
        content = content,
    )
}
