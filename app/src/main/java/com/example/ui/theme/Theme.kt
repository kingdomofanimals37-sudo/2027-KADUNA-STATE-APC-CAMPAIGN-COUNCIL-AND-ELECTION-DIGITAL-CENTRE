package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

enum class BrandEnvironment(val wireValue: String, val displayName: String) {
    GOVERNMENT("GOVERNMENT", "Kaduna State Government"),
    CAMPAIGN("CAMPAIGN", "APC Campaign Council");

    companion object {
        fun fromWire(value: String?): BrandEnvironment =
            entries.firstOrNull { it.wireValue == value } ?: GOVERNMENT
    }
}

val LocalBrandEnvironment = staticCompositionLocalOf { BrandEnvironment.GOVERNMENT }

private val GovernmentLightColors = lightColorScheme(
    primary = GovDeepEmerald,
    onPrimary = Color.White,
    primaryContainer = GovSurfaceVariant,
    onPrimaryContainer = GovDeepEmerald,
    secondary = GovCeremonialGold,
    onSecondary = Color.White,
    secondaryContainer = GovGoldContainer,
    onSecondaryContainer = GovOnGoldContainer,
    tertiary = GovForestGreen,
    onTertiary = Color.White,
    background = GovLightCanvas,
    onBackground = GovInkPrimary,
    surface = GovSurfaceCard,
    onSurface = GovInkPrimary,
    surfaceVariant = GovSurfaceVariant,
    onSurfaceVariant = GovInkSecondary,
    outline = GovOutline,
    error = StatusCritical,
    onError = Color.White
)

private val GovernmentDarkColors = darkColorScheme(
    primary = GovDarkPrimary,
    onPrimary = GovDarkOnPrimary,
    primaryContainer = GovDeepEmerald,
    onPrimaryContainer = Color(0xFFC5F7DF),
    secondary = GovDarkGold,
    onSecondary = Color(0xFF3A2900),
    secondaryContainer = Color(0xFF533D0A),
    onSecondaryContainer = GovGoldContainer,
    tertiary = Color(0xFF7FD9B0),
    onTertiary = Color(0xFF003822),
    background = GovDarkCanvas,
    onBackground = Color(0xFFE7F0EC),
    surface = GovDarkSurface,
    onSurface = Color(0xFFE7F0EC),
    surfaceVariant = GovDarkSurfaceVariant,
    onSurfaceVariant = Color(0xFFB7CBC2),
    outline = Color(0xFF395447),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005)
)

private val CampaignLightColors = lightColorScheme(
    primary = ApcGreen,
    onPrimary = ApcWhite,
    primaryContainer = ApcGreenContainer,
    onPrimaryContainer = ApcOnGreenContainer,
    secondary = ApcRed,
    onSecondary = ApcWhite,
    secondaryContainer = ApcRedContainer,
    onSecondaryContainer = ApcOnRedContainer,
    tertiary = ApcGold,
    onTertiary = Color.White,
    tertiaryContainer = GovGoldContainer,
    onTertiaryContainer = GovOnGoldContainer,
    background = ApcLightCanvas,
    onBackground = GovInkPrimary,
    surface = ApcWhite,
    onSurface = GovInkPrimary,
    surfaceVariant = Color(0xFFEAF2ED),
    onSurfaceVariant = Color(0xFF3E5247),
    outline = Color(0xFFC4D4CB),
    error = ApcRed,
    onError = ApcWhite
)

private val CampaignDarkColors = darkColorScheme(
    primary = Color(0xFF54DC8E),
    onPrimary = Color(0xFF003919),
    primaryContainer = ApcDeepGreen,
    onPrimaryContainer = ApcGreenContainer,
    secondary = Color(0xFFFF6B73),
    onSecondary = Color(0xFF67000F),
    secondaryContainer = Color(0xFF8C0D1D),
    onSecondaryContainer = ApcRedContainer,
    tertiary = GovDarkGold,
    onTertiary = Color(0xFF3E2C04),
    background = Color(0xFF09130E),
    onBackground = Color(0xFFEBF2EE),
    surface = Color(0xFF111E18),
    onSurface = Color(0xFFEBF2EE),
    surfaceVariant = Color(0xFF1D3026),
    onSurfaceVariant = Color(0xFFBACCC2),
    outline = Color(0xFF3C5447),
    error = Color(0xFFFF898D),
    onError = Color(0xFF680010)
)

private val KsdcpcShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun KsdcpcTheme(
    environment: BrandEnvironment = BrandEnvironment.GOVERNMENT,
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = when (environment) {
        BrandEnvironment.GOVERNMENT -> if (darkTheme) GovernmentDarkColors else GovernmentLightColors
        BrandEnvironment.CAMPAIGN -> if (darkTheme) CampaignDarkColors else CampaignLightColors
    }

    CompositionLocalProvider(LocalBrandEnvironment provides environment) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = KsdcpcTypography,
            shapes = KsdcpcShapes,
            content = content
        )
    }
}
