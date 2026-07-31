package com.example.model

enum class PlayerActionState {
    IDLE,
    RUN,
    JUMP,
    FALL,
    DASH,
    BLOCK,
    ATTACK_1,
    ATTACK_2,
    ATTACK_3,
    SPECIAL_SLASH,
    HIT,
    DEAD
}

enum class EnemyType(
    val displayName: String,
    val isBoss: Boolean = false
) {
    RONIN_REBEL("Ronin Rebelde", false),
    NINJA_ASSASSIN("Ninja Assassino", false),
    YARI_SPEARMAN("Lanceto Yari", false),
    ARCHER("Arqueiro Ashigaru", false),
    HEAVY_SAMURAI("Samurai Blindado", false),
    BOSS_RONIN_KAGE("Líder Ronin Kage", true),
    BOSS_SHADOW_HANZO("Mestre Das Sombras Hanzo", true),
    BOSS_FLAME_TAKEDA("General Das Chamas Takeda", true),
    BOSS_DAIMYO_OROCHI("Daimyo Dragão Orochi", true)
}

enum class EnemyActionState {
    IDLE,
    PATROL,
    PURSUE,
    MELEE_ATTACK,
    RANGED_ATTACK,
    BLOCK,
    TELEPORT,
    HIT,
    DEAD
}

enum class EnvironmentTheme(val displayName: String, val description: String) {
    SAKURA_GROVE("Bosque Das Cerejeiras", "Pétalas caindo, pontes de madeira e névoa matinal"),
    BAMBOO_SHRINE("Santuário Do Bambuzal", "Bambus densos, lanternas de pedra e ninjas ocultos"),
    SUNSET_PASS("Passagem Das Montanhas", "Céu de pôr do sol alaranjado e abismos perigosos"),
    CASTLE_CITADEL("Castelo Do Daimyo", "Telhados tradicionais japoneses, chuva de fogo e sombras")
}

data class PlayerState(
    var x: Float = 100f,
    var y: Float = 400f,
    var vx: Float = 0f,
    var vy: Float = 0f,
    var hp: Float = 100f,
    var maxHp: Float = 100f,
    var spirit: Float = 100f,
    var maxSpirit: Float = 100f,
    var actionState: PlayerActionState = PlayerActionState.IDLE,
    var facingRight: Boolean = true,
    var comboStep: Int = 0,
    var attackTimer: Float = 0f,
    var isBlocking: Boolean = false,
    var isDashing: Boolean = false,
    var dashTimer: Float = 0f,
    var dashCooldown: Float = 0f,
    var invincibleTimer: Float = 0f,
    var level: Int = 1,
    var currentXp: Int = 0,
    var nextLevelXp: Int = 100,
    var attrPoints: Int = 0,
    var strength: Int = 5,
    var defense: Int = 5,
    var agility: Int = 5,
    var spiritAttr: Int = 5,
    var comboCount: Int = 0,
    var comboResetTimer: Float = 0f,
    var isGrounded: Boolean = true,
    var hitTimer: Float = 0f
) {
    val attackPower: Float
        get() = 15f + (strength * 2.5f)

    val damageReduction: Float
        get() = (defense * 0.8f).coerceAtMost(60f)

    val moveSpeed: Float
        get() = 6.5f + (agility * 0.35f)

    val maxHealthCalc: Float
        get() = 80f + (defense * 12f)

    val maxSpiritCalc: Float
        get() = 80f + (spiritAttr * 10f)
}

data class EnemyState(
    val id: String,
    val type: EnemyType,
    var x: Float,
    var y: Float,
    var vx: Float = 0f,
    var vy: Float = 0f,
    var hp: Float,
    val maxHp: Float,
    val attackPower: Float,
    val defense: Float,
    val moveSpeed: Float,
    var actionState: EnemyActionState = EnemyActionState.PATROL,
    var facingRight: Boolean = false,
    var attackCooldown: Float = 0f,
    val patrolStartX: Float,
    val patrolEndX: Float,
    val xpReward: Int,
    val goldReward: Int,
    var hitTimer: Float = 0f,
    var isGrounded: Boolean = true,
    var specialTimer: Float = 0f
)

data class Platform(
    val x: Float,
    val y: Float,
    val width: Float,
    val height: Float,
    val type: PlatformType = PlatformType.WOOD_BRIDGE
)

enum class PlatformType {
    GROUND,
    WOOD_BRIDGE,
    SHRINE_ROOF,
    STONE_PRACTICE,
    CASTLE_TILES
}

enum class ParticleType {
    SAKURA_PETAL,
    BLOOD_SPARK,
    KATANA_ARC,
    FIRE_FLAME,
    LEVEL_UP_BURST
}

data class Particle(
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    val color: Long,
    val size: Float,
    var life: Float,
    val maxLife: Float,
    val type: ParticleType
)

data class Projectile(
    val id: String,
    var x: Float,
    var y: Float,
    val vx: Float,
    val vy: Float,
    val damage: Float,
    val isFromPlayer: Boolean,
    val type: ProjectileType,
    var life: Float = 4.0f
)

enum class ProjectileType {
    SHURIKEN,
    ARROW,
    FIREBALL_ORB
}

data class DamageNumber(
    val id: String,
    var x: Float,
    var y: Float,
    val text: String,
    val color: Long,
    var life: Float = 0.8f,
    val isCritical: Boolean = false
)

data class KatanaWeapon(
    val id: String,
    val name: String,
    val description: String,
    val bonusAttack: Float,
    val bonusCrit: Float,
    val requiredLevel: Int,
    val priceRyo: Int,
    val auraColor: Long
)

data class EventSheetItem(
    val condition: String,
    val action: String,
    val category: String
)
