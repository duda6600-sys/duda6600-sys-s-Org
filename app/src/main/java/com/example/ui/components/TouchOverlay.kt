package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun TouchOverlay(
    onMove: (Float) -> Unit,
    onJump: () -> Unit,
    onAttack: () -> Unit,
    onBlock: (Boolean) -> Unit,
    onDash: () -> Unit,
    onSpecialSkill: () -> Unit,
    spiritRatio: Float,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Left Virtual D-Pad / Joystick for Movement
        Box(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .size(160.dp)
                .clip(CircleShape)
                .background(Color.Black.copy(alpha = 0.45f))
                .pointerInput(Unit) {
                    detectDragGestures(
                        onDragEnd = { onMove(0f) },
                        onDragCancel = { onMove(0f) },
                        onDrag = { change, dragAmount ->
                            change.consume()
                            if (dragAmount.x > 5f) onMove(1f)
                            else if (dragAmount.x < -5f) onMove(-1f)
                        }
                    )
                },
            contentAlignment = Alignment.Center
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Left Arrow Button
                IconButton(
                    onClick = { },
                    modifier = Modifier
                        .size(56.dp)
                        .testTag("btn_move_left")
                        .pointerInput(Unit) {
                            detectTapGestures(
                                onPress = {
                                    onMove(-1f)
                                    tryAwaitRelease()
                                    onMove(0f)
                                }
                            )
                        }
                ) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Mover Esquerda",
                        tint = Color.White,
                        modifier = Modifier.size(32.dp)
                    )
                }

                // Right Arrow Button
                IconButton(
                    onClick = { },
                    modifier = Modifier
                        .size(56.dp)
                        .testTag("btn_move_right")
                        .pointerInput(Unit) {
                            detectTapGestures(
                                onPress = {
                                    onMove(1f)
                                    tryAwaitRelease()
                                    onMove(0f)
                                }
                            )
                        }
                ) {
                    Icon(
                        imageVector = Icons.Default.ArrowForward,
                        contentDescription = "Mover Direita",
                        tint = Color.White,
                        modifier = Modifier.size(32.dp)
                    )
                }
            }
        }

        // Right Action Cluster (Jump, Attack, Block, Dash, Special Skill)
        Column(
            modifier = Modifier.align(Alignment.BottomEnd),
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Top Row: Special Flame Skill & Dash
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                // Special Skill (Flame Katana Slash)
                val specialEnabled = spiritRatio >= 0.4f
                FloatingActionButton(
                    onClick = { if (specialEnabled) onSpecialSkill() },
                    containerColor = if (specialEnabled) Color(0xFFDC2626) else Color.DarkGray,
                    contentColor = Color.White,
                    modifier = Modifier
                        .size(56.dp)
                        .testTag("btn_special_skill")
                ) {
                    Icon(
                        imageVector = Icons.Default.LocalFireDepartment,
                        contentDescription = "Habilidade Especial Trovão",
                        modifier = Modifier.size(28.dp)
                    )
                }

                // Dash / Evade
                FloatingActionButton(
                    onClick = onDash,
                    containerColor = Color(0xFF0284C7),
                    contentColor = Color.White,
                    modifier = Modifier
                        .size(56.dp)
                        .testTag("btn_dash")
                ) {
                    Icon(
                        imageVector = Icons.Default.FastForward,
                        contentDescription = "Dash Esquiva",
                        modifier = Modifier.size(28.dp)
                    )
                }
            }

            // Bottom Row: Block, Attack (B), Jump (A)
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                // Block / Shield Button
                IconButton(
                    onClick = { },
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF334155))
                        .testTag("btn_block")
                        .pointerInput(Unit) {
                            detectTapGestures(
                                onPress = {
                                    onBlock(true)
                                    tryAwaitRelease()
                                    onBlock(false)
                                }
                            )
                        }
                ) {
                    Icon(
                        imageVector = Icons.Default.Shield,
                        contentDescription = "Bloqueio e Parada",
                        tint = Color.White,
                        modifier = Modifier.size(28.dp)
                    )
                }

                // Attack Button (Katana Strike B)
                FloatingActionButton(
                    onClick = onAttack,
                    containerColor = Color(0xFFF59E0B),
                    contentColor = Color.Black,
                    modifier = Modifier
                        .size(64.dp)
                        .testTag("btn_attack")
                ) {
                    Text(
                        text = "ATK",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Black
                    )
                }

                // Jump Button (A)
                FloatingActionButton(
                    onClick = onJump,
                    containerColor = Color(0xFF10B981),
                    contentColor = Color.White,
                    modifier = Modifier
                        .size(60.dp)
                        .testTag("btn_jump")
                ) {
                    Icon(
                        imageVector = Icons.Default.ArrowUpward,
                        contentDescription = "Pular e Pulo Duplo",
                        modifier = Modifier.size(32.dp)
                    )
                }
            }
        }
    }
}
