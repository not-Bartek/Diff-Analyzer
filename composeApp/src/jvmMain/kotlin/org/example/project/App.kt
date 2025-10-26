package org.example.project

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.selection.LocalTextSelectionColors
import androidx.compose.foundation.text.selection.TextSelectionColors
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import changesllm.composeapp.generated.resources.Res
import changesllm.composeapp.generated.resources.background
import changesllm.composeapp.generated.resources.compose_multiplatform
import changesllm.composeapp.generated.resources.diff
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.ui.tooling.preview.Preview



@Composable
@Preview
fun App() {
    MaterialTheme {
        var code by remember {mutableStateOf("import System\nint main() {\n\tConsole.WriteLine(\"HelloWorld\");\n}")}
        var showPopup by remember { mutableStateOf(false) }
        var changes by remember {mutableStateOf("")}
        var base by remember {mutableStateOf("import System\nint main() {\n\tConsole.WriteLine(\"HelloWorld\");\n}")}
        val analyzer = DiffAnalyzer()
        val client = LLMClient()
        val scope = rememberCoroutineScope()

        var prompt by remember {mutableStateOf("""
            Analyze changes of this code, notation: plus sign means added line, minus sign means deleted line.
            $changes
            """.trimIndent())}
        Box (
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF2b2d42))
        )
        {
            Image(
                painter = painterResource(Res.drawable.background),
                contentDescription = null,
                modifier = Modifier.matchParentSize(),
                contentScale = ContentScale.Crop
            )

            Column (
                modifier = Modifier
                    .fillMaxSize()

            ){
                Row(
                    modifier = Modifier.padding( 16.dp, 16.dp, 16.dp, 0.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        painter = painterResource(Res.drawable.diff),
                        contentDescription = null,
                        modifier = Modifier.width(60.dp).height(60.dp)
                            .clip(RoundedCornerShape(12.dp)),
                        contentScale = ContentScale.Crop,
                    )
                    Text("Diff Analyzer",
                        style = TextStyle(fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            fontSize = 40.sp),
                        color = Color(0xFFedf2f4),
                        modifier = Modifier.padding(16.dp))
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .fillMaxHeight(0.8f)
                        .padding(16.dp)
                        .background(Color(0x88000000), shape = RoundedCornerShape(12.dp),)
                        .border(
                            width = 3.dp,
                            color = Color(0xB0282828),
                            shape = RoundedCornerShape(12.dp)
                        )
                        .padding(10.dp)
                ) {
                    val customSelectionColors = TextSelectionColors(
                        handleColor = Color(0xAAE00D7A),
                        backgroundColor = Color(0xAAE00D7A)
                    )
                    CompositionLocalProvider(LocalTextSelectionColors provides customSelectionColors) {
                        BasicTextField(
                            value = code.replace("\t", "    "),
                            onValueChange = { code = it.replace("    ", "\t") },
                            cursorBrush = SolidColor(Color(0xFFFFFFFF)),
                            textStyle = TextStyle(
                                color = Color.White,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 16.sp,
                                lineHeight = 20.sp
                            ),

                            modifier = Modifier

                                .fillMaxWidth()
                                .fillMaxHeight()
                                .verticalScroll(rememberScrollState())
                            ,
                            enabled = !showPopup
                        )
                    }

                }

                Box(
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .padding(16.dp)
                        .border(2.dp, Color(0xFFFF4C7C), RoundedCornerShape(20.dp))
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color(0xA8FF4C7C), RoundedCornerShape(20.dp))
                        .clickable(enabled = !showPopup) {

                            changes = analyzer.analyze(code, base)
                            prompt = "Analyze changes of this code, notation: plus sign means added line, minus sign means deleted line.\n$changes\nContext:\n$code"
                            showPopup = true

                        }
                        .padding(horizontal = 24.dp, vertical = 12.dp),


                ) {
                    Text("Analyze Changes", color = Color.White)
                }

            }

            var response by remember {mutableStateOf("Form a prompt")}
            var dotCount by remember { mutableStateOf(0) }
            var thinking by remember { mutableStateOf(false) }

            LaunchedEffect(Unit) {
                while (true) {
                    dotCount = (dotCount + 1) % 4
                    delay(500)
                }
            }


            if (showPopup) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0x6B000000)),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.5f)
                                .fillMaxHeight(0.8f)
                                .padding(16.dp)

                                .border(
                                    width = 3.dp,
                                    color = Color(0xCE3D3D3D),
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .background(Color(0xBA232323),
                                    shape = RoundedCornerShape(12.dp))
                                .padding(16.dp)
                        ) {
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Prompt",style = TextStyle(fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 23.sp),
                                    color = Color(0xFFedf2f4))

                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .fillMaxHeight(0.8f)
                                        .padding(16.dp)
                                        .background(Color(0xB5686868), shape = RoundedCornerShape(12.dp),)
                                        .border(
                                            width = 3.dp,
                                            color = Color(0xFF686868),
                                            shape = RoundedCornerShape(12.dp)
                                        )
                                        .padding(10.dp)
                                ) {
                                    val customSelectionColors = TextSelectionColors(
                                        handleColor = Color(0xAAE00D7A),
                                        backgroundColor = Color(0xAAE00D7A)
                                    )
                                    CompositionLocalProvider(LocalTextSelectionColors provides customSelectionColors) {
                                        BasicTextField(value = prompt.replace("\t", "    "),
                                            onValueChange = { prompt = it.replace("    ", "\t") },
                                            textStyle = TextStyle(
                                                color = Color.White,
                                                fontFamily = FontFamily.Monospace,
                                                fontSize = 16.sp,
                                                lineHeight = 20.sp
                                            ),
                                            cursorBrush = SolidColor(Color(0xFFFFFFFF)),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .fillMaxHeight()
                                                .verticalScroll(rememberScrollState())

                                        )
                                    }

                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween) {
                                    Button(onClick = { showPopup = false

                                                     }, colors = ButtonDefaults.buttonColors(
                                        containerColor = Color(0xA1FF50B8),
                                        contentColor = Color.White
                                    )) {
                                        Text("Close")

                                    }
                                    Button(onClick = {
                                        response = "Thinking"
                                        base = code
                                        scope.launch {
                                            thinking = true
                                            response = client.response(prompt)
                                            thinking = false
                                        }

                                                     }, colors = ButtonDefaults.buttonColors(
                                        containerColor = Color(0xAE161BFF),
                                        contentColor = Color.White

                                    )
                                    ) {
                                        Text("Send to AI")

                                    }
                                }

                            }
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .fillMaxHeight(0.8f)
                                .padding(16.dp)

                                .border(
                                    width = 3.dp,
                                    color = Color(0xCE3D3D3D),
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .background(Color(0xBA232323),
                                    shape = RoundedCornerShape(12.dp))
                                .padding(16.dp)
                        ) {
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("LLM Response",style = TextStyle(fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 23.sp),
                                    color = Color(0xFFedf2f4))

                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .fillMaxHeight()
                                        .padding(16.dp)
                                        .background(Color(0xB5686868), shape = RoundedCornerShape(12.dp),)
                                        .border(
                                            width = 3.dp,
                                            color = Color(0xFF686868),
                                            shape = RoundedCornerShape(12.dp)
                                        )
                                        .padding(10.dp)

                                ) {


                                    val dots = ".".repeat(dotCount)
                                    Text(text=if (thinking) "$response$dots" else response,
                                        style = TextStyle(
                                            color = Color.White,
                                            fontFamily = FontFamily.Monospace,
                                            fontSize = 16.sp,
                                            lineHeight = 20.sp
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .fillMaxHeight()
                                            .verticalScroll(rememberScrollState())
                                            .align(Alignment.TopStart))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}