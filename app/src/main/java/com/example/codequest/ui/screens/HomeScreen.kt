package com.example.codequest.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.codequest.domain.model.GameModeType
import com.example.codequest.domain.model.LanguageTrack
import com.example.codequest.domain.model.UserProfile
import com.example.codequest.ui.components.*

@Composable
fun HomeScreen(
    user: UserProfile,
    tracks: List<Pair<LanguageTrack, Int>>,
    onNavigateTrack: (String) -> Unit,
    onNavigateGameMode: (GameModeType) -> Unit,
    onNavigatePlayground: () -> Unit,
    onNavigateRevision: () -> Unit,
    onNavigateLeaderboard: () -> Unit,
    onNavigateAchievements: () -> Unit
) {
    val activeTrack = remember(user.activeTrackId) {
        LanguageTrack.entries.firstOrNull { it.id == user.activeTrackId } ?: LanguageTrack.PYTHON
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkCanvas),
        contentPadding = PaddingValues(bottom = 80.dp)
    ) {
        // Welcome Banner
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceCard)
            ) {
                Column(Modifier.padding(20.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                text = "CODEQUEST LEARNING HUB",
                                color = PrimaryPurple,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.5.sp
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "Welcome back,\n${user.displayName}!",
                                color = TextWhite,
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold,
                                lineHeight = 30.sp
                            )
                        }
                        Surface(
                            color = PrimaryPurple.copy(alpha = 0.2f),
                            shape = CircleShape,
                            modifier = Modifier.size(54.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text("⚔️", fontSize = 26.sp)
                            }
                        }
                    }

                    Spacer(Modifier.height(16.dp))
                    AnimatedXPBar(currentXp = user.totalXp, maxXp = user.level * 100)
                }
            }
        }

        // Active Track Roadmap Card
        item {
            PaddingHeading("CURRENT ROADMAP", "Track Progress")
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clickable { onNavigateTrack(activeTrack.id) },
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color(activeTrack.colorHex).copy(alpha = 0.85f))
            ) {
                Row(
                    modifier = Modifier.padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = Color.White.copy(alpha = 0.2f),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text(
                            text = activeTrack.iconTag,
                            color = TextWhite,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text(activeTrack.displayName, color = TextWhite, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        Text(activeTrack.description, color = TextWhite.copy(alpha = 0.8f), fontSize = 12.sp)
                    }
                    Text("Continue →", color = TextWhite, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
            }
        }

        // Quick Game Modes Grid
        item {
            Spacer(Modifier.height(20.dp))
            PaddingHeading("7 GAME MODES", "Choose Challenge")
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(GameModeType.entries) { mode ->
                    GameModeCard(mode = mode, onClick = { onNavigateGameMode(mode) })
                }
            }
        }

        // Quick Tools Row (Playground, Personalized Revision, Leaderboards)
        item {
            Spacer(Modifier.height(20.dp))
            PaddingHeading("STUDY TOOLS & REWARDS", "Interactive Hub")
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                QuickToolTile(
                    title = "Code Sandbox",
                    subtitle = "Live Playground",
                    icon = "💻",
                    color = PrimaryPurple,
                    modifier = Modifier.weight(1f),
                    onClick = onNavigatePlayground
                )
                QuickToolTile(
                    title = "Smart Revision",
                    subtitle = "Weak Concepts",
                    icon = "🧠",
                    color = MintAccent,
                    modifier = Modifier.weight(1f),
                    onClick = onNavigateRevision
                )
            }
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                QuickToolTile(
                    title = "Leaderboards",
                    subtitle = "Ranks & Badges",
                    icon = "🏆",
                    color = GoldCoin,
                    modifier = Modifier.weight(1f),
                    onClick = onNavigateLeaderboard
                )
                QuickToolTile(
                    title = "Achievements",
                    subtitle = "Unlocked Badges",
                    icon = "🎖️",
                    color = Color(0xFFFF7675),
                    modifier = Modifier.weight(1f),
                    onClick = onNavigateAchievements
                )
            }
        }

        // All 8 Language Tracks Horizontal Carousel
        item {
            Spacer(Modifier.height(24.dp))
            PaddingHeading("8 LANGUAGE TRACKS", "Full Curriculum")
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(LanguageTrack.entries) { lang ->
                    val progress = tracks.firstOrNull { it.first == lang }?.second ?: 0
                    LanguageChipCard(track = lang, progress = progress, onClick = { onNavigateTrack(lang.id) })
                }
            }
        }
    }
}

@Composable
private fun PaddingHeading(title: String, detail: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, color = TextWhite, fontWeight = FontWeight.Bold, fontSize = 14.sp, modifier = Modifier.weight(1f))
        Text(detail, color = TextMuted, fontSize = 12.sp)
    }
}

@Composable
private fun GameModeCard(mode: GameModeType, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .width(160.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceCard)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                color = PrimaryPurple.copy(alpha = 0.2f),
                shape = CircleShape,
                modifier = Modifier.size(42.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(mode.iconSymbol, fontSize = 20.sp)
                }
            }
            Text(mode.title, color = TextWhite, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Text(mode.description, color = TextMuted, fontSize = 11.sp, maxLines = 2, lineHeight = 14.sp)
            Text("+${mode.baseRewardXp} XP", color = MintAccent, fontWeight = FontWeight.Bold, fontSize = 11.sp)
        }
    }
}

@Composable
private fun QuickToolTile(
    title: String,
    subtitle: String,
    icon: String,
    color: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier.clickable(onClick = onClick),
        color = SurfaceCard,
        shape = RoundedCornerShape(18.dp)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                color = color.copy(alpha = 0.2f),
                shape = CircleShape,
                modifier = Modifier.size(40.dp)
            ) {
                Box(contentAlignment = Alignment.Center) { Text(icon, fontSize = 18.sp) }
            }
            Spacer(Modifier.width(10.dp))
            Column {
                Text(title, color = TextWhite, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Text(subtitle, color = TextMuted, fontSize = 11.sp)
            }
        }
    }
}

@Composable
private fun LanguageChipCard(track: LanguageTrack, progress: Int, onClick: () -> Unit) {
    Surface(
        modifier = Modifier.clickable(onClick = onClick),
        color = SurfaceCard,
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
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
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    fontSize = 12.sp
                )
            }
            Spacer(Modifier.width(10.dp))
            Column {
                Text(track.displayName, color = TextWhite, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Text("$progress% completed", color = TextMuted, fontSize = 11.sp)
            }
        }
    }
}
