package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.GameProgressEntity
import com.example.model.StageData

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CharacterStatsScreen(
    progress: GameProgressEntity,
    onSaveProgress: (GameProgressEntity) -> Unit,
    onBack: () -> Unit
) {
    var strStat by remember(progress) { mutableStateOf(progress.strengthStat) }
    var defStat by remember(progress) { mutableStateOf(progress.defenseStat) }
    var agiStat by remember(progress) { mutableStateOf(progress.agilityStat) }
    var spiStat by remember(progress) { mutableStateOf(progress.spiritStat) }
    var attrPoints by remember(progress) { mutableStateOf(progress.attributePoints) }
    var equippedKatanaId by remember(progress) { mutableStateOf(progress.equippedKatanaId) }
    var goldRyo by remember(progress) { mutableStateOf(progress.goldRyo) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("EVOLUÇÃO E ATRIBUTOS", fontWeight = FontWeight.Bold, color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("btn_back_char_stats")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar", tint = Color.White)
                    }
                },
                actions = {
                    Button(
                        onClick = {
                            onSaveProgress(
                                progress.copy(
                                    strengthStat = strStat,
                                    defenseStat = defStat,
                                    agilityStat = agiStat,
                                    spiritStat = spiStat,
                                    attributePoints = attrPoints,
                                    equippedKatanaId = equippedKatanaId,
                                    goldRyo = goldRyo
                                )
                            )
                            onBack()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)),
                        modifier = Modifier
                            .padding(end = 8.dp)
                            .testTag("btn_save_attributes")
                    ) {
                        Text("SALVAR", fontWeight = FontWeight.Bold)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF0F172A))
            )
        },
        containerColor = Color(0xFF020617)
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Level & Points Header Card
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.MilitaryTech, contentDescription = "Nível", tint = Color(0xFFF59E0B))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "SAMURAI NÍVEL ${progress.playerLevel}",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Black,
                                color = Color.White
                            )
                        }
                        Text(
                            text = "Ryō: $goldRyo 🪙",
                            color = Color(0xFFFDE047),
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Pontos Disponíveis: $attrPoints",
                            color = if (attrPoints > 0) Color(0xFF38BDF8) else Color.Gray,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                    }
                }
            }

            // Attributes Allocation Section
            Text(
                text = "ATRIBUTOS DO PERSONAGEM",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF94A3B8)
            )

            // Strength (Ataque)
            AttributeRow(
                title = "Ataque (Força)",
                description = "Aumenta o dano base da katana e chance de golpe crítico.",
                value = strStat,
                canIncrease = attrPoints > 0,
                onIncrease = {
                    strStat++
                    attrPoints--
                },
                color = Color(0xFFEF4444),
                testTag = "attr_strength"
            )

            // Defense (Armadura)
            AttributeRow(
                title = "Defesa (Armadura)",
                description = "Aumenta a vida máxima e reduz o dano recebido dos inimigos.",
                value = defStat,
                canIncrease = attrPoints > 0,
                onIncrease = {
                    defStat++
                    attrPoints--
                },
                color = Color(0xFF10B981),
                testTag = "attr_defense"
            )

            // Agility (Velocidade)
            AttributeRow(
                title = "Velocidade (Agilidade)",
                description = "Aumenta a velocidade de movimento e alcance da esquiva (Dash).",
                value = agiStat,
                canIncrease = attrPoints > 0,
                onIncrease = {
                    agiStat++
                    attrPoints--
                },
                color = Color(0xFF06B6D4),
                testTag = "attr_agility"
            )

            // Spirit (Energia Ki)
            AttributeRow(
                title = "Espírito (Energia Ki)",
                description = "Aumenta a barra de espírito e o dano do Corte Flamejante Especial.",
                value = spiStat,
                canIncrease = attrPoints > 0,
                onIncrease = {
                    spiStat++
                    attrPoints--
                },
                color = Color(0xFF3B82F6),
                testTag = "attr_spirit"
            )

            // Katana Weapons Section
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "ARSENAL DE KATANAS",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF94A3B8)
            )

            for (katana in StageData.katanas) {
                val isEquipped = katana.id == equippedKatanaId
                val canUnlock = progress.playerLevel >= katana.requiredLevel && goldRyo >= katana.priceRyo

                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = if (isEquipped) Color(0xFF1E3A8A) else Color(0xFF1E293B)
                    ),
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
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = katana.name,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = Color.White
                                )
                                if (isEquipped) {
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "(EQUIPADA)",
                                        color = Color(0xFF38BDF8),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            Text(
                                text = katana.description,
                                fontSize = 12.sp,
                                color = Color.LightGray
                            )
                            Text(
                                text = "+${katana.bonusAttack.toInt()} Atq  |  +${katana.bonusCrit.toInt()}% Crítico",
                                fontSize = 12.sp,
                                color = Color(0xFFF59E0B),
                                fontWeight = FontWeight.Bold
                            )
                        }

                        if (!isEquipped) {
                            Button(
                                onClick = {
                                    if (katana.priceRyo > 0 && goldRyo >= katana.priceRyo) {
                                        goldRyo -= katana.priceRyo
                                    }
                                    equippedKatanaId = katana.id
                                },
                                enabled = progress.playerLevel >= katana.requiredLevel,
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF3B82F6))
                            ) {
                                Text(if (katana.priceRyo > 0) "${katana.priceRyo} 🪙" else "EQUIPAR")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AttributeRow(
    title: String,
    description: String,
    value: Int,
    canIncrease: Boolean,
    onIncrease: () -> Unit,
    color: Color,
    testTag: String
) {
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
            Column(modifier = Modifier.weight(1f)) {
                Text(text = title, fontWeight = FontWeight.Bold, color = color, fontSize = 15.sp)
                Text(text = description, fontSize = 12.sp, color = Color.LightGray)
                Text(text = "Nível Atual: $value", fontSize = 13.sp, color = Color.White, fontWeight = FontWeight.Bold)
            }

            IconButton(
                onClick = onIncrease,
                enabled = canIncrease,
                modifier = Modifier
                    .background(if (canIncrease) color else Color.DarkGray, RoundedCornerShape(10.dp))
                    .testTag("${testTag}_add")
            ) {
                Icon(Icons.Default.Add, contentDescription = "Aumentar", tint = Color.White)
            }
        }
    }
}
