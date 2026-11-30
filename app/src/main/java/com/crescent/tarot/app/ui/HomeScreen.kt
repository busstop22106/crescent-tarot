package com.crescent.tarot.app.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.crescent.tarot.app.data.MoonPhase
import com.crescent.tarot.app.data.SpreadKind
import com.crescent.tarot.app.data.TarotDeck
import com.crescent.tarot.app.ui.theme.CrescentColors
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

/** 첫 화면. 밤하늘·달·질문·스프레드 선택·섞기까지, 한 화면에서
 *  의식처럼 이어진다. 회원가입 화면은 없다. */
@Composable
fun HomeScreen(
    viewModel: CrescentViewModel,
    onStartDraw: () -> Unit,
    onOpenCard: (String) -> Unit
) {
    val today = remember { LocalDate.now() }
    val moon = remember(today) { MoonPhase.forDate(today) }
    val daily = remember(today) { TarotDeck.dailyCard(today) }
    var questionText by remember { mutableStateOf(viewModel.question) }
    var selectedSpread by remember { mutableStateOf(viewModel.spread) }
    var entered by remember { mutableStateOf(false) }
    val haptics = LocalHapticFeedback.current
    LaunchedEffect(Unit) { entered = true }

    val dateLine = remember(today) {
        today.format(DateTimeFormatter.ofPattern("M월 d일 E요일", Locale.KOREAN))
    }

    Box(Modifier.fillMaxSize()) {
        NightSkyBackground(
            moon = moon,
            modifier = Modifier.fillMaxSize(),
            calmMode = viewModel.calmMode
        )
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
                .padding(top = 28.dp, bottom = 32.dp)
        ) {
            Spacer(Modifier.height(96.dp))
            Entrance(entered, delay = 0) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "초승달타로",
                        style = androidx.compose.material3.MaterialTheme.typography.displayLarge,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "C R E S C E N T   M O O N   T A R O T",
                        fontFamily = FontFamily.Serif,
                        fontSize = 11.sp,
                        letterSpacing = 2.sp,
                        color = CrescentColors.Gold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = dateLine,
                        color = CrescentColors.Muted,
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
            Spacer(Modifier.height(28.dp))
            Entrance(entered, delay = 120) {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = CrescentColors.Card.copy(alpha = 0.82f)
                    ),
                    border = BorderStroke(1.dp, CrescentColors.Line),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                text = "오늘 밤의 달 · ${moon.phaseName}",
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 16.sp,
                                color = CrescentColors.Ink
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "달의 나이 ${"%.1f".format(moon.ageDays)}일 · 비치는 빛 " +
                                    "${(moon.illumination * 100).toInt()}%",
                                color = CrescentColors.Muted,
                                fontSize = 13.sp
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "오늘의 카드",
                                color = CrescentColors.Muted,
                                fontSize = 12.sp
                            )
                            Text(
                                text = daily.card.name,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = CrescentColors.Gold
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(28.dp))
            Entrance(entered, delay = 240) {
                Column {
                    Text(
                        text = "마음에 품은 질문이 있나요?",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 16.sp,
                        color = CrescentColors.Ink
                    )
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = questionText,
                        onValueChange = { questionText = it },
                        placeholder = {
                            Text("질문을 적어보세요. 비워도 괜찮아요.")
                        },
                        modifier = Modifier.fillMaxWidth(),
                        maxLines = 3,
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = CrescentColors.Ink,
                            unfocusedTextColor = CrescentColors.Ink,
                            focusedContainerColor = CrescentColors.Card.copy(alpha = 0.7f),
                            unfocusedContainerColor = CrescentColors.Card.copy(alpha = 0.5f),
                            cursorColor = CrescentColors.Gold,
                            focusedBorderColor = CrescentColors.Gold,
                            unfocusedBorderColor = CrescentColors.Line,
                            focusedPlaceholderColor = CrescentColors.Muted,
                            unfocusedPlaceholderColor = CrescentColors.Muted
                        )
                    )
                }
            }
            Spacer(Modifier.height(24.dp))
            Entrance(entered, delay = 360) {
                Column {
                    Text(
                        text = "어떻게 뽑을까요?",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 16.sp,
                        color = CrescentColors.Ink
                    )
                    Spacer(Modifier.height(10.dp))
                    SpreadKind.entries.forEach { kind ->
                        val selected = kind == selectedSpread
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = if (selected) {
                                    CrescentColors.Gold.copy(alpha = 0.14f)
                                } else {
                                    CrescentColors.Card.copy(alpha = 0.7f)
                                }
                            ),
                            border = BorderStroke(
                                1.dp,
                                if (selected) CrescentColors.Gold else CrescentColors.Line
                            ),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 10.dp)
                                .clickable {
                                    selectedSpread = kind
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                }
                        ) {
                            Row(
                                Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 18.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(Modifier.weight(1f)) {
                                    Text(
                                        text = kind.title,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 16.sp,
                                        color = CrescentColors.Ink
                                    )
                                    Text(
                                        text = when (kind) {
                                            SpreadKind.SINGLE -> "오늘 하루를 비추는 한 장"
                                            SpreadKind.PAST_PRESENT_FUTURE -> "흐름을 읽는 세 장"
                                            SpreadKind.MIND_SITUATION_ADVICE -> "질문에 답하는 세 장"
                                            SpreadKind.LOVE_RELATIONSHIP -> "두 사람의 마음을 읽는 세 장"
                                            SpreadKind.MONEY_ACHIEVEMENT -> "일과 금전의 흐름을 읽는 세 장"
                                        },
                                        color = CrescentColors.Muted,
                                        fontSize = 13.sp
                                    )
                                }
                                Text(
                                    text = if (selected) "✦  ${kind.slotCount}장" else "${kind.slotCount}장",
                                    color = if (selected) CrescentColors.Gold else CrescentColors.Muted,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            Entrance(entered, delay = 480) {
                Column {
                    Button(
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            viewModel.startDraw(selectedSpread, questionText)
                            onStartDraw()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        shape = RoundedCornerShape(28.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CrescentColors.Gold,
                            contentColor = CrescentColors.OnGold
                        )
                    ) {
                        Text(
                            text = "카드 섞기  ✦",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = "회원가입도 서버도 없어요. 모든 기록은 이 폰 안에만 남아요.",
                        color = CrescentColors.Muted,
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(20.dp))
                    Row(
                        Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                text = "고요한 모드",
                                color = CrescentColors.Ink,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "별똥별과 반짝임을 줄여요",
                                color = CrescentColors.Muted,
                                fontSize = 12.sp
                            )
                        }
                        Switch(
                            checked = viewModel.calmMode,
                            onCheckedChange = { viewModel.calmMode = it },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = CrescentColors.OnGold,
                                checkedTrackColor = CrescentColors.Gold,
                                uncheckedThumbColor = CrescentColors.Muted,
                                uncheckedTrackColor = CrescentColors.Card
                            )
                        )
                    }
                    Spacer(Modifier.height(20.dp))
                    Row(
                        Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CardFaceView(
                            card = daily.card,
                            reversed = daily.reversed,
                            modifier = Modifier.width(58.dp),
                            compact = true
                        )
                        Spacer(Modifier.width(14.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                text = "오늘의 카드는 ${daily.card.name}이에요.",
                                color = CrescentColors.Ink,
                                fontSize = 14.sp
                            )
                            Text(
                                text = "오늘의 카드는 날짜로 정해져 하루 종일 같아요.",
                                color = CrescentColors.Muted,
                                fontSize = 12.sp
                            )
                        }
                        Text(
                            text = "도감에서 보기",
                            color = CrescentColors.Gold,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.clickable { onOpenCard(daily.card.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun Entrance(visible: Boolean, delay: Int, content: @Composable () -> Unit) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(500, delayMillis = delay)) +
            slideInVertically(tween(500, delayMillis = delay)) { it / 3 }
    ) {
        content()
    }
}
