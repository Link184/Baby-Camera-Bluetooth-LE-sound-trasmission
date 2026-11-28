package com.link184.babycamera.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.link184.babycamera.MonitorRole
import com.link184.babycamera.link.PairingCode

/**
 * The monitor before it starts (design/Main.dc.html): which role this phone has, its pairing, and the
 * start button. [babyUnitId] is the baby unit a parent listens to, [pairedParents] how many parent
 * phones a baby unit has paired.
 */
@Composable
internal fun SetupScreen(
    role: MonitorRole,
    babyUnitId: String?,
    pairedParents: Int,
    startError: String?,
    onChooseRole: (MonitorRole) -> Unit,
    onAddParent: () -> Unit,
    onShowParents: () -> Unit,
    onScan: () -> Unit,
    onStart: () -> Unit,
    onLinkTest: () -> Unit,
    insets: WindowInsets = WindowInsets.safeDrawing,
) {
    Surface(Modifier.fillMaxSize(), color = BabyColors.Background, contentColor = BabyColors.OnSurface) {
        CornerRings()
        BoxWithConstraints(Modifier.fillMaxSize().windowInsetsPadding(insets)) {
            Column(
                Modifier
                    .verticalScroll(rememberScrollState())
                    .heightIn(min = maxHeight)
                    .padding(start = 24.dp, end = 24.dp, top = 16.dp, bottom = 24.dp),
            ) {
                Header(onLinkTest)
                Spacer(Modifier.height(44.dp))
                Text("Which phone is this?", style = MaterialTheme.typography.displaySmall)
                Spacer(Modifier.height(10.dp))
                Text(
                    "One phone stays with the baby, the others listen. You can switch while the monitor is stopped.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = BabyColors.OnSurfaceVariant,
                )
                Spacer(Modifier.height(28.dp))
                Row(Modifier.height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    RoleCard(
                        title = "Baby",
                        description = "Stays next to the baby and listens",
                        icon = BabyIcons.Microphone,
                        iconColor = BabyColors.Primary,
                        selected = role == MonitorRole.Baby,
                        onClick = { onChooseRole(MonitorRole.Baby) },
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                    )
                    RoleCard(
                        title = "Parent",
                        description = "Plays the sound and alerts you",
                        icon = BabyIcons.Speaker,
                        iconColor = BabyColors.Secondary,
                        selected = role == MonitorRole.Parent,
                        onClick = { onChooseRole(MonitorRole.Parent) },
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                    )
                }
                Spacer(Modifier.height(16.dp))
                when (role) {
                    MonitorRole.Baby -> Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        // Uneven, so "Add a parent unit" fits on one line next to the short "Paired".
                        OutlinedPillButton(onClick = onAddParent, modifier = Modifier.weight(1.25f)) {
                            Icon(BabyIcons.QrCode, contentDescription = null, modifier = Modifier.size(18.dp))
                            Text("Add a parent unit", style = MaterialTheme.typography.labelLarge, maxLines = 1)
                        }
                        OutlinedPillButton(onClick = onShowParents, modifier = Modifier.weight(0.75f)) {
                            Text("Paired", style = MaterialTheme.typography.labelLarge)
                            CountBadge(pairedParents)
                        }
                    }
                    MonitorRole.Parent -> PairedUnitCard(babyUnitId, onScan)
                }

                Spacer(Modifier.weight(1f))
                Spacer(Modifier.height(24.dp))
                Row(
                    Modifier.padding(horizontal = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(BabyIcons.Moon, contentDescription = null, tint = BabyColors.OnSurfaceVariant, modifier = Modifier.size(18.dp))
                    Text(
                        "Phone to phone over Bluetooth, end-to-end encrypted. No internet, no cloud.",
                        style = MaterialTheme.typography.bodySmall,
                        color = BabyColors.OnSurfaceVariant,
                    )
                }
                Spacer(Modifier.height(16.dp))
                if (startError != null) {
                    Text(startError, style = MaterialTheme.typography.bodyMedium, color = BabyColors.Alert)
                    Spacer(Modifier.height(12.dp))
                }
                PrimaryPillButton(
                    text = if (role == MonitorRole.Baby) "Start listening to the baby" else "Start receiving",
                    icon = if (role == MonitorRole.Baby) BabyIcons.MicrophoneBold else BabyIcons.SpeakerBold,
                    onClick = onStart,
                    enabled = role == MonitorRole.Baby || babyUnitId != null,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
private fun Header(onLinkTest: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Image(BabyIcons.Logo, contentDescription = null, modifier = Modifier.size(44.dp).clip(RoundedCornerShape(14.dp)))
        Text(
            "BabyCamera",
            fontSize = 21.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = (-0.2).sp,
            modifier = Modifier.weight(1f),
        )
        RoundIconButton(BabyIcons.LinkTest, contentDescription = "Link test", onClick = onLinkTest)
    }
}

/** Three faint rings peeking in at the top right. */
@Composable
private fun CornerRings() {
    Canvas(Modifier.fillMaxSize()) {
        val center = Offset(size.width - 40.dp.toPx(), 60.dp.toPx())
        val rings = listOf(90 to Color(0xFF2A2660), 140 to Color(0xFF221F52), 190 to Color(0xFF1C1946))
        for ((radius, color) in rings) {
            drawCircle(color, radius.dp.toPx(), center, alpha = 0.5f, style = Stroke(2.dp.toPx()))
        }
    }
}

@Composable
private fun RoleCard(
    title: String,
    description: String,
    icon: ImageVector,
    iconColor: Color,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        selected = selected,
        onClick = onClick,
        shape = MaterialTheme.shapes.large,
        color = if (selected) BabyColors.SurfaceRaised else BabyColors.Surface,
        contentColor = BabyColors.OnSurface,
        border = BorderStroke(2.dp, if (selected) BabyColors.Primary else BabyColors.Outline),
        modifier = modifier,
    ) {
        Box {
            Column(
                Modifier.padding(horizontal = 16.dp, vertical = 18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Box(
                    Modifier.size(56.dp).background(BabyColors.SurfaceVariant, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(icon, contentDescription = null, tint = iconColor, modifier = Modifier.size(26.dp))
                }
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(title, style = MaterialTheme.typography.titleLarge)
                    Text(
                        description,
                        fontSize = 14.sp,
                        lineHeight = 19.sp,
                        color = BabyColors.OnSurfaceVariant,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }
            if (selected) {
                Box(
                    Modifier
                        .align(Alignment.TopEnd)
                        .padding(14.dp)
                        .size(26.dp)
                        .background(BabyColors.Primary, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(BabyIcons.Check, contentDescription = null, tint = BabyColors.OnPrimary, modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}

/** On a parent unit: which baby unit it listens to and how to scan another, or how to pair the first. */
@Composable
private fun PairedUnitCard(babyUnitId: String?, onScan: () -> Unit) {
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = BabyColors.Surface,
        border = BorderStroke(1.dp, BabyColors.Outline),
        modifier = Modifier.fillMaxWidth(),
    ) {
        if (babyUnitId == null) {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text(
                    "First, scan the QR code on the baby unit: on that phone choose Baby and tap \"Add a parent unit\".",
                    style = MaterialTheme.typography.bodyMedium,
                    color = BabyColors.OnSurfaceVariant,
                )
                TonalPillButton(
                    text = "Scan the baby unit's QR code",
                    icon = BabyIcons.QrCode,
                    onClick = onScan,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        } else {
            Row(
                Modifier.padding(start = 18.dp, top = 12.dp, bottom = 12.dp, end = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text("LISTENS TO", style = MaterialTheme.typography.labelMedium, color = BabyColors.OnSurfaceVariant)
                    Text(
                        buildAnnotatedString {
                            append("Baby unit ")
                            withStyle(SpanStyle(fontFamily = monoFamily(), fontWeight = FontWeight.SemiBold, color = BabyColors.Primary)) {
                                append(PairingCode.shortName(babyUnitId))
                            }
                        },
                        style = MaterialTheme.typography.bodyLarge,
                    )
                }
                TextButton(onClick = onScan, modifier = Modifier.height(44.dp)) {
                    Text("Scan another", style = MaterialTheme.typography.labelLarge, color = BabyColors.Primary)
                }
            }
        }
    }
}
