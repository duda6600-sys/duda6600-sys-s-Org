package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import com.example.model.EventSheetItem
import com.example.model.StageData

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GddViewerScreen(onBack: () -> Unit) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabTitles = listOf(
        "GDD: 20 Fases",
        "Event Sheet: Touch",
        "Event Sheet: Combate",
        "Event Sheet: XP & Nível",
        "Event Sheet: IA Ronin"
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("GAME DESIGN DOCUMENT (GDD)", fontWeight = FontWeight.Bold, color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("btn_back_gdd")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar", tint = Color.White)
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
        ) {
            ScrollableTabRow(
                selectedTabIndex = selectedTab,
                containerColor = Color(0xFF0F172A),
                contentColor = Color(0xFFF59E0B)
            ) {
                tabTitles.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = { Text(title, fontWeight = FontWeight.Bold, fontSize = 13.sp) }
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                when (selectedTab) {
                    0 -> GddStageProgressionTab()
                    1 -> EventSheetControlsTab()
                    2 -> EventSheetCombatTab()
                    3 -> EventSheetProgressionTab()
                    4 -> EventSheetAiTab()
                }
            }
        }
    }
}

@Composable
fun GddStageProgressionTab() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "🎯 VISÃO GERAL DE DESIGN: 20 FASES DE PROGRESSÃO GRADUAL",
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFF59E0B),
                    fontSize = 15.sp
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "A curva de dificuldade foi projetada para ensinar os comandos no Capítulo 1 (Fases 1-5), introduzir projéteis e ninjas no Capítulo 2 (Fases 6-10), desafiar plataformas no Capítulo 3 (Fases 11-15) e culminar na cidadela do castelo (Fases 16-20).",
                    color = Color.LightGray,
                    fontSize = 12.sp
                )
            }
        }

        for (stage in StageData.stages) {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "FASE ${stage.stageNumber}: ${stage.title}",
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            fontSize = 14.sp
                        )
                        Text(
                            text = "Nível Recom: ${stage.recommendedLevel}",
                            color = Color(0xFF38BDF8),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Text(text = "Cenário: ${stage.theme.displayName}", color = Color(0xFFF472B6), fontSize = 12.sp)
                    Text(text = stage.description, color = Color.LightGray, fontSize = 11.sp)

                    if (stage.bossType != null) {
                        Text(
                            text = "⚔️ CHEFÃO DE FASE: ${stage.bossType.displayName}",
                            color = Color(0xFFEF4444),
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = "Inimigos: ${stage.enemyCount}", color = Color.Gray, fontSize = 11.sp)
                        Text(text = "Recompensa: +${stage.xpReward} XP | +${stage.goldReward} Ryō", color = Color(0xFF10B981), fontSize = 11.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun EventSheetControlsTab() {
    val events = listOf(
        EventSheetItem("Ao tocar seta esquerda/direita no D-Pad", "Define Direção do Samurai (facingRight) e vx = Direção * MovSpeed", "Movimento"),
        EventSheetItem("Ao soltar toque no D-Pad", "Zera velocidade horizontal (vx = 0) e troca estado para IDLE", "Movimento"),
        EventSheetItem("Ao pressionar Botão Pulo (A) estando no chão", "Aplica velocidade vertical vy = -14.5, troca estado para JUMP", "Plataforma"),
        EventSheetItem("Ao pressionar Botão Pulo (A) no ar (Double Jump)", "Aplica vy = -12.5, gera partículas de vento azuladas", "Plataforma"),
        EventSheetItem("Ao pressionar Botão Dash (Esquiva)", "Concede 0.35s de frames de invencibilidade, consome 15 de Ki e aplica vel = 2.6x", "Mobilidade"),
        EventSheetItem("Ao manter pressionado Botão Bloqueio", "Ativa postura de defesa, reduz dano recebido em até 90% ou realiza parry metalizado", "Defesa")
    )
    EventSheetList(events)
}

@Composable
fun EventSheetCombatTab() {
    val events = listOf(
        EventSheetItem("Ao pressionar Botão Ataque (B)", "Executa sequência de combos katana 1 -> 2 -> 3 com multiplicadores 1.0x, 1.25x e 1.6x", "Ataque"),
        EventSheetItem("Caixa de Colisão Katana sobrepõe Inimigo", "Calcula Dano = (AtqBase + Força * 2.5) * Combo - DefInimigo. Aplica hit-stop e partículas", "Dano"),
        EventSheetItem("Ao atingir Acerto Crítico (20% chance)", "Multiplica dano por 1.8x, exibe número flutuante em vermelho vivo com efeito sonoro", "Crítico"),
        EventSheetItem("Ao pressionar Habilidade Especial (Espírito >= 40)", "Consome 40 de Ki, dispara Corte de Fogo em área com 2.8x de dano empurrando inimigos", "Especial"),
        EventSheetItem("Vida do Samurai reduz a 0", "Ativa animação de queda do guerreiro, abre Modal de Derrota com opção de tentar novamente", "Morte")
    )
    EventSheetList(events)
}

@Composable
fun EventSheetProgressionTab() {
    val events = listOf(
        EventSheetItem("Inimigo é derrotado pelo Samurai", "Gera recompensa em XP e Ryō (Ouro). Adiciona valor ao acumulador da fase atual", "XP"),
        EventSheetItem("XP do jogador atinge nextLevelXp", "Subir de Nível! Restaura Vida e Ki ao máximo, concede +3 Pontos de Atributo", "Level Up"),
        EventSheetItem("Jogador distribui Ponto em Ataque (Força)", "Aumenta o dano físico das katanas e chance de acerto crítico", "Atributos"),
        EventSheetItem("Jogador distribui Ponto em Defesa (Armadura)", "Aumenta os pontos de vida máxima (+12 HP) e mitigação de dano", "Atributos"),
        EventSheetItem("Concluir Fase Atual", "Desbloqueia a próxima fase na seleção (1 a 20) e salva progresso no Banco Room local", "Persistência")
    )
    EventSheetList(events)
}

@Composable
fun EventSheetAiTab() {
    val events = listOf(
        EventSheetItem("Ronin Rebelde em estado PATROL", "Patrulha entre patrolStartX e patrolEndX até detectar o Samurai", "IA Básica"),
        EventSheetItem("Distância do Samurai < 600px", "Altera estado para PURSUE (Perseguir) avançando na direção do jogador", "Detecção"),
        EventSheetItem("Distância do Samurai <= 80px", "Inicia ataque com espada em área. Aplica dano na vida do jogador se não houver bloqueio", "Ataque IA"),
        EventSheetItem("Ronin recebe golpe da Katana", "Entra em estado HIT por 0.2s, recua com empurrão (Knockback) e gerafaíscas", "Dano IA"),
        EventSheetItem("Vida do Ronin chega a 0", "Executa animação de queda, gera recompensas e remove colisão do mapa", "Morte IA")
    )
    EventSheetList(events)
}

@Composable
fun EventSheetList(events: List<EventSheetItem>) {
    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        items(events) { item ->
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = "CONDIÇÃO (EVENTO)", fontSize = 11.sp, color = Color(0xFF38BDF8), fontWeight = FontWeight.Bold)
                        Text(text = item.category, fontSize = 11.sp, color = Color(0xFFF59E0B), fontWeight = FontWeight.Bold)
                    }
                    Text(text = "⚡ ${item.condition}", fontSize = 13.sp, color = Color.White, fontWeight = FontWeight.Bold)
                    Divider(color = Color.DarkGray, thickness = 0.5.dp)
                    Text(text = "AÇÃO (LÓGICA)", fontSize = 11.sp, color = Color(0xFF10B981), fontWeight = FontWeight.Bold)
                    Text(text = "➡️ ${item.action}", fontSize = 12.sp, color = Color.LightGray)
                }
            }
        }
    }
}
