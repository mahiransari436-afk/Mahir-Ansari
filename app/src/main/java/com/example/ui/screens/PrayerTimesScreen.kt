package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.WbTwilight
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.data.local.AppSettings
import com.example.data.model.CalculationMethod
import com.example.data.model.CityLocation
import com.example.data.model.JuristicMethod
import com.example.data.model.PrayerName
import com.example.data.static.WorldCities
import com.example.ui.components.IslamicPatternOverlay
import com.example.ui.state.PrayerDashboardState
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldMid
import com.example.ui.theme.GoldBright
import com.example.ui.theme.LocalIslamicAccents
import com.example.util.PrayerTimeCalculator

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrayerTimesScreen(
    settings: AppSettings,
    prayerDashboard: PrayerDashboardState,
    locationMessage: String?,
    onDetectGps: () -> Unit,
    onSelectCity: (CityLocation) -> Unit,
    onSelectCalcMethod: (CalculationMethod) -> Unit,
    onSelectJuristic: (JuristicMethod) -> Unit,
    onTogglePrayerNotif: (PrayerName, Boolean) -> Unit,
    onSendTestNotif: () -> Unit,
    onClearLocationMessage: () -> Unit,
    onOpenRamadan: () -> Unit,
) {
    val context = LocalContext.current
    val accents = LocalIslamicAccents.current
    var showCitySheet by remember { mutableStateOf(false) }
    var showMethodSheet by remember { mutableStateOf(false) }
    var cityQuery by remember { mutableStateOf("") }

    LaunchedEffect(locationMessage) {
        if (locationMessage != null) {
            Toast.makeText(context, locationMessage, Toast.LENGTH_SHORT).show()
            onClearLocationMessage()
        }
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) onDetectGps()
        else Toast.makeText(context, "Permission denied. Please choose a city manually.", Toast.LENGTH_SHORT).show()
    }

    val notifPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) onSendTestNotif()
        else Toast.makeText(context, "Enable notifications in settings for prayer alerts.", Toast.LENGTH_SHORT).show()
    }

    val schedule = prayerDashboard.todaySchedule
    val next = prayerDashboard.nextPrayer

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        text = "Prayer Times",
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        text = prayerDashboard.hijriDate.formatted(),
                        style = MaterialTheme.typography.bodySmall,
                        color = accents.gold,
                    )
                }
                IconButton(
                    onClick = { showMethodSheet = true },
                    modifier = Modifier.testTag("prayer_method_button"),
                ) {
                    Icon(Icons.Filled.Tune, contentDescription = "Calculation method settings")
                }
            }
        }

        // Countdown Hero Card
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(Brush.linearGradient(listOf(EmeraldDeep, EmeraldMid))),
            ) {
                IslamicPatternOverlay(
                    modifier = Modifier.matchParentSize(),
                    color = GoldBright.copy(alpha = 0.12f),
                )
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = next?.prayer?.arabicName ?: "الصلاة",
                        fontFamily = AmiriFontFamily,
                        fontSize = 26.sp,
                        color = GoldBright,
                    )
                    Text(
                        text = if (next != null) "Next: ${next.prayer.displayName}" else "Daily Namaz",
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White,
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = if (next != null) PrayerTimeCalculator.formatCountdown(next.remainingMillis) else "--:--:--",
                        style = MaterialTheme.typography.displayLarge,
                        color = GoldBright,
                    )
                    if (next != null) {
                        Text(
                            text = "at ${PrayerTimeCalculator.formatTime(next.timeMillis, settings.city.timeZoneId)}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.85f),
                        )
                    }
                    Spacer(Modifier.height(14.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color.White.copy(alpha = 0.14f),
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable { showCitySheet = true }
                                .testTag("prayer_city_chip"),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(Icons.Filled.LocationOn, contentDescription = null, tint = GoldBright, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(5.dp))
                                Text(settings.city.label, color = Color.White, style = MaterialTheme.typography.labelMedium)
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = GoldBright,
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable {
                                    val hasPerm = ContextCompat.checkSelfPermission(
                                        context,
                                        Manifest.permission.ACCESS_COARSE_LOCATION,
                                    ) == PackageManager.PERMISSION_GRANTED
                                    if (hasPerm) onDetectGps()
                                    else locationPermissionLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                                }
                                .testTag("prayer_gps_button"),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(Icons.Filled.MyLocation, contentDescription = "Use GPS", tint = EmeraldDeep, modifier = Modifier.size(15.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("GPS", color = EmeraldDeep, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // Sehri & Iftar Summary Banner
        if (schedule != null) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(18.dp))
                            .clickable(onClick = onOpenRamadan),
                    ) {
                        Column(
                            modifier = Modifier
                                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(18.dp))
                                .padding(14.dp),
                        ) {
                            Text("SEHRI ENDS", style = MaterialTheme.typography.labelSmall, color = accents.gold)
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = PrayerTimeCalculator.formatTime(schedule.sehriEndMillis, settings.city.timeZoneId),
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(18.dp))
                            .clickable(onClick = onOpenRamadan),
                    ) {
                        Column(
                            modifier = Modifier
                                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(18.dp))
                                .padding(14.dp),
                        ) {
                            Text("IFTAR TIME", style = MaterialTheme.typography.labelSmall, color = accents.gold)
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = PrayerTimeCalculator.formatTime(schedule.iftarMillis, settings.city.timeZoneId),
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }
                }
            }
        }

        // Full Prayer Schedule List
        if (schedule != null) {
            items(schedule.obligatoryEntries()) { (prayer, timeMillis) ->
                val isNext = next?.prayer == prayer
                val isObligatory = prayer != PrayerName.SUNRISE
                val notifOn = settings.prayerNotifEnabled[prayer] ?: false
                val icon = when (prayer) {
                    PrayerName.FAJR, PrayerName.MAGHRIB -> Icons.Filled.WbTwilight
                    PrayerName.SUNRISE, PrayerName.DHUHR, PrayerName.ASR -> Icons.Filled.WbSunny
                    PrayerName.ISHA -> Icons.Filled.NightsStay
                }

                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = if (isNext) MaterialTheme.colorScheme.primaryContainer
                    else MaterialTheme.colorScheme.surface,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            width = if (isNext) 1.5.dp else 1.dp,
                            color = if (isNext) accents.gold else MaterialTheme.colorScheme.outlineVariant,
                            shape = RoundedCornerShape(18.dp),
                        ),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(
                                    if (isNext) accents.gold.copy(alpha = 0.22f)
                                    else MaterialTheme.colorScheme.surfaceContainer,
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = if (isNext) accents.gold else MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = prayer.displayName,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = if (isNext) FontWeight.Bold else FontWeight.SemiBold,
                            )
                            Text(
                                text = prayer.arabicName,
                                fontFamily = AmiriFontFamily,
                                fontSize = 15.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Text(
                            text = PrayerTimeCalculator.formatTime(timeMillis, settings.city.timeZoneId),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (isNext) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                        )
                        if (isObligatory) {
                            Spacer(Modifier.width(6.dp))
                            IconButton(
                                onClick = {
                                    if (!notifOn && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
                                        != PackageManager.PERMISSION_GRANTED
                                    ) {
                                        notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                    }
                                    onTogglePrayerNotif(prayer, !notifOn)
                                },
                                modifier = Modifier.testTag("notif_toggle_${prayer.name.lowercase()}"),
                            ) {
                                Icon(
                                    imageVector = if (notifOn) Icons.Filled.NotificationsActive else Icons.Filled.NotificationsOff,
                                    contentDescription = "Toggle ${prayer.displayName} alert",
                                    tint = if (notifOn) accents.gold else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f),
                                )
                            }
                        } else {
                            Spacer(Modifier.width(48.dp))
                        }
                    }
                }
            }
        }

        // Method info + Test Notification + Ramadan CTA
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Method: ${settings.calculationMethod.title} • Asr: ${settings.juristicMethod.title}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
                                != PackageManager.PERMISSION_GRANTED
                            ) {
                                notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else {
                                onSendTestNotif()
                            }
                        },
                        modifier = Modifier.weight(1f).testTag("test_notification_button"),
                    ) {
                        Text("Test Alert")
                    }
                    Button(
                        onClick = onOpenRamadan,
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        modifier = Modifier.weight(1f).testTag("open_ramadan_button"),
                    ) {
                        Text("Ramadan Schedule")
                    }
                }
            }
        }
    }

    if (showCitySheet) {
        ModalBottomSheet(onDismissRequest = { showCitySheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
            ) {
                Text("Select City", style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = cityQuery,
                    onValueChange = { cityQuery = it },
                    placeholder = { Text("Search city or country...") },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(10.dp))
                val matches = remember(cityQuery) {
                    val q = cityQuery.trim().lowercase()
                    if (q.isEmpty()) WorldCities.ALL
                    else WorldCities.ALL.filter {
                        it.name.lowercase().contains(q) || it.country.lowercase().contains(q)
                    }
                }
                LazyColumn(
                    modifier = Modifier.height(340.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    items(matches) { city ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    onSelectCity(city)
                                    showCitySheet = false
                                }
                                .padding(horizontal = 12.dp, vertical = 14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(city.label, style = MaterialTheme.typography.bodyLarge)
                            Text(
                                String.format("%.1f°, %.1f°", city.latitude, city.longitude),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }

    if (showMethodSheet) {
        ModalBottomSheet(onDismissRequest = { showMethodSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text("Calculation Method", style = MaterialTheme.typography.titleLarge)
                CalculationMethod.entries.forEach { method ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onSelectCalcMethod(method) }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(
                            selected = settings.calculationMethod == method,
                            onClick = { onSelectCalcMethod(method) },
                        )
                        Text(method.title, style = MaterialTheme.typography.bodyMedium)
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text("Asr Juristic Method", style = MaterialTheme.typography.titleMedium)
                JuristicMethod.entries.forEach { jm ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onSelectJuristic(jm) }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(
                            selected = settings.juristicMethod == jm,
                            onClick = { onSelectJuristic(jm) },
                        )
                        Text(jm.title, style = MaterialTheme.typography.bodyMedium)
                    }
                }
                Spacer(Modifier.height(20.dp))
            }
        }
    }
}
