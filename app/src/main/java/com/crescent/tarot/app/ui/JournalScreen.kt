package com.crescent.tarot.app.ui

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.crescent.tarot.app.data.MoonPhase
import com.crescent.tarot.app.data.ReadingRecord
import com.crescent.tarot.app.ui.theme.CrescentColors
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

internal fun formatReadingDate(epochMs: Long): String {
    val zoned: ZonedDateTime = Instant.ofEpochMilli(epochMs).atZone(ZoneId.systemDefault())
    return zoned.format(
        DateTimeFormatter.ofPattern("yyyy년 M월 d일 E요일 a h:mm", Locale.KOREAN)
    )
}

/** 기록 목록. 저장한 리딩을 날짜 순으로 보여준다. */
@Composable
fun JournalScreen(
    viewModel: CrescentViewModel,
    onOpenDetail: (String) -> Unit,
    onDrawNow: () -> Unit
) {
    val moon = MoonPhase.forDate(LocalDate.now())
    val readings by viewModel.readings.collectAsState()

    Box(Modifier.fillMaxSize()) {
        NightSkyBackground(
            moon = moon,
            modifier = Modifier.fillMaxSize(),
            calmMode = viewModel.calmMode,
            showMoon = false
        )
        Column(Modifier.fillMaxSize().padding(horizontal = 20.dp, vertical = 20.dp)) {
            Text(
                text = "기록",
                style = androidx.compose.material3.MaterialTheme.typography.titleLarge,
                fontSize = 24.sp
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "뽑은 카드와 그날의 마음이 여기에 남아요. 모두 이 폰 안에만 있어요.",
                color = CrescentColors.Muted,
                fontSize = 13.sp
            )
            Spacer(Modifier.height(16.dp))
            if (readings.isEmpty()) {
                Column(
                    Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text("☾", color = CrescentColors.Gold, fontSize = 44.sp)
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = "아직 기록이 없어요.",
                        color = CrescentColors.Ink,
                        fontSize = 16.sp
                    )
                    Text(
                        text = "오늘 밤 첫 카드를 뽑아보세요.",
                        color = CrescentColors.Muted,
                        fontSize = 13.sp
                    )
                    Spacer(Modifier.height(18.dp))
                    Button(
                        onClick = onDrawNow,
                        shape = RoundedCornerShape(24.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CrescentColors.Gold,
                            contentColor = CrescentColors.OnGold
                        )
                    ) {
                        Text("카드 뽑으러 가기", fontWeight = FontWeight.Bold)
                    }
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(readings, key = { it.id }) { record ->
                        JournalRow(
                            record = record,
                            onClick = { onOpenDetail(record.id) },
                            onToggleFavorite = { viewModel.toggleFavorite(record.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun JournalRow(
    record: ReadingRecord,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = CrescentColors.Card.copy(alpha = 0.85f)
        ),
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Column(Modifier.fillMaxWidth().padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = formatReadingDate(record.createdAtEpochMs),
                    color = CrescentColors.Muted,
                    fontSize = 12.sp,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = record.spread.title,
                    color = CrescentColors.Gold,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
                IconButton(onClick = onToggleFavorite) {
                    Icon(
                        if (record.favorite) Icons.Filled.Star else Icons.Outlined.StarBorder,
                        contentDescription = "즐겨찾기",
                        tint = if (record.favorite) CrescentColors.Gold else CrescentColors.Muted
                    )
                }
            }
            if (record.question.isNotBlank()) {
                Text(
                    text = "“${record.question}”",
                    color = CrescentColors.Ink,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.height(4.dp))
            }
            Row {
                record.drawnCards().forEach { drawn ->
                    CardFaceView(
                        card = drawn.card,
                        reversed = drawn.reversed,
                        modifier = Modifier
                            .width(46.dp)
                            .padding(end = 6.dp),
                        compact = true
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = record.synthesis.substringBefore("\n\n"),
                color = CrescentColors.Muted,
                fontSize = 13.sp,
                lineHeight = 20.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            if (record.note.isNotBlank()) {
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "메모: ${record.note}",
                    color = CrescentColors.Ink,
                    fontSize = 13.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

/** 기록 상세. 합성 글 전문, 메모, 즐겨찾기, 삭제, 공유. */
@Composable
fun JournalDetailScreen(
    viewModel: CrescentViewModel,
    recordId: String,
    onBack: () -> Unit
) {
    val moon = MoonPhase.forDate(LocalDate.now())
    val readings by viewModel.readings.collectAsState()
    val record = readings.firstOrNull { it.id == recordId }
    val context = LocalContext.current
    var showDeleteDialog by remember { mutableStateOf(false) }
    var noteText by remember(recordId) { mutableStateOf(record?.note.orEmpty()) }
    var justSaved by remember { mutableStateOf(false) }

    Box(Modifier.fillMaxSize()) {
        NightSkyBackground(
            moon = moon,
            modifier = Modifier.fillMaxSize(),
            calmMode = viewModel.calmMode,
            showMoon = false
        )
        if (record == null) {
            Column(
                Modifier.fillMaxSize().padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text("기록을 찾을 수 없어요.", color = CrescentColors.Ink, fontSize = 16.sp)
                Spacer(Modifier.height(12.dp))
                TextButton(onClick = onBack) { Text("돌아가기", color = CrescentColors.Gold) }
            }
            return@Box
        }
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(
                        Icons.Filled.ArrowBack,
                        contentDescription = "돌아가기",
                        tint = CrescentColors.Ink
                    )
                }
                Text(
                    text = record.spread.title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = { viewModel.toggleFavorite(record.id) }) {
                    Icon(
                        if (record.favorite) Icons.Filled.Star else Icons.Outlined.StarBorder,
                        contentDescription = "즐겨찾기",
                        tint = if (record.favorite) CrescentColors.Gold else CrescentColors.Muted
                    )
                }
            }
            Text(
                text = formatReadingDate(record.createdAtEpochMs),
                color = CrescentColors.Muted,
                fontSize = 13.sp
            )
            if (record.question.isNotBlank()) {
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "“${record.question}”",
                    color = CrescentColors.Gold,
                    fontSize = 16.sp
                )
            }
            Spacer(Modifier.height(20.dp))
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                record.drawnCards().forEachIndexed { index, drawn ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(horizontal = 6.dp)
                    ) {
                        CardFaceView(
                            card = drawn.card,
                            reversed = drawn.reversed,
                            modifier = Modifier.width(86.dp)
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = record.spread.labels.getOrNull(index).orEmpty(),
                            color = CrescentColors.Muted,
                            fontSize = 12.sp
                        )
                    }
                }
            }
            Spacer(Modifier.height(24.dp))
            record.synthesis.split("\n\n").forEach { paragraph ->
                Text(
                    text = paragraph,
                    fontSize = 16.sp,
                    lineHeight = 26.sp,
                    color = CrescentColors.Ink
                )
                Spacer(Modifier.height(14.dp))
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = "그날의 메모",
                fontWeight = FontWeight.SemiBold,
                fontSize = 15.sp,
                color = CrescentColors.Ink
            )
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = noteText,
                onValueChange = {
                    noteText = it
                    justSaved = false
                },
                placeholder = { Text("그날 느낀 것을 적어두세요.") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3,
                maxLines = 6,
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
            Spacer(Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Button(
                    onClick = {
                        viewModel.updateNote(record.id, noteText)
                        justSaved = true
                    },
                    shape = RoundedCornerShape(22.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CrescentColors.Gold,
                        contentColor = CrescentColors.OnGold
                    )
                ) {
                    Text("메모 저장", fontWeight = FontWeight.Bold)
                }
                if (justSaved) {
                    Spacer(Modifier.width(10.dp))
                    Text("저장했어요.", color = CrescentColors.Gold, fontSize = 13.sp)
                }
                Spacer(Modifier.weight(1f))
                IconButton(onClick = {
                    shareReadingText(
                        context,
                        record.question,
                        record.spread.title,
                        record.drawnCards(),
                        record.synthesis
                    )
                }) {
                    Icon(Icons.Filled.Share, contentDescription = "공유하기", tint = CrescentColors.Ink)
                }
                IconButton(onClick = { showDeleteDialog = true }) {
                    Icon(Icons.Filled.Delete, contentDescription = "삭제하기", tint = Color(0xFFEF9A9A))
                }
            }
            Spacer(Modifier.height(16.dp))
            Text(
                text = "타로는 성찰을 위한 거울이에요. 중요한 결정은 당신의 판단으로 해요.",
                color = CrescentColors.Muted,
                fontSize = 12.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("기록을 지울까요?", fontSize = 16.sp) },
            text = { Text("지운 기록은 되돌릴 수 없어요.", fontSize = 14.sp) },
            confirmButton = {
                TextButton(onClick = {
                    record?.let { viewModel.deleteReading(it.id) }
                    showDeleteDialog = false
                    onBack()
                }) {
                    Text("지우기", color = Color(0xFFEF9A9A))
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("취소", color = CrescentColors.Ink)
                }
            }
        )
    }
}
