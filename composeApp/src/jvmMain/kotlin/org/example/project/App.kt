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
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import changesllm.composeapp.generated.resources.Res
import changesllm.composeapp.generated.resources.background
import changesllm.composeapp.generated.resources.diff
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.ui.tooling.preview.Preview

fun csharpSyntaxTransformation(): VisualTransformation {
    val keywords = listOf(
        "using", "namespace", "class", "public", "private", "protected",
        "static", "void", "int", "string", "bool", "return", "if", "else", "for", "while"
    )

    return VisualTransformation { text ->
        val builder = AnnotatedString.Builder(text)

        for (keyword in keywords) {
            val regex = Regex("\\b$keyword\\b")
            val stringRegex = Regex("\"(\\\\.|[^\"])*\"")
            val numberRegex = Regex("\\b\\d+(\\.\\d+)?\\b")

            regex.findAll(text).forEach { match ->
                builder.addStyle(
                    SpanStyle(color = Color(0xFF42A5F5)),
                    start = match.range.first,
                    end = match.range.last + 1
                )
            }
            stringRegex.findAll(text).forEach { match ->
                builder.addStyle(
                    SpanStyle(color = Color(0xFF00FFCC)),
                    start = match.range.first,
                    end = match.range.last + 1
                )
            }
            numberRegex.findAll(text).forEach { match ->
                builder.addStyle(
                    SpanStyle(color = Color(0xFFFF28E2)),
                    start = match.range.first,
                    end = match.range.last + 1
                )
            }
        }

        TransformedText(builder.toAnnotatedString(), OffsetMapping.Identity)
    }
}

@Composable
@Preview
fun App() {
    MaterialTheme {
        var code by remember {mutableStateOf("using System\nint main() {\n\tConsole.WriteLine(\"HelloWorld\");\n}")}
        var showPopup by remember { mutableStateOf(false) }
        var changes by remember {mutableStateOf("")}
        var base by remember {mutableStateOf("using System\nint main() {\n\tConsole.WriteLine(\"HelloWorld\");\n}")}
        val analyzer = DiffAnalyzer()
        val client = LLMClient()
        val scope = rememberCoroutineScope()
        var marioMode by remember { mutableStateOf(false) }
        var marioPrompt by remember {mutableStateOf("")}
        var prompt by remember {mutableStateOf("""
            Analyze changes of this code, notation: plus sign means added line, minus sign means deleted line.
            $changes
            $marioPrompt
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
                            visualTransformation = csharpSyntaxTransformation(),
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
                            prompt = "Analyze changes of this code. There may be incorrect but take the code literally as it is written. Say if the changes are correct or not, you can suggest upgrades, next steps or ways to clean up the code. Prompt does not include full code (just the changes), do not lie (there may not be changes or just added/just deleted) notation: signs are at the start of the line then are four ' ' spaces.'+' sign means added line, '-' sign means deleted line.\nDiff:\n$changes$marioPrompt"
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
                                verticalArrangement = Arrangement.SpaceBetween,

                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Prompt",style = TextStyle(fontFamily = FontFamily.Monospace,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 23.sp),
                                        color = Color(0xFFedf2f4))
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text("Mario Mode 🍄",
                                            style = TextStyle(fontFamily = FontFamily.Monospace,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 20.sp),
                                            color = Color(0xFFedf2f4),
                                            modifier = Modifier.padding(16.dp))
                                        Spacer(Modifier.width(8.dp))
                                        Switch(
                                            checked = marioMode,
                                            onCheckedChange = { marioMode = it
                                                            if (marioMode) {
                                                                marioPrompt = "\nMario Mode enabled: respond like Mario Italian plumper from Nintendo game. Use stereotypical Italian sayings, you don't have to be fully grammatically correct"
                                                            } else {
                                                                marioPrompt = ""
                                                            }
                                                            prompt = "Analyze changes of this code. There may be incorrect but take the code literally as it is written. Say if the changes are correct or not, you can suggest upgrades, next steps or ways to clean up the code. Prompt does not include full code (just the changes), do not lie (there may not be changes or just added/just deleted) notation: signs are at the start of the line then are four ' ' spaces.'+' sign means added line, '-' sign means deleted line.\nDiff:\n$changes$marioPrompt"

                                            },
                                            colors = SwitchDefaults.colors(checkedThumbColor = Color(0x6F3E3E3E),
                                                uncheckedThumbColor = Color(0xF7FF6D83),
                                                checkedTrackColor = Color(0xC800FFA6),
                                                uncheckedTrackColor = Color(0x95343434)
                                            ),
                                        )
                                    }
                                }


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
                                        base = code
                                        changes = analyzer.analyze(code, base)
                                        prompt = "Analyze changes of this code. There may be incorrect but take the code literally as it is written. Say if the changes are correct or not, you can suggest upgrades, next steps or ways to clean up the code. Prompt does not include full code (just the changes), do not lie (there may not be changes or just added/just deleted) notation: signs are at the start of the line then are four ' ' spaces.'+' sign means added line, '-' sign means deleted line.\nDiff:\n$changes$marioPrompt"
                                    }, colors = ButtonDefaults.buttonColors(
                                        containerColor = Color(0xA100F8FF),
                                        contentColor = Color.White
                                    )) {
                                        Text("Save")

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