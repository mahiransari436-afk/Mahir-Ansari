package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.RadioButtonChecked
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.AppSettings
import com.example.data.model.PrayerName
import com.example.data.static.DuasAndHadithData
import com.example.data.static.QuranSurahCatalog
import com.example.ui.components.GoldOrnamentDivider
import com.example.ui.components.IslamicPatternOverlay
import com.example.ui.components.SectionHeader
import com.example.ui.state.PrayerDashboardState
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.GoldBright
import com.example.ui.theme.LocalIslamicAccents
import com.example.util.PrayerTimeCalculator
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private data class QuickAction(
    val label: String,
    val icon: ImageVector,
    val route: String,
    val testTag: String,
)

@Composable
fun HomeScreen(
    settings: AppSettings,
    prayerDashboard: PrayerDashboardState,
    todayTasbeehCount: Int,
    onOpenSurah: (Int) -> Unit,
    onNavigate: (String) -> Unit,
) {
    val accents = LocalIslamicAccents.current
    val dayOfYear = remember { Calendar.getInstance().get(Calendar.DAY_OF_YEAR) }
    val dailyAyah = remember(dayOfYear) {
        QuranSurahCatalog.DAILY_AYAHS[dayOfYear % QuranSurahCatalog.DAILY_AYAHS.size]
    }
    val dailyHadith = remember(dayOfYear) {
        DuasAndHadithData.HADITHS[dayOfYear % DuasAndHadithData.HADITHS.size]
    }
    val gregorianDate = remember(prayerDashboard.nowMillis) {
        SimpleDateFormat("EEE, d MMM yyyy", Locale.getDefault()).format(Date(prayerDashboard.nowMillis))
    }

    val quickActions = remember {
        listOf(
            QuickAction("Qibla", Icons.Filled.Explore, "qibla", "quick_qibla"),
            QuickAction("Tasbeeh", Icons.Filled.RadioButtonChecked, "tasbeeh", "quick_tasbeeh"),
            QuickAction("Duas", Icons.Filled.VolunteerActivism, "duas", "quick_duas"),
            QuickAction("99 Names", Icons.Filled.AutoAwesome, "names", "quick_names"),
            QuickAction("Calendar", Icons.Filled.CalendarMonth, "calendar", "quick_calendar"),
            QuickAction("Zakat", Icons.Filled.Calculate, "zakat", "quick_zakat"),
            QuickAction("Ramadan", Icons.Filled.NightsStay, "ramadan", "quick_ramadan"),
            QuickAction("Knowledge", Icons.Filled.School, "knowledge", "quick_knowledge"),
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Greeting Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ",
                        fontFamily = AmiriFontFamily,
                        fontSize = 18.sp,
                        color = accents.gold,
                    )
                    Text(
                        text = "Al Quran Majeed",
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        text = "${prayerDashboard.hijriDate.formatted()} • $gregorianDate",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                IconButton(
                    onClick = { onNavigate("settings") },
                    modifier = Modifier.testTag("home_settings_button"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Settings,
                        contentDescription = "Settings",
                        tint = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }
        }

        // Sanctuary Hero Card with Next Prayer Countdown
        item {
            val next = prayerDashboard.nextPrayer
            val schedule = prayerDashboard.todaySchedule
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .clickable { onNavigate("prayer") }
                    .testTag("home_hero_prayer_card"),
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_hero_sanctuary),
                    contentDescription = "Islamic courtyard sanctuary at twilight",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.matchParentSize(),
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    EmeraldDeep.copy(alpha = 0.94f),
                                    EmeraldDeep.copy(alpha = 0.72f),
                                    EmeraldDeep.copy(alpha = 0.35f),
                                )
                            )
                        ),
                )
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(Color.White.copy(alpha = 0.14f))
                            .padding(horizontal = 10.dp, vertical = 5.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.LocationOn,
                            contentDescription = null,
                            tint = GoldBright,
                            modifier = Modifier.size(14.dp),
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = settings.city.label,
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }

                    Spacer(Modifier.height(14.dp))

                    Text(
                        text = if (next != null) "NEXT PRAYER • ${next.prayer.arabicName}" else "DAILY PRAYER",
                        style = MaterialTheme.typography.labelMedium,
                        color = GoldBright,
                        letterSpacing = 1.sp,
                    )
                    Row(
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text(
                            text = next?.prayer?.displayName ?: "—",
                            style = MaterialTheme.typography.displayMedium,
                            color = Color.White,
                        )
                        if (next != null) {
                            Text(
                                text = PrayerTimeCalculator.formatTime(next.timeMillis, settings.city.timeZoneId),
                                style = MaterialTheme.typography.titleMedium,
                                color = GoldBright,
                                modifier = Modifier.padding(bottom = 4.dp),
                            )
                        }
                    }

                    Spacer(Modifier.height(4.dp))
                    if (next != null) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.AccessTime,
                                contentDescription = null,
                                tint = Color.White.copy(alpha = 0.85f),
                                modifier = Modifier.size(15.dp),
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "in ${PrayerTimeCalculator.formatCountdown(next.remainingMillis)}",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = Color.White.copy(alpha = 0.92f),
                            )
                        }
                    }

                    if (schedule != null) {
                        Spacer(Modifier.height(16.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color.Black.copy(alpha = 0.30f))
                                .border(0.5.dp, GoldBright.copy(alpha = 0.25f), RoundedCornerShape(14.dp))
                                .padding(horizontal = 8.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            val items = listOf(
                                PrayerName.FAJR to schedule.fajrMillis,
                                PrayerName.DHUHR to schedule.dhuhrMillis,
                                PrayerName.ASR to schedule.asrMillis,
                                PrayerName.MAGHRIB to schedule.maghribMillis,
                                PrayerName.ISHA to schedule.ishaMillis,
                            )
                            items.forEach { (name, millis) ->
                                val isNext = next?.prayer == name
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Text(
                                        text = name.displayName,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isNext) GoldBright else Color.White.copy(alpha = 0.72f),
                                        fontWeight = if (isNext) FontWeight.Bold else FontWeight.Medium,
                                    )
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        text = PrayerTimeCalculator.formatTime(millis, settings.city.timeZoneId)
                                            .replace(" AM", "")
                                            .replace(" PM", ""),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (isNext) Color.White else Color.White.copy(alpha = 0.88f),
                                        fontWeight = if (isNext) FontWeight.Bold else FontWeight.Normal,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Last Read Quran Card + Daily Tasbeeh Progress
        item {
            val last = settings.lastRead
            val surahMeta = QuranSurahCatalog.getSurah(last?.surahNumber ?: 1)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Surface(
                    modifier = Modifier
                        .weight(1.35f)
                        .height(118.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .clickable { onOpenSurah(surahMeta.number) }
                        .testTag("home_last_read_card"),
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        IslamicPatternOverlay(modifier = Modifier.matchParentSize())
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.MenuBook,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.size(16.dp),
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = "LAST READ",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f),
                                )
                            }
                            Column {
                                Text(
                                    text = surahMeta.englishName,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = "Ayah ${last?.ayahNumberInSurah ?: 1} • ${surahMeta.arabicName}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f),
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                }

                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .height(118.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .clickable { onNavigate("tasbeeh") }
                        .testTag("home_tasbeeh_card"),
                    shape = RoundedCornerShape(20.dp),
                    color = accents.goldContainer,
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = "DAILY DHIKR",
                            style = MaterialTheme.typography.labelSmall,
                            color = accents.onGoldContainer.copy(alpha = 0.8f),
                        )
                        Column {
                            Text(
                                text = "$todayTasbeehCount / ${settings.dailyTasbeehGoal}",
                                style = MaterialTheme.typography.headlineMedium,
                                color = accents.onGoldContainer,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = if (todayTasbeehCount >= settings.dailyTasbeehGoal) "Goal reached!" else "Tap to continue",
                                style = MaterialTheme.typography.bodySmall,
                                color = accents.onGoldContainer.copy(alpha = 0.82f),
                            )
                        }
                    }
                }
            }
        }

        // Quick Islamic Tools Row
        item {
            SectionHeader(title = "Islamic Essentials", subtitle = "All core tools at your fingertips")
            Spacer(Modifier.height(10.dp))
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(quickActions) { action ->
                    Surface(
                        modifier = Modifier
                            .width(86.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .clickable { onNavigate(action.route) }
                            .testTag(action.testTag),
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        tonalElevation = 1.dp,
                    ) {
                        Column(
                            modifier = Modifier
                                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(18.dp))
                                .padding(vertical = 12.dp, horizontal = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = action.icon,
                                    contentDescription = action.label,
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = action.label,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }

        // Daily Ayah Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("home_daily_ayah_card"),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, accents.gold.copy(alpha = 0.28f), RoundedCornerShape(22.dp))
                        .padding(18.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "AYAH OF THE DAY",
                            style = MaterialTheme.typography.labelMedium,
                            color = accents.gold,
                            letterSpacing = 1.sp,
                        )
                        Text(
                            text = dailyAyah.third,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = dailyAyah.first,
                        fontFamily = AmiriFontFamily,
                        fontSize = 24.sp,
                        lineHeight = 40.sp,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.End,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(Modifier.height(10.dp))
                    GoldOrnamentDivider()
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "\"${dailyAyah.second}\"",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        // Daily Hadith Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onNavigate("hadith") }
                    .testTag("home_daily_hadith_card"),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(22.dp))
                        .padding(18.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "DAILY HADITH",
                            style = MaterialTheme.typography.labelMedium,
                            color = accents.gold,
                            letterSpacing = 1.sp,
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Read more",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                            )
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(14.dp),
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = dailyHadith.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "\"${dailyHadith.english}\"",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "${dailyHadith.source} • Narrated by ${dailyHadith.narrator}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.85f),
                    )
                }
            }
        }
    }
}
