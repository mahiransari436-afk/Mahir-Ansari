package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.AppSettings
import com.example.ui.components.MoonPhaseGraphic
import com.example.ui.components.SectionHeader
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldMid
import com.example.ui.theme.GoldBright
import com.example.ui.theme.LocalIslamicAccents
import com.example.util.HijriCalendarUtil
import com.example.util.PrayerTimeCalculator
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IslamicCalendarScreen(
    onBack: () -> Unit,
) {
    val accents = LocalIslamicAccents.current
    var monthOffset by remember { mutableIntStateOf(0) }

    val cal = remember(monthOffset) {
        Calendar.getInstance().apply {
            set(Calendar.DAY_OF_MONTH, 1)
            add(Calendar.MONTH, monthOffset)
        }
    }
    val todayMillis = remember { System.currentTimeMillis() }
    val todayCal = remember { Calendar.getInstance() }
    val todayHijri = remember(todayMillis) { HijriCalendarUtil.gregorianToHijri(todayMillis) }
    val moonPhase = remember(todayMillis) { HijriCalendarUtil.moonPhase(todayMillis) }

    val monthLabel = remember(monthOffset) {
        SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(cal.time)
    }
    val daysInMonth = remember(monthOffset) { cal.getActualMaximum(Calendar.DAY_OF_MONTH) }
    val firstDayOfWeek = remember(monthOffset) { cal.get(Calendar.DAY_OF_WEEK) - 1 } // 0 = Sun
    val monthStartHijri = remember(monthOffset) { HijriCalendarUtil.gregorianToHijri(cal.timeInMillis) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        TopAppBar(
            title = { Text("Islamic Calendar") },
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
        )

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Today Hijri + Moon Phase Card
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(Brush.linearGradient(listOf(EmeraldDeep, EmeraldMid))),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("TODAY'S HIJRI DATE", style = MaterialTheme.typography.labelSmall, color = GoldBright)
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = todayHijri.formatted(),
                                style = MaterialTheme.typography.headlineMedium,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = "${todayHijri.arabicMonthName} ${todayHijri.year}",
                                fontFamily = AmiriFontFamily,
                                fontSize = 20.sp,
                                color = GoldBright,
                            )
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = "${moonPhase.name} • ${(moonPhase.illuminationFraction * 100).toInt()}% lit",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White,
                            )
                            Text(
                                text = moonPhase.visibilityHint,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.8f),
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        MoonPhaseGraphic(
                            illuminationFraction = moonPhase.illuminationFraction,
                            isWaxing = moonPhase.isWaxing,
                            size = 82.dp,
                        )
                    }
                }
            }

            // Dual Hijri-Gregorian Monthly Grid
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(20.dp)),
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            IconButton(onClick = { monthOffset -= 1 }) {
                                Icon(Icons.Filled.ChevronLeft, contentDescription = "Previous month")
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(monthLabel, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text(
                                    "${monthStartHijri.monthName} ${monthStartHijri.year} AH",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = accents.gold,
                                )
                            }
                            IconButton(onClick = { monthOffset += 1 }) {
                                Icon(Icons.Filled.ChevronRight, contentDescription = "Next month")
                            }
                        }

                        Row(modifier = Modifier.fillMaxWidth()) {
                            listOf("S", "M", "T", "W", "T", "F", "S").forEach { d ->
                                Text(
                                    text = d,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.weight(1f).padding(vertical = 6.dp),
                                )
                            }
                        }

                        val totalCells = ((firstDayOfWeek + daysInMonth + 6) / 7) * 7
                        val rows = totalCells / 7
                        for (r in 0 until rows) {
                            Row(modifier = Modifier.fillMaxWidth()) {
                                for (c in 0 until 7) {
                                    val cellIdx = r * 7 + c
                                    val dayNum = cellIdx - firstDayOfWeek + 1
                                    if (dayNum in 1..daysInMonth) {
                                        val cellCal = (cal.clone() as Calendar).apply {
                                            set(Calendar.DAY_OF_MONTH, dayNum)
                                        }
                                        val cellHijri = HijriCalendarUtil.gregorianToHijri(cellCal.timeInMillis)
                                        val isToday = monthOffset == 0 &&
                                            cellCal.get(Calendar.DAY_OF_MONTH) == todayCal.get(Calendar.DAY_OF_MONTH)
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .padding(2.dp)
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(
                                                    if (isToday) MaterialTheme.colorScheme.primary
                                                    else Color.Transparent,
                                                )
                                                .padding(vertical = 6.dp),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                Text(
                                                    text = dayNum.toString(),
                                                    style = MaterialTheme.typography.bodySmall,
                                                    fontWeight = if (isToday) FontWeight.Bold else FontWeight.Medium,
                                                    color = if (isToday) MaterialTheme.colorScheme.onPrimary
                                                    else MaterialTheme.colorScheme.onSurface,
                                                )
                                                Text(
                                                    text = cellHijri.day.toString(),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = if (isToday) GoldBright else accents.gold,
                                                )
                                            }
                                        }
                                    } else {
                                        Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Important Islamic Events
            item {
                SectionHeader(title = "Important Islamic Dates", subtitle = "Upcoming holy nights & festivals")
            }

            items(HijriCalendarUtil.IMPORTANT_EVENTS) { event ->
                val daysAway = HijriCalendarUtil.daysUntilEvent(todayHijri, event)
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(18.dp)),
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(accents.goldContainer),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = "${event.hijriDay}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = accents.onGoldContainer,
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(event.title, style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = "${event.hijriDay} ${HijriCalendarUtil.HIJRI_MONTHS[event.hijriMonth - 1]} • ${event.description}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (daysAway == 0) "Today" else "${daysAway}d",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RamadanScheduleScreen(
    settings: AppSettings,
    onBack: () -> Unit,
) {
    val accents = LocalIslamicAccents.current
    val days = remember(settings.city, settings.calculationMethod, settings.juristicMethod) {
        val now = System.currentTimeMillis()
        val fmt = SimpleDateFormat("EEE, d MMM", Locale.getDefault())
        (0 until 30).map { offset ->
            val millis = now + offset * 86_400_000L
            val schedule = PrayerTimeCalculator.calculate(
                dateMillis = millis,
                latitude = settings.city.latitude,
                longitude = settings.city.longitude,
                timeZoneId = settings.city.timeZoneId,
                method = settings.calculationMethod,
                juristic = settings.juristicMethod,
            )
            Triple(
                offset + 1,
                "${fmt.format(millis)} • ${HijriCalendarUtil.gregorianToHijri(millis).day} ${HijriCalendarUtil.gregorianToHijri(millis).monthName}",
                PrayerTimeCalculator.formatTime(schedule.sehriEndMillis, settings.city.timeZoneId) to
                    PrayerTimeCalculator.formatTime(schedule.iftarMillis, settings.city.timeZoneId),
            )
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        TopAppBar(
            title = {
                Column {
                    Text("Sehri & Iftar Schedule")
                    Text(
                        text = settings.city.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = accents.gold,
                    )
                }
            },
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
        )

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = EmeraldDeep,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text("DAY / DATE", style = MaterialTheme.typography.labelSmall, color = GoldBright, modifier = Modifier.weight(1.6f))
                        Text("SEHRI", style = MaterialTheme.typography.labelSmall, color = GoldBright, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
                        Text("IFTAR", style = MaterialTheme.typography.labelSmall, color = GoldBright, modifier = Modifier.weight(1f), textAlign = TextAlign.End)
                    }
                }
            }
            items(days) { (dayNum, label, times) ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (dayNum == 1) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(14.dp)),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = if (dayNum == 1) FontWeight.Bold else FontWeight.Normal,
                            modifier = Modifier.weight(1.6f),
                        )
                        Text(
                            text = times.first,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.weight(1f),
                            textAlign = TextAlign.Center,
                        )
                        Text(
                            text = times.second,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = accents.gold,
                            modifier = Modifier.weight(1f),
                            textAlign = TextAlign.End,
                        )
                    }
                }
            }
        }
    }
}
