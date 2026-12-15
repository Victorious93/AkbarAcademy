package com.victorious.akbaracademy.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/** A simple open-book icon, drawn here so the app does not need the big extended icon set. */
val QuranIcon: ImageVector = ImageVector.Builder(
    name = "QuranBook",
    defaultWidth = 24.dp,
    defaultHeight = 24.dp,
    viewportWidth = 24f,
    viewportHeight = 24f,
).apply {
    path(fill = SolidColor(Color.Black)) {
        // left page
        moveTo(3f, 5f); lineTo(11f, 5f); lineTo(12f, 6f); lineTo(12f, 20f); lineTo(11f, 19f); lineTo(3f, 19f); close()
        // right page
        moveTo(21f, 5f); lineTo(13f, 5f); lineTo(12f, 6f); lineTo(12f, 20f); lineTo(13f, 19f); lineTo(21f, 19f); close()
    }
}.build()
