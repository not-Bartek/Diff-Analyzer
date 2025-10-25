package org.example.project

import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import changesllm.composeapp.generated.resources.Res
import changesllm.composeapp.generated.resources.diff
import org.jetbrains.compose.resources.painterResource
import java.awt.Dimension

fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "Code Changes Analyzer",
        state = rememberWindowState(
            size = DpSize(width = 1000.dp, height = 618.dp)
        ) ,
        icon = painterResource(Res.drawable.diff)

    ) {
        window.minimumSize = Dimension(809, 500)

        App()
    }
}