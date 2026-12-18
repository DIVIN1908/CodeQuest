package com.example.codequest.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.codequest.domain.model.Lesson
import com.example.codequest.ui.components.*

@Composable
fun LessonDetailScreen(
    lesson: Lesson?,
    onBack: () -> Unit,
    onComplete: () -> Unit
) {
    if (lesson == null) {
        Box(
            modifier = Modifier.fillMaxSize().background(DarkCanvas),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = PrimaryPurple)
        }
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkCanvas)
    ) {
        // Top App Bar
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
                Spacer(Modifier.width(8.dp))
                Text(
                    lesson.title,
                    color = TextWhite,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp,
                    maxLines = 1
                )
            }
        }

        // Content Scrollable
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Explanation Card
            LessonSectionCard(title = "📖 Concept Explanation", iconColor = PrimaryPurple) {
                Text(
                    text = lesson.explanation,
                    color = TextWhite,
                    fontSize = 14.sp,
                    lineHeight = 22.sp
                )
            }

            // Code Example Block
            LessonSectionCard(title = "💻 Code Example", iconColor = MintAccent) {
                CodeEditorView(
                    code = lesson.codeExample,
                    onCodeChange = {},
                    readOnly = true
                )
            }

            // Real World Application
            LessonSectionCard(title = "🌍 Real-World Use Case", iconColor = GoldCoin) {
                Text(
                    text = lesson.realWorldExample,
                    color = TextWhite,
                    fontSize = 14.sp,
                    lineHeight = 22.sp
                )
            }

            // Lesson Summary
            LessonSectionCard(title = "⚡ Key Takeaway", iconColor = Color(0xFFFF7675)) {
                Text(
                    text = lesson.summary,
                    color = MintAccent,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    lineHeight = 20.sp
                )
            }
        }

        // Bottom Action Bar
        Surface(color = SurfaceCard, shadowElevation = 8.dp) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Button(
                    onClick = onComplete,
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryPurple)
                ) {
                    Text("Complete & Earn 20 XP  →", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun LessonSectionCard(
    title: String,
    iconColor: Color,
    content: @Composable () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceCard)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(title, color = iconColor, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            content()
        }
    }
}
