package com.example.codequest.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.codequest.domain.model.GameModeType
import com.example.codequest.domain.model.LanguageTrack
import com.example.codequest.ui.components.*

@Composable
fun AdminDashboardScreen(
    statusMessage: String,
    onBack: () -> Unit,
    onCreateTopic: (trackId: String, title: String, desc: String, order: Int) -> Unit,
    onCreateQuestion: (trackId: String, topicId: String, mode: GameModeType, title: String, snippet: String, options: List<String>, correctIdx: Int, hint: String, explanation: String) -> Unit
) {
    var selectedTrack by remember { mutableStateOf(LanguageTrack.PYTHON) }
    var selectedMode by remember { mutableStateOf(GameModeType.PREDICT_OUTPUT) }

    var topicTitle by remember { mutableStateOf("") }
    var topicDesc by remember { mutableStateOf("") }

    var questionTitle by remember { mutableStateOf("") }
    var questionSnippet by remember { mutableStateOf("") }
    var option1 by remember { mutableStateOf("") }
    var option2 by remember { mutableStateOf("") }
    var correctIdxText by remember { mutableStateOf("0") }
    var hintText by remember { mutableStateOf("") }
    var explanationText by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkCanvas)
    ) {
        Surface(color = SurfaceCard) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onBack) { Text("← Back", color = PrimaryPurple, fontWeight = FontWeight.Bold) }
                Spacer(Modifier.weight(1f))
                Text("CMS ADMIN DASHBOARD", color = GoldCoin, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (statusMessage.isNotBlank()) {
                Surface(
                    color = MintAccent.copy(alpha = 0.2f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        statusMessage,
                        color = MintAccent,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            // Topic Manager Form
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceCard)
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("ADD NEW ROADMAP TOPIC", color = PrimaryPurple, fontWeight = FontWeight.Bold, fontSize = 14.sp)

                    OutlinedTextField(
                        value = topicTitle,
                        onValueChange = { topicTitle = it },
                        label = { Text("Topic Title", color = TextMuted) },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = topicDesc,
                        onValueChange = { topicDesc = it },
                        label = { Text("Topic Description", color = TextMuted) },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Button(
                        onClick = {
                            if (topicTitle.isNotBlank()) {
                                onCreateTopic(selectedTrack.id, topicTitle, topicDesc, 1)
                                topicTitle = ""
                                topicDesc = ""
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryPurple)
                    ) {
                        Text("Save Topic to Database", fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Challenge Question Manager Form
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceCard)
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("PUBLISH GAME CHALLENGE QUESTION", color = MintAccent, fontWeight = FontWeight.Bold, fontSize = 14.sp)

                    OutlinedTextField(
                        value = questionTitle,
                        onValueChange = { questionTitle = it },
                        label = { Text("Question Title", color = TextMuted) },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = questionSnippet,
                        onValueChange = { questionSnippet = it },
                        label = { Text("Code Snippet", color = TextMuted) },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = option1,
                        onValueChange = { option1 = it },
                        label = { Text("Option 1", color = TextMuted) },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = option2,
                        onValueChange = { option2 = it },
                        label = { Text("Option 2", color = TextMuted) },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = hintText,
                        onValueChange = { hintText = it },
                        label = { Text("Hint Text", color = TextMuted) },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = explanationText,
                        onValueChange = { explanationText = it },
                        label = { Text("Explanation Text", color = TextMuted) },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Button(
                        onClick = {
                            if (questionTitle.isNotBlank() && questionSnippet.isNotBlank()) {
                                onCreateQuestion(
                                    selectedTrack.id,
                                    "py_t1",
                                    selectedMode,
                                    questionTitle,
                                    questionSnippet,
                                    listOf(option1, option2),
                                    correctIdxText.toIntOrNull() ?: 0,
                                    hintText,
                                    explanationText
                                )
                                questionTitle = ""
                                questionSnippet = ""
                                option1 = ""
                                option2 = ""
                                hintText = ""
                                explanationText = ""
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = MintAccent)
                    ) {
                        Text("Publish Challenge Question", color = DarkCanvas, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
