package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.GameProgressEntity

@Composable
fun MainMenuScreen(
    progress: GameProgressEntity,
    onStartGame: (Int) -> Unit,
    onOpenStageSelect: () -> Unit,
    onOpenCharacterStats: () -> Unit,
    onOpenGddViewer: () -> Unit,
    soundEnabled: Boolean,
    onToggleSound: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF020617))
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Spacer(modifier = Modifier.height(24.dp))

        // Hero Banner Art
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
                .clip(RoundedCornerShape(16.dp))
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_samurai_banner_1785459212129),
                contentDescription = "Samurai Hero Banner Pixel Art",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.35f))
            )
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(16.dp)
            ) {
                Text(
                    text = "SAMURAI BLADE",
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.White
                )
                Text(
                    text = "SHADOW RONIN • 16-BIT ACTION",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFF59E0B)
                )
            }
        }

        // Quick Player Info Bar
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Samurai Nível ${progress.playerLevel}",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                    Text(
                        text = "Fase Desbloqueada: ${progress.maxUnlockedStage}/20",
                        color = Color(0xFF38BDF8),
                        fontSize = 12.sp
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Ryō: ${progress.goldRyo} 🪙",
                        color = Color(0xFFFDE047),
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    IconButton(
                        onClick = onToggleSound,
                        modifier = Modifier.testTag("btn_toggle_sound")
                    ) {
                        Icon(
                            imageVector = if (soundEnabled) Icons.Default.VolumeUp else Icons.Default.VolumeOff,
                            contentDescription = "Som",
                            tint = Color.White
                        )
                    }
                }
            }
        }

        // Menu Buttons List
        // 1. Play Current Stage
        Button(
            onClick = { onStartGame(progress.maxUnlockedStage) },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .testTag("btn_play_game"),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)),
            shape = RoundedCornerShape(12.dp)
        ) {
            Icon(Icons.Default.PlayArrow, contentDescription = "Jogar")
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "JOGAR FASE ${progress.maxUnlockedStage}",
                fontSize = 16.sp,
                fontWeight = FontWeight.Black
            )
        }

        // 2. Stage Select (20 stages)
        Button(
            onClick = onOpenStageSelect,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("btn_stage_select"),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E3A8A)),
            shape = RoundedCornerShape(12.dp)
        ) {
            Icon(Icons.Default.Map, contentDescription = "Seleção de Fases")
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "SELEÇÃO DE FASES (20 FASES)",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
        }

        // 3. Character Stats & Level Up
        Button(
            onClick = onOpenCharacterStats,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("btn_character_stats"),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF334155)),
            shape = RoundedCornerShape(12.dp)
        ) {
            Icon(Icons.Default.MilitaryTech, contentDescription = "Atributos")
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = if (progress.attributePoints > 0) "EVOLUIR PERSONAGEM ✨ (${progress.attributePoints} PTS)" else "ATRIBUTOS E ARSENAL",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = if (progress.attributePoints > 0) Color(0xFFFDE047) else Color.White
            )
        }

        // 4. GDD & Event Sheets
        OutlinedButton(
            onClick = onOpenGddViewer,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("btn_gdd_viewer"),
            shape = RoundedCornerShape(12.dp)
        ) {
            Icon(Icons.Default.MenuBook, contentDescription = "GDD & Event Sheets", tint = Color(0xFFF59E0B))
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "GDD E EVENT SHEETS (DOCUMENTAÇÃO)",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFF59E0B)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Desenvolvido em Kotlin + Jetpack Compose Engine 16-Bit",
            fontSize = 11.sp,
            color = Color.DarkGray
        )
    }
}
