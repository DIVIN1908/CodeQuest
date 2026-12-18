package com.example.codequest.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.codequest.domain.model.DifficultyLevel
import com.example.codequest.domain.model.UserProfile

val DarkCanvas = Color(0xFF131524)
val SurfaceCard = Color(0xFF1D2136)
val PrimaryPurple = Color(0xFF6C5CE7)
val MintAccent = Color(0xFF00B894)
val GoldCoin = Color(0xFFFDCB6E)
val CrimsonError = Color(0xFFFF7675)
val TextWhite = Color(0xFFF5F6FA)
val TextMuted = Color(0xFFA0A5BD)

@Composable
fun TopHeaderBar(
    user: UserProfile,
    onProfileClick: () -> Unit,
    onAdminClick: () -> Unit = {}
) {
    Surface(
        color = SurfaceCard,
        shape = RoundedCornerShape(bottomStart = 20.dp, bottomEnd = 20.dp),
        shadowElevation = 4.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Profile & Level
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(onClick = onProfileClick)
                    .padding(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = PrimaryPurple,
                    shape = CircleShape,
                    modifier = Modifier.size(36.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "L${user.level}",
                            color = TextWhite,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }
                }
                Spacer(Modifier.width(8.dp))
                Column {
                    Text(
                        text = user.displayName,
                        color = TextWhite,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                    Text(
                        text = "Level ${user.level} Adventurer",
                        color = TextMuted,
                        fontSize = 11.sp
                    )
                }
            }

            Spacer(Modifier.weight(1f))

            // Gamification Pills
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                StatChip(icon = "🔥", text = "${user.dailyStreak}d", color = Color(0xFFFF7675))
                StatChip(icon = "⚡", text = "${user.totalXp} XP", color = PrimaryPurple)
                StatChip(icon = "🪙", text = "${user.coins}", color = GoldCoin)

                IconButton(
                    onClick = onAdminClick,
                    modifier = Modifier
                        .size(32.dp)
                        .background(Color(0xFF2C3250), CircleShape)
                ) {
                    Text("⚙", color = TextWhite, fontSize = 14.sp)
                }
            }
        }
    }
}

@Composable
fun StatChip(icon: String, text: String, color: Color) {
    Surface(
        color = Color(0xFF282D48),
        shape = RoundedCornerShape(20.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(icon, fontSize = 12.sp)
            Spacer(Modifier.width(4.dp))
            Text(text, color = color, fontWeight = FontWeight.Bold, fontSize = 12.sp)
        }
    }
}

@Composable
fun DifficultyBadge(difficulty: DifficultyLevel) {
    val (bg, text) = when (difficulty) {
        DifficultyLevel.BEGINNER -> MintAccent to Color(0xFF0F382C)
        DifficultyLevel.INTERMEDIATE -> GoldCoin to Color(0xFF423200)
        DifficultyLevel.ADVANCED -> CrimsonError to Color(0xFF470B0B)
    }
    Surface(
        color = bg.copy(alpha = 0.2f),
        shape = RoundedCornerShape(8.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, bg)
    ) {
        Text(
            text = difficulty.label,
            color = bg,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}

@Composable
fun AnimatedXPBar(currentXp: Int, maxXp: Int = 500) {
    val targetProgress = (currentXp.toFloat() / maxXp).coerceIn(0f, 1f)
    val animatedProgress by animateFloatAsState(
        targetValue = targetProgress,
        animationSpec = tween(durationMillis = 800),
        label = "xp_anim"
    )

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("XP Level Progress", color = TextMuted, fontSize = 12.sp)
            Text("$currentXp / $maxXp XP", color = MintAccent, fontWeight = FontWeight.Bold, fontSize = 12.sp)
        }
        Spacer(Modifier.height(6.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
                .background(Color(0xFF2B304C), CircleShape)
                .clip(CircleShape)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(animatedProgress)
                    .fillMaxHeight()
                    .background(MintAccent, CircleShape)
            )
        }
    }
}

@Composable
fun CodeEditorView(
    code: String,
    onCodeChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    readOnly: Boolean = false
) {
    val lines = remember(code) { code.split("\n") }

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = Color(0xFF0F111E),
        shape = RoundedCornerShape(14.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF2C3250))
    ) {
        Row(
            modifier = Modifier
                .padding(12.dp)
                .fillMaxWidth()
        ) {
            // Line numbers
            Column(
                horizontalAlignment = Alignment.End,
                modifier = Modifier.padding(end = 12.dp)
            ) {
                for (i in 1..lines.size.coerceAtLeast(1)) {
                    Text(
                        text = "$i",
                        color = Color(0xFF535B80),
                        fontFamily = FontFamily.Monospace,
                        fontSize = 13.sp,
                        lineHeight = 20.sp
                    )
                }
            }

            // Divider line
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .height((lines.size.coerceAtLeast(1) * 20).dp)
                    .background(Color(0xFF2C3250))
            )

            Spacer(Modifier.width(12.dp))

            // Code input area
            BasicTextField(
                value = code,
                onValueChange = onCodeChange,
                readOnly = readOnly,
                textStyle = TextStyle(
                    color = MintAccent,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 13.sp,
                    lineHeight = 20.sp
                ),
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
