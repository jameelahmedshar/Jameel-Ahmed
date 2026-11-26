package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class StudySnapExtendedColors(
    val success: Color,
    val successContainer: Color,
    val amberAccent: Color,
    val amberContainer: Color,
    val onAmberContainer: Color,
    val paperSheet: Color,
    val hairline: Color
)

private val LightExtendedColors = StudySnapExtendedColors(
    success = ForestSage,
    successContainer = ForestSageContainer,
    amberAccent = ScholarAmber,
    amberContainer = ScholarAmberContainer,
    onAmberContainer = OnScholarAmberContainer,
    paperSheet = IvorySheetLight,
    hairline = WarmHairlineLight
)

private val DarkExtendedColors = StudySnapExtendedColors(
    success = ForestSageDark,
    successContainer = ForestSageContainerDark,
    amberAccent = AmberLightAccent,
    amberContainer = AmberContainerDark,
    onAmberContainer = OnAmberContainerDark,
    paperSheet = DeskSurfaceDark,
    hairline = WarmHairlineDark
)

val LocalStudySnapColors = staticCompositionLocalOf { LightExtendedColors }

private val StudySnapLightColorScheme = lightColorScheme(
    primary = AcademicIndigo,
    onPrimary = Color.White,
    primaryContainer = AcademicIndigoContainer,
    onPrimaryContainer = OnAcademicIndigoContainer,
    secondary = ScholarAmber,
    onSecondary = Color.White,
    secondaryContainer = ScholarAmberContainer,
    onSecondaryContainer = OnScholarAmberContainer,
    tertiary = ForestSage,
    onTertiary = Color.White,
    tertiaryContainer = ForestSageContainer,
    onTertiaryContainer = Color(0xFF0A3317),
    background = PaperCanvasLight,
    onBackground = DeepCharcoalInk,
    surface = IvorySheetLight,
    onSurface = DeepCharcoalInk,
    surfaceVariant = ParchmentSurfaceLight,
    onSurfaceVariant = MutedSlateInk,
    surfaceContainerLowest = IvorySheetLight,
    surfaceContainerLow = Color(0xFFFDF9F3),
    surfaceContainer = ParchmentSurfaceLight,
    surfaceContainerHigh = ParchmentElevatedLight,
    outline = WarmBorderLight,
    outlineVariant = WarmHairlineLight,
    error = CrimsonInk,
    onError = Color.White,
    errorContainer = CrimsonInkContainer,
    onErrorContainer = Color(0xFF690005)
)

private val StudySnapDarkColorScheme = darkColorScheme(
    primary = IndigoLightAccent,
    onPrimary = Color(0xFF0D1652),
    primaryContainer = IndigoContainerDark,
    onPrimaryContainer = OnIndigoContainerDark,
    secondary = AmberLightAccent,
    onSecondary = Color(0xFF362100),
    secondaryContainer = AmberContainerDark,
    onSecondaryContainer = OnAmberContainerDark,
    tertiary = ForestSageDark,
    onTertiary = Color(0xFF093819),
    tertiaryContainer = ForestSageContainerDark,
    onTertiaryContainer = Color(0xFFC3F5D2),
    background = CharcoalCanvasDark,
    onBackground = WarmCreamTextDark,
    surface = DeskSurfaceDark,
    onSurface = WarmCreamTextDark,
    surfaceVariant = DeskSurfaceElevatedDark,
    onSurfaceVariant = MutedStoneTextDark,
    surfaceContainerLowest = CharcoalCanvasDark,
    surfaceContainerLow = DeskSurfaceDark,
    surfaceContainer = DeskSurfaceElevatedDark,
    surfaceContainerHigh = Color(0xFF36312C),
    outline = WarmBorderDark,
    outlineVariant = WarmHairlineDark,
    error = CrimsonLightDark,
    onError = Color(0xFF56100E),
    errorContainer = CrimsonContainerDark,
    onErrorContainer = Color(0xFFFFDAD6)
)

private val StudySnapShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp)
)

@Composable
fun StudySnapTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) StudySnapDarkColorScheme else StudySnapLightColorScheme
    val extendedColors = if (darkTheme) DarkExtendedColors else LightExtendedColors

    CompositionLocalProvider(LocalStudySnapColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = StudySnapTypography,
            shapes = StudySnapShapes,
            content = content
        )
    }
}
