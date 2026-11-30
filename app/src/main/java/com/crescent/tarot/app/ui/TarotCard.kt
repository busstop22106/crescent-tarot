package com.crescent.tarot.app.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.crescent.tarot.app.data.DrawnCard
import com.crescent.tarot.app.data.TarotCard
import com.crescent.tarot.app.ui.theme.CrescentColors
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/** 카드 비율. 타로 카드의 5:8 비율이다. */
const val CARD_ASPECT = 5f / 8f

/** 카드 뒷면. 이미지 에셋 없이 Canvas로 그린다. 깊은 밤색 바탕에
 *  금빛 이중 테두리, 가운데 초승달, 흩어진 별. */
@Composable
fun CardBack(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .aspectRatio(CARD_ASPECT)
            .clip(RoundedCornerShape(16.dp))
            .background(
                Brush.verticalGradient(
                    listOf(CrescentColors.Card, CrescentColors.CardDeep)
                )
            )
            .border(1.dp, CrescentColors.Gold.copy(alpha = 0.55f), RoundedCornerShape(16.dp))
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val inset = 14f
            drawRoundRect(
                color = CrescentColors.Gold.copy(alpha = 0.28f),
                topLeft = Offset(inset, inset),
                size = size.copy(
                    width = size.width - inset * 2,
                    height = size.height - inset * 2
                ),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(22f, 22f),
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2f)
            )
            val rng = Random(7)
            repeat(26) {
                val x = inset + rng.nextFloat() * (size.width - inset * 2)
                val y = inset + rng.nextFloat() * (size.height - inset * 2)
                drawCircle(
                    Color.White.copy(alpha = 0.12f + rng.nextFloat() * 0.25f),
                    radius = 1.2f + rng.nextFloat() * 1.6f,
                    center = Offset(x, y)
                )
            }
            // 가운데 초승달.
            val center = Offset(size.width / 2f, size.height * 0.42f)
            val radius = size.width * 0.21f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(CrescentColors.Moonlight, Color(0xFFE8D9B0)),
                    center = center,
                    radius = radius * 1.3f
                ),
                radius = radius,
                center = center
            )
            drawCircle(
                color = CrescentColors.Card,
                radius = radius,
                center = center + Offset(-radius * 0.85f, -radius * 0.15f)
            )
        }
        Text(
            text = "초승달타로",
            color = CrescentColors.Gold.copy(alpha = 0.75f),
            fontSize = 10.sp,
            letterSpacing = 3.sp,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 14.dp)
        )
    }
}

/** 카드 앞면. 크림빛 바탕에 금빛 테두리, 큰 기호, 이름, 키워드.
 *  [compact]면 작은 슬롯·도감용으로 키워드와 아래 정보를 줄인다. */
@Composable
fun CardFaceView(
    card: TarotCard,
    reversed: Boolean,
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    Box(
        modifier = modifier
            .aspectRatio(CARD_ASPECT)
            .clip(RoundedCornerShape(16.dp))
            .background(
                Brush.verticalGradient(
                    listOf(CrescentColors.CardFace, CrescentColors.CardFaceEdge)
                )
            )
            .border(1.dp, CrescentColors.Gold.copy(alpha = 0.8f), RoundedCornerShape(16.dp))
            .graphicsLayer { rotationZ = if (reversed) 180f else 0f }
            .padding(if (compact) 6.dp else 14.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = card.englishName.uppercase(),
                fontFamily = FontFamily.Serif,
                fontSize = if (compact) 7.sp else 10.sp,
                letterSpacing = 1.5.sp,
                color = CrescentColors.GoldDeep,
                textAlign = TextAlign.Center,
                maxLines = 2
            )
            Spacer(Modifier.height(if (compact) 2.dp else 8.dp))
            Text(
                text = card.symbol,
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold,
                fontSize = if (compact) 22.sp else 46.sp,
                color = CrescentColors.GoldDeep,
                textAlign = TextAlign.Center
            )
            if (!compact) {
                Text(
                    text = card.suit?.let { "${it.koreanName} · ${it.element}" } ?: card.arcana,
                    fontSize = 11.sp,
                    color = CrescentColors.Muted,
                    textAlign = TextAlign.Center
                )
            }
            Spacer(Modifier.height(if (compact) 2.dp else 8.dp))
            Text(
                text = card.name,
                fontWeight = FontWeight.Bold,
                fontSize = if (compact) 11.sp else 21.sp,
                color = CrescentColors.OnGold,
                textAlign = TextAlign.Center
            )
            if (!compact) {
                Spacer(Modifier.height(10.dp))
                Row {
                    card.keywords.forEachIndexed { index, keyword ->
                        if (index > 0) {
                            Text(" · ", color = CrescentColors.Muted, fontSize = 12.sp)
                        }
                        Text(keyword, color = CrescentColors.GoldDeep, fontSize = 13.sp)
                    }
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    text = card.arcana,
                    fontSize = 11.sp,
                    color = CrescentColors.Muted,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

/** 뒤집기 카드. [flipped]가 되면 850ms 동안 Y축으로 돌아
 *  뒷면에서 앞면으로 넘어간다. 90도를 지나는 순간 앞뒷면이 바뀐다. */
@Composable
fun FlipCard(
    drawn: DrawnCard,
    flipped: Boolean,
    modifier: Modifier = Modifier,
    width: Dp = 200.dp,
    onFlipFinished: (() -> Unit)? = null
) {
    val rotation by animateFloatAsState(
        targetValue = if (flipped) 180f else 0f,
        animationSpec = tween(durationMillis = 850, easing = FastOutSlowInEasing),
        label = "cardFlip",
        finishedListener = { onFlipFinished?.invoke() }
    )
    Box(
        modifier = modifier
            .width(width)
            .height(width / CARD_ASPECT)
            .graphicsLayer {
                rotationY = rotation
                cameraDistance = 12f * density
            },
        contentAlignment = Alignment.Center
    ) {
        if (rotation <= 90f) {
            CardBack(Modifier.fillMaxSize())
        } else {
            Box(
                Modifier
                    .fillMaxSize()
                    .graphicsLayer { rotationY = 180f }
            ) {
                CardFaceView(drawn.card, drawn.reversed, Modifier.fillMaxSize())
            }
        }
    }
}

/** 카드를 뒤집는 순간 터지는 금빛 별가루. [trigger]가 바뀔 때마다
 *  한 번 재생된다. 입자는 시드로 정해져 매번 같은 별자리를 그린다. */
@Composable
fun StarBurst(trigger: Int, modifier: Modifier = Modifier, calmMode: Boolean = false) {
    if (calmMode || trigger <= 0) return
    val progress = remember(trigger) { Animatable(0f) }
    LaunchedEffect(trigger) {
        progress.snapTo(0f)
        progress.animateTo(1f, tween(1000, easing = FastOutSlowInEasing))
    }
    val particles = remember {
        val rng = Random(11)
        List(30) {
            val angle = rng.nextFloat() * (2f * Math.PI).toFloat()
            Particle(
                dx = cos(angle),
                dy = sin(angle),
                distance = 0.55f + rng.nextFloat() * 0.45f,
                size = 2f + rng.nextFloat() * 3.5f
            )
        }
    }
    val value = progress.value
    Canvas(modifier) {
        if (value <= 0f || value >= 1f) return@Canvas
        val maxRadius = size.minDimension * 0.62f
        drawCircle(
            color = CrescentColors.Gold.copy(alpha = (1f - value) * 0.45f),
            radius = maxRadius * value,
            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2f)
        )
        for (p in particles) {
            val radius = maxRadius * p.distance * value
            drawCircle(
                color = CrescentColors.Gold.copy(alpha = (1f - value) * 0.9f),
                radius = p.size * (1f - value * 0.4f),
                center = center + Offset(p.dx * radius, p.dy * radius)
            )
        }
    }
}

private data class Particle(val dx: Float, val dy: Float, val distance: Float, val size: Float)
