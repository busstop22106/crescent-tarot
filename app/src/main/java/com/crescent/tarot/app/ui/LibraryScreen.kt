package com.crescent.tarot.app.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.crescent.tarot.app.data.MoonPhase
import com.crescent.tarot.app.data.ReadingSynthesis
import com.crescent.tarot.app.data.TarotDeckData
import com.crescent.tarot.app.data.TarotSuit
import com.crescent.tarot.app.ui.theme.CrescentColors
import java.time.LocalDate

private enum class LibraryFilter(val label: String) {
    ALL("전체"),
    MAJOR("메이저"),
    WANDS("완드"),
    CUPS("컵"),
    SWORDS("소드"),
    PENTACLES("펜타클")
}

/** 78장 도감. 검색·수트 필터로 카드를 찾아 뜻을 읽는다. */
@Composable
fun LibraryScreen(viewModel: CrescentViewModel, onOpenCard: (String) -> Unit) {
    val moon = MoonPhase.forDate(LocalDate.now())
    var query by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf(LibraryFilter.ALL) }
    val filtered = remember(query, filter) {
        TarotDeckData.allCards.filter { card ->
            val matchesFilter = when (filter) {
                LibraryFilter.ALL -> true
                LibraryFilter.MAJOR -> card.isMajor
                LibraryFilter.WANDS -> card.suit == TarotSuit.WANDS
                LibraryFilter.CUPS -> card.suit == TarotSuit.CUPS
                LibraryFilter.SWORDS -> card.suit == TarotSuit.SWORDS
                LibraryFilter.PENTACLES -> card.suit == TarotSuit.PENTACLES
            }
            val q = query.trim()
            val matchesQuery = q.isEmpty() ||
                card.name.contains(q) ||
                card.englishName.contains(q, ignoreCase = true) ||
                card.keywords.any { it.contains(q) }
            matchesFilter && matchesQuery
        }
    }

    Box(Modifier.fillMaxSize()) {
        NightSkyBackground(
            moon = moon,
            modifier = Modifier.fillMaxSize(),
            calmMode = viewModel.calmMode,
            showMoon = false
        )
        Column(Modifier.fillMaxSize().padding(horizontal = 20.dp, vertical = 20.dp)) {
            Text(
                text = "도감 · 78장",
                style = androidx.compose.material3.MaterialTheme.typography.titleLarge,
                fontSize = 24.sp
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "카드의 정방향·역방향 뜻을 미리 읽어두세요.",
                color = CrescentColors.Muted,
                fontSize = 13.sp
            )
            Spacer(Modifier.height(14.dp))
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("카드 이름이나 키워드로 찾기") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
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
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                LibraryFilter.entries.forEach { entry ->
                    FilterChip(
                        selected = filter == entry,
                        onClick = { filter = entry },
                        label = { Text(entry.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = CrescentColors.Gold,
                            selectedLabelColor = CrescentColors.OnGold,
                            containerColor = CrescentColors.Card,
                            labelColor = CrescentColors.Ink
                        )
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            Text(
                text = "${filtered.size}장",
                color = CrescentColors.Muted,
                fontSize = 13.sp
            )
            Spacer(Modifier.height(8.dp))
            BoxWithConstraints(Modifier.fillMaxSize()) {
                val itemWidth = (maxWidth - 24.dp) / 3
                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    items(filtered, key = { it.id }) { card ->
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.clickable { onOpenCard(card.id) }
                        ) {
                            CardFaceView(
                                card = card,
                                reversed = false,
                                modifier = Modifier.width(itemWidth),
                                compact = true
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = card.name,
                                color = CrescentColors.Ink,
                                fontSize = 12.sp,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }
    }
}

/** 카드 상세. 정·역방향을 바꿔보며 뜻과 안내를 읽는다. */
@Composable
fun CardDetailScreen(viewModel: CrescentViewModel, cardId: String, onBack: () -> Unit) {
    val moon = MoonPhase.forDate(LocalDate.now())
    val card = runCatching { TarotDeckData.byId(cardId) }.getOrNull()
    var reversed by remember { mutableStateOf(false) }
    val readings by viewModel.readings.collectAsState()
    val appearedCount = remember(readings, cardId) {
        readings.count { record -> record.cardIds.contains(cardId) }
    }

    Box(Modifier.fillMaxSize()) {
        NightSkyBackground(
            moon = moon,
            modifier = Modifier.fillMaxSize(),
            calmMode = viewModel.calmMode,
            showMoon = false
        )
        if (card == null) {
            Column(
                Modifier.fillMaxSize().padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text("카드를 찾을 수 없어요.", color = CrescentColors.Ink, fontSize = 16.sp)
                Spacer(Modifier.height(12.dp))
                androidx.compose.material3.TextButton(onClick = onBack) {
                    Text("돌아가기", color = CrescentColors.Gold)
                }
            }
            return@Box
        }
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        Icons.Filled.ArrowBack,
                        contentDescription = "돌아가기",
                        tint = CrescentColors.Ink
                    )
                }
                Spacer(Modifier.weight(1f))
                Text(
                    text = card.arcana,
                    color = CrescentColors.Muted,
                    fontSize = 13.sp
                )
            }
            Spacer(Modifier.height(8.dp))
            CardFaceView(card = card, reversed = reversed, modifier = Modifier.width(230.dp))
            Spacer(Modifier.height(16.dp))
            Text(
                text = card.name,
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp,
                color = CrescentColors.Ink
            )
            Text(
                text = card.englishName,
                fontFamily = androidx.compose.ui.text.font.FontFamily.Serif,
                color = CrescentColors.Gold,
                fontSize = 14.sp,
                letterSpacing = 1.sp
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = card.keywords.joinToString(" · "),
                color = CrescentColors.Muted,
                fontSize = 14.sp
            )
            Spacer(Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                FilterChip(
                    selected = !reversed,
                    onClick = { reversed = false },
                    label = { Text("정방향") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = CrescentColors.Gold,
                        selectedLabelColor = CrescentColors.OnGold,
                        containerColor = CrescentColors.Card,
                        labelColor = CrescentColors.Ink
                    )
                )
                FilterChip(
                    selected = reversed,
                    onClick = { reversed = true },
                    label = { Text("역방향") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = CrescentColors.Gold,
                        selectedLabelColor = CrescentColors.OnGold,
                        containerColor = CrescentColors.Card,
                        labelColor = CrescentColors.Ink
                    )
                )
            }
            Spacer(Modifier.height(14.dp))
            Text(
                text = card.meaning(reversed),
                fontSize = 16.sp,
                lineHeight = 26.sp,
                color = CrescentColors.Ink,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = ReadingSynthesis.guidanceFor(card, reversed),
                fontSize = 14.sp,
                lineHeight = 23.sp,
                color = CrescentColors.Muted,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(20.dp))
            Text(
                text = if (appearedCount > 0) {
                    "이 카드는 당신의 기록에서 ${appearedCount}번 나왔어요."
                } else {
                    "이 카드는 아직 당신의 기록에 없어요."
                },
                color = CrescentColors.Muted,
                fontSize = 13.sp,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(16.dp))
        }
    }
}
