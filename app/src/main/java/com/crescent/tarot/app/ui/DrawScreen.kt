package com.crescent.tarot.app.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.crescent.tarot.app.data.DrawnCard
import com.crescent.tarot.app.data.MoonPhase
import com.crescent.tarot.app.data.TarotDeckData
import com.crescent.tarot.app.ui.theme.CrescentColors
import java.time.LocalDate
import kotlin.math.abs
import kotlin.math.sin
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** 카드 뽑기 화면. 부채꼴로 펼쳐진 덱을 손가락으로 훑어보고,
 *  가운데 카드를 누르면 카드가 중앙으로 날아와 뒤집힌 뒤
 *  자리로 내려앉는다. 세 장을 다 뽑으면 결과 보기가 열린다. */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun DrawScreen(
    viewModel: CrescentViewModel,
    onReadingReady: () -> Unit,
    onBackHome: () -> Unit
) {
    val moon = remember { MoonPhase.forDate(LocalDate.now()) }
    val remaining = viewModel.remainingOrder
    val picked = viewModel.picked
    val spread = viewModel.spread
    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()

    val lazyListState = rememberLazyListState()
    val flingBehavior = rememberSnapFlingBehavior(lazyListState)

    var flying by remember { mutableStateOf<DrawnCard?>(null) }
    var pickLocked by remember { mutableStateOf(false) }
    var flyingFlipped by remember { mutableStateOf(false) }
    var flyingSettled by remember { mutableStateOf(false) }
    var burstTrigger by remember { mutableIntStateOf(0) }
    val shuffleProgress = remember { Animatable(0f) }

    suspend fun playShuffle() {
        shuffleProgress.snapTo(0f)
        shuffleProgress.animateTo(1f, tween(750))
    }

    LaunchedEffect(Unit) {
        if (remaining.isNotEmpty()) {
            lazyListState.scrollToItem(remaining.size / 2)
        }
        playShuffle()
    }

    // 뽑기 연출: 날아오르기 → 뒤집기 → 별가루 → 자리로.
    LaunchedEffect(flying) {
        val card = flying
        if (card == null) {
            pickLocked = false
            return@LaunchedEffect
        }
        flyingFlipped = false
        flyingSettled = false
        delay(180L)
        flyingFlipped = true
        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
        delay(900L)
        burstTrigger++
        delay(650L)
        flyingSettled = true
        delay(420L)
        flying = null
        flyingFlipped = false
    }

    fun pickAt(listIndex: Int) {
        if (flying != null || pickLocked) return
        if (lazyListState.isScrollInProgress) return
        if (listIndex !in remaining.indices) return
        pickLocked = true
        val drawn = viewModel.pickAt(listIndex) ?: run {
            pickLocked = false
            return
        }
        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
        flying = drawn
        scope.launch {
            val rest = viewModel.remainingOrder
            if (rest.isNotEmpty()) {
                val target = listIndex.coerceIn(0, rest.size - 1)
                if (target < lazyListState.layoutInfo.totalItemsCount) {
                    lazyListState.scrollToItem(target)
                }
            }
        }
    }

    val flyingAlpha by animateFloatAsState(
        targetValue = if (flyingSettled) 0f else 1f,
        animationSpec = tween(380),
        label = "flyingFade"
    )

    Box(Modifier.fillMaxSize()) {
        NightSkyBackground(
            moon = moon,
            modifier = Modifier.fillMaxSize(),
            calmMode = viewModel.calmMode
        )
        Column(Modifier.fillMaxSize()) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp, end = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBackHome) {
                    Icon(
                        Icons.Filled.ArrowBack,
                        contentDescription = "돌아가기",
                        tint = CrescentColors.Ink
                    )
                }
                Text(
                    text = spread.title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = CrescentColors.Ink,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.width(48.dp))
            }
            Text(
                text = "뽑은 카드 ${picked.size} / ${spread.slotCount} · 남은 카드 ${remaining.size}장",
                color = CrescentColors.Muted,
                fontSize = 13.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(14.dp))
            // 뽑은 카드를 담는 자리들.
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                spread.labels.forEachIndexed { index, label ->
                    val drawn = picked.getOrNull(index)
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(horizontal = 7.dp)
                    ) {
                        if (drawn != null) {
                            CardFaceView(
                                card = drawn.card,
                                reversed = drawn.reversed,
                                modifier = Modifier.width(62.dp),
                                compact = true
                            )
                        } else {
                            Box(
                                Modifier
                                    .width(62.dp)
                                    .height(62.dp / CARD_ASPECT)
                                    .border(
                                        1.dp,
                                        CrescentColors.Line,
                                        RoundedCornerShape(12.dp)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("✦", color = CrescentColors.Muted, fontSize = 16.sp)
                            }
                        }
                        Spacer(Modifier.height(5.dp))
                        Text(
                            text = if (drawn?.reversed == true) "$label · 역방향" else label,
                            color = CrescentColors.Muted,
                            fontSize = 12.sp
                        )
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            // 부채꼴 덱. 네이티브 스크롤 + 스냅으로 훑어본다.
            BoxWithConstraints(
                Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                val cardWidth = 100.dp
                LazyRow(
                    state = lazyListState,
                    flingBehavior = flingBehavior,
                    contentPadding = PaddingValues(horizontal = (maxWidth - cardWidth) / 2),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxSize()
                ) {
                    itemsIndexed(remaining, key = { _, faceIndex -> faceIndex }) { listIndex, faceIndex ->
                        val layoutInfo = lazyListState.layoutInfo
                        val itemInfo = layoutInfo.visibleItemsInfo
                            .firstOrNull { it.index == listIndex }
                        val delta = if (itemInfo != null) {
                            val viewportCenter =
                                (layoutInfo.viewportStartOffset + layoutInfo.viewportEndOffset) / 2f
                            val itemCenter = itemInfo.offset + itemInfo.size / 2f
                            ((itemCenter - viewportCenter) / (itemInfo.size + 6f)).coerceIn(-3f, 3f)
                        } else {
                            3f
                        }
                        val closeness = (1f - abs(delta) / 3f).coerceIn(0f, 1f)
                        val jitter = shuffleProgress.value
                        Box(
                            Modifier
                                .width(cardWidth)
                                .height(cardWidth / CARD_ASPECT)
                                .graphicsLayer {
                                    rotationZ = delta * 6f
                                    translationY = abs(delta) * 26f
                                    scaleX = 0.86f + closeness * 0.14f
                                    scaleY = 0.86f + closeness * 0.14f
                                    translationX = sin(jitter * 12f + listIndex * 0.7f) *
                                        14f * (1f - jitter)
                                    alpha = 0.55f + closeness * 0.45f
                                }
                                .clickable(enabled = flying == null) {
                                    if (abs(delta) < 0.6f) {
                                        pickAt(listIndex)
                                    } else {
                                        scope.launch {
                                            lazyListState.animateScrollToItem(listIndex)
                                        }
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            CardBack(Modifier.fillMaxSize())
                            // 가운데 카드에만 금빛 안내를 띄운다.
                            if (abs(delta) < 0.6f && flying == null) {
                                Text(
                                    text = "눌러서 뽑기",
                                    color = CrescentColors.Gold,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier
                                        .align(Alignment.BottomCenter)
                                        .padding(bottom = 30.dp)
                                )
                            }
                        }
                    }
                }
            }
            Text(
                text = when {
                    viewModel.isComplete() -> "세 장을 다 뽑았어요. 달빛이 결과를 기다리고 있어요."
                    flying != null -> "카드가 달빛을 받고 있어요."
                    else -> "덱을 좌우로 훑어보고, 마음이 가는 카드를 눌러보세요."
                },
                color = CrescentColors.Muted,
                fontSize = 13.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 32.dp)
            )
            Spacer(Modifier.height(12.dp))
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        viewModel.reshuffle()
                        scope.launch {
                            playShuffle()
                            if (remaining.isNotEmpty()) {
                                lazyListState.animateScrollToItem(remaining.size / 2)
                            }
                        }
                    },
                    enabled = flying == null,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(24.dp)
                ) {
                    Text("다시 섞기", color = CrescentColors.Ink)
                }
                AnimatedVisibility(
                    visible = viewModel.isComplete() && flying == null,
                    enter = fadeIn(tween(400)) + scaleIn(tween(400), initialScale = 0.9f),
                    exit = fadeOut(tween(200)),
                    modifier = Modifier.weight(1f)
                ) {
                    Button(
                        onClick = {
                            viewModel.completeReading()
                            onReadingReady()
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CrescentColors.Gold,
                            contentColor = CrescentColors.OnGold
                        )
                    ) {
                        Text("결과 보기", fontWeight = FontWeight.Bold)
                    }
                }
            }
            Spacer(Modifier.height(28.dp))
        }

        // 뽑은 카드 비행 오버레이.
        val flyingCard = flying
        if (flyingCard != null) {
            Box(
                Modifier
                    .fillMaxSize()
                    .graphicsLayer { alpha = flyingAlpha },
                contentAlignment = Alignment.Center
            ) {
                // 비행 중에는 뒤의 덱을 살짝 어둡게 한다.
                Box(
                    Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.35f))
                )
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(contentAlignment = Alignment.Center) {
                        FlipCard(
                            drawn = flyingCard,
                            flipped = flyingFlipped,
                            width = 200.dp
                        )
                        StarBurst(
                            trigger = burstTrigger,
                            modifier = Modifier.fillMaxSize(),
                            calmMode = viewModel.calmMode
                        )
                    }
                    Spacer(Modifier.height(16.dp))
                    AnimatedVisibility(visible = flyingFlipped) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = flyingCard.card.name,
                                fontWeight = FontWeight.Bold,
                                fontSize = 22.sp,
                                color = CrescentColors.Ink
                            )
                            Text(
                                text = if (flyingCard.reversed) "역방향" else "정방향",
                                color = CrescentColors.Gold,
                                fontSize = 14.sp
                            )
                        }
                    }
                }
            }
        }
    }
}
