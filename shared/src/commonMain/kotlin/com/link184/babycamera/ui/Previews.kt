package com.link184.babycamera.ui

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.link184.babycamera.MonitorRole

/** A phone's status bar and home indicator, the same as in the design's 390x844 frames. */
internal val PreviewInsets = WindowInsets(top = 44.dp, bottom = 8.dp)

private const val UNIT_ID = "4b1e-9d0c-7f3a-c21d"

/**
 * Every designed screen in each of its states, by name. The previews below show them in Android Studio,
 * and ScreenshotTest saves each one as a PNG.
 */
internal val previewScreens: Map<String, @Composable () -> Unit> = mapOf(
    "Main-Baby" to { SetupPreview(MonitorRole.Baby, babyUnitId = null) },
    "Main-Parent" to { SetupPreview(MonitorRole.Parent, babyUnitId = UNIT_ID) },
    "Main-Parent-unpaired" to { SetupPreview(MonitorRole.Parent, babyUnitId = null) },
    "Main-Baby-error" to { SetupPreview(MonitorRole.Baby, babyUnitId = null, startError = "Microphone permission not granted") },
)

@Composable
private fun SetupPreview(role: MonitorRole, babyUnitId: String?, startError: String? = null) {
    BabyCameraTheme {
        SetupScreen(
            role = role,
            babyUnitId = babyUnitId,
            pairedParents = 2,
            startError = startError,
            onChooseRole = {},
            onAddParent = {},
            onShowParents = {},
            onScan = {},
            onStart = {},
            onLinkTest = {},
            insets = PreviewInsets,
        )
    }
}

@Preview(widthDp = 390, heightDp = 844)
@Composable
private fun MainBabyPreview() = previewScreens.getValue("Main-Baby")()

@Preview(widthDp = 390, heightDp = 844)
@Composable
private fun MainParentPreview() = previewScreens.getValue("Main-Parent")()

@Preview(widthDp = 390, heightDp = 844)
@Composable
private fun MainParentUnpairedPreview() = previewScreens.getValue("Main-Parent-unpaired")()
