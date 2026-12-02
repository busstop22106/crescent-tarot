package com.crescent.tarot.app.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.crescent.tarot.app.ui.theme.CrescentColors
import kotlin.math.PI
import kotlin.math.sin

/** 달을 향해 오르는 작은 조형물. 모뉴먼트밸리에서 가져온 것은
 *  건축물·레벨이 아니라 원칙뿐이다: 말 대신 조형물로 안내하고,
 *  움직임은 느리고 고요하게, 장면은 오래 보고 싶게.
 *  계단·아치·초승달은 모두 이 파일에서 새로 그린 오리지널이다.
 *  이미지 에셋은 쓰지 않는다. */
@Composable
fun MonumentScene(
    calmMode: Boolean,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "monumentDrift")
    val time by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(18000, easing = LinearEasing)),
        label = "monumentTime"
    )
    val phase = if (calmMode) 0.8f else time
    val motionScale = if (calmMode) 0f else 1f

    Canvas(modifier) {
        val drift = sin(phase) * size.height * 0.008f * motionScale
        val shimmer = if (calmMode) 0.6f else 0.5f + 0.5f * sin(phase)
        val baseY = size.height * 0.94f
        val stepCount = 5
        val stepW = size.width * 0.16f

        // 수평선 뒤로 스미는 새벽빛.
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    CrescentColors.DawnRose.copy(alpha = 0.16f + 0.05f * shimmer),
                    Color.Transparent
                ),
                center = Offset(size.width * 0.55f, baseY - size.height * 0.10f),
                radius = size.width * 0.45f
            ),
            radius = size.width * 0.45f,
            center = Offset(size.width * 0.55f, baseY - size.height * 0.10f)
        )
        // 조형물 아래 부드러운 그림자.
        drawOval(
            color = Color.Black.copy(alpha = 0.25f),
            topLeft = Offset(size.width * 0.04f, baseY - 4f),
            size = Size(size.width * 0.92f, 14f)
        )
        // 왼쪽에서 오른쪽으로 오르는 다섯 단의 계단.
        var lastLeft = 0f
        var lastTop = 0f
        var lastHeight = 0f
        repeat(stepCount) { i ->
            val stepH = size.height * (0.10f + i * 0.055f)
            val left = size.width * 0.06f + i * stepW * 0.92f
            val top = baseY - stepH
            drawIsoStep(
                left = left,
                topY = top,
                boxWidth = stepW,
                boxHeight = stepH,
                drift = drift,
                topColor = CrescentColors.TerraceTop,
                frontColor = CrescentColors.TerraceFront,
                sideColor = CrescentColors.TerraceSide,
                edgeColor = CrescentColors.Gold.copy(alpha = 0.45f)
            )
            lastLeft = left
            lastTop = top
            lastHeight = stepH
        }
        // 가장 높은 단에 난 아치 문. 문 안쪽이 새벽빛으로 빛난다.
        val doorW = stepW * 0.34f
        val doorH = lastHeight * 0.45f
        val doorX = lastLeft + (stepW - doorW) / 2f
        val doorTop = lastTop + drift + lastHeight - doorH - 4f
        drawRoundRect(
            color = CrescentColors.DawnRose.copy(alpha = 0.85f),
            topLeft = Offset(doorX, doorTop),
            size = Size(doorW, doorH),
            cornerRadius = CornerRadius(doorW / 2f, doorW / 2f)
        )
        // 계단 끝에 뜬 얇은 초승달.
        val moonRadius = size.width * 0.055f
        val moonCenter = Offset(
            lastLeft + stepW * 0.62f,
            lastTop + drift - moonRadius * 2.4f
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    CrescentColors.Gold.copy(alpha = 0.22f + 0.06f * shimmer),
                    Color.Transparent
                ),
                center = moonCenter,
                radius = moonRadius * 2.8f
            ),
            radius = moonRadius * 2.8f,
            center = moonCenter
        )
        val crescent = crescentPath(
            center = moonCenter,
            radius = moonRadius,
            shadowCenter = moonCenter + Offset(-moonRadius * 0.34f, 0f)
        )
        drawPath(
            crescent,
            brush = Brush.radialGradient(
                colors = listOf(CrescentColors.Moonlight, Color(0xFFE8D9B0)),
                center = moonCenter + Offset(-moonRadius * 0.3f, -moonRadius * 0.3f),
                radius = moonRadius * 1.45f
            )
        )
        // 달 곁의 작은 반짝임 두 개.
        val sparkleAlpha = 0.35f + 0.4f * shimmer
        drawSparkleCross(
            center = moonCenter + Offset(moonRadius * 1.9f, -moonRadius * 1.1f),
            radius = moonRadius * 0.28f,
            alpha = sparkleAlpha
        )
        drawSparkleCross(
            center = Offset(size.width * 0.16f, size.height * 0.18f),
            radius = moonRadius * 0.22f,
            alpha = sparkleAlpha * 0.8f
        )
    }
}

/** 한 단의 아이소메트릭 상자. 윗면·정면·옆면 세 면만 그린다. */
private fun DrawScope.drawIsoStep(
    left: Float,
    topY: Float,
    boxWidth: Float,
    boxHeight: Float,
    drift: Float,
    topColor: Color,
    frontColor: Color,
    sideColor: Color,
    edgeColor: Color
) {
    val dx = boxWidth * 0.30f
    val dy = boxWidth * 0.16f
    val top = topY + drift
    val bottom = top + boxHeight
    drawRect(
        color = frontColor,
        topLeft = Offset(left, top),
        size = Size(boxWidth, boxHeight)
    )
    val side = Path().apply {
        moveTo(left + boxWidth, top)
        lineTo(left + boxWidth + dx, top - dy)
        lineTo(left + boxWidth + dx, bottom - dy)
        lineTo(left + boxWidth, bottom)
        close()
    }
    drawPath(side, sideColor)
    val topFace = Path().apply {
        moveTo(left, top)
        lineTo(left + dx, top - dy)
        lineTo(left + boxWidth + dx, top - dy)
        lineTo(left + boxWidth, top)
        close()
    }
    drawPath(topFace, topColor)
    drawLine(edgeColor, Offset(left, top), Offset(left + boxWidth, top), strokeWidth = 2f)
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

/** 네 갈래 반짝임. */
private fun DrawScope.drawSparkleCross(center: Offset, radius: Float, alpha: Float) {
    val color = Color.White.copy(alpha = alpha)
    drawLine(color, center - Offset(radius, 0f), center + Offset(radius, 0f), strokeWidth = 2f)
    drawLine(color, center - Offset(0f, radius), center + Offset(0f, radius), strokeWidth = 2f)
    drawCircle(color, radius * 0.22f, center)
}
