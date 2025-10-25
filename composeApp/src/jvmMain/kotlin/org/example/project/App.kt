package org.example.project

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.useResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import changesllm.composeapp.generated.resources.Res
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.ui.tooling.preview.Preview


@Composable
@Preview
fun App() {
    MaterialTheme {
        var code by remember {mutableStateOf("import System\nint main() {\n\tConsole.WriteLine(\"HelloWorld\");\n}")}
        var showPopup by remember { mutableStateOf(false) }
        Box (
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF2b2d42))
        )
        {
            Column (
                modifier = Modifier
                    .fillMaxSize()
            ){
                Text("Code Changes Analyzer",
                    style = TextStyle(fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 30.sp),
                    color = Color(0xFFedf2f4),
                    modifier = Modifier.padding(16.dp))
                Box(
                    modifier = Modifier

                        .background(Color(0xaa8d99ae))
                        .padding(16.dp)
                ) {
                    BasicTextField(
                        value = code.replace("\t", "    "),
                        onValueChange = { code = it.replace("    ", "\t") },
                        textStyle = TextStyle(
                            color = Color.White,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 16.sp,
                            lineHeight = 20.sp
                        ),
                        modifier = Modifier

                            .fillMaxWidth()
                            .fillMaxHeight(0.8f)
                            .verticalScroll(rememberScrollState())
                    )
                }
                Button(onClick = { showPopup = true},
                    colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFef233c),
                    contentColor = Color.White
                    ),modifier = Modifier.padding(16.dp).align(Alignment.CenterHorizontally)
                    ){

                    Text("Analyze Changes", color = Color.White, )
                }
            }
            if (showPopup) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.5f)),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.6f)
                            .fillMaxHeight(0.6f)
                            .background(Color(0xFF2b2d42))
                            .padding(16.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Analyze Changes",style = TextStyle(fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                fontSize = 30.sp),
                                color = Color(0xFFedf2f4))
                            Button(onClick = { showPopup = false }, colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFFef233c),
                                contentColor = Color.White
                            )) {
                                Text("Close")
                            }
                        }
                    }
                }
            }
        }



    }
}