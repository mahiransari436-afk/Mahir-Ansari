package com.example.ui.screens

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.view.Surface
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.data.local.AppSettings
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldBright
import com.example.ui.theme.LocalIslamicAccents
import com.example.ui.theme.SuccessGreen
import com.example.util.QiblaCalculator
import java.text.NumberFormat
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun QiblaScreen(
    settings: AppSettings,
    onDetectGps: () -> Unit,
) {
    val context = LocalContext.current
    val view = LocalView.current
    val haptic = LocalHapticFeedback.current
    val accents = LocalIslamicAccents.current

    val qiblaBearing = remember(settings.city.latitude, settings.city.longitude) {
        QiblaCalculator.bearingDegrees(settings.city.latitude, settings.city.longitude)
    }
    val distanceKm = remember(settings.city.latitude, settings.city.longitude) {
        QiblaCalculator.distanceKm(settings.city.latitude, settings.city.longitude)
    }
    val cardinal = remember(qiblaBearing) { QiblaCalculator.cardinalDirection(qiblaBearing) }

    var azimuth by remember { mutableFloatStateOf(0f) }
    var hasSensor by remember { mutableStateOf(false) }

    val displayRotation = view.display?.rotation ?: Surface.ROTATION_0

    DisposableEffect(context, displayRotation) {
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val rotationVector = sensorManager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
        val accel = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        val magnet = sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)

        hasSensor = rotationVector != null || (accel != null && magnet != null)

        val gravity = FloatArray(3)
        val geomagnetic = FloatArray(3)
        val rotMatrix = FloatArray(9)
        val remappedMatrix = FloatArray(9)
        val orientation = FloatArray(3)

        fun updateFromMatrix() {
            val (axisX, axisY) = when (displayRotation) {
                Surface.ROTATION_90 -> SensorManager.AXIS_Y to SensorManager.AXIS_MINUS_X
                Surface.ROTATION_180 -> SensorManager.AXIS_MINUS_X to SensorManager.AXIS_MINUS_Y
                Surface.ROTATION_270 -> SensorManager.AXIS_MINUS_Y to SensorManager.AXIS_X
                else -> SensorManager.AXIS_X to SensorManager.AXIS_Y
            }
            SensorManager.remapCoordinateSystem(rotMatrix, axisX, axisY, remappedMatrix)
            SensorManager.getOrientation(remappedMatrix, orientation)
            val deg = (Math.toDegrees(orientation[0].toDouble()).toFloat() + 360f) % 360f
            azimuth = deg
        }

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                when (event.sensor.type) {
                    Sensor.TYPE_ROTATION_VECTOR -> {
                        SensorManager.getRotationMatrixFromVector(rotMatrix, event.values)
                        updateFromMatrix()
                    }
                    Sensor.TYPE_ACCELEROMETER -> {
                        System.arraycopy(event.values, 0, gravity, 0, 3)
                        if (SensorManager.getRotationMatrix(rotMatrix, null, gravity, geomagnetic)) {
                            updateFromMatrix()
                        }
                    }
                    Sensor.TYPE_MAGNETIC_FIELD -> {
                        System.arraycopy(event.values, 0, geomagnetic, 0, 3)
                        if (SensorManager.getRotationMatrix(rotMatrix, null, gravity, geomagnetic)) {
                            updateFromMatrix()
                        }
                    }
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }

        if (rotationVector != null) {
            sensorManager.registerListener(listener, rotationVector, SensorManager.SENSOR_DELAY_UI)
        } else if (accel != null && magnet != null) {
            sensorManager.registerListener(listener, accel, SensorManager.SENSOR_DELAY_UI)
            sensorManager.registerListener(listener, magnet, SensorManager.SENSOR_DELAY_UI)
        }

        onDispose {
            sensorManager.unregisterListener(listener)
        }
    }

    val diff = remember(azimuth, qiblaBearing) {
        val raw = ((qiblaBearing - azimuth + 540.0) % 360.0) - 180.0
        raw
    }
    val isAligned = hasSensor && abs(diff) <= 4.0

    LaunchedEffect(isAligned) {
        if (isAligned) {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        }
    }

    val animatedDialRotation by animateFloatAsState(
        targetValue = if (hasSensor) -azimuth else 0f,
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "compass_rotation",
    )

    val locLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) onDetectGps()
        else Toast.makeText(context, "Grant location access for live Qibla updates.", Toast.LENGTH_SHORT).show()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = "الْقِبْلَة",
            fontFamily = AmiriFontFamily,
            fontSize = 24.sp,
            color = accents.gold,
        )
        Text(
            text = "Qibla Finder",
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Spacer(Modifier.height(6.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(MaterialTheme.colorScheme.surfaceContainerLow)
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(50))
                .padding(horizontal = 12.dp, vertical = 6.dp),
        ) {
            Icon(Icons.Filled.LocationOn, contentDescription = null, tint = accents.gold, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(4.dp))
            Text(settings.city.label, style = MaterialTheme.typography.labelLarge)
        }

        Spacer(Modifier.height(24.dp))

        // Interactive Qibla Compass Dial
        Box(
            modifier = Modifier
                .fillMaxWidth(0.86f)
                .aspectRatio(1f),
            contentAlignment = Alignment.Center,
        ) {
            val ringColor = if (isAligned) SuccessGreen else accents.gold
            Canvas(modifier = Modifier.fillMaxSize()) {
                val radius = size.minDimension / 2f
                val cx = size.width / 2f
                val cy = size.height / 2f

                // Outer glow ring
                drawCircle(
                    color = ringColor.copy(alpha = if (isAligned) 0.25f else 0.12f),
                    radius = radius,
                    center = Offset(cx, cy),
                )
                drawCircle(
                    color = EmeraldDeep,
                    radius = radius * 0.92f,
                    center = Offset(cx, cy),
                )
                drawCircle(
                    color = ringColor,
                    radius = radius * 0.92f,
                    center = Offset(cx, cy),
                    style = Stroke(width = 3.dp.toPx()),
                )

                // Rotate dial with phone compass heading
                rotate(degrees = animatedDialRotation, pivot = Offset(cx, cy)) {
                    // Subtle 8-point star geometry inside dial
                    val starR = radius * 0.72f
                    val starPath = Path()
                    for (i in 0 until 8) {
                        val a = Math.toRadians((i * 45).toDouble())
                        val px = cx + starR * cos(a).toFloat()
                        val py = cy + starR * sin(a).toFloat()
                        if (i == 0) starPath.moveTo(px, py) else starPath.lineTo(px, py)
                    }
                    starPath.close()
                    drawPath(starPath, color = GoldBright.copy(alpha = 0.15f), style = Stroke(1.2.dp.toPx()))

                    // Degree ticks
                    for (deg in 0 until 360 step 10) {
                        val isMajor = deg % 90 == 0
                        val isMid = deg % 30 == 0
                        val rad = Math.toRadians((deg - 90).toDouble())
                        val inner = radius * if (isMajor) 0.76f else if (isMid) 0.81f else 0.85f
                        val outer = radius * 0.90f
                        drawLine(
                            color = if (deg == 0) Color(0xFFFF6B6B) else GoldBright.copy(alpha = if (isMajor) 0.95f else 0.45f),
                            start = Offset(cx + inner * cos(rad).toFloat(), cy + inner * sin(rad).toFloat()),
                            end = Offset(cx + outer * cos(rad).toFloat(), cy + outer * sin(rad).toFloat()),
                            strokeWidth = if (isMajor) 3.dp.toPx() else 1.2.dp.toPx(),
                        )
                    }

                    // Qibla needle pointing accurately to Kaaba bearing
                    rotate(degrees = qiblaBearing.toFloat(), pivot = Offset(cx, cy)) {
                        val needlePath = Path().apply {
                            moveTo(cx, cy - radius * 0.80f)
                            lineTo(cx - 10.dp.toPx(), cy - radius * 0.48f)
                            lineTo(cx, cy - radius * 0.56f)
                            lineTo(cx + 10.dp.toPx(), cy - radius * 0.48f)
                            close()
                        }
                        drawPath(needlePath, color = if (isAligned) SuccessGreen else GoldBright)
                        drawLine(
                            color = if (isAligned) SuccessGreen else GoldBright,
                            start = Offset(cx, cy),
                            end = Offset(cx, cy - radius * 0.56f),
                            strokeWidth = 3.dp.toPx(),
                        )
                    }
                }
            }

            // Center Kaaba emblem artwork
            Image(
                painter = painterResource(id = R.drawable.img_kaaba_emblem),
                contentDescription = "Holy Kaaba direction emblem",
                modifier = Modifier
                    .size(86.dp)
                    .clip(CircleShape)
                    .border(2.dp, if (isAligned) SuccessGreen else GoldBright, CircleShape),
            )
        }

        Spacer(Modifier.height(20.dp))

        // Alignment status badge
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = if (isAligned) SuccessGreen.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceContainerLow,
            modifier = Modifier
                .fillMaxWidth()
                .border(
                    1.dp,
                    if (isAligned) SuccessGreen else MaterialTheme.colorScheme.outlineVariant,
                    RoundedCornerShape(16.dp),
                ),
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
            ) {
                if (isAligned) {
                    Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = SuccessGreen)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Aligned with the Holy Kaaba",
                        style = MaterialTheme.typography.titleMedium,
                        color = SuccessGreen,
                        fontWeight = FontWeight.Bold,
                    )
                } else if (hasSensor) {
                    Text(
                        text = "Turn phone gently until the golden needle points straight up",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                } else {
                    Text(
                        text = "Compass sensor unavailable on this device. Face ${String.format("%.1f°", qiblaBearing)} $cardinal from True North.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        // Metrics Grid
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            MetricTile(
                label = "QIBLA BEARING",
                value = "${String.format("%.1f°", qiblaBearing)} $cardinal",
                modifier = Modifier.weight(1f),
            )
            MetricTile(
                label = "DISTANCE TO KAABA",
                value = "${NumberFormat.getIntegerInstance().format(distanceKm.toInt())} km",
                modifier = Modifier.weight(1f),
            )
        }

        Spacer(Modifier.height(16.dp))

        Button(
            onClick = {
                val hasPerm = ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.ACCESS_COARSE_LOCATION,
                ) == PackageManager.PERMISSION_GRANTED
                if (hasPerm) onDetectGps()
                else locLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
            },
            colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary, contentColor = Color.White),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("qibla_update_gps_button"),
        ) {
            Icon(Icons.Filled.MyLocation, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text("Refresh My GPS Location")
        }

        Spacer(Modifier.height(12.dp))
        Text(
            text = "Tip: Move your phone in a figure-8 motion away from magnetic cases or metal surfaces to calibrate the compass.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun MetricTile(label: String, value: String, modifier: Modifier = Modifier) {
    val accents = LocalIslamicAccents.current
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = modifier.border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(18.dp)),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = accents.gold)
            Spacer(Modifier.height(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}
