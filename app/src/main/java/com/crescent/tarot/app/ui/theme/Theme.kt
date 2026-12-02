package com.crescent.tarot.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/** 달의 타로 '밤하늘' 팔레트. 타로별의 밤하늘 색을 그대로 쓴다. */
object CrescentColors {
    val Background = Color(0xFF0C1226)
    val BackgroundDeep = Color(0xFF080D1D)
    val Horizon = Color(0xFF1D2A52)
    val Card = Color(0xFF151D38)
    val CardDeep = Color(0xFF101A33)
    val Gold = Color(0xFFE3B959)
    val GoldDeep = Color(0xFF8A6A45)
    val Moonlight = Color(0xFFF9E9C9)
    val Ink = Color(0xFFEEF1FA)
    val Muted = Color(0xFF93A0BE)
    val Line = Color(0xFF27335A)
    val OnGold = Color(0xFF131A30)
    val CardFace = Color(0xFFFFF8E7)
    val CardFaceEdge = Color(0xFFE8D9B0)
    // 모뉴먼트밸리 방향: 밤하늘에 앉는 조형물 색. 채도를 낮춰 금빛 액센트와 겹치지 않게 한다.
    val TerraceTop = Color(0xFF9A8FAE)
    val TerraceFront = Color(0xFF3A4468)
    val TerraceSide = Color(0xFF232C4A)
    val DawnRose = Color(0xFFD9A08C)
    val Sage = Color(0xFF9DB5A0)
}

private val ColorScheme = darkColorScheme(
    primary = CrescentColors.Gold,
    onPrimary = CrescentColors.OnGold,
    secondary = CrescentColors.Moonlight,
    background = CrescentColors.Background,
    surface = CrescentColors.Card,
    onSurface = CrescentColors.Ink,
    surfaceVariant = CrescentColors.CardDeep,
    onSurfaceVariant = CrescentColors.Muted,
    outline = CrescentColors.Line,
    surfaceContainerLowest = CrescentColors.BackgroundDeep
)

/** 영문·숫자 표기는 세리프로 달빛 편지처럼, 한글 본문은 기본 산세리프로
 *  또렷하게. 커스텀 폰트 파일은 쓰지 않는다. 폰트는 서버 없이
 *  기기에 있는 것만 쓴다. */
private val AppTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Bold,
        fontSize = 34.sp,
        letterSpacing = 0.5.sp,
        color = CrescentColors.Ink
    ),
    displayMedium = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Bold,
        fontSize = 26.sp,
        color = CrescentColors.Ink
    ),
    titleLarge = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        color = CrescentColors.Ink
    ),
    titleMedium = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 17.sp,
        color = CrescentColors.Ink
    ),
    bodyLarge = TextStyle(
        fontSize = 17.sp,
        lineHeight = 27.sp,
        color = CrescentColors.Ink
    ),
    bodyMedium = TextStyle(
        fontSize = 15.sp,
        lineHeight = 24.sp,
        color = CrescentColors.Ink
    ),
    bodySmall = TextStyle(
        fontSize = 13.sp,
        lineHeight = 20.sp,
        color = CrescentColors.Muted
    ),
    labelLarge = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        color = CrescentColors.Ink
    )
)

@Composable
fun CrescentTarotTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = ColorScheme,
        typography = AppTypography,
        content = content
    )
}
