package com.victorious.akbaracademy.ui.screens

import android.hardware.GeomagneticField
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.victorious.akbaracademy.data.AppSettings
import com.victorious.akbaracademy.prayer.PrayerCalculator
import com.victorious.akbaracademy.ui.theme.Cyan
import com.victorious.akbaracademy.ui.theme.NeonGreen
import com.victorious.akbaracademy.ui.theme.TextBright
import com.victorious.akbaracademy.ui.theme.Muted
import com.victorious.akbaracademy.ui.theme.Night
import com.victorious.akbaracademy.ui.theme.NightLine
import com.victorious.akbaracademy.ui.theme.Pink
import java.util.Locale
import kotlin.math.abs

/** Smallest signed difference between two bearings, in -180..180. */
internal fun angleDiff(target: Float, current: Float): Float = ((target - current + 540f) % 360f) - 180f

@Composable
fun QiblaScreen(settings: AppSettings, onSetLocation: () -> Unit) {
    val lat = settings.latitude
    val lon = settings.longitude
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text("Qibla", color = NeonGreen, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        if (lat == null || lon == null) {
            NightCard {
                Text("Set your location first so the Qibla direction can be worked out.", color = TextBright)
                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = onSetLocation,
                    colors = ButtonDefaults.buttonColors(containerColor = NeonGreen, contentColor = Night),
                ) { Text("Set location") }
            }
            return@Column
        }
        val qibla = remember(lat, lon) { PrayerCalculator.qibla(lat, lon).toFloat() }
        val context = LocalContext.current
        var heading by remember { mutableStateOf<Float?>(null) }
        var lowAccuracy by remember { mutableStateOf(false) }
        var hasSensor by remember { mutableStateOf(true) }

        DisposableEffect(lat, lon) {
            val sm = context.getSystemService(SensorManager::class.java)
            val sensor = sm?.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
            hasSensor = sensor != null
            // Rotation vector points to magnetic north; add declination to get true north.
            val declination = GeomagneticField(lat.toFloat(), lon.toFloat(), 0f, System.currentTimeMillis()).declination
            val rot = FloatArray(9)
            val orient = FloatArray(3)
            val listener = object : SensorEventListener {
                override fun onSensorChanged(event: SensorEvent) {
                    SensorManager.getRotationMatrixFromVector(rot, event.values)
                    SensorManager.getOrientation(rot, orient)
                    val raw = (Math.toDegrees(orient[0].toDouble()).toFloat() + declination + 360f) % 360f
                    val old = heading
                    heading = if (old == null) raw else (old + 0.15f * angleDiff(raw, old) + 360f) % 360f
                }

                override fun onAccuracyChanged(s: Sensor?, accuracy: Int) {
                    lowAccuracy = accuracy <= SensorManager.SENSOR_STATUS_ACCURACY_LOW
                }
            }
            if (sm != null && sensor != null) sm.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_UI)
            onDispose { sm?.unregisterListener(listener) }
        }

        val h = heading
        val needle = if (h == null) qibla else qibla - h
        val facing = h != null && abs(angleDiff(qibla, h)) < 3f

        Canvas(Modifier.fillMaxWidth(0.85f).aspectRatio(1f)) {
            val r = size.minDimension / 2f
            val c = Offset(size.width / 2f, size.height / 2f)
            drawCircle(NightLine, radius = r, center = c, style = Stroke(width = 4.dp.toPx()))
            drawCircle(if (facing) Cyan else NeonGreen, radius = r * 0.96f, center = c, style = Stroke(width = 2.dp.toPx()))
            // North marker turns with the phone.
            rotate(if (h == null) 0f else -h, c) {
                drawCircle(Muted, radius = 6.dp.toPx(), center = Offset(c.x, c.y - r * 0.86f))
            }
            // Qibla needle.
            rotate(needle, c) {
                val p = Path().apply {
                    moveTo(c.x, c.y - r * 0.78f)
                    lineTo(c.x - r * 0.08f, c.y)
                    lineTo(c.x + r * 0.08f, c.y)
                    close()
                }
                drawPath(p, if (facing) Cyan else NeonGreen)
                val k = r * 0.12f
                drawRect(Night, topLeft = Offset(c.x - k / 2, c.y - r * 0.9f - k / 2), size = Size(k, k))
                drawRect(Pink, topLeft = Offset(c.x - k / 2, c.y - r * 0.9f - k / 2), size = Size(k, k), style = Stroke(2.dp.toPx()))
            }
            drawCircle(NeonGreen, radius = 6.dp.toPx(), center = c)
        }

        NightCard {
            Text(
                "Qibla: %.1f° from true north".format(Locale.US, qibla),
                color = TextBright,
                style = MaterialTheme.typography.titleMedium,
            )
            Spacer(Modifier.height(6.dp))
            when {
                !hasSensor -> Text(
                    "This phone has no compass sensor. Use the angle above with a separate compass.",
                    color = Muted,
                )
                h == null -> Text("Waiting for the compass...", color = Muted)
                facing -> Text("You are facing the Qibla.", color = Cyan, fontWeight = FontWeight.SemiBold)
                else -> Text("Hold the phone flat and turn until the green arrow points straight up.", color = Muted)
            }
            if (lowAccuracy) {
                Spacer(Modifier.height(6.dp))
                Text(
                    "Compass accuracy is low. Move the phone in a figure 8 and keep away from metal and magnets.",
                    color = Pink,
                    style = MaterialTheme.typography.bodySmall,
                )
            }
        }
    }
}
