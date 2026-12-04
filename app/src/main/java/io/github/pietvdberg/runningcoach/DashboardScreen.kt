package io.github.pietvdberg.runningcoach

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import java.util.Locale
import kotlin.math.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(coach: TrainingCoach, state: CoachState, onReport: (String) -> Unit, onLog: () -> Unit, onHistory: () -> Unit) {
    var type by rememberSaveable { mutableStateOf<RunType?>(null) }
    var filterMenu by remember { mutableStateOf(false) }
    var selected by remember { mutableStateOf<DashboardPoint?>(null) }
    var showRuns by rememberSaveable { mutableStateOf(false) }
    val days = state.preferences.dashboardDays
    val data = remember(state, type, days, coach.today()) { coach.dashboard(days, type) }
    LazyColumn(Modifier.fillMaxSize().padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(14.dp), contentPadding = PaddingValues(vertical = 16.dp)) {
        item {
            Text("Your recorded performance", style = MaterialTheme.typography.headlineMedium)
            Text("${data.startDate} — ${data.endDate}", style = MaterialTheme.typography.bodyMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(7, 30, 90).forEach { period -> FilterChip(selected = days == period, onClick = { coach.setDashboardPeriod(period) }, label = { Text("$period days") }) }
            }
        }
        item {
            Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                Column(Modifier.padding(20.dp)) {
                    Text("Goal target pace", style = MaterialTheme.typography.labelLarge)
                    Text(data.targetSecondsPerKm?.let { "${formatPace(it)} / km" } ?: "No goal yet", style = MaterialTheme.typography.headlineLarge)
                    Text("Desired finishing pace · separate from prescribed or actual pace", style = MaterialTheme.typography.bodySmall)
                }
            }
        }
        item {
            OutlinedCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(20.dp)) {
                    Text("Recorded completed distance", style = MaterialTheme.typography.labelLarge)
                    Text(String.format(Locale.ENGLISH, "%.1f km", data.recordedKm), style = MaterialTheme.typography.headlineLarge)
                    Text("${data.completedRuns} completed runs · ${type?.label ?: "All run types"}")
                    if (data.missingDistance > 0) Text("${data.missingDistance} completed runs have no distance recorded. Their distance is not included.", style = MaterialTheme.typography.bodySmall)
                }
            }
        }
        item {
            Text("Distance, pace & effort", style = MaterialTheme.typography.titleLarge)
            Box {
                OutlinedButton(onClick = { filterMenu = true }) { Text(type?.label ?: "All run types") }
                DropdownMenu(expanded = filterMenu, onDismissRequest = { filterMenu = false }) {
                    DropdownMenuItem(text = { Text("All run types") }, onClick = { type = null; filterMenu = false })
                    RunType.entries.forEach { value -> DropdownMenuItem(text = { Text(value.label) }, onClick = { type = value; filterMenu = false }) }
                }
            }
            Text("Whole-session average pace includes warm-up, recovery and cooldown. Points compare recorded runs, not splits or predicted fitness.", style = MaterialTheme.typography.bodySmall)
        }
        if (data.points.isEmpty()) item {
            Card { Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("No pace points in this view", style = MaterialTheme.typography.titleMedium)
                Text("Add actual distance and total elapsed time to a run, or choose another period/type. RPE can remain unknown.")
                Button(onClick = onLog) { Text("Log a run") }
                TextButton(onClick = onHistory) { Text("Review run history") }
            } }
        } else item {
            PacePlot(data.points, onSelect = { selected = it })
            FlowRow(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                RpeLabel(1); RpeLabel(10); RpeLabel(null)
            }
            TextButton(onClick = { showRuns = !showRuns }) { Text(if (showRuns) "Hide plotted runs" else "View plotted runs (${data.points.size})") }
        }
        if (data.omittedPace > 0) item {
            Text("${data.omittedPace} completed runs are not plotted because distance or elapsed time is missing.")
            TextButton(onClick = onHistory) { Text("Review incomplete measurements") }
        }
        if (showRuns) items(data.points, key = { it.reportId }) { point ->
            OutlinedCard(onClick = { selected = point }, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("${point.date} · ${point.type.label}", style = MaterialTheme.typography.titleMedium)
                    Text("${point.distanceKm} km · ${formatPace(point.paceSecondsPerKm)} / km")
                    RpeLabel(point.rpe)
                }
            }
        }
    }
    selected?.let { point -> AlertDialog(onDismissRequest = { selected = null }, title = { Text("${point.date} · ${point.type.label}") },
        text = { Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Actual distance: ${point.distanceKm} km")
            Text("Total elapsed time: ${formatRunTime(point.elapsedSeconds)}")
            Text("Whole-session average pace: ${formatPace(point.paceSecondsPerKm)} / km")
            RpeLabel(point.rpe)
        } }, confirmButton = { TextButton(onClick = { selected = null; onReport(point.reportId) }) { Text("Open run report") } },
        dismissButton = { TextButton(onClick = { selected = null }) { Text("Close") } }) }
}

@Composable
private fun PacePlot(points: List<DashboardPoint>, onSelect: (DashboardPoint) -> Unit) {
    var size by remember { mutableStateOf(IntSize.Zero) }
    val border = MaterialTheme.colorScheme.onSurface
    val grid = MaterialTheme.colorScheme.outline.copy(alpha = .4f)
    val unknown = if (MaterialTheme.colorScheme.surface.luminance() < .3f) Color(0xFFB9B7C0) else Color(0xFF66666C)
    val minimum = points.minOf { it.paceSecondsPerKm }
    val maximum = maxOf(points.maxOf { it.paceSecondsPerKm }, minimum + 60)
    val maxDistance = maxOf(points.maxOf { it.distanceKm }, 1.0) * 1.1
    fun positions(width: Float, height: Float): List<Offset> = points.map {
        Offset(24 + (it.distanceKm / maxDistance * (width - 48)).toFloat(), 24 + ((it.paceSecondsPerKm - minimum) / (maximum - minimum) * (height - 48)).toFloat())
    }
    Text("Pace: ${formatPace(minimum)} — ${formatPace(maximum)} min/km", style = MaterialTheme.typography.labelMedium)
    Canvas(Modifier.fillMaxWidth().height(240.dp).onSizeChanged { size = it }.semantics {
        contentDescription = "Distance versus whole-session average pace. ${points.size} runs. Use View plotted runs for accessible values and overlapping points."
    }.pointerInput(points, size) {
        detectTapGestures { tapped ->
            val positions = positions(size.width.toFloat(), size.height.toFloat())
            val index = positions.indices.minByOrNull { (positions[it] - tapped).getDistanceSquared() }
            if (index != null && (positions[index] - tapped).getDistance() <= 32.dp.toPx()) onSelect(points[index])
        }
    }) {
        for (i in 0..4) {
            val y = 24 + (this.size.height - 48) * i / 4f
            drawLine(grid, Offset(24f, y), Offset(this.size.width - 24, y))
        }
        val mapped = positions(this.size.width, this.size.height)
        points.forEachIndexed { index, point ->
            val color = point.rpe?.let(::rpeColor) ?: unknown
            drawCircle(color, 7.dp.toPx(), mapped[index]); drawCircle(border, 7.dp.toPx(), mapped[index], style = Stroke(1.5.dp.toPx()))
        }
    }
    Text(String.format(Locale.ENGLISH, "Distance: 0 — %.1f km", maxDistance), style = MaterialTheme.typography.labelMedium)
}

@Composable
internal fun RpeLabel(rpe: Int?) {
    val dark = MaterialTheme.colorScheme.surface.luminance() < .3f
    val background = rpe?.let(::rpeColor) ?: if (dark) Color(0xFFB9B7C0) else Color(0xFF66666C)
    val foreground = if (rpe == null && dark) Color(0xFF121212) else Color(0xFFF7F7F7)
    Surface(color = background, contentColor = foreground, shape = MaterialTheme.shapes.small) {
        Text(rpe?.let { "RPE $it" } ?: "No RPE recorded", Modifier.padding(horizontal = 8.dp, vertical = 6.dp), style = MaterialTheme.typography.labelMedium)
    }
}
private fun rpeColor(rpe: Int): Color = androidx.compose.ui.graphics.lerp(Color(0xFF094ECB), Color(0xFFB64A0D), (rpe - 1) / 9f)
private fun formatPace(seconds: Double): String = formatRunTime(seconds.roundToInt())
