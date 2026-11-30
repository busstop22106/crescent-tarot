package com.crescent.tarot.app.ui

import android.content.Context
import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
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
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.crescent.tarot.app.data.DrawnCard
import com.crescent.tarot.app.data.MoonPhase
import com.crescent.tarot.app.data.ReadingSynthesis
import com.crescent.tarot.app.ui.theme.CrescentColors
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

/** 리딩 결과 화면. 합성 글 → 카드별 큰 얼굴 → 저장·공유·다시 뽑기.
 *  합성 글은 규칙으로 만든 것이며, 저장할 때 그 순간의 글을 그대로 둔다. */
@Composable
fun ReadingScreen(
    viewModel: CrescentViewModel,
    onDrawAgain: () -> Unit,
    onOpenJournal: () -> Unit
) {
    val moon = MoonPhase.forDate(LocalDate.now())
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val picked = viewModel.picked.toList()
    val spread = viewModel.spread

    LaunchedEffect(Unit) {
        if (viewModel.synthesis == null && viewModel.isComplete()) {
            viewModel.completeReading()
        }
    }
    val synthesis = viewModel.synthesis
    val saved = viewModel.savedRecordId != null
    val dateLine = LocalDate.now()
        .format(DateTimeFormatter.ofPattern("M월 d일 E요일", Locale.KOREAN))

    androidx.compose.foundation.layout.Box(Modifier.fillMaxSize()) {
        NightSkyBackground(
            moon = moon,
            modifier = Modifier.fillMaxSize(),
            calmMode = viewModel.calmMode,
            showMoon = false
        )
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
                .padding(top = 24.dp, bottom = 36.dp)
        ) {
            Text(
                text = "리딩 결과",
                style = androidx.compose.material3.MaterialTheme.typography.displayMedium,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "$dateLine · ${spread.title}",
                color = CrescentColors.Muted,
                fontSize = 13.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            if (viewModel.question.isNotBlank()) {
                Spacer(Modifier.height(12.dp))
                Text(
                    text = "“${viewModel.question}”",
                    color = CrescentColors.Gold,
                    fontSize = 15.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            Spacer(Modifier.height(24.dp))
            if (synthesis != null) {
                synthesis.split("\n\n").forEach { paragraph ->
                    Text(
                        text = paragraph,
                        fontSize = 16.sp,
                        lineHeight = 26.sp,
                        color = CrescentColors.Ink
                    )
                    Spacer(Modifier.height(14.dp))
                }
            }
            Spacer(Modifier.height(12.dp))
            picked.forEachIndexed { index, drawn ->
                AnimatedVisibility(
                    visible = true,
                    enter = fadeIn(tween(500, delayMillis = index * 200)) +
                        slideInVertically(tween(500, delayMillis = index * 200)) { it / 3 }
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        if (index > 0) {
                            Spacer(Modifier.height(28.dp))
                            androidx.compose.material3.Divider(color = CrescentColors.Line)
                            Spacer(Modifier.height(28.dp))
                        }
                        Text(
                            text = spread.labels[index],
                            color = CrescentColors.Gold,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(12.dp))
                        CardFaceView(
                            card = drawn.card,
                            reversed = drawn.reversed,
                            modifier = Modifier.width(200.dp)
                        )
                        Spacer(Modifier.height(12.dp))
                        Text(
                            text = drawn.card.name,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            color = CrescentColors.Ink
                        )
                        Text(
                            text = drawn.card.keywords.joinToString(" · "),
                            color = CrescentColors.Muted,
                            fontSize = 14.sp
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = drawn.card.meaning(drawn.reversed),
                            fontSize = 15.sp,
                            lineHeight = 24.sp,
                            color = CrescentColors.Ink,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = ReadingSynthesis.guidanceFor(drawn.card, drawn.reversed),
                            fontSize = 14.sp,
                            lineHeight = 23.sp,
                            color = CrescentColors.Muted,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
            Spacer(Modifier.height(32.dp))
            Button(
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    viewModel.saveReading()
                },
                enabled = !saved && synthesis != null,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(26.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = CrescentColors.Gold,
                    contentColor = CrescentColors.OnGold,
                    disabledContainerColor = CrescentColors.Gold.copy(alpha = 0.35f),
                    disabledContentColor = CrescentColors.OnGold.copy(alpha = 0.7f)
                )
            ) {
                Text(
                    text = if (saved) "기록에 남겼어요  ✦" else "기록에 남기기",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }
            Spacer(Modifier.height(10.dp))
            Row(Modifier.fillMaxWidth()) {
                OutlinedButton(
                    onClick = {
                        if (synthesis != null) {
                            shareReadingText(context, viewModel.question, spread.title, picked, synthesis)
                        }
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(24.dp)
                ) {
                    Text("공유하기", color = CrescentColors.Ink)
                }
                Spacer(Modifier.width(12.dp))
                OutlinedButton(
                    onClick = onDrawAgain,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(24.dp)
                ) {
                    Text("다시 뽑기", color = CrescentColors.Ink)
                }
            }
            if (saved) {
                Spacer(Modifier.height(10.dp))
                TextButton(
                    onClick = onOpenJournal,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                ) {
                    Text("기록에서 보기", color = CrescentColors.Gold)
                }
            }
            Spacer(Modifier.height(20.dp))
            Text(
                text = "타로는 성찰을 위한 거울이에요. 중요한 결정은 당신의 판단으로 해요.",
                color = CrescentColors.Muted,
                fontSize = 12.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

/** 기록·공유에 쓰는 글. 카드와 합성 글을 그대로 텍스트로 옮긴다. */
internal fun shareReadingText(
    context: Context,
    question: String,
    spreadTitle: String,
    cards: List<DrawnCard>,
    synthesis: String
) {
    val cardLines = cards.joinToString("\n") { drawn ->
        "- ${drawn.card.name} (${drawn.card.englishName}) · " +
            if (drawn.reversed) "역방향" else "정방향"
    }
    val body = buildString {
        appendLine("초승달타로 · $spreadTitle")
        if (question.isNotBlank()) appendLine("질문: $question")
        appendLine(cardLines)
        appendLine()
        append(synthesis)
    }
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, body)
    }
    context.startActivity(Intent.createChooser(intent, "리딩 공유하기"))
}
