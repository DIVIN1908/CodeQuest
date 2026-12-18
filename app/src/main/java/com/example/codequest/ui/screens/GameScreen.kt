package com.example.codequest.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.codequest.domain.model.ChallengeQuestion
import com.example.codequest.domain.model.GameModeType
import com.example.codequest.ui.components.*

@Composable
fun GameScreen(
    modeType: GameModeType,
    question: ChallengeQuestion?,
    currentIndex: Int,
    totalQuestions: Int,
    selectedOption: Int,
    puzzleUserOrder: List<Int>,
    fillBlankInput: String,
    isSubmitted: Boolean,
    isCorrect: Boolean,
    earnedXp: Int,
    showHint: Boolean,
    timeLeftSeconds: Int,
    onBack: () -> Unit,
    onSelectOption: (Int) -> Unit,
    onUpdateFillBlank: (String) -> Unit,
    onSetPuzzleOrder: (List<Int>) -> Unit,
    onToggleHint: () -> Unit,
    onSubmit: () -> Unit,
    onNext: () -> Unit
) {
    if (question == null) {
        Box(
            modifier = Modifier.fillMaxSize().background(DarkCanvas),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                CircularProgressIndicator(color = PrimaryPurple)
                Spacer(Modifier.height(12.dp))
                Text("Loading ${modeType.title}...", color = TextWhite, fontSize = 14.sp)
            }
        }
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkCanvas)
    ) {
        // App Bar & Timer Header
        Surface(color = SurfaceCard) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextWhite)
                }
                Spacer(Modifier.width(6.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        modeType.title.uppercase(),
                        color = PrimaryPurple,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        letterSpacing = 1.2.sp
                    )
                    Text(
                        question.title,
                        color = TextWhite,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        maxLines = 1
                    )
                }
                if (modeType == GameModeType.CONCEPT_BATTLE) {
                    Surface(
                        color = if (timeLeftSeconds <= 10) CrimsonError.copy(alpha = 0.2f) else PrimaryPurple.copy(alpha = 0.2f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            "⏱ ${timeLeftSeconds}s",
                            color = if (timeLeftSeconds <= 10) CrimsonError else MintAccent,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }

        // Main Question Content
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Code Snippet Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceCard)
            ) {
                Column(Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("CODE SNIPPET", color = TextMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
                        Spacer(Modifier.weight(1f))
                        DifficultyBadge(difficulty = question.difficulty)
                    }
                    Spacer(Modifier.height(10.dp))
                    CodeEditorView(
                        code = question.codeSnippet,
                        onCodeChange = {},
                        readOnly = true
                    )
                }
            }

            // Hint Accordion
            if (showHint) {
                Surface(
                    color = GoldCoin.copy(alpha = 0.15f),
                    shape = RoundedCornerShape(14.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, GoldCoin)
                ) {
                    Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("💡", fontSize = 18.sp)
                        Spacer(Modifier.width(10.dp))
                        Text(question.hint, color = TextWhite, fontSize = 13.sp)
                    }
                }
            } else {
                TextButton(onClick = onToggleHint) {
                    Text("💡 Show Hint", color = GoldCoin, fontWeight = FontWeight.Bold)
                }
            }

            // Interaction Section based on Game Mode
            when (question.modeType) {
                GameModeType.PREDICT_OUTPUT, GameModeType.DEBUGGING, GameModeType.FIND_BUG, GameModeType.CONCEPT_BATTLE, GameModeType.DAILY_MISSION -> {
                    Text("CHOOSE ANSWER", color = TextMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
                    question.options.forEachIndexed { idx, option ->
                        val isChosen = selectedOption == idx
                        val isCorrectOption = isSubmitted && idx == question.correctAnswerIndex
                        val isWrongChosen = isSubmitted && isChosen && !isCorrectOption

                        val bgColor = when {
                            isCorrectOption -> MintAccent.copy(alpha = 0.25f)
                            isWrongChosen -> CrimsonError.copy(alpha = 0.25f)
                            isChosen -> PrimaryPurple.copy(alpha = 0.3f)
                            else -> SurfaceCard
                        }

                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(enabled = !isSubmitted) { onSelectOption(idx) },
                            color = bgColor,
                            shape = RoundedCornerShape(16.dp),
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp,
                                if (isChosen || isCorrectOption) PrimaryPurple else Color.Transparent
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = option,
                                    color = TextWhite,
                                    fontWeight = if (isChosen) FontWeight.Bold else FontWeight.Medium,
                                    fontSize = 14.sp,
                                    fontFamily = FontFamily.Monospace,
                                    modifier = Modifier.weight(1f)
                                )
                                if (isCorrectOption) Text("✓", color = MintAccent, fontWeight = FontWeight.Bold)
                                if (isWrongChosen) Text("✗", color = CrimsonError, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                GameModeType.CODE_PUZZLE -> {
                    Text("ARRANGE CODE STATEMENTS IN CORRECT ORDER", color = TextMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
                    val scrambled = question.scrambledLines
                    val currentOrder = remember(scrambled, puzzleUserOrder) {
                        if (puzzleUserOrder.size == scrambled.size) puzzleUserOrder else scrambled.indices.toList()
                    }

                    currentOrder.forEachIndexed { pos, lineIdx ->
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            color = SurfaceCard,
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("${pos + 1}.", color = PrimaryPurple, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    text = scrambled.getOrElse(lineIdx) { "" },
                                    color = TextWhite,
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 13.sp,
                                    modifier = Modifier.weight(1f)
                                )
                                if (!isSubmitted) {
                                    Row {
                                        IconButton(
                                            onClick = {
                                                if (pos > 0) {
                                                    val mutable = currentOrder.toMutableList()
                                                    val tmp = mutable[pos]
                                                    mutable[pos] = mutable[pos - 1]
                                                    mutable[pos - 1] = tmp
                                                    onSetPuzzleOrder(mutable)
                                                }
                                            },
                                            modifier = Modifier.size(32.dp)
                                        ) {
                                            Text("▲", color = TextWhite, fontSize = 12.sp)
                                        }
                                        IconButton(
                                            onClick = {
                                                if (pos < currentOrder.size - 1) {
                                                    val mutable = currentOrder.toMutableList()
                                                    val tmp = mutable[pos]
                                                    mutable[pos] = mutable[pos + 1]
                                                    mutable[pos + 1] = tmp
                                                    onSetPuzzleOrder(mutable)
                                                }
                                            },
                                            modifier = Modifier.size(32.dp)
                                        ) {
                                            Text("▼", color = TextWhite, fontSize = 12.sp)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                GameModeType.FILL_MISSING -> {
                    Text("FILL IN MISSING CODE STATEMENT", color = TextMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
                    OutlinedTextField(
                        value = fillBlankInput,
                        onValueChange = onUpdateFillBlank,
                        readOnly = isSubmitted,
                        placeholder = { Text("Type missing code token...", color = TextMuted) },
                        textStyle = androidx.compose.ui.text.TextStyle(
                            color = MintAccent,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 14.sp
                        ),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp)
                    )

                    if (question.options.isNotEmpty()) {
                        Spacer(Modifier.height(8.dp))
                        Text("OR SELECT MULTIPLE CHOICE TOKEN:", color = TextMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        question.options.forEachIndexed { idx, token ->
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable(enabled = !isSubmitted) {
                                        onSelectOption(idx)
                                        onUpdateFillBlank(token)
                                    },
                                color = if (selectedOption == idx) PrimaryPurple.copy(alpha = 0.3f) else SurfaceCard,
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(token, Modifier.padding(14.dp), color = TextWhite, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // Post-submission Explanation Card
            if (isSubmitted) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isCorrect) MintAccent.copy(alpha = 0.2f) else CrimsonError.copy(alpha = 0.2f)
                    )
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = if (isCorrect) "🎉 Correct! +$earnedXp XP" else "❌ Incorrect",
                                color = if (isCorrect) MintAccent else CrimsonError,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(question.explanation, color = TextWhite, fontSize = 13.sp, lineHeight = 19.sp)
                    }
                }
            }
        }

        // Bottom Action Bar
        Surface(color = SurfaceCard, shadowElevation = 8.dp) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                if (!isSubmitted) {
                    Button(
                        onClick = onSubmit,
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryPurple)
                    ) {
                        Text("Check Answer", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    }
                } else {
                    Button(
                        onClick = onNext,
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MintAccent)
                    ) {
                        Text("Next Challenge  →", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0F382C))
                    }
                }
            }
        }
    }
}
