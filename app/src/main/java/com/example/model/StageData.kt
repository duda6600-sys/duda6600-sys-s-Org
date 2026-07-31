package com.example.model

data class StageConfig(
    val stageNumber: Int,
    val title: String,
    val japaneseTitle: String,
    val description: String,
    val theme: EnvironmentTheme,
    val recommendedLevel: Int,
    val enemyCount: Int,
    val enemyTypes: List<EnemyType>,
    val bossType: EnemyType?,
    val xpReward: Int,
    val goldReward: Int,
    val mapWidth: Float = 3200f
)

object StageData {
    val katanas = listOf(
        KatanaWeapon("katana_default", "Katana Tradicional (Uchigatana)", "Lâmina de aço temperado padrão dos samurais.", 0f, 5f, 1, 0, 0xFF3B82F6),
        KatanaWeapon("katana_cherry", "Lâmina Das Cerejeiras", "Forjada com minério sagrado sob pétalas de sakura.", 12f, 10f, 3, 200, 0xFFEC4899),
        KatanaWeapon("katana_thunder", "Katana Trovão Azul", "Emana faíscas elétricas em ataques rápidos.", 25f, 15f, 7, 500, 0xFF06B6D4),
        KatanaWeapon("katana_demon", "Lâmina Do Demônio Vermelho", "Sede de sangue que aumenta o dano crítico.", 45f, 25f, 12, 1200, 0xFFEF4444),
        KatanaWeapon("katana_orochi", "Lâmina Dragão Sagrado", "Arma lendária capaz de cortar a escuridão de Orochi.", 75f, 35f, 18, 3000, 0xFFF59E0B)
    )

    val stages: List<StageConfig> = listOf(
        // Chapter 1: Sakura Grove (Stages 1-5)
        StageConfig(
            stageNumber = 1,
            title = "A Caminho Do Dojô",
            japaneseTitle = "道場への道",
            description = "Aprenda os fundamentos de combate com katana contra os rebeldes iniciantes.",
            theme = EnvironmentTheme.SAKURA_GROVE,
            recommendedLevel = 1,
            enemyCount = 4,
            enemyTypes = listOf(EnemyType.RONIN_REBEL),
            bossType = null,
            xpReward = 80,
            goldReward = 50
        ),
        StageConfig(
            stageNumber = 2,
            title = "Ponte De Madeira Salgueiro",
            japaneseTitle = "柳の木橋",
            description = "Inimigos com arcos começam a atacar das plataformas elevadas.",
            theme = EnvironmentTheme.SAKURA_GROVE,
            recommendedLevel = 2,
            enemyCount = 6,
            enemyTypes = listOf(EnemyType.RONIN_REBEL, EnemyType.ARCHER),
            bossType = null,
            xpReward = 120,
            goldReward = 80
        ),
        StageConfig(
            stageNumber = 3,
            title = "Emboscada Sob Pétalas",
            japaneseTitle = "花びらの伏兵",
            description = "Uma horda maior de Ronins e Arqueiros tenta bloquear o avanço.",
            theme = EnvironmentTheme.SAKURA_GROVE,
            recommendedLevel = 3,
            enemyCount = 8,
            enemyTypes = listOf(EnemyType.RONIN_REBEL, EnemyType.ARCHER),
            bossType = null,
            xpReward = 180,
            goldReward = 120
        ),
        StageConfig(
            stageNumber = 4,
            title = "O Portão Torii Sagrado",
            japaneseTitle = "神聖な鳥居",
            description = "Enfrente guerreiros Yari com lanças de longo alcance.",
            theme = EnvironmentTheme.SAKURA_GROVE,
            recommendedLevel = 4,
            enemyCount = 10,
            enemyTypes = listOf(EnemyType.RONIN_REBEL, EnemyType.YARI_SPEARMAN, EnemyType.ARCHER),
            bossType = null,
            xpReward = 250,
            goldReward = 160
        ),
        StageConfig(
            stageNumber = 5,
            title = "Duelo Com O Líder Kage",
            japaneseTitle = "影の頭領との決闘",
            description = "CHEFÃO: Derrote o Líder Ronin Kage para libertar o vale de Sakura.",
            theme = EnvironmentTheme.SAKURA_GROVE,
            recommendedLevel = 5,
            enemyCount = 8,
            enemyTypes = listOf(EnemyType.RONIN_REBEL, EnemyType.YARI_SPEARMAN),
            bossType = EnemyType.BOSS_RONIN_KAGE,
            xpReward = 500,
            goldReward = 350
        ),

        // Chapter 2: Bamboo Shrine (Stages 6-10)
        StageConfig(
            stageNumber = 6,
            title = "Entrada Do Bambuzal Obscuro",
            japaneseTitle = "竹林の入り口",
            description = "Ninjas sorrateiros surgem das sombras arremessando shurikens rápidas.",
            theme = EnvironmentTheme.BAMBOO_SHRINE,
            recommendedLevel = 6,
            enemyCount = 10,
            enemyTypes = listOf(EnemyType.RONIN_REBEL, EnemyType.NINJA_ASSASSIN),
            bossType = null,
            xpReward = 320,
            goldReward = 200
        ),
        StageConfig(
            stageNumber = 7,
            title = "Santuário Das Lanternas",
            japaneseTitle = "燈籠の神社",
            description = "Utilize bloqueios e esquivas para sobreviver a projéteis contínuos.",
            theme = EnvironmentTheme.BAMBOO_SHRINE,
            recommendedLevel = 7,
            enemyCount = 12,
            enemyTypes = listOf(EnemyType.NINJA_ASSASSIN, EnemyType.ARCHER, EnemyType.YARI_SPEARMAN),
            bossType = null,
            xpReward = 400,
            goldReward = 260
        ),
        StageConfig(
            stageNumber = 8,
            title = "Guerreiros De Armadura Pesada",
            japaneseTitle = "重装甲の武士",
            description = "Aparecem Samurais Blindados lentos, porém com defesa e ataque devastadores.",
            theme = EnvironmentTheme.BAMBOO_SHRINE,
            recommendedLevel = 8,
            enemyCount = 12,
            enemyTypes = listOf(EnemyType.HEAVY_SAMURAI, EnemyType.NINJA_ASSASSIN, EnemyType.ARCHER),
            bossType = null,
            xpReward = 520,
            goldReward = 320
        ),
        StageConfig(
            stageNumber = 9,
            title = "Labirinto De Bambus",
            japaneseTitle = "竹の迷宮",
            description = "Combata reforços em plataformas sobrepostas no coração do santuário.",
            theme = EnvironmentTheme.BAMBOO_SHRINE,
            recommendedLevel = 9,
            enemyCount = 14,
            enemyTypes = listOf(EnemyType.RONIN_REBEL, EnemyType.NINJA_ASSASSIN, EnemyType.HEAVY_SAMURAI),
            bossType = null,
            xpReward = 650,
            goldReward = 400
        ),
        StageConfig(
            stageNumber = 10,
            title = "Lorde Das Sombras Hanzo",
            japaneseTitle = "影の主・半蔵",
            description = "CHEFÃO: Enfrente o Mestre Ninja Hanzo com habilidades de teleporte.",
            theme = EnvironmentTheme.BAMBOO_SHRINE,
            recommendedLevel = 10,
            enemyCount = 10,
            enemyTypes = listOf(EnemyType.NINJA_ASSASSIN, EnemyType.HEAVY_SAMURAI),
            bossType = EnemyType.BOSS_SHADOW_HANZO,
            xpReward = 1000,
            goldReward = 650
        ),

        // Chapter 3: Sunset Mountain Pass (Stages 11-15)
        StageConfig(
            stageNumber = 11,
            title = "Cume Ao Por Do Sol",
            japaneseTitle = "夕日の頂上",
            description = "Plataforma estreita sobre penhascos dramáticos no pôr do sol.",
            theme = EnvironmentTheme.SUNSET_PASS,
            recommendedLevel = 11,
            enemyCount = 14,
            enemyTypes = listOf(EnemyType.YARI_SPEARMAN, EnemyType.HEAVY_SAMURAI, EnemyType.ARCHER),
            bossType = null,
            xpReward = 800,
            goldReward = 500
        ),
        StageConfig(
            stageNumber = 12,
            title = "Ponte Suspensa Das Nuvens",
            japaneseTitle = "雲の吊り橋",
            description = "Inimigos tentam cercar você em ambas as direções.",
            theme = EnvironmentTheme.SUNSET_PASS,
            recommendedLevel = 12,
            enemyCount = 16,
            enemyTypes = listOf(EnemyType.NINJA_ASSASSIN, EnemyType.HEAVY_SAMURAI, EnemyType.ARCHER),
            bossType = null,
            xpReward = 950,
            goldReward = 600
        ),
        StageConfig(
            stageNumber = 13,
            title = "Fortaleza De Pedra",
            japaneseTitle = "石の要塞",
            description = "Ondas de reforços de elite defendem a passagem das montanhas.",
            theme = EnvironmentTheme.SUNSET_PASS,
            recommendedLevel = 13,
            enemyCount = 18,
            enemyTypes = listOf(EnemyType.RONIN_REBEL, EnemyType.YARI_SPEARMAN, EnemyType.HEAVY_SAMURAI),
            bossType = null,
            xpReward = 1150,
            goldReward = 720
        ),
        StageConfig(
            stageNumber = 14,
            title = "Guarda De Elite Takeda",
            japaneseTitle = "武田親衛隊",
            description = "Enfrente as forças mais leais do General Takeda.",
            theme = EnvironmentTheme.SUNSET_PASS,
            recommendedLevel = 14,
            enemyCount = 18,
            enemyTypes = listOf(EnemyType.HEAVY_SAMURAI, EnemyType.NINJA_ASSASSIN, EnemyType.YARI_SPEARMAN),
            bossType = null,
            xpReward = 1400,
            goldReward = 850
        ),
        StageConfig(
            stageNumber = 15,
            title = "Fúria Do General Takeda",
            japaneseTitle = "武田将軍の怒り",
            description = "CHEFÃO: Derrote o General Takeda e suas lâminas flamejantes.",
            theme = EnvironmentTheme.SUNSET_PASS,
            recommendedLevel = 15,
            enemyCount = 12,
            enemyTypes = listOf(EnemyType.HEAVY_SAMURAI, EnemyType.YARI_SPEARMAN),
            bossType = EnemyType.BOSS_FLAME_TAKEDA,
            xpReward = 2000,
            goldReward = 1200
        ),

        // Chapter 4: Castle Citadel (Stages 16-20)
        StageConfig(
            stageNumber = 16,
            title = "Muralhas Do Castelo Orochi",
            japaneseTitle = "大蛇城の城壁",
            description = "Avance pelos telhados imperiais do castelo sob chuva e vento.",
            theme = EnvironmentTheme.CASTLE_CITADEL,
            recommendedLevel = 16,
            enemyCount = 18,
            enemyTypes = listOf(EnemyType.HEAVY_SAMURAI, EnemyType.NINJA_ASSASSIN, EnemyType.ARCHER),
            bossType = null,
            xpReward = 1800,
            goldReward = 1000
        ),
        StageConfig(
            stageNumber = 17,
            title = "Pátio Das Sombras",
            japaneseTitle = "影の中庭",
            description = "Combate intenso em espaço fechado contra múltiplos mercenários.",
            theme = EnvironmentTheme.CASTLE_CITADEL,
            recommendedLevel = 17,
            enemyCount = 20,
            enemyTypes = listOf(EnemyType.HEAVY_SAMURAI, EnemyType.YARI_SPEARMAN, EnemyType.NINJA_ASSASSIN),
            bossType = null,
            xpReward = 2200,
            goldReward = 1300
        ),
        StageConfig(
            stageNumber = 18,
            title = "Saguão Dos Três Dragões",
            japaneseTitle = "三龍の間",
            description = "A guarda de elite suprema protege as portas do trono.",
            theme = EnvironmentTheme.CASTLE_CITADEL,
            recommendedLevel = 18,
            enemyCount = 22,
            enemyTypes = listOf(EnemyType.HEAVY_SAMURAI, EnemyType.NINJA_ASSASSIN, EnemyType.YARI_SPEARMAN, EnemyType.ARCHER),
            bossType = null,
            xpReward = 2700,
            goldReward = 1600
        ),
        StageConfig(
            stageNumber = 19,
            title = "A Ascensão Ao Trono",
            japaneseTitle = "玉座への登頂",
            description = "Último corredor antes da batalha final contra o tirano.",
            theme = EnvironmentTheme.CASTLE_CITADEL,
            recommendedLevel = 19,
            enemyCount = 24,
            enemyTypes = listOf(EnemyType.HEAVY_SAMURAI, EnemyType.NINJA_ASSASSIN, EnemyType.YARI_SPEARMAN),
            bossType = null,
            xpReward = 3300,
            goldReward = 2000
        ),
        StageConfig(
            stageNumber = 20,
            title = "Confronto Final: Daimyo Orochi",
            japaneseTitle = "決戦：大蛇大名",
            description = "BATALHA FINAL EM 2 FASES: Enfrente a forma humana e o avatar do Dragão Orochi!",
            theme = EnvironmentTheme.CASTLE_CITADEL,
            recommendedLevel = 20,
            enemyCount = 15,
            enemyTypes = listOf(EnemyType.HEAVY_SAMURAI, EnemyType.NINJA_ASSASSIN),
            bossType = EnemyType.BOSS_DAIMYO_OROCHI,
            xpReward = 6000,
            goldReward = 5000
        )
    )
}
