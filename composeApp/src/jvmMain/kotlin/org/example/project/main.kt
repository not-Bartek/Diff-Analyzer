package org.example.project

import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.WindowState
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import java.awt.Dimension

fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "Code Changes Analyzer",
        state = rememberWindowState(
            size = DpSize(width = 1000.dp, height = 618.dp) // poprawny typ
        )

    ) {
        window.minimumSize = Dimension(809, 500)

        App()
    }
}