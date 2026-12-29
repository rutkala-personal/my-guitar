package com.myguitar.app

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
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
private val chordRow = Color(0xFF4B3018)
private val chordTint = Color(0x33F2B36B)
private val wire = Color(0xFFB9B2A8)
private val dot = Color(0x66E8DCC8)
private val stringColour = Color(0xFFE3D6BE)
private const val RING_NANOS = 700_000_000L

private class Ringing(val fret: Int, val since: Long)

@Composable
fun PlayScreen(
    sound: Sound,
    onSound: (Sound) -> Unit,
    chords: ChordSettings,
    onChords: (ChordSettings) -> Unit,
    position: Int,
    onPosition: (Int) -> Unit,
    status: SoundStatus?,
    strings: Strings,
    onStrum: (chord: Chord, velocity: Float) -> Unit,
) {
    var showSound by rememberSaveable { mutableStateOf(false) }
    var showChords by rememberSaveable { mutableStateOf(false) }
    // Written by the touches themselves, so a tap shorter than a picture counts.
    val pressed = remember { mutableStateListOf<ChordType>() }
    MaterialTheme(colorScheme = colours) {
        Column(
            Modifier
                .fillMaxSize()
                .background(colours.background)
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 8.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Row(
                Modifier.fillMaxWidth().height(48.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (chords.strings > 0) {
                    ChordButtons(
                        chords, onChords, pressed, Modifier.weight(1f),
                    )
                }
                TextButton(onClick = { showChords = true }) {
                    Text(if (chords.strings > 0) keyName(chords.key) else stringResource(R.string.chords))
                }
                FilterChip(
                    selected = sound.electric,
                    onClick = { onSound(sound.copy(electric = !sound.electric)) },
                    label = { Text(stringResource(R.string.electric)) },
                )
                TextButton(onClick = { showSound = true }) { Text(stringResource(R.string.sound)) }
            }
            Problem(status, sound.electric)
            Fretboard(position, chords, pressed, strings, onStrum, Modifier.weight(1f).fillMaxWidth())
            NeckStrip(position, onPosition)
        }
        if (showSound) {
            SoundDialog(sound, onSound, status, onClose = { showSound = false })
        }
        if (showChords) {
            ChordDialog(chords, onChords, onClose = { showChords = false })
        }
    }
}

/**
 * For the left hand. A button held gives its type to every chord played
 * meanwhile. When the type is chosen by hand, a tap also keeps it.
 */
@Composable
private fun ChordButtons(
    chords: ChordSettings,
    onChords: (ChordSettings) -> Unit,
    pressed: MutableList<ChordType>,
    modifier: Modifier,
) {
    val byHand = chords.source == ChordSource.CHOSEN
    val held = pressed.lastOrNull()
    val currentOnChords by rememberUpdatedState(onChords)
    val currentChords by rememberUpdatedState(chords)
    Row(modifier.fillMaxHeight(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        for (type in ChordType.entries) {
            fun keep() {
                if (currentChords.source == ChordSource.CHOSEN) {
                    currentOnChords(currentChords.copy(chosen = type))
                }
            }
            val on = held == type || (held == null && byHand && chords.chosen == type)
            Box(
                Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (on) colours.primary else colours.secondaryContainer)
                    .semantics(mergeDescendants = true) {
                        role = Role.Button
                        selected = on
                        onClick { keep(); byHand }
                    }
                    .pointerInput(type) {
                        awaitEachGesture {
                            awaitFirstDown()
                            pressed += type
                            keep()
                            try {
                                do {
                                    val event = awaitPointerEvent()
                                } while (event.changes.any { it.pressed })
                            } finally {
                                pressed -= type
                            }
                        }
                    },
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    type.button,
                    color = if (on) colours.onPrimary else colours.onSecondaryContainer,
                    fontSize = 14.sp,
                    maxLines = 1,
                    softWrap = false,
                )
            }
        }
    }
}

@Composable
private fun keyName(key: Key): String = stringResource(
    if (key.minor) R.string.key_minor else R.string.key_major, key.nameOf(key.tonic),
)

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
    chords: ChordSettings,
    pressed: List<ChordType>,
    strings: Strings,
    onStrum: (Chord, Float) -> Unit,
    modifier: Modifier,
) {
    val ringing = remember { mutableStateListOf<Ringing?>(null, null, null, null, null, null) }
    var now by remember { mutableLongStateOf(0L) }
    var plucks by remember { mutableLongStateOf(0L) }
    val currentPosition by rememberUpdatedState(position)
    val currentStrum by rememberUpdatedState(onStrum)
    val currentChords by rememberUpdatedState(chords)
    val held = pressed.lastOrNull()
    val pulled = remember { mutableStateMapOf<Int, Float>() } // cents per string
    val hands = remember {
        // Sound first, picture after.
        Hands(
            object : Strings {
                override fun pluck(string: Int, fret: Int, velocity: Float) {
                    if (string < currentChords.strings) {
                        currentStrum(currentChords.chordAt(string, fret, pressed.lastOrNull()), velocity)
                    } else {
                        strings.pluck(string, fret, velocity)
                    }
                    pulled.remove(string)
                    ringing[string] = Ringing(fret, System.nanoTime())
                    plucks++
                }

                override fun bend(string: Int, fret: Int, cents: Float) {
                    strings.bend(string, fret, cents)
                    if (cents == 0f) pulled.remove(string) else pulled[string] = cents
                }

                override fun release(string: Int) {
                    strings.release(string)
                    pulled.remove(string)
                    ringing[string] = null
                }
            },
        ) { currentChords.strings }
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
    val chordLabel = TextStyle(color = stringColour, fontSize = 15.sp)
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
                            size.width.toFloat(), size.height.toFloat(), currentPosition, density,
                        )
                        for (change in event.changes) {
                            val finger = change.id.value
                            val at = Point(change.position.x, change.position.y, change.uptimeMillis)
                            when {
                                change.changedToDown() -> hands.down(finger, at, board)
                                change.pressed -> hands.move(finger, at, board)
                                else -> hands.up(finger, at)
                            }
                            change.consume()
                        }
                        // Also ends touches the system took away.
                        if (event.changes.none { it.pressed }) hands.cancel()
                    }
                }
            },
    ) {
        val board = BoardLayout(size.width, size.height, position)
        drawNeck(board)
        drawRect(
            chordTint,
            topLeft = Offset(0f, size.height - chords.strings * board.rowHeight),
            size = Size(size.width, chords.strings * board.rowHeight),
        )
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
        for (string in 0 until Guitar.STRINGS) {
            drawString(board, string, ringing[string], pulled[string] ?: 0f, now)
        }
        if (chords.names) {
            for (string in 0 until chords.strings) {
                for (fret in listOf(0) + (position + 1..position + Guitar.VISIBLE_FRETS)) {
                    val chord = chords.chordAt(string, fret, held)
                    val name = measurer.measure(chords.nameOf(chord), chordLabel)
                    val corner = Offset(
                        board.fretX(fret)!! - name.size.width / 2f,
                        board.stringY(string) - name.size.height / 2f,
                    )
                    val edge = 4.dp.toPx()
                    val ring = ringing[string]
                    val sounding = ring != null && ring.fret == fret && now - ring.since < RING_NANOS
                    if (!sounding) {
                        drawRoundRect(
                            chordRow,
                            Offset(corner.x - edge, corner.y),
                            Size(name.size.width + 2 * edge, name.size.height.toFloat()),
                            CornerRadius(edge),
                        )
                    }
                    drawText(name, topLeft = corner, alpha = if (chord.inKey) 1f else 0.4f)
                }
            }
        }
    }
}

private fun DrawScope.drawNeck(board: BoardLayout) {
    drawRect(wood)
    drawRect(nutWood, size = Size(board.openWidth, size.height))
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

private fun DrawScope.drawString(
    board: BoardLayout, string: Int, ringing: Ringing?, cents: Float, now: Long,
) {
    val y = board.stringY(string)
    val thick = (1.2f + (Guitar.STRINGS - 1 - string) * 0.5f).dp.toPx()
    val age = if (ringing == null) RING_NANOS else (now - ringing.since).coerceAtLeast(0)
    if (ringing == null || (age >= RING_NANOS && cents == 0f)) {
        drawLine(stringColour, Offset(0f, y), Offset(size.width, y), thick)
        return
    }
    val strength = (1f - age / RING_NANOS.toFloat()).coerceAtLeast(0f)
    val from = board.fretX(ringing.fret) ?: 0f
    // A bent string is drawn pulled towards the middle of the neck.
    val side = if (string >= Guitar.STRINGS / 2) 1 else -1
    val pull = side * cents / Hands.WHOLE_TONE * board.rowHeight * 0.6f
    val swing = board.rowHeight * 0.10f * strength * sin(age / 1e9 * 2 * PI * 22).toFloat()
    drawLine(stringColour, Offset(0f, y), Offset(from, y + pull), thick)
    var last = Offset(from, y + pull)
    val steps = 24
    for (i in 1..steps) {
        val part = i / steps.toFloat()
        val next = Offset(
            from + (size.width - from) * part,
            y + pull * (1 - part) + swing * sin(part * PI).toFloat(),
        )
        drawLine(stringColour, last, next, thick)
        last = next
    }
    if (board.fretX(ringing.fret) != null) {
        val radius = minOf(board.rowHeight * 0.36f, 18.dp.toPx())
        val shine = if (cents == 0f) strength else 0.8f
        drawCircle(colours.primary.copy(alpha = shine), radius, Offset(from, y + pull))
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
    var showLicences by rememberSaveable { mutableStateOf(false) }
    if (showLicences) {
        LicenceDialog(onClose = { showLicences = false })
        return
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
                TextButton(onClick = { showLicences = true }) {
                    Text(stringResource(R.string.licences))
                }
            }
        },
    )
}

@Composable
private fun LicenceDialog(onClose: () -> Unit) {
    val context = LocalContext.current
    val lines = remember {
        context.assets.open("licences.txt").bufferedReader().use { it.readLines() }
    }
    AlertDialog(
        onDismissRequest = onClose,
        confirmButton = { TextButton(onClick = onClose) { Text(stringResource(R.string.close)) } },
        title = { Text(stringResource(R.string.licences)) },
        text = {
            LazyColumn {
                items(lines) { Text(it, style = MaterialTheme.typography.bodySmall) }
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ChordDialog(
    chords: ChordSettings,
    onChords: (ChordSettings) -> Unit,
    onClose: () -> Unit,
) {
    @Composable
    fun <T> Choice(title: Int, options: List<T>, chosen: T, name: @Composable (T) -> String, onChoose: (T) -> Unit) {
        Text(stringResource(title), Modifier.padding(top = 8.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            for (option in options) {
                FilterChip(option == chosen, { onChoose(option) }, { Text(name(option)) })
            }
        }
    }
    AlertDialog(
        onDismissRequest = onClose,
        confirmButton = { TextButton(onClick = onClose) { Text(stringResource(R.string.close)) } },
        title = { Text(stringResource(R.string.chords)) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                Choice(
                    R.string.chord_strings, ChordSettings.STRING_CHOICES, chords.strings,
                    { if (it == 0) stringResource(R.string.none) else it.toString() },
                ) { onChords(chords.copy(strings = it)) }
                Choice(
                    R.string.chord_source, ChordSource.entries, chords.source,
                    {
                        stringResource(
                            when (it) {
                                ChordSource.KEY -> R.string.source_key
                                ChordSource.KEY_SEVENTHS -> R.string.source_sevenths
                                ChordSource.CHOSEN -> R.string.source_chosen
                            },
                        )
                    },
                ) { onChords(chords.copy(source = it)) }
                Text(stringResource(R.string.hold_hint), style = MaterialTheme.typography.bodySmall)
                Choice(
                    R.string.key, listOf(true, false), chords.key.minor,
                    { stringResource(if (it) R.string.minor else R.string.major) },
                ) { onChords(chords.copy(key = chords.key.copy(minor = it))) }
                Choice(
                    R.string.tonic, (0..11).toList(), chords.key.tonic,
                    { chords.key.copy(tonic = it).run { nameOf(tonic) } },
                ) { onChords(chords.copy(key = chords.key.copy(tonic = it))) }
                Row(
                    Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .toggleable(chords.names, role = Role.Switch) {
                            onChords(chords.copy(names = it))
                        },
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(stringResource(R.string.chord_names))
                    Switch(chords.names, onCheckedChange = null)
                }
            }
        },
    )
}
