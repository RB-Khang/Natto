package dev.natto.app

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/** The manuscript-paper palette of the final design (docs/design/F-*.dc.html). Light only. */
object Ink {
    val paper = Color(0xFFFBFAF7)
    val paperDeep = Color(0xFFF3F0EA)
    val card = Color(0xFFFFFFFF)
    val ink = Color(0xFF1D1F24)
    val inkSoft = Color(0xFF3D414A)
    val muted = Color(0xFF545862)       // secondary text, 7.0:1 on paper
    val hairline = Color(0xFFE3DFD6)
    val rule = Color(0xFFD9D4C9)
    val persimmon = Color(0xFFA8401A)   // "what you are looking at now", 5.9:1 on paper
    val persimmonDeep = Color(0xFF7A2E10)
    val persimmonTint = Color(0xFFFBE6DC)
    val done = Color(0xFF1F5A3C)
    val highlight = Color(0xFFFFEDBF)
}

@OptIn(androidx.compose.ui.text.ExperimentalTextApi::class)
private fun literata(weight: FontWeight) = Font(
    R.font.literata, weight,
    variationSettings = FontVariation.Settings(FontVariation.weight(weight.weight), FontVariation.Setting("opsz", 24f)),
)

val Literata = FontFamily(literata(FontWeight.Normal), literata(FontWeight.SemiBold), literata(FontWeight.Bold))
val BeVietnam = FontFamily(
    Font(R.font.be_vietnam_pro_regular, FontWeight.Normal),
    Font(R.font.be_vietnam_pro_medium, FontWeight.Medium),
    Font(R.font.be_vietnam_pro_semibold, FontWeight.SemiBold),
    Font(R.font.be_vietnam_pro_bold, FontWeight.Bold),
)

private val typography = Typography(
    headlineMedium = TextStyle(fontFamily = Literata, fontWeight = FontWeight.SemiBold, fontSize = 26.sp, lineHeight = 32.sp, color = Ink.ink),
    titleLarge = TextStyle(fontFamily = Literata, fontWeight = FontWeight.SemiBold, fontSize = 20.sp, lineHeight = 26.sp, color = Ink.ink),
    titleMedium = TextStyle(fontFamily = BeVietnam, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, lineHeight = 22.sp),
    bodyLarge = TextStyle(fontFamily = BeVietnam, fontSize = 16.sp, lineHeight = 24.sp),
    bodyMedium = TextStyle(fontFamily = BeVietnam, fontSize = 14.sp, lineHeight = 20.sp),
    labelLarge = TextStyle(fontFamily = BeVietnam, fontWeight = FontWeight.SemiBold, fontSize = 14.sp),
    labelMedium = TextStyle(fontFamily = BeVietnam, fontWeight = FontWeight.Medium, fontSize = 12.sp),
)

@Composable
fun NattoTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Ink.persimmon, onPrimary = Color.White, primaryContainer = Ink.persimmonTint,
            onPrimaryContainer = Ink.persimmonDeep, background = Ink.paper, onBackground = Ink.ink,
            surface = Ink.paper, onSurface = Ink.ink, surfaceVariant = Ink.paperDeep, onSurfaceVariant = Ink.muted,
            outline = Ink.rule, outlineVariant = Ink.hairline, secondaryContainer = Ink.persimmonTint,
        ),
        typography = typography,
        content = content,
    )
}
