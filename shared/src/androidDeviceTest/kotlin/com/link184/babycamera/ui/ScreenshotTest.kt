package com.link184.babycamera.ui

import android.graphics.Bitmap
import android.os.Environment
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

/**
 * Saves every screen in [previewScreens] as a 390x844dp PNG at 2x, on the device, in
 * /sdcard/Pictures/BabyCameraScreenshots, which outlives the test app (Android 11 and later). Not a
 * check: a way to look. Fetch and clear them with
 * `adb pull /sdcard/Pictures/BabyCameraScreenshots && adb shell rm -r /sdcard/Pictures/BabyCameraScreenshots`.
 */
@RunWith(AndroidJUnit4::class)
class ScreenshotTest {
    @get:Rule
    val rule = createComposeRule()

    @Test
    fun saveScreenshots() {
        val dir = File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES), "BabyCameraScreenshots")
        dir.mkdirs()
        val current = mutableStateOf(previewScreens.values.first())
        // The listening screens pulse forever, so the clock only moves when told to.
        rule.mainClock.autoAdvance = false
        rule.setContent {
            // A fixed density, so the frame fits any test device's screen.
            CompositionLocalProvider(LocalDensity provides Density(2f, 1f)) {
                Box(Modifier.requiredSize(390.dp, 844.dp).testTag("screen")) { current.value() }
            }
        }
        for ((name, screen) in previewScreens) {
            current.value = screen
            rule.mainClock.advanceTimeBy(1_200)
            val bitmap = rule.onNodeWithTag("screen").captureToImage().asAndroidBitmap()
            File(dir, "$name.png").outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        }
    }
}
