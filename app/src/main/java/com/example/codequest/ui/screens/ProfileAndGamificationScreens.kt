package com.example.codequest.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.codequest.domain.model.*
import com.example.codequest.ui.components.*

@Composable
fun ProfileScreen(
    user: UserProfile,
    achievements: List<Achievement>,
    onLeaderboardClick: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkCanvas),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // User Profile Header Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceCard)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Surface(
                        color = PrimaryPurple,
                        shape = CircleShape,
                        modifier = Modifier.size(70.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text("🛡️", fontSize = 36.sp)
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(user.displayName, color = TextWhite, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Text("Level ${user.level} Code Explorer", color = TextMuted, fontSize = 13.sp)

                    Spacer(Modifier.height(16.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        StatBox(title = "Streak", value = "🔥 ${user.dailyStreak} Days")
                        StatBox(title = "Total XP", value = "⚡ ${user.totalXp}")
                        StatBox(title = "Coins", value = "🪙 ${user.coins}")
                    }
                }
            }
        }

        // Achievements Grid Section
        item {
            Text("UNLOCKED ACHIEVEMENTS & BADGES", color = TextMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
            Spacer(Modifier.height(8.dp))
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier.height(260.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(achievements) { ach ->
                    AchievementTile(ach)
                }
            }
        }

        item {
            Button(
                onClick = onLeaderboardClick,
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = GoldCoin)
            ) {
                Text("🏆 View Global Leaderboard", color = Color(0xFF423200), fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }
        }
    }
}

@Composable
private fun StatBox(title: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, color = TextWhite, fontWeight = FontWeight.Bold, fontSize = 15.sp)
        Text(title, color = TextMuted, fontSize = 11.sp)
    }
}

@Composable
private fun AchievementTile(ach: Achievement) {
    Surface(
        color = if (ach.isUnlocked) SurfaceCard else Color(0xFF161A2B),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                color = if (ach.isUnlocked) PrimaryPurple.copy(alpha = 0.25f) else Color(0xFF23283E),
                shape = CircleShape,
                modifier = Modifier.size(38.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(ach.iconSymbol, fontSize = 18.sp)
                }
            }
            Spacer(Modifier.width(10.dp))
            Column {
                Text(
                    ach.title,
                    color = if (ach.isUnlocked) TextWhite else TextMuted,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
                Text(
                    if (ach.isUnlocked) "Unlocked!" else "Locked",
                    color = if (ach.isUnlocked) MintAccent else TextMuted,
                    fontSize = 10.sp
                )
            }
        }
    }
}

@Composable
fun LeaderboardScreen(
    leaderboard: List<LeaderboardEntry>,
    onBack: () -> Unit
) {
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
                Text("GLOBAL LEADERBOARD", color = GoldCoin, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(leaderboard) { entry ->
                Surface(
                    color = if (entry.isCurrentUser) PrimaryPurple.copy(alpha = 0.3f) else SurfaceCard,
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "#${entry.rank}",
                            color = when (entry.rank) {
                                1 -> GoldCoin
                                2 -> Color(0xFFDFE6E9)
                                3 -> Color(0xFFCD7F32)
                                else -> TextMuted
                            },
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                        Spacer(Modifier.width(16.dp))
                        Text(entry.username, color = TextWhite, fontWeight = FontWeight.Bold, fontSize = 15.sp, modifier = Modifier.weight(1f))
                        Text("${entry.xp} XP", color = MintAccent, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun PersonalizedRevisionScreen(
    analytics: UserAnalytics?,
    onBack: () -> Unit,
    onStartRevision: () -> Unit
) {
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
                Text("SMART REVISION ENGINE", color = MintAccent, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            val stats = analytics ?: UserAnalytics(12, 10, 83.3f, 3.8f, listOf("Syntax"), listOf("Pointers"))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceCard)
            ) {
                Column(Modifier.padding(18.dp)) {
                    Text("LEARNING METRICS & ACCURACY", color = TextMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
                    Spacer(Modifier.height(12.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column {
                            Text("${stats.accuracyPercentage.toInt()}%", color = MintAccent, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                            Text("Accuracy Rate", color = TextMuted, fontSize = 11.sp)
                        }
                        Column {
                            Text("${stats.avgResponseTimeSeconds}s", color = GoldCoin, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                            Text("Avg Speed", color = TextMuted, fontSize = 11.sp)
                        }
                        Column {
                            Text("${stats.totalAnswered}", color = TextWhite, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                            Text("Answered", color = TextMuted, fontSize = 11.sp)
                        }
                    }
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceCard)
            ) {
                Column(Modifier.padding(18.dp)) {
                    Text("RECOMMENDED REVISION FOCUS", color = PrimaryPurple, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(6.dp))
                    Text("Weak Concepts Identified:", color = TextWhite, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    stats.weakConcepts.forEach { concept ->
                        Text("• $concept", color = CrimsonError, fontSize = 13.sp, modifier = Modifier.padding(top = 4.dp))
                    }
                }
            }

            Spacer(Modifier.weight(1f))

            Button(
                onClick = onStartRevision,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryPurple)
            ) {
                Text("🧠 Start Tailored Revision Practice", fontSize = 15.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}
