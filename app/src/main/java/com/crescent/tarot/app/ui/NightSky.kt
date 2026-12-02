package com.crescent.tarot.app.ui

import android.app.ActivityManager
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.crescent.tarot.app.data.MoonInfo
import com.crescent.tarot.app.ui.theme.CrescentColors
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random
import kotlinx.coroutines.delay

/** 밤하늘의 품질. 메모리가 작은 폰에서는 별과 별똥별을 줄인다.
 *  타로별에서 WebView 3D가 저사양 폰에서 끊겼던 교훈을 네이티브에서
 *  되풀이하지 않기 위한 가벼운 적응이다. */
enum class SkyQuality(val starCount: Int, val shootingStars: Boolean) {
    FULL(170, true),
    LIGHT(80, false)
}

private data class StarSpec(
    val xFrac: Float,
    val yFrac: Float,
    val radius: Float,
    val phase: Float,
    val speed: Float,
    val baseAlpha: Float
)

@Composable
fun rememberSkyQuality(): SkyQuality {
    val context = LocalContext.current
    return remember {
        val manager = context.getSystemService(ActivityManager::class.java)
        if ((manager?.memoryClass ?: 512) <= 256) SkyQuality.LIGHT else SkyQuality.FULL
    }
}

/** 밤하늘 배경. 그라데이션 하늘 + 반짝이는 별 + 오늘의 달 + 별똥별.
 *
 *  달은 날짜로 계산한 달 위상 그대로 그린다. 초승달일수록 오른쪽에
 *  얇은 빛만 남고, 보름달에 가까워질수록 둥글게 차오른다. */
@Composable
fun NightSkyBackground(
    moon: MoonInfo,
    modifier: Modifier = Modifier,
    quality: SkyQuality = rememberSkyQuality(),
    calmMode: Boolean = false,
    showMoon: Boolean = true
) {
    val stars = remember(quality) {
        val rng = Random(42)
        List(quality.starCount) {
            StarSpec(
                xFrac = rng.nextFloat(),
                yFrac = rng.nextFloat() * 0.85f,
                radius = 0.8f + rng.nextFloat() * 1.7f,
                phase = rng.nextFloat() * (2f * PI.toFloat()),
                speed = 0.35f + rng.nextFloat() * 0.8f,
                baseAlpha = 0.35f + rng.nextFloat() * 0.55f
            )
        }
    }
    val transition = rememberInfiniteTransition(label = "starTwinkle")
    val time by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(11000, easing = LinearEasing)),
        label = "twinkleTime"
    )
    val density = LocalDensity.current

    Box(modifier) {
        Canvas(Modifier.fillMaxSize()) {
            val skyBrush = Brush.verticalGradient(
                colors = listOf(
                    CrescentColors.BackgroundDeep,
                    CrescentColors.Background,
                    CrescentColors.Horizon
                ),
                startY = 0f,
                endY = size.height
            )
            drawRect(skyBrush)
            // 수평선 근처 은은한 빛.
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        CrescentColors.Horizon.copy(alpha = 0.55f),
                        Color.Transparent
                    ),
                    center = Offset(size.width * 0.5f, size.height * 0.98f),
                    radius = size.width * 0.75f
                ),
                radius = size.width * 0.75f,
                center = Offset(size.width * 0.5f, size.height * 0.98f)
            )
            val twinkleScale = if (calmMode) 0.25f else 1f
            for (star in stars) {
                val twinkle = 0.5f + 0.5f * sin(time * star.speed + star.phase)
                val alpha = (star.baseAlpha * (0.55f + 0.45f * twinkle * twinkleScale))
                    .coerceIn(0.05f, 1f)
                drawCircle(
                    color = Color.White.copy(alpha = alpha),
                    radius = with(density) { star.radius.dp.toPx() } * 0.5f,
                    center = Offset(star.xFrac * size.width, star.yFrac * size.height)
                )
            }
            if (showMoon) {
                val moonRadius = minOf(size.width, size.height) * 0.105f
                drawMoon(
                    center = Offset(size.width * 0.74f, size.height * 0.16f),
                    radius = moonRadius,
                    moon = moon,
                    skyBrush = skyBrush
                )
            }
        }
        if (quality.shootingStars && !calmMode) {
            ShootingStarOverlay()
        }
    }
}

private fun DrawScope.drawMoon(
    center: Offset,
    radius: Float,
    moon: MoonInfo,
    skyBrush: Brush
) {
    // 달빛 후광.
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                CrescentColors.Gold.copy(alpha = 0.22f),
                CrescentColors.Gold.copy(alpha = 0.06f),
                Color.Transparent
            ),
            center = center,
            radius = radius * 2.6f
        ),
        radius = radius * 2.6f,
        center = center
    )
    // 달 원반. 왼쪽 위에서 빛이 오는 듯한 그라데이션.
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(CrescentColors.Moonlight, Color(0xFFE8D9B0), Color(0xFFD9C08A)),
            center = center + Offset(-radius * 0.3f, -radius * 0.3f),
            radius = radius * 1.45f
        ),
        radius = radius,
        center = center
    )
    // 희미한 크레이터.
    val crater = CrescentColors.GoldDeep.copy(alpha = 0.14f)
    drawCircle(crater, radius * 0.16f, center + Offset(-radius * 0.32f, radius * 0.18f))
    drawCircle(crater, radius * 0.11f, center + Offset(radius * 0.28f, -radius * 0.30f))
    drawCircle(crater, radius * 0.09f, center + Offset(radius * 0.15f, radius * 0.42f))
    // 그림자 원반. 하늘과 같은 그라데이션을 입혀 경계가 녹아들게 한다.
    // 차오르는 달은 왼쪽에서, 기우는 달은 오른쪽에서 그림자가 온다.
    val shadowDistance = (2f * radius * moon.illumination.toFloat()).coerceIn(0f, 2f * radius)
    val direction = if (moon.isWaxing) -1f else 1f
    drawCircle(
        brush = skyBrush,
        radius = radius,
        center = center + Offset(direction * shadowDistance, 0f)
    )
    // 달 옆 작은 반짝임.
    val sparkle = center + Offset(radius * 1.55f, -radius * 0.9f)
    drawCircle(Color.White.copy(alpha = 0.8f), radius * 0.045f, sparkle)
}

/** 가끔 하늘을 가로지르는 별똥별. */
@Composable
private fun ShootingStarOverlay() {
    var active by remember { mutableStateOf(false) }
    var progress by remember { mutableStateOf(0f) }
    LaunchedEffect(Unit) {
        val rng = Random(System.currentTimeMillis())
        while (true) {
            delay(9_000L + rng.nextLong(7_000L))
            active = true
            val start = System.currentTimeMillis()
            while (System.currentTimeMillis() - start < 950L) {
                progress = (System.currentTimeMillis() - start) / 950f
                delay(16L)
            }
            active = false
            progress = 0f
        }
    }
    if (!active) return
    Canvas(Modifier.fillMaxSize()) {
        val startX = size.width * 0.78f
        val startY = size.height * 0.10f
        val travel = size.width * 0.34f * progress
        val head = Offset(startX - travel, startY + travel * 0.42f)
        val tail = head + Offset(size.width * 0.10f, -size.width * 0.042f)
        drawLine(
            brush = Brush.linearGradient(
                colors = listOf(Color.White.copy(alpha = 0.9f), Color.Transparent),
                start = head,
                end = tail
            ),
            start = head,
            end = tail,
            strokeWidth = 2.5f
        )
        drawCircle(Color.White.copy(alpha = 0.9f), 3f, head)
    }
}
