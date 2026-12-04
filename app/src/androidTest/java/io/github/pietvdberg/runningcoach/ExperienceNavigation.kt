package io.github.pietvdberg.runningcoach

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.ComposeTestRule

internal fun ComposeTestRule.destination(label: String) {
    onNodeWithContentDescription("Open menu").performClick()
    onNodeWithText(label, useUnmergedTree = false).performClick()
    waitForIdle()
}
internal fun ComposeTestRule.trainingDetail(label: String) {
    destination("Settings")
    onNodeWithText(label).performScrollTo().performClick()
    onNodeWithText("Back").performScrollTo().performClick()
}
