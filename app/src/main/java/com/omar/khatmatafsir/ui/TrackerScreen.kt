package com.omar.khatmatafsir.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.omar.khatmatafsir.data.*
import kotlinx.coroutines.launch
import java.time.LocalDate

private sealed interface Row {
    data class MonthHeader(val month: Int, val year: Int) : Row
    data class Day(val plan: DayPlan) : Row
}

@Composable
fun TrackerScreen(store: ProgressStore) {
    var today by remember { mutableStateOf(LocalDate.now()) }
    LifecycleResumeEffect(Unit) {
        today = LocalDate.now()
        onPauseOrDispose { }
    }
    val schedule = remember(today) { buildSchedule(today) }
    val checked by store.checkedMap().collectAsStateWithLifecycle(initialValue = null)
    val scope = rememberCoroutineScope()

    val rows = remember(schedule) {
        buildList {
            add(Row.MonthHeader(RAJAB, schedule.hijriYear))
            schedule.days.filter { it.hijriMonth == RAJAB }.forEach { add(Row.Day(it)) }
            add(Row.MonthHeader(SHABAN, schedule.hijriYear))
            schedule.days.filter { it.hijriMonth == SHABAN }.forEach { add(Row.Day(it)) }
        }
    }

    fun isOn(d: DayPlan, p: Part) = checked?.get("${d.key}_${p.suffix}") == true
    fun isDone(d: DayPlan) = isOn(d, Part.QURAN) && isOn(d, Part.TAFSIR)

    val doneCount = schedule.days.count { isDone(it) }
    val total = schedule.days.size

    val listState = rememberLazyListState()
    val todayRow = rows.indexOfFirst { it is Row.Day && it.plan.gregorian == today }
    LaunchedEffect(todayRow, checked != null) {
        if (checked != null && todayRow >= 0) listState.scrollToItem(maxOf(todayRow - 1, 0))
    }

    Column(Modifier.fillMaxSize().background(Cream)) {
        Header(schedule.hijriYear, doneCount, total)
        if (checked == null) return@Column
        LazyColumn(
            state = listState,
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxSize(),
        ) {
            items(rows, key = { r -> if (r is Row.Day) r.plan.key else "m${(r as Row.MonthHeader).month}" }) { r ->
                when (r) {
                    is Row.MonthHeader -> MonthHeader(r.month, r.year)
                    is Row.Day -> DayCard(
                        plan = r.plan,
                        quran = isOn(r.plan, Part.QURAN),
                        tafsir = isOn(r.plan, Part.TAFSIR),
                        isToday = r.plan.gregorian == today,
                        isPast = r.plan.gregorian.isBefore(today),
                        onToggle = { part, v -> scope.launch { store.set(r.plan.key, part, v) } },
                    )
                }
            }
            item { Spacer(Modifier.height(24.dp)) }
        }
    }
}

@Composable
private fun Header(year: Int, done: Int, total: Int) {
    val fraction = if (total == 0) 0f else done.toFloat() / total
    val pct = (fraction * 100).toInt()
    Box(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
            .background(Brush.verticalGradient(listOf(Green, DarkGreen)))
    ) {
        GeometricPattern(Modifier.matchParentSize())
        Column(
            Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 20.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                "ختمة التفسير الميسر",
                fontFamily = Fonts.title, fontSize = 30.sp, fontWeight = FontWeight.Bold,
                color = Cream, textAlign = TextAlign.Center,
            )
            Text(
                "رجب وشعبان ${year.ar()} هـ",
                fontFamily = Fonts.ui, fontSize = 15.sp, color = Gold,
            )
            GoldDivider(Modifier.padding(vertical = 12.dp).width(180.dp).height(14.dp))
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "أنجزت ${done.ar()} من ${total.ar()} يوم",
                    fontFamily = Fonts.ui, fontSize = 14.sp, color = Cream, modifier = Modifier.weight(1f),
                )
                Text("٪${pct.ar()}", fontFamily = Fonts.ui, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Gold)
            }
            Spacer(Modifier.height(8.dp))
            Box(
                Modifier.fillMaxWidth().height(10.dp).clip(CircleShape)
                    .background(Cream.copy(alpha = 0.18f))
            ) {
                Box(
                    Modifier.fillMaxHeight().fillMaxWidth(fraction).clip(CircleShape)
                        .background(Brush.horizontalGradient(listOf(Color(0xFFE2C478), Gold)))
                )
            }
        }
    }
}

@Composable
private fun MonthHeader(month: Int, year: Int) {
    Column(Modifier.fillMaxWidth().padding(top = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            "${hijriMonthName(month)} ${year.ar()} هـ",
            fontFamily = Fonts.title, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Green,
        )
        GoldDivider(Modifier.padding(top = 4.dp).width(140.dp).height(12.dp))
    }
}

@Composable
private fun DayCard(
    plan: DayPlan, quran: Boolean, tafsir: Boolean,
    isToday: Boolean, isPast: Boolean,
    onToggle: (Part, Boolean) -> Unit,
) {
    val done = quran && tafsir
    val missed = isPast && !done
    val bg by animateColorAsState(
        when { done -> CompletedTint; isToday -> TodayTint; missed -> MissedTint; else -> Color.White }, label = "bg",
    )
    val shape = RoundedCornerShape(18.dp)
    val borderColor = when { isToday -> Gold; done -> Green.copy(alpha = 0.25f); else -> Gold.copy(alpha = 0.25f) }
    Column(
        Modifier.fillMaxWidth().clip(shape).background(bg)
            .border(if (isToday) 2.dp else 1.dp, borderColor, shape)
            .padding(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "${hijriMonthName(plan.hijriMonth)} ${plan.hijriDay.ar()}",
                        style = MaterialTheme.typography.titleMedium, color = Green,
                    )
                    Text(
                        "  •  ${weekdayAr(plan.gregorian.dayOfWeek)}",
                        style = MaterialTheme.typography.bodyMedium, color = Ink,
                    )
                    if (isToday) {
                        Spacer(Modifier.width(8.dp))
                        Text(
                            "اليوم", fontFamily = Fonts.ui, fontSize = 11.sp, fontWeight = FontWeight.Bold,
                            color = DarkGreen,
                            modifier = Modifier.clip(CircleShape).background(Gold).padding(horizontal = 8.dp, vertical = 1.dp),
                        )
                    }
                }
                Text(gregorianAr(plan.gregorian), style = MaterialTheme.typography.bodySmall)
            }
            if (done) GoldCheckBadge()
        }
        Spacer(Modifier.height(10.dp))
        Box(Modifier.fillMaxWidth().height(1.dp).background(Gold.copy(alpha = 0.35f)))
        Spacer(Modifier.height(10.dp))
        Text(plan.wirdText(), style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold, color = Ink)
        Text(plan.startAyahText(), style = MaterialTheme.typography.bodyMedium, color = Ink, modifier = Modifier.padding(top = 4.dp))
        Text(plan.endAyahText(), style = MaterialTheme.typography.bodyMedium, color = Ink)
        Row(Modifier.padding(top = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(plan.pageCountText(), style = MaterialTheme.typography.bodyMedium, color = Muted)
            Text("  •  ", color = Gold)
            Text(plan.juzText(), style = MaterialTheme.typography.bodyMedium, color = Green, fontWeight = FontWeight.Bold)
            if (missed) {
                Spacer(Modifier.weight(1f))
                Text("لم يكتمل", fontFamily = Fonts.ui, fontSize = 12.sp, color = MissedText)
            }
        }
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            CheckChip("قرآن", quran, Modifier.weight(1f)) { onToggle(Part.QURAN, it) }
            CheckChip("تفسير", tafsir, Modifier.weight(1f)) { onToggle(Part.TAFSIR, it) }
        }
    }
}

@Composable
private fun CheckChip(label: String, checked: Boolean, modifier: Modifier, onChange: (Boolean) -> Unit) {
    val shape = RoundedCornerShape(12.dp)
    Row(
        modifier.clip(shape)
            .background(if (checked) Green else Cream)
            .border(1.dp, if (checked) Green else Green.copy(alpha = 0.35f), shape)
            .clickable(role = Role.Checkbox) { onChange(!checked) }
            .padding(vertical = 10.dp, horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        Box(
            Modifier.size(20.dp).clip(RoundedCornerShape(5.dp))
                .background(if (checked) Gold else Color.White)
                .border(1.5.dp, if (checked) Gold else Green.copy(alpha = 0.5f), RoundedCornerShape(5.dp)),
            contentAlignment = Alignment.Center,
        ) { if (checked) CheckMark(DarkGreen, 14) }
        Spacer(Modifier.width(8.dp))
        Text(label, style = MaterialTheme.typography.labelLarge, color = if (checked) Cream else Green)
    }
}

@Composable
private fun CheckMark(color: Color, sizeDp: Int) {
    Canvas(Modifier.size(sizeDp.dp)) {
        val p = Path().apply {
            moveTo(size.width * 0.15f, size.height * 0.52f)
            lineTo(size.width * 0.42f, size.height * 0.78f)
            lineTo(size.width * 0.86f, size.height * 0.26f)
        }
        drawPath(p, color, style = Stroke(width = 2.4.dp.toPx(), cap = StrokeCap.Round))
    }
}

@Composable
private fun GoldCheckBadge() {
    Box(
        Modifier.size(32.dp).clip(CircleShape).background(Gold).border(2.dp, Cream, CircleShape),
        contentAlignment = Alignment.Center,
    ) { CheckMark(DarkGreen, 18) }
}
