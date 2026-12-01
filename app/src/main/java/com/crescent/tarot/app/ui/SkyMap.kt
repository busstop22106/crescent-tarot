package com.crescent.tarot.app.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.crescent.tarot.app.data.MoonInfo
import com.crescent.tarot.app.data.SpreadKind
import com.crescent.tarot.app.ui.theme.CrescentColors
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/** 밤하늘 지도에 뜨는 천체. 스프레드 선택지를 느낌이 닮은
 *  별·행성으로 대치한다. 달은 오늘의 카드, 토성은 시간의 흐름,
 *  금성은 금(金)빛 돈의 기운, 해왕성은 마음의 깊은 곳,
 *  쌍성은 서로를 도는 두 사람이다. */
private enum class BodyKind { MOON, SATURN, VENUS, NEPTUNE, BINARY }

private data class SkyBody(
    val kind: BodyKind,
    val spread: SpreadKind,
    val label: String,
    val caption: String,
    val xFrac: Float,
    val yFrac: Float,
    val phase: Float
)

private val SKY_BODIES = listOf(
    SkyBody(
        kind = BodyKind.MOON,
        spread = SpreadKind.SINGLE,
        label = "오늘의 카드",
        caption = "오늘 하루를 비추는 한 장",
        xFrac = 0.72f,
        yFrac = 0.10f,
        phase = 0.0f
    ),
    SkyBody(
        kind = BodyKind.SATURN,
        spread = SpreadKind.PAST_PRESENT_FUTURE,
        label = "과거 · 현재 · 미래",
        caption = "흐름을 읽는 세 장",
        xFrac = 0.19f,
        yFrac = 0.36f,
        phase = 1.3f
    ),
    SkyBody(
        kind = BodyKind.VENUS,
        spread = SpreadKind.MONEY_ACHIEVEMENT,
        label = "금전 · 성취",
        caption = "일과 금전의 흐름을 읽는 세 장",
        xFrac = 0.52f,
        yFrac = 0.35f,
        phase = 2.6f
    ),
    SkyBody(
        kind = BodyKind.NEPTUNE,
        spread = SpreadKind.MIND_SITUATION_ADVICE,
        label = "마음 · 상황 · 조언",
        caption = "질문에 답하는 세 장",
        xFrac = 0.80f,
        yFrac = 0.60f,
        phase = 4.0f
    ),
    SkyBody(
        kind = BodyKind.BINARY,
        spread = SpreadKind.LOVE_RELATIONSHIP,
        label = "애정 · 관계",
        caption = "두 사람의 마음을 읽는 세 장",
        xFrac = 0.24f,
        yFrac = 0.68f,
        phase = 5.2f
    )
)

/** 밤하늘 지도. 천체를 누르면 그 스프레드로 바로 카드를 뽑는다. */
@Composable
fun SkyMap(
    moon: MoonInfo,
    reduceMotion: Boolean,
    onSelect: (SpreadKind) -> Unit,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "skyMotion")
    val time by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(9000, easing = LinearEasing)),
        label = "skyFloatTime"
    )
    val orbitAngle by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(14000, easing = LinearEasing)),
        label = "binaryOrbit"
    )
    val motionScale = if (reduceMotion) 0f else 1f

    BoxWithConstraints(modifier.height(400.dp)) {
        val mapWidth = maxWidth
        val mapHeight = maxHeight
        SKY_BODIES.forEach { body ->
            val floatY = (sin(time * 0.9f + body.phase) * 4f * motionScale).dp
            SkyBodyItem(
                body = body,
                moon = moon,
                orbitAngle = if (reduceMotion) 0.6f else orbitAngle,
                modifier = Modifier.offset(
                    x = mapWidth * body.xFrac - 64.dp,
                    y = mapHeight * body.yFrac - 30.dp + floatY
                ),
                onSelect = onSelect
            )
        }
    }
}

@Composable
private fun SkyBodyItem(
    body: SkyBody,
    moon: MoonInfo,
    orbitAngle: Float,
    modifier: Modifier = Modifier,
    onSelect: (SpreadKind) -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 1.12f else 1f,
        animationSpec = tween(150),
        label = "bodyPressScale"
    )
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .width(128.dp)
            .graphicsLayer(scaleX = scale, scaleY = scale)
            .clickable(
                interactionSource = interaction,
                indication = null,
                onClickLabel = "${body.label} 뽑기"
            ) { onSelect(body.spread) }
    ) {
        Canvas(Modifier.size(60.dp)) {
            val center = Offset(size.width / 2f, size.height / 2f)
            when (body.kind) {
                BodyKind.MOON -> drawMapMoon(center, size.minDimension * 0.30f, moon)
                BodyKind.SATURN -> drawSaturn(center, size.minDimension * 0.24f)
                BodyKind.VENUS -> drawVenus(center, size.minDimension * 0.26f)
                BodyKind.NEPTUNE -> drawNeptune(center, size.minDimension * 0.24f)
                BodyKind.BINARY -> drawBinaryStars(center, size.minDimension * 0.30f, orbitAngle)
            }
        }
        Text(
            text = body.label,
            fontWeight = FontWeight.SemiBold,
            fontSize = 13.sp,
            color = CrescentColors.Ink,
            textAlign = TextAlign.Center
        )
        Text(
            text = body.caption,
            fontSize = 11.sp,
            color = CrescentColors.Muted,
            textAlign = TextAlign.Center,
            maxLines = 1
        )
    }
}

private fun DrawScope.drawGlow(center: Offset, radius: Float, color: Color, alpha: Float) {
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(color.copy(alpha = alpha), Color.Transparent),
            center = center,
            radius = radius
        ),
        radius = radius,
        center = center
    )
}

/** 지도 위의 달. 날짜로 계산한 진짜 달 위상을 그대로 그린다.
 *  어두운 부분은 아예 그리지 않고 하늘을 비워둔다: 그림자 원반을
 *  그리면 달 옆에 검은 덩어리가 따로 떠 보이는 문제가 생긴다. */
private fun DrawScope.drawMapMoon(center: Offset, radius: Float, moon: MoonInfo) {
    drawGlow(center, radius * 2.8f, CrescentColors.Gold, 0.30f)
    val shadowDistance = (2f * radius * moon.illumination.toFloat()).coerceIn(0f, 2f * radius)
    val direction = if (moon.isWaxing) -1f else 1f
    val shadowCenter = center + Offset(direction * shadowDistance, 0f)
    val crescent = crescentPath(center, radius, shadowCenter)
    drawPath(
        crescent,
        brush = Brush.radialGradient(
            colors = listOf(CrescentColors.Moonlight, Color(0xFFE8D9B0), Color(0xFFD9C08A)),
            center = center + Offset(-radius * 0.3f, -radius * 0.3f),
            radius = radius * 1.45f
        )
    )
    // 크레이터는 초승달 안에만 그린다.
    clipPath(crescent) {
        val crater = CrescentColors.GoldDeep.copy(alpha = 0.14f)
        drawCircle(crater, radius * 0.16f, center + Offset(-radius * 0.32f, radius * 0.18f))
        drawCircle(crater, radius * 0.11f, center + Offset(radius * 0.28f, -radius * 0.30f))
    }
    val sparkle = center + Offset(radius * 1.55f, -radius * 0.9f)
    drawCircle(Color.White.copy(alpha = 0.8f), radius * 0.045f, sparkle)
}

/** 달 원반에서 그림자 원반을 뺀 초승달 모양. */
private fun crescentPath(center: Offset, radius: Float, shadowCenter: Offset): Path {
    val disc = Path().apply {
        addOval(Rect(center.x - radius, center.y - radius, center.x + radius, center.y + radius))
    }
    val shadow = Path().apply {
        addOval(
            Rect(
                shadowCenter.x - radius,
                shadowCenter.y - radius,
                shadowCenter.x + radius,
                shadowCenter.y + radius
            )
        )
    }
    return Path.combine(PathOperation.Difference, disc, shadow)
}

/** 토성. 고리(시간의 순환)가 과거·현재·미래를 감싼다. */
private fun DrawScope.drawSaturn(center: Offset, radius: Float) {
    val ringColor = Color(0xFFD9B77C)
    drawGlow(center, radius * 2.6f, ringColor, 0.22f)
    val ringSize = Size(radius * 3.4f, radius * 1.05f)
    val ringTopLeft = center - Offset(ringSize.width / 2f, ringSize.height / 2f)
    rotate(degrees = -20f, pivot = center) {
        drawOval(
            color = ringColor.copy(alpha = 0.75f),
            topLeft = ringTopLeft,
            size = ringSize,
            style = Stroke(width = radius * 0.26f)
        )
    }
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFFF0D49A), Color(0xFFD9AE6A), Color(0xFFB98A4E)),
            center = center + Offset(-radius * 0.3f, -radius * 0.3f),
            radius = radius * 1.4f
        ),
        radius = radius,
        center = center
    )
    // 행성 앞을 지나는 고리 아랫부분.
    rotate(degrees = -20f, pivot = center) {
        drawArc(
            color = ringColor.copy(alpha = 0.9f),
            startAngle = 20f,
            sweepAngle = 140f,
            useCenter = false,
            topLeft = ringTopLeft,
            size = ringSize,
            style = Stroke(width = radius * 0.26f)
        )
    }
}

/** 금성. 가장 밝고 금빛으로 빛나는 별. 돈의 기운을 닮았다. */
private fun DrawScope.drawVenus(center: Offset, radius: Float) {
    drawGlow(center, radius * 3.1f, Color(0xFFFFD97A), 0.45f)
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFFFFF6DC), Color(0xFFFFE49A), Color(0xFFE8B85C)),
            center = center + Offset(-radius * 0.25f, -radius * 0.25f),
            radius = radius * 1.4f
        ),
        radius = radius,
        center = center
    )
    drawCircle(
        Color.White.copy(alpha = 0.85f),
        radius * 0.14f,
        center + Offset(-radius * 0.32f, -radius * 0.32f)
    )
}

/** 해왕성. 깊고 푸른 행성. 마음의 깊은 곳을 닮았다. */
private fun DrawScope.drawNeptune(center: Offset, radius: Float) {
    drawGlow(center, radius * 2.7f, Color(0xFF6F9BE0), 0.30f)
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFF8FB4EC), Color(0xFF4A6DB5), Color(0xFF2B4A8F)),
            center = center + Offset(-radius * 0.3f, -radius * 0.3f),
            radius = radius * 1.4f
        ),
        radius = radius,
        center = center
    )
    drawArc(
        color = Color.White.copy(alpha = 0.20f),
        startAngle = 15f,
        sweepAngle = 150f,
        useCenter = false,
        topLeft = center - Offset(radius, radius),
        size = Size(radius * 2f, radius * 2f),
        style = Stroke(width = radius * 0.30f)
    )
    drawCircle(
        Color(0xFF1D3568).copy(alpha = 0.5f),
        radius * 0.18f,
        center + Offset(radius * 0.30f, radius * 0.22f)
    )
}

/** 쌍성. 서로를 돌며 빛나는 두 개의 별. 두 사람의 관계를 닮았다. */
private fun DrawScope.drawBinaryStars(center: Offset, orbitRadius: Float, angle: Float) {
    drawCircle(
        color = Color.White.copy(alpha = 0.22f),
        radius = orbitRadius,
        center = center,
        style = Stroke(width = 1.5f)
    )
    val first = center + Offset(cos(angle) * orbitRadius, sin(angle) * orbitRadius)
    val second = center - Offset(cos(angle) * orbitRadius, sin(angle) * orbitRadius)
    drawStar(first, orbitRadius * 0.30f, Color(0xFFFFE9B0))
    drawStar(second, orbitRadius * 0.22f, Color(0xFFBFD4FF))
}

private fun DrawScope.drawStar(center: Offset, radius: Float, color: Color) {
    drawGlow(center, radius * 3.2f, color, 0.45f)
    val ray = radius * 1.9f
    drawLine(
        color = Color.White.copy(alpha = 0.85f),
        start = center - Offset(ray, 0f),
        end = center + Offset(ray, 0f),
        strokeWidth = 2f
    )
    drawLine(
        color = Color.White.copy(alpha = 0.85f),
        start = center - Offset(0f, ray),
        end = center + Offset(0f, ray),
        strokeWidth = 2f
    )
    drawCircle(color, radius, center)
    drawCircle(Color.White.copy(alpha = 0.9f), radius * 0.45f, center)
}
