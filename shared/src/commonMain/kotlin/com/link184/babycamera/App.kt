package com.link184.babycamera

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import com.link184.babycamera.link.LinkState
import com.link184.babycamera.link.MAX_LISTENERS
import com.link184.babycamera.link.PairingCode
import com.link184.babycamera.link.Peer
import com.link184.babycamera.security.PairedParent
import com.link184.babycamera.security.Pairings
import com.link184.babycamera.ui.BabyCameraTheme
import com.link184.babycamera.ui.SetupScreen
import io.github.alexzhirkevich.qrose.rememberQrCodePainter
import org.ncgroup.kscan.BarcodeFormat
import org.ncgroup.kscan.BarcodeResult
import org.ncgroup.kscan.ScannerView

private enum class Screen { Monitor, LinkTest, ScanBabyUnit }

@Composable
fun App(controller: MonitorController, cameraPermission: CameraPermission) {
    var screen by remember { mutableStateOf(Screen.Monitor) }
    BabyCameraTheme {
        Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            val back = { screen = Screen.Monitor }
            when (screen) {
                Screen.Monitor -> MonitorScreen(
                    controller,
                    onScan = { screen = Screen.ScanBabyUnit },
                    onLinkTest = { screen = Screen.LinkTest },
                )
                Screen.LinkTest -> PlainScreen { LinkTestScreen(controller, onBack = back) }
                Screen.ScanBabyUnit -> PlainScreen {
                    ScanScreen(cameraPermission, onScanned = controller::pairWith, onDone = back)
                }
            }
        }
    }
}

/** A padded column, for the screens without a design of their own. */
@Composable
private fun PlainScreen(content: @Composable ColumnScope.() -> Unit) {
    Column(
        Modifier.safeDrawingPadding().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        content = content,
    )
}

@Composable
private fun MonitorScreen(
    controller: MonitorController,
    onScan: () -> Unit,
    onLinkTest: () -> Unit,
) {
    var showQrCode by remember { mutableStateOf(false) }
    var showParents by remember { mutableStateOf(false) }
    val babyUnit by controller.pairings.babyUnit.collectAsState()
    val parents by controller.pairings.parents.collectAsState()
    val running = controller.session

    if (running == null) {
        SetupScreen(
            role = controller.chosenRole,
            babyUnitId = babyUnit?.unitId,
            pairedParents = parents.count { it.confirmed },
            startError = controller.startError,
            onChooseRole = controller::chooseRole,
            onAddParent = { showQrCode = true },
            onShowParents = { showParents = true },
            onScan = onScan,
            onStart = { controller.start(controller.chosenRole) },
            onLinkTest = onLinkTest,
        )
    } else {
        PlainScreen {
            RunningScreen(
                controller,
                running.role,
                babyUnitId = babyUnit?.unitId,
                pairedParents = parents.count { it.confirmed },
                onAddParent = { showQrCode = true },
                onShowParents = { showParents = true },
                onLinkTest = onLinkTest,
            )
        }
    }

    if (showQrCode) {
        // A new key each time the dialog opens: one code per parent phone.
        val code = remember { controller.newParentCode() }
        PairingQrDialog(code, controller.pairings.ownUnitId, onDismiss = { showQrCode = false })
    }
    if (showParents) PairedParentsDialog(parents, onRemove = controller::removeParent, onDismiss = { showParents = false })
}

/** The monitor while it runs. */
@Composable
private fun ColumnScope.RunningScreen(
    controller: MonitorController,
    role: MonitorRole,
    babyUnitId: String?,
    pairedParents: Int,
    onAddParent: () -> Unit,
    onShowParents: () -> Unit,
    onLinkTest: () -> Unit,
) {
    val state by controller.state.collectAsState()

    Text("BabyCamera", style = MaterialTheme.typography.headlineSmall)

    when (role) {
        MonitorRole.Baby -> Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = onAddParent, modifier = Modifier.weight(1f)) { Text("Add a parent unit") }
            OutlinedButton(onClick = onShowParents, modifier = Modifier.weight(1f)) {
                Text("Paired ($pairedParents)")
            }
        }
        MonitorRole.Parent -> babyUnitId?.let {
            Text("Baby unit ${PairingCode.shortName(it)}", style = MaterialTheme.typography.bodyMedium)
        }
    }

    OutlinedButton(onClick = controller::stop, modifier = Modifier.fillMaxWidth()) { Text("Stop") }
    StatusLine(state, reconnecting = true)
    if (role == MonitorRole.Baby) {
        val listening = (state as? LinkState.Connected)?.peers?.size ?: 0
        Text(
            if (listening < MAX_LISTENERS) {
                "Parent units listening: $listening of $MAX_LISTENERS. Tap \"Add a parent unit\" to add another."
            } else {
                "Parent units listening: $listening of $MAX_LISTENERS (full)."
            },
            style = MaterialTheme.typography.bodyMedium,
        )
    }
    Text(
        "Keeps working with the screen off or another app open.",
        style = MaterialTheme.typography.bodySmall,
    )

    if (controller.crying) CryingBanner(onDismiss = controller::dismissAlert)

    LevelMeter(
        controller.level,
        threshold = if (role == MonitorRole.Parent) controller.threshold else null,
        silentText = if (role == MonitorRole.Baby && !controller.microphoneOn) "Microphone off until a parent unit connects" else "Sound level: no sound yet",
    )
    if (role == MonitorRole.Parent) {
        Text(
            "Alert me when the sound stays above ${percent(controller.threshold)} for about a second",
            style = MaterialTheme.typography.bodyMedium,
        )
        Slider(value = controller.threshold, onValueChange = controller::updateThreshold)
    }

    Spacer(Modifier.weight(1f))
    TextButton(onClick = onLinkTest, modifier = Modifier.align(Alignment.CenterHorizontally)) {
        Text("Link test")
    }
}

/** On the baby unit: the code each parent unit scans once. */
@Composable
private fun PairingQrDialog(code: String, unitId: String, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = { TextButton(onClick = onDismiss) { Text("Done") } },
        title = { Text("Add a parent unit") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                // Dark on white whatever the theme, so every camera can read it.
                Box(Modifier.background(Color.White, MaterialTheme.shapes.medium).padding(16.dp)) {
                    Image(rememberQrCodePainter(code) {}, contentDescription = "Pairing QR code", modifier = Modifier.size(220.dp))
                }
                Text("Baby unit ${PairingCode.shortName(unitId)}", style = MaterialTheme.typography.titleMedium)
                Text(
                    "On the parent phone, choose Parent and tap \"Scan the baby unit's QR code\", then start both. " +
                        "This code is for one phone and must be used within ${Pairings.PENDING_MS / 60_000} minutes; " +
                        "for another phone, open this again for a new code. Don't share a photo of it: it holds " +
                        "the key to listen.",
                    style = MaterialTheme.typography.bodySmall,
                )
            }
        },
    )
}

/** On the baby unit: the parent units that may listen, each removable. */
@Composable
private fun PairedParentsDialog(parents: List<PairedParent>, onRemove: (String) -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = { TextButton(onClick = onDismiss) { Text("Done") } },
        title = { Text("Paired parent units") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (parents.isEmpty()) Text("None yet. Tap \"Add a parent unit\" to pair one.")
                for (parent in parents) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(parent.name ?: "Code shown, not used yet", style = MaterialTheme.typography.bodyLarge)
                            Text(
                                if (parent.confirmed) "Paired" else "Stops working if unused for ${Pairings.PENDING_MS / 60_000} minutes",
                                style = MaterialTheme.typography.bodySmall,
                            )
                        }
                        TextButton(onClick = { onRemove(parent.id) }) { Text("Remove") }
                    }
                }
                Text(
                    "Removing a phone stops it listening at once. To use it again, pair it with a new code.",
                    style = MaterialTheme.typography.bodySmall,
                )
            }
        },
    )
}

/** Full-screen camera that reads the baby unit's QR code, then returns. */
@Composable
private fun ColumnScope.ScanScreen(cameraPermission: CameraPermission, onScanned: (String) -> Boolean, onDone: () -> Unit) {
    var granted by remember { mutableStateOf<Boolean?>(null) }
    var problem by remember { mutableStateOf<String?>(null) }
    var attempt by remember { mutableIntStateOf(0) }
    LaunchedEffect(Unit) { cameraPermission.request { granted = it } }

    Row(verticalAlignment = Alignment.CenterVertically) {
        TextButton(onClick = onDone) { Text("< Back") }
        Text("Scan the baby unit's QR code", style = MaterialTheme.typography.titleMedium)
    }
    when (granted) {
        null -> Text("Asking for the camera...", style = MaterialTheme.typography.bodyMedium)
        false -> Text(
            "BabyCamera needs the camera to read the QR code. Allow it in the phone's settings, then try again.",
            color = MaterialTheme.colorScheme.error,
        )
        true -> {
            Text(
                "On the baby unit, tap \"Add a parent unit\" and point this camera at the code.",
                style = MaterialTheme.typography.bodyMedium,
            )
            problem?.let {
                Text(it, color = MaterialTheme.colorScheme.error)
                Button(onClick = { problem = null; attempt++ }) { Text("Try again") }
            }
            // The scanner stops at its first result, so a new attempt needs a new scanner.
            if (problem == null) {
                key(attempt) {
                    ScannerView(
                        codeTypes = listOf(BarcodeFormat.FORMAT_QR_CODE),
                        modifier = Modifier.fillMaxWidth().weight(1f),
                    ) { result ->
                        when (result) {
                            is BarcodeResult.OnSuccess ->
                                if (onScanned(result.barcode.data)) onDone() else problem = "That isn't a BabyCamera code."
                            is BarcodeResult.OnFailed -> problem = "Scanning failed: ${result.exception.message}"
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CryingBanner(onDismiss: () -> Unit) {
    Surface(
        color = MaterialTheme.colorScheme.errorContainer,
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(
                "The baby is crying",
                color = MaterialTheme.colorScheme.onErrorContainer,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.weight(1f),
            )
            Button(onClick = onDismiss) { Text("OK") }
        }
    }
}

/** Live sound level, with a mark at [threshold] when there is one. */
@Composable
private fun LevelMeter(level: Float?, threshold: Float?, silentText: String) {
    val value = level ?: 0f
    val loud = threshold != null && value >= threshold
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            if (level == null) silentText else "Sound level: ${percent(value)}",
            style = MaterialTheme.typography.bodyMedium,
        )
        Box(Modifier.fillMaxWidth().height(14.dp)) {
            LinearProgressIndicator(
                progress = { value },
                color = if (loud) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                modifier = Modifier.matchParentSize(),
            )
            if (threshold != null) {
                val mark = threshold.coerceIn(0.01f, 0.99f)
                Row(Modifier.matchParentSize()) {
                    Spacer(Modifier.weight(mark))
                    Box(Modifier.width(3.dp).fillMaxHeight().background(MaterialTheme.colorScheme.onSurface))
                    Spacer(Modifier.weight(1f - mark))
                }
            }
        }
    }
}

@Composable
private fun ColumnScope.LinkTestScreen(controller: MonitorController, onBack: () -> Unit) {
    val state by controller.state.collectAsState()
    val rssi by controller.rssi.collectAsState()
    val running = controller.session != null
    val supportsLongRange = controller.link.supportsLongRange

    Row(verticalAlignment = Alignment.CenterVertically) {
        TextButton(onClick = onBack) { Text("< Back") }
        Text("Link test", style = MaterialTheme.typography.titleMedium)
    }

    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
        Switch(
            checked = controller.longRange && supportsLongRange,
            onCheckedChange = { controller.longRange = it },
            enabled = !running && supportsLongRange,
        )
        Text(
            if (supportsLongRange) {
                "Always long range (LE Coded), for testing. Off, Android phones switch to it by themselves when " +
                    "the signal gets weak. On, only Android phones with it on can join. Applies on the next start."
            } else {
                "Long range not available on this phone: normal range only"
            },
            style = MaterialTheme.typography.bodySmall,
        )
    }

    if (!running) {
        Text("Start the monitor on the main screen to test the link.", style = MaterialTheme.typography.bodyMedium)
    }
    StatusLine(state, reconnecting = running)
    val connected = state as? LinkState.Connected
    if (connected != null) {
        Metrics(connected.peers, controller.rttMs, rssi, controller.peerRssi, controller.drops)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = controller::runBulkTest, enabled = !controller.bulkRunning) {
                Text(if (controller.bulkRunning) "Measuring..." else "Throughput test")
            }
            OutlinedButton(onClick = controller::toggleStream) {
                Text(if (controller.streaming) "Stop stream" else "Simulated stream")
            }
        }
    } else if (controller.drops > 0) {
        Text("Drops so far: ${controller.drops}", style = MaterialTheme.typography.bodyMedium)
    }
    controller.audioReport?.let { Text("Sound: $it", style = MaterialTheme.typography.bodySmall) }
    controller.streamReport?.let { Text("Simulated: $it", style = MaterialTheme.typography.bodySmall) }

    HorizontalDivider()
    LogView(controller.logLines, Modifier.weight(1f))
}

@Composable
private fun StatusLine(state: LinkState, reconnecting: Boolean) {
    val text = when (state) {
        LinkState.Idle -> "Idle"
        is LinkState.Working -> state.step
        is LinkState.Connected -> "Connected to ${state.peers.joinToString { it.name }}"
        is LinkState.Failed -> if (reconnecting) "Lost: ${state.reason} - retrying" else "Failed: ${state.reason}"
    }
    val color = when (state) {
        is LinkState.Failed -> MaterialTheme.colorScheme.error
        is LinkState.Connected -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.onSurface
    }
    Text(text, color = color, style = MaterialTheme.typography.bodyLarge)
}

/** One line per connected peer. [rssi] is this phone's own measurement, which only a joiner has. */
@Composable
private fun Metrics(peers: List<Peer>, rttMs: Map<Int, Double>, rssi: Int?, peerRssi: Map<Int, Int>, drops: Int) {
    for (peer in peers) {
        val parts = buildList {
            rttMs[peer.id]?.let { add("round trip ${(it * 10).toLong() / 10.0} ms") }
            (rssi ?: peerRssi[peer.id])?.let { add("signal $it dBm") }
        }
        Text(
            "${peer.name}: ${parts.joinToString("  -  ").ifEmpty { "measuring..." }}",
            style = MaterialTheme.typography.bodyMedium,
        )
    }
    Text("Drops so far: $drops", style = MaterialTheme.typography.bodyMedium)
}

@Composable
private fun LogView(lines: List<String>, modifier: Modifier = Modifier) {
    val listState = rememberLazyListState()
    LaunchedEffect(lines.size) {
        if (lines.isNotEmpty()) listState.scrollToItem(lines.lastIndex)
    }
    SelectionContainer(modifier.fillMaxWidth()) {
        LazyColumn(state = listState) {
            items(lines) { line ->
                Text(line, fontFamily = FontFamily.Monospace, style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}
