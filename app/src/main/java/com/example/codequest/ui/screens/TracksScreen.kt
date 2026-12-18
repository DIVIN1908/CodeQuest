package com.example.codequest.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.codequest.domain.model.LanguageTrack
import com.example.codequest.domain.model.Topic
import com.example.codequest.ui.components.*

@Composable
fun TracksScreen(
    tracks: List<Pair<LanguageTrack, Int>>,
    selectedTrack: LanguageTrack,
    topics: List<Topic>,
    onSelectTrack: (LanguageTrack) -> Unit,
    onLessonClick: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkCanvas)
    ) {
        // Track selector horizontal carousel
        LazyRow(
            modifier = Modifier.padding(vertical = 12.dp),
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(LanguageTrack.entries) { track ->
                val isSelected = track == selectedTrack
                val progress = tracks.firstOrNull { it.first == track }?.second ?: 0
                Surface(
                    modifier = Modifier.clickable { onSelectTrack(track) },
                    color = if (isSelected) PrimaryPurple else SurfaceCard,
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = Color(track.colorHex),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                track.iconTag,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                fontSize = 11.sp
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Text(track.displayName, color = TextWhite, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
            }
        }

        // Active Track Header Banner
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = SurfaceCard)
        ) {
            Column(Modifier.padding(18.dp)) {
                Text(
                    text = "${selectedTrack.displayName.uppercase()} ROADMAP",
                    color = PrimaryPurple,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.5.sp
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = selectedTrack.description,
                    color = TextWhite,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        Spacer(Modifier.height(14.dp))

        // Topic Step Nodes
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(topics) { topic ->
                TopicStepCard(topic = topic, onClick = { onLessonClick(topic.id) })
            }
        }
    }
}

@Composable
private fun TopicStepCard(topic: Topic, onClick: () -> Unit) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        color = SurfaceCard,
        shape = RoundedCornerShape(18.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                color = if (topic.isCompleted) MintAccent else PrimaryPurple.copy(alpha = 0.2f),
                shape = CircleShape,
                modifier = Modifier.size(42.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = if (topic.isCompleted) "✓" else "${topic.orderIndex}",
                        color = if (topic.isCompleted) Color(0xFF0F382C) else TextWhite,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                }
            }

            Spacer(Modifier.width(14.dp))

            Column(Modifier.weight(1f)) {
                Text(topic.title, color = TextWhite, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                Spacer(Modifier.height(2.dp))
                Text(topic.description, color = TextMuted, fontSize = 12.sp)
                Spacer(Modifier.height(6.dp))
                DifficultyBadge(difficulty = topic.difficulty)
            }

            Text(
                text = if (topic.isCompleted) "Completed" else "Start →",
                color = if (topic.isCompleted) MintAccent else PrimaryPurple,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp
            )
        }
    }
}
