package com.myguitar.app

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.systemGestureExclusion
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.changedToDown
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.roundToInt
import kotlin.math.sin

// The neck is dark wood in light and dark mode alike, so the app has one look.
private val colours = darkColorScheme(
    primary = Color(0xFFF2B36B),
    onPrimary = Color(0xFF2A1800),
    secondaryContainer = Color(0xFF6A4520),
    onSecondaryContainer = Color(0xFFFFE3C4),
    background = Color(0xFF14110F),
    surface = Color(0xFF14110F),
)
private val wood = Color(0xFF3A2519)
private val nutWood = Color(0xFF4A3426)
private val strumWood = Color(0xFF251A14)
private val wire = Color(0xFFB9B2A8)
private val dot = Color(0x66E8DCC8)
private val stringColour = Color(0xFFE3D6BE)
private const val RING_NANOS = 700_000_000L

private class Ringing(val fret: Int, val since: Long)

@Composable
fun PlayScreen(
    sound: Sound,
    onSound: (Sound) -> Unit,
    position: Int,
    onPosition: (Int) -> Unit,
    status: SoundStatus?,
    onPluck: (string: Int, fret: Int, velocity: Float) -> Unit,
) {
    var showSound by rememberSaveable { mutableStateOf(false) }
    MaterialTheme(colorScheme = colours) {
        Column(
            Modifier
                .fillMaxSize()
                .background(colours.background)
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 8.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            TopBar(sound, onSound, onMore = { showSound = true })
            Problem(status, sound.electric)
            Fretboard(position, onPluck, Modifier.weight(1f).fillMaxWidth())
            NeckStrip(position, onPosition)
        }
        if (showSound) {
            SoundDialog(sound, onSound, status, onClose = { showSound = false })
        }
    }
}

@Composable
private fun TopBar(sound: Sound, onSound: (Sound) -> Unit, onMore: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().heightIn(min = 48.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        FilterChip(
            selected = !sound.electric,
            onClick = { onSound(sound.copy(electric = false)) },
            label = { Text(stringResource(R.string.acoustic)) },
        )
        FilterChip(
            selected = sound.electric,
            onClick = { onSound(sound.copy(electric = true)) },
            label = { Text(stringResource(R.string.electric)) },
        )
        TextButton(onClick = onMore) { Text(stringResource(R.string.sound)) }
    }
}

/** Silence always has a reason on the screen. */
@Composable
private fun Problem(status: SoundStatus?, electric: Boolean) {
    val text = when {
        status == null -> stringResource(R.string.starting)
        status.error.isNotEmpty() -> stringResource(R.string.sound_error, status.error)
        !status.running -> stringResource(R.string.starting)
        electric && status.missing.isNotEmpty() ->
            stringResource(R.string.missing_plugins, status.missing)
        else -> return
    }
    Text(text, color = colours.primary, style = MaterialTheme.typography.bodyMedium, maxLines = 2)
}

@Composable
private fun Fretboard(
    position: Int,
    onPluck: (Int, Int, Float) -> Unit,
    modifier: Modifier,
) {
    val ringing = remember { mutableStateListOf<Ringing?>(null, null, null, null, null, null) }
    var now by remember { mutableLongStateOf(0L) }
    var plucks by remember { mutableLongStateOf(0L) }
    val currentPosition by rememberUpdatedState(position)
    val currentPluck by rememberUpdatedState(onPluck)
    val hands = remember {
        Hands { string, fret, velocity ->
            currentPluck(string, fret, velocity) // sound first, picture after
            ringing[string] = Ringing(fret, System.nanoTime())
            plucks++
        }
    }
    LaunchedEffect(plucks) {
        val end = System.nanoTime() + RING_NANOS
        do {
            withFrameNanos { }
            now = System.nanoTime()
        } while (now < end)
    }

    val measurer = rememberTextMeasurer()
    val label = TextStyle(color = wire, fontSize = 12.sp)
    val strum = stringResource(R.string.strum)
    val description = stringResource(R.string.fretboard_description)
    Canvas(
        modifier
            .systemGestureExclusion()
            .semantics { contentDescription = description }
            .pointerInput(Unit) {
                awaitPointerEventScope {
                    while (true) {
                        val event = awaitPointerEvent()
                        val board = BoardLayout(
                            size.width.toFloat(), size.height.toFloat(), currentPosition,
                        )
                        for (change in event.changes) {
                            val finger = change.id.value
                            val spot = board.spotAt(change.position.x, change.position.y)
                            when {
                                change.changedToDown() -> hands.down(finger, spot)
                                change.pressed -> hands.move(finger, spot)
                                else -> hands.up(finger)
                            }
                            change.consume()
                        }
                        // Also ends touches the system took away.
                        if (event.changes.none { it.pressed }) hands.release()
                    }
                }
            },
    ) {
        val board = BoardLayout(size.width, size.height, position)
        drawNeck(board)
        for (fret in position + 1..position + Guitar.VISIBLE_FRETS) {
            val text = measurer.measure(fret.toString(), label)
            drawText(
                text,
                topLeft = Offset(
                    board.fretX(fret)!! + board.fretWidth / 2 - text.size.width - 4.dp.toPx(),
                    size.height - text.size.height,
                ),
            )
        }
        val strumText = measurer.measure(strum, label)
        drawText(
            strumText,
            topLeft = Offset(size.width - strumText.size.width - 4.dp.toPx(), size.height - strumText.size.height),
        )
        for (string in 0 until Guitar.STRINGS) {
            drawString(board, string, ringing[string], now)
        }
    }
}

private fun DrawScope.drawNeck(board: BoardLayout) {
    drawRect(wood)
    drawRect(nutWood, size = Size(board.openWidth, size.height))
    drawRect(
        strumWood,
        topLeft = Offset(board.strumStart, 0f),
        size = Size(size.width - board.strumStart, size.height),
    )
    for (i in 0..Guitar.VISIBLE_FRETS) {
        val x = board.openWidth + i * board.fretWidth
        val thick = if (i == 0) 6.dp else 2.dp
        drawLine(wire, Offset(x, 0f), Offset(x, size.height), thick.toPx())
    }
    val radius = 7.dp.toPx()
    for (fret in Guitar.dots) {
        val x = if (fret > board.position) board.fretX(fret) ?: continue else continue
        val rows = if (fret == 12) listOf(1f, 5f) else listOf(3f)
        for (row in rows) drawCircle(dot, radius, Offset(x, row * board.rowHeight))
    }
}

private fun DrawScope.drawString(board: BoardLayout, string: Int, ringing: Ringing?, now: Long) {
    val y = board.stringY(string)
    val thick = (1.2f + (Guitar.STRINGS - 1 - string) * 0.5f).dp.toPx()
    val age = if (ringing == null) RING_NANOS else (now - ringing.since).coerceAtLeast(0)
    if (ringing == null || age >= RING_NANOS) {
        drawLine(stringColour, Offset(0f, y), Offset(size.width, y), thick)
        return
    }
    val strength = 1f - age / RING_NANOS.toFloat()
    val from = board.fretX(ringing.fret) ?: 0f
    val swing = board.rowHeight * 0.10f * strength * sin(age / 1e9 * 2 * PI * 22).toFloat()
    drawLine(stringColour, Offset(0f, y), Offset(from, y), thick)
    var last = Offset(from, y)
    val steps = 24
    for (i in 1..steps) {
        val part = i / steps.toFloat()
        val next = Offset(
            from + (size.width - from) * part,
            y + swing * sin(part * PI).toFloat(),
        )
        drawLine(stringColour, last, next, thick)
        last = next
    }
    if (board.fretX(ringing.fret) != null) {
        val radius = minOf(board.rowHeight * 0.36f, 18.dp.toPx())
        drawCircle(colours.primary.copy(alpha = strength), radius, Offset(from, y))
    }
}

/** The whole neck in small; drag or tap to move the seven visible frets. */
@Composable
private fun NeckStrip(position: Int, onPosition: (Int) -> Unit) {
    val description = stringResource(R.string.neck_description)
    val state = stringResource(
        R.string.neck_position, position + 1, position + Guitar.VISIBLE_FRETS,
    )
    val current by rememberUpdatedState(position)
    val move by rememberUpdatedState(onPosition)
    Canvas(
        Modifier
            .fillMaxWidth()
            .height(48.dp)
            .systemGestureExclusion()
            .semantics {
                contentDescription = description
                stateDescription = state
                progressBarRangeInfo = ProgressBarRangeInfo(
                    position.toFloat(), 0f..Guitar.LAST_POSITION.toFloat(), Guitar.LAST_POSITION - 1,
                )
                setProgress { value ->
                    move(value.roundToInt().coerceIn(0, Guitar.LAST_POSITION))
                    true
                }
            }
            .pointerInput(Unit) {
                val fretWidth = size.width / Guitar.LAST_FRET.toFloat()
                fun show(x: Float) {
                    val wanted = (x / fretWidth - Guitar.VISIBLE_FRETS / 2f).roundToInt()
                        .coerceIn(0, Guitar.LAST_POSITION)
                    if (wanted != current) move(wanted)
                }
                awaitEachGesture {
                    val down = awaitFirstDown()
                    show(down.position.x)
                    while (true) {
                        val change = awaitPointerEvent().changes.firstOrNull { it.id == down.id }
                        if (change == null || !change.pressed) break
                        show(change.position.x)
                        change.consume()
                    }
                }
            },
    ) {
        val fretWidth = size.width / Guitar.LAST_FRET
        val top = 8.dp.toPx()
        val height = size.height - 2 * top
        drawRoundRect(wood, Offset(0f, top), Size(size.width, height), CornerRadius(8.dp.toPx()))
        for (fret in 1 until Guitar.LAST_FRET) {
            drawLine(
                wire.copy(alpha = 0.4f),
                Offset(fret * fretWidth, top), Offset(fret * fretWidth, top + height), 1.dp.toPx(),
            )
        }
        for (fret in Guitar.dots) {
            val x = (fret - 0.5f) * fretWidth
            val rows = if (fret == 12) listOf(0.3f, 0.7f) else listOf(0.5f)
            for (row in rows) drawCircle(dot, 3.dp.toPx(), Offset(x, top + height * row))
        }
        drawRoundRect(
            colours.primary,
            Offset(position * fretWidth, top),
            Size(Guitar.VISIBLE_FRETS * fretWidth, height),
            CornerRadius(8.dp.toPx()),
            style = Stroke(3.dp.toPx()),
        )
    }
}

@Composable
private fun SoundDialog(
    sound: Sound,
    onSound: (Sound) -> Unit,
    status: SoundStatus?,
    onClose: () -> Unit,
) {
    val context = LocalContext.current
    val version = remember {
        context.packageManager.getPackageInfo(context.packageName, 0).versionName.orEmpty()
    }
    AlertDialog(
        onDismissRequest = onClose,
        confirmButton = { TextButton(onClick = onClose) { Text(stringResource(R.string.close)) } },
        title = { Text(stringResource(R.string.sound)) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                if (!sound.electric) Text(stringResource(R.string.electric_only))
                Row(
                    Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .toggleable(sound.cabinet, sound.electric, Role.Switch) {
                            onSound(sound.copy(cabinet = it))
                        },
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(stringResource(R.string.cabinet))
                    Switch(sound.cabinet, onCheckedChange = null, enabled = sound.electric)
                }
                Knob(R.string.amp_volume, sound.volume, sound.electric) { onSound(sound.copy(volume = it)) }
                Knob(R.string.tone, sound.tone, sound.electric) { onSound(sound.copy(tone = it)) }
                Knob(R.string.master, sound.master, sound.electric) { onSound(sound.copy(master = it)) }
                if (status != null) {
                    Text(
                        if (status.latencyMs > 0) {
                            stringResource(R.string.measured, status.latencyMs, status.gaps)
                        } else {
                            stringResource(R.string.not_measured, status.gaps)
                        },
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
                Text(
                    stringResource(R.string.about, version),
                    Modifier.padding(top = 8.dp),
                    style = MaterialTheme.typography.bodySmall,
                )
            }
        },
    )
}

@Composable
private fun Knob(name: Int, value: Float, enabled: Boolean, onChange: (Float) -> Unit) {
    val label = stringResource(name)
    Text(label)
    Slider(value, onChange, Modifier.semantics { contentDescription = label }, enabled)
}
