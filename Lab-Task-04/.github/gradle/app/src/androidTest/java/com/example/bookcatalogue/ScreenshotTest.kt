package com.example.bookcatalogue

import android.graphics.Bitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextReplacement
import androidx.test.platform.app.InstrumentationRegistry
import java.io.File
import java.io.FileOutputStream
import org.junit.Rule
import org.junit.Test

/**
 * Drives the real app on an emulator and saves the three screenshots
 * required by the lab sheet (full list, filtered list, empty state).
 */
class ScreenshotTest {

    @get:Rule
    val rule = createAndroidComposeRule<MainActivity>()

    private fun shot(name: String) {
        rule.waitForIdle()
        val bitmap = rule.onRoot().captureToImage().asAndroidBitmap()
        val dir = File(
            InstrumentationRegistry.getInstrumentation().targetContext.filesDir,
            "shots"
        ).apply { mkdirs() }
        FileOutputStream(File(dir, name)).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
        }
    }

    @Test
    fun takeScreenshots() {
        // 1) Full list, nothing typed
        shot("01_full_list.png")

        // 2) Filtered list: Networks chip + search "an"
        rule.onNodeWithTag("chip_Networks").performClick()
        rule.onNodeWithTag("search").performTextReplacement("an")
        shot("02_filtered_list.png")

        // 3) Empty state: search "zz"
        rule.onNodeWithTag("search").performTextReplacement("zz")
        shot("03_empty_state.png")
    }
}
