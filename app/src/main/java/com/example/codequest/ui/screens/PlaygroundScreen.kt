package com.example.codequest.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.codequest.domain.model.CodeExecutionResult
import com.example.codequest.ui.components.*

@Composable
fun PlaygroundScreen(
    selectedLanguage: String,
    sourceCode: String,
    stdinInput: String,
    executionResult: CodeExecutionResult?,
    isExecuting: Boolean,
    onSelectLanguage: (String) -> Unit,
    onUpdateCode: (String) -> Unit,
    onUpdateStdin: (String) -> Unit,
    onRunCode: () -> Unit
) {
    val languages = remember { listOf("python", "kotlin", "java", "c", "cpp", "go", "js", "sql") }
    var menuExpanded by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkCanvas)
    ) {
        // App Bar & Language Selector Header
        Surface(color = SurfaceCard) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text("SANDBOX PLAYGROUND", color = PrimaryPurple, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
                    Text("Live Code Execution Engine", color = TextWhite, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }

                // Dropdown Language Switcher
                Box {
                    Surface(
                        modifier = Modifier.clickable { menuExpanded = true },
                        color = PrimaryPurple.copy(alpha = 0.25f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = "${selectedLanguage.uppercase()} ▼",
                            color = PrimaryPurple,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }

                    DropdownMenu(
                        expanded = menuExpanded,
                        onDismissRequest = { menuExpanded = false },
                        modifier = Modifier.background(SurfaceCard)
                    ) {
                        languages.forEach { lang ->
                            DropdownMenuItem(
                                text = { Text(lang.uppercase(), color = TextWhite, fontWeight = FontWeight.Bold) },
                                onClick = {
                                    onSelectLanguage(lang)
                                    menuExpanded = false
                                }
                            )
                        }
                    }
                }
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Code Editor Component
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceCard)
            ) {
                Column(Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("SOURCE CODE EDITOR", color = TextMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
                        Spacer(Modifier.weight(1f))
                        Text(selectedLanguage.uppercase(), color = MintAccent, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.height(10.dp))
                    CodeEditorView(
                        code = sourceCode,
                        onCodeChange = onUpdateCode,
                        modifier = Modifier.height(240.dp)
                    )
                }
            }

            // STDIN Input Console
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceCard)
            ) {
                Column(Modifier.padding(14.dp)) {
                    Text("STANDARD INPUT (STDIN)", color = TextMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = stdinInput,
                        onValueChange = onUpdateStdin,
                        placeholder = { Text("Optional program input parameters...", color = TextMuted, fontSize = 12.sp) },
                        textStyle = androidx.compose.ui.text.TextStyle(
                            color = TextWhite,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 13.sp
                        ),
                        modifier = Modifier.fillMaxWidth().height(70.dp),
                        shape = RoundedCornerShape(12.dp)
                    )
                }
            }

            // Output Panel & Sandbox Status Setup State
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceCard)
            ) {
                Column(Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("EXECUTION CONSOLE OUTPUT", color = TextMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
                        Spacer(Modifier.weight(1f))
                        if (isExecuting) {
                            Text("Executing...", color = GoldCoin, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    Spacer(Modifier.height(10.dp))

                    Surface(
                        modifier = Modifier.fillMaxWidth().heightIn(min = 110.dp),
                        color = Color(0xFF0C0E1A),
                        shape = RoundedCornerShape(12.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF2C3250))
                    ) {
                        Box(Modifier.padding(12.dp)) {
                            when {
                                isExecuting -> {
                                    CircularProgressIndicator(
                                        color = PrimaryPurple,
                                        modifier = Modifier.size(28.dp).align(Alignment.Center)
                                    )
                                }
                                executionResult != null -> {
                                    Column {
                                        if (!executionResult.isSandboxConfigured) {
                                            Surface(
                                                color = GoldCoin.copy(alpha = 0.15f),
                                                shape = RoundedCornerShape(8.dp),
                                                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                                            ) {
                                                Text(
                                                    "⚠️ SANDBOX COMPILER SETUP STATE: No remote compilation server configured. " +
                                                            "Set up Compiler API endpoint in network configuration to execute code live.",
                                                    color = GoldCoin,
                                                    fontSize = 11.sp,
                                                    lineHeight = 16.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.padding(8.dp)
                                                )
                                            }
                                        }
                                        if (executionResult.stdout.isNotBlank()) {
                                            Text(
                                                text = executionResult.stdout,
                                                color = MintAccent,
                                                fontFamily = FontFamily.Monospace,
                                                fontSize = 12.sp,
                                                lineHeight = 18.sp
                                            )
                                        }
                                        if (executionResult.stderr.isNotBlank()) {
                                            Text(
                                                text = executionResult.stderr,
                                                color = CrimsonError,
                                                fontFamily = FontFamily.Monospace,
                                                fontSize = 12.sp,
                                                lineHeight = 18.sp
                                            )
                                        }
                                    }
                                }
                                else -> {
                                    Text(
                                        "Click 'Run Code' below to compile and execute program in sandbox.",
                                        color = TextMuted,
                                        fontSize = 12.sp,
                                        fontFamily = FontFamily.Monospace
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Bottom Run Code Action Bar
        Surface(color = SurfaceCard, shadowElevation = 8.dp) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Button(
                    onClick = onRunCode,
                    enabled = !isExecuting,
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryPurple)
                ) {
                    Text("▶ Run Code in Sandbox", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
