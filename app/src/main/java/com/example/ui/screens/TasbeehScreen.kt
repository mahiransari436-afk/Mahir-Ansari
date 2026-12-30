package com.example.ui.screens

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.AppSettings
import com.example.data.local.TasbeehEntity
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldMid
import com.example.ui.theme.GoldBright
import com.example.ui.theme.LocalIslamicAccents

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TasbeehScreen(
    settings: AppSettings,
    items: List<TasbeehEntity>,
    todayCount: Int,
    totalLifetimeCount: Int,
    onBack: () -> Unit,
    onIncrement: (TasbeehEntity) -> Unit,
    onReset: (TasbeehEntity) -> Unit,
    onAddCustom: (String, String, String, Int) -> Unit,
    onDeleteCustom: (TasbeehEntity) -> Unit,
    onToggleHaptic: (Boolean) -> Unit,
    onSetDailyGoal: (Int) -> Unit,
) {
    val accents = LocalIslamicAccents.current
    val haptic = LocalHapticFeedback.current

    var selectedId by remember { mutableIntStateOf(0) }
    val activeItem = items.firstOrNull { it.id == selectedId } ?: items.firstOrNull()

    var tapPulse by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (tapPulse) 0.94f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessHigh),
        finishedListener = { tapPulse = false },
        label = "tasbeeh_pulse",
    )

    var showAddDialog by remember { mutableStateOf(false) }
    var showGoalDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        TopAppBar(
            title = { Text("Digital Tasbeeh") },
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
            },
            actions = {
                IconButton(onClick = { onToggleHaptic(!settings.tasbeehHapticEnabled) }) {
                    Icon(
                        imageVector = Icons.Filled.Vibration,
                        contentDescription = "Toggle vibration",
                        tint = if (settings.tasbeehHapticEnabled) accents.gold else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                IconButton(
                    onClick = { showAddDialog = true },
                    modifier = Modifier.testTag("tasbeeh_add_custom_button"),
                ) {
                    Icon(Icons.Filled.Add, contentDescription = "Add custom Dhikr")
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Daily goal progress bar card
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .clickable { showGoalDialog = true }
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(18.dp)),
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = "Daily Goal: $todayCount / ${settings.dailyTasbeehGoal}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            text = "Lifetime: $totalLifetimeCount",
                            style = MaterialTheme.typography.labelMedium,
                            color = accents.gold,
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { (todayCount.toFloat() / settings.dailyTasbeehGoal.coerceAtLeast(1)).coerceIn(0f, 1f) },
                        color = accents.gold,
                        trackColor = MaterialTheme.colorScheme.outlineVariant,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(50)),
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            // Dhikr preset selector chips
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(horizontal = 2.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                items(items, key = { it.id }) { item ->
                    FilterChip(
                        selected = activeItem?.id == item.id,
                        onClick = { selectedId = item.id },
                        label = { Text(item.title) },
                    )
                }
            }

            Spacer(Modifier.height(20.dp))

            if (activeItem != null) {
                Text(
                    text = activeItem.arabic,
                    fontFamily = AmiriFontFamily,
                    fontSize = 36.sp,
                    color = accents.gold,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = activeItem.meaning,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )

                Spacer(Modifier.weight(1f))

                // Glowing Interactive Counter Ring
                val progress = (activeItem.currentCount.toFloat() / activeItem.targetCount.coerceAtLeast(1)).coerceIn(0f, 1f)
                val animatedSweep by animateFloatAsState(
                    targetValue = progress * 360f,
                    animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                    label = "tasbeeh_arc",
                )

                Box(
                    modifier = Modifier
                        .size(250.dp)
                        .scale(scale)
                        .clip(CircleShape)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                        ) {
                            tapPulse = true
                            if (settings.tasbeehHapticEnabled) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            }
                            onIncrement(activeItem)
                        }
                        .testTag("tasbeeh_tap_circle"),
                    contentAlignment = Alignment.Center,
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val strokeW = 14.dp.toPx()
                        drawCircle(
                            brush = Brush.radialGradient(listOf(EmeraldMid, EmeraldDeep)),
                            radius = size.minDimension / 2f - strokeW,
                        )
                        drawCircle(
                            color = Color.White.copy(alpha = 0.14f),
                            radius = size.minDimension / 2f - strokeW / 2f,
                            style = Stroke(width = strokeW),
                        )
                        drawArc(
                            color = GoldBright,
                            startAngle = -90f,
                            sweepAngle = animatedSweep,
                            useCenter = false,
                            style = Stroke(width = strokeW, cap = StrokeCap.Round),
                        )
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "${activeItem.currentCount}",
                            style = MaterialTheme.typography.displayLarge.copy(fontSize = 64.sp),
                            color = Color.White,
                        )
                        Text(
                            text = "of ${activeItem.targetCount}",
                            style = MaterialTheme.typography.titleMedium,
                            color = GoldBright,
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "TAP TO COUNT",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.7f),
                            letterSpacing = 1.5.sp,
                        )
                    }
                }

                Spacer(Modifier.weight(1f))

                // Bottom Controls
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.padding(bottom = 24.dp),
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable { onReset(activeItem) }
                            .testTag("tasbeeh_reset_button"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Reset", style = MaterialTheme.typography.labelLarge)
                        }
                    }

                    if (activeItem.isCustom) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.errorContainer,
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable { onDeleteCustom(activeItem) },
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(Icons.Filled.DeleteOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Delete", style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        var title by remember { mutableStateOf("") }
        var arabic by remember { mutableStateOf("") }
        var meaning by remember { mutableStateOf("") }
        var target by remember { mutableStateOf("33") }
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Add Custom Dhikr") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title (e.g. SubhanAllahi wa bihamdihi)") }, singleLine = true)
                    OutlinedTextField(value = arabic, onValueChange = { arabic = it }, label = { Text("Arabic (optional)") }, singleLine = true)
                    OutlinedTextField(value = meaning, onValueChange = { meaning = it }, label = { Text("Meaning (optional)") }, singleLine = true)
                    OutlinedTextField(value = target, onValueChange = { target = it.filter(Char::isDigit) }, label = { Text("Target Count") }, singleLine = true)
                }
            },
            confirmButton = {
                Button(onClick = {
                    onAddCustom(title, arabic, meaning, target.toIntOrNull() ?: 33)
                    showAddDialog = false
                }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) { Text("Cancel") }
            },
        )
    }

    if (showGoalDialog) {
        var goalText by remember { mutableStateOf(settings.dailyTasbeehGoal.toString()) }
        AlertDialog(
            onDismissRequest = { showGoalDialog = false },
            title = { Text("Set Daily Tasbeeh Goal") },
            text = {
                OutlinedTextField(
                    value = goalText,
                    onValueChange = { goalText = it.filter(Char::isDigit) },
                    label = { Text("Daily target count") },
                    singleLine = true,
                )
            },
            confirmButton = {
                Button(onClick = {
                    onSetDailyGoal(goalText.toIntOrNull() ?: 100)
                    showGoalDialog = false
                }) { Text("Update") }
            },
            dismissButton = {
                TextButton(onClick = { showGoalDialog = false }) { Text("Cancel") }
            },
        )
    }
}
