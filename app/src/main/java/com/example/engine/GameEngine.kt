package com.example.engine

import com.example.data.GameProgressEntity
import com.example.data.GameRepository
import com.example.model.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.UUID

class GameEngine(
    val repository: GameRepository,
    val soundSynthesizer: SoundSynthesizer
) {
    private val _playerState = MutableStateFlow(PlayerState())
    val playerState: StateFlow<PlayerState> = _playerState.asStateFlow()

    private val _enemies = MutableStateFlow<List<EnemyState>>(emptyList())
    val enemies: StateFlow<List<EnemyState>> = _enemies.asStateFlow()

    private val _particles = MutableStateFlow<List<Particle>>(emptyList())
    val particles: StateFlow<List<Particle>> = _particles.asStateFlow()

    private val _projectiles = MutableStateFlow<List<Projectile>>(emptyList())
    val projectiles: StateFlow<List<Projectile>> = _projectiles.asStateFlow()

    private val _damageNumbers = MutableStateFlow<List<DamageNumber>>(emptyList())
    val damageNumbers: StateFlow<List<DamageNumber>> = _damageNumbers.asStateFlow()

    private val _platforms = MutableStateFlow<List<Platform>>(emptyList())
    val platforms: StateFlow<List<Platform>> = _platforms.asStateFlow()

    private val _currentStage = MutableStateFlow<StageConfig>(StageData.stages[0])
    val currentStage: StateFlow<StageConfig> = _currentStage.asStateFlow()

    private val _cameraX = MutableStateFlow(0f)
    val cameraX: StateFlow<Float> = _cameraX.asStateFlow()

    private val _isGameOver = MutableStateFlow(false)
    val isGameOver: StateFlow<Boolean> = _isGameOver.asStateFlow()

    private val _isStageCleared = MutableStateFlow(false)
    val isStageCleared: StateFlow<Boolean> = _isStageCleared.asStateFlow()

    private val _stageTime = MutableStateFlow(0f)
    val stageTime: StateFlow<Float> = _stageTime.asStateFlow()

    private val _earnedXpInStage = MutableStateFlow(0)
    val earnedXpInStage: StateFlow<Int> = _earnedXpInStage.asStateFlow()

    private val _earnedGoldInStage = MutableStateFlow(0)
    val earnedGoldInStage: StateFlow<Int> = _earnedGoldInStage.asStateFlow()

    private var hasDoubleJumped = false
    private var enemySpawnQueue = mutableListOf<EnemyState>()
    private var isEnginePaused = false

    fun loadStage(stageNumber: Int, progress: GameProgressEntity) {
        val stageIndex = (stageNumber - 1).coerceIn(0, StageData.stages.size - 1)
        val stage = StageData.stages[stageIndex]
        _currentStage.value = stage
        _isGameOver.value = false
        _isStageCleared.value = false
        _stageTime.value = 0f
        _earnedXpInStage.value = 0
        _earnedGoldInStage.value = 0
        _cameraX.value = 0f
        hasDoubleJumped = false

        // Init player stats from persistent progress
        val basePlayer = PlayerState(
            x = 120f,
            y = 480f,
            level = progress.playerLevel,
            currentXp = progress.currentXp,
            nextLevelXp = progress.playerLevel * 120,
            attrPoints = progress.attributePoints,
            strength = progress.strengthStat,
            defense = progress.defenseStat,
            agility = progress.agilityStat,
            spiritAttr = progress.spiritStat
        )
        basePlayer.maxHp = basePlayer.maxHealthCalc
        basePlayer.hp = basePlayer.maxHp
        basePlayer.maxSpirit = basePlayer.maxSpiritCalc
        basePlayer.spirit = basePlayer.maxSpirit
        _playerState.value = basePlayer

        // Build platforms for stage environment
        _platforms.value = buildPlatformsForStage(stage)

        // Generate enemy waves for this stage
        enemySpawnQueue = generateStageEnemies(stage).toMutableList()
        val initialEnemies = mutableListOf<EnemyState>()
        
        // Take initial wave
        val initialWaveSize = minOf(4, enemySpawnQueue.size)
        for (i in 0 until initialWaveSize) {
            initialEnemies.add(enemySpawnQueue.removeAt(0))
        }
        _enemies.value = initialEnemies
        _particles.value = emptyList()
        _projectiles.value = emptyList()
        _damageNumbers.value = emptyList()
    }

    private fun buildPlatformsForStage(stage: StageConfig): List<Platform> {
        val list = mutableListOf<Platform>()
        // Ground platform
        list.add(Platform(0f, 600f, stage.mapWidth, 200f, PlatformType.GROUND))

        // Raised platforms based on theme
        when (stage.theme) {
            EnvironmentTheme.SAKURA_GROVE -> {
                list.add(Platform(400f, 440f, 300f, 30f, PlatformType.WOOD_BRIDGE))
                list.add(Platform(900f, 400f, 350f, 30f, PlatformType.WOOD_BRIDGE))
                list.add(Platform(1400f, 460f, 300f, 30f, PlatformType.WOOD_BRIDGE))
                list.add(Platform(1900f, 420f, 400f, 30f, PlatformType.WOOD_BRIDGE))
                list.add(Platform(2500f, 450f, 350f, 30f, PlatformType.WOOD_BRIDGE))
            }
            EnvironmentTheme.BAMBOO_SHRINE -> {
                list.add(Platform(350f, 430f, 280f, 30f, PlatformType.SHRINE_ROOF))
                list.add(Platform(800f, 380f, 320f, 30f, PlatformType.SHRINE_ROOF))
                list.add(Platform(1300f, 440f, 300f, 30f, PlatformType.SHRINE_ROOF))
                list.add(Platform(1850f, 390f, 350f, 30f, PlatformType.SHRINE_ROOF))
                list.add(Platform(2400f, 430f, 300f, 30f, PlatformType.SHRINE_ROOF))
            }
            EnvironmentTheme.SUNSET_PASS -> {
                list.add(Platform(450f, 450f, 250f, 30f, PlatformType.STONE_PRACTICE))
                list.add(Platform(850f, 390f, 300f, 30f, PlatformType.STONE_PRACTICE))
                list.add(Platform(1350f, 420f, 350f, 30f, PlatformType.STONE_PRACTICE))
                list.add(Platform(1900f, 370f, 300f, 30f, PlatformType.STONE_PRACTICE))
                list.add(Platform(2450f, 440f, 350f, 30f, PlatformType.STONE_PRACTICE))
            }
            EnvironmentTheme.CASTLE_CITADEL -> {
                list.add(Platform(400f, 420f, 320f, 30f, PlatformType.CASTLE_TILES))
                list.add(Platform(900f, 360f, 400f, 30f, PlatformType.CASTLE_TILES))
                list.add(Platform(1500f, 410f, 350f, 30f, PlatformType.CASTLE_TILES))
                list.add(Platform(2100f, 370f, 400f, 30f, PlatformType.CASTLE_TILES))
                list.add(Platform(2600f, 430f, 350f, 30f, PlatformType.CASTLE_TILES))
            }
        }
        return list
    }

    private fun generateStageEnemies(stage: StageConfig): List<EnemyState> {
        val list = mutableListOf<EnemyState>()
        val types = stage.enemyTypes
        val scale = 1f + (stage.stageNumber * 0.12f)

        for (i in 0 until stage.enemyCount) {
            val type = types[i % types.size]
            val spawnX = 600f + (i * 260f)
            val hp = when (type) {
                EnemyType.RONIN_REBEL -> 50f * scale
                EnemyType.NINJA_ASSASSIN -> 40f * scale
                EnemyType.YARI_SPEARMAN -> 70f * scale
                EnemyType.ARCHER -> 35f * scale
                EnemyType.HEAVY_SAMURAI -> 120f * scale
                else -> 100f
            }
            val atk = when (type) {
                EnemyType.RONIN_REBEL -> 10f * scale
                EnemyType.NINJA_ASSASSIN -> 14f * scale
                EnemyType.YARI_SPEARMAN -> 12f * scale
                EnemyType.ARCHER -> 11f * scale
                EnemyType.HEAVY_SAMURAI -> 22f * scale
                else -> 15f
            }
            val speed = when (type) {
                EnemyType.NINJA_ASSASSIN -> 4.5f
                EnemyType.RONIN_REBEL -> 3.2f
                EnemyType.ARCHER -> 2.5f
                EnemyType.HEAVY_SAMURAI -> 1.8f
                else -> 3.0f
            }

            list.add(
                EnemyState(
                    id = UUID.randomUUID().toString(),
                    type = type,
                    x = spawnX,
                    y = 520f,
                    hp = hp,
                    maxHp = hp,
                    attackPower = atk,
                    defense = 2f * stage.stageNumber,
                    moveSpeed = speed,
                    patrolStartX = spawnX - 150f,
                    patrolEndX = spawnX + 150f,
                    xpReward = (20 * scale).toInt(),
                    goldReward = (15 * scale).toInt()
                )
            )
        }

        // Add Stage Boss if present
        stage.bossType?.let { bossType ->
            val bossHp = 350f * scale + (stage.stageNumber * 60f)
            val bossAtk = 25f * scale + (stage.stageNumber * 3f)
            list.add(
                EnemyState(
                    id = "BOSS_${stage.stageNumber}",
                    type = bossType,
                    x = stage.mapWidth - 500f,
                    y = 480f,
                    hp = bossHp,
                    maxHp = bossHp,
                    attackPower = bossAtk,
                    defense = 5f * stage.stageNumber,
                    moveSpeed = 3.5f,
                    patrolStartX = stage.mapWidth - 800f,
                    patrolEndX = stage.mapWidth - 200f,
                    xpReward = stage.xpReward,
                    goldReward = stage.goldReward
                )
            )
        }

        return list
    }

    // Input handlers from virtual touch controls
    fun handleMove(direction: Float) {
        val player = _playerState.value
        if (player.actionState == PlayerActionState.DEAD || player.isDashing) return

        if (direction != 0f) {
            player.facingRight = direction > 0
            player.vx = direction * player.moveSpeed
            if (player.isGrounded && player.actionState == PlayerActionState.IDLE) {
                player.actionState = PlayerActionState.RUN
            }
        } else {
            player.vx = 0f
            if (player.isGrounded && player.actionState == PlayerActionState.RUN) {
                player.actionState = PlayerActionState.IDLE
            }
        }
    }

    fun handleJump() {
        val player = _playerState.value
        if (player.actionState == PlayerActionState.DEAD) return

        if (player.isGrounded) {
            player.vy = -14.5f
            player.isGrounded = false
            player.actionState = PlayerActionState.JUMP
            hasDoubleJumped = false
            soundSynthesizer.playJump()
        } else if (!hasDoubleJumped) {
            // Air Double Jump
            player.vy = -12.5f
            hasDoubleJumped = true
            soundSynthesizer.playJump()
            spawnLevelUpParticles(player.x, player.y, 8, 0xFF3B82F6)
        }
    }

    fun handleAttack() {
        val player = _playerState.value
        if (player.actionState == PlayerActionState.DEAD || player.isDashing || player.attackTimer > 0f) return

        soundSynthesizer.playKatanaSwing()
        player.comboStep = (player.comboStep % 3) + 1
        player.attackTimer = 0.25f
        player.comboResetTimer = 1.2f

        player.actionState = when (player.comboStep) {
            1 -> PlayerActionState.ATTACK_1
            2 -> PlayerActionState.ATTACK_2
            else -> PlayerActionState.ATTACK_3
        }

        // Perform hit detection on nearby enemies
        val attackRange = 110f
        val currentEnemies = _enemies.value.toMutableList()
        var hitAny = false

        for (enemy in currentEnemies) {
            if (enemy.hp <= 0) continue
            val inFront = if (player.facingRight) (enemy.x >= player.x && enemy.x <= player.x + attackRange)
            else (enemy.x <= player.x && enemy.x >= player.x - attackRange)

            if (inFront && Math.abs(enemy.y - player.y) < 70f) {
                hitAny = true
                val comboMult = when (player.comboStep) {
                    1 -> 1.0f
                    2 -> 1.25f
                    else -> 1.6f
                }
                val rawDamage = (player.attackPower * comboMult) - enemy.defense
                val isCrit = Math.random() < 0.2
                val finalDamage = (if (isCrit) rawDamage * 1.8f else rawDamage).coerceAtLeast(8f)

                enemy.hp = (enemy.hp - finalDamage).coerceAtLeast(0f)
                enemy.hitTimer = 0.2f
                enemy.actionState = EnemyActionState.HIT
                enemy.vx = if (player.facingRight) 6f else -6f

                soundSynthesizer.playHitImpact()
                spawnDamageNumber(enemy.x, enemy.y - 40f, "${finalDamage.toInt()}", if (isCrit) 0xFFEF4444 else 0xFFF59E0B, isCrit)
                spawnBloodSparks(enemy.x, enemy.y, player.facingRight)

                player.comboCount++

                if (enemy.hp <= 0) {
                    onEnemyKilled(enemy)
                }
            }
        }

        if (hitAny) {
            _enemies.value = currentEnemies
        }
    }

    fun handleSpecialSkill() {
        val player = _playerState.value
        if (player.actionState == PlayerActionState.DEAD || player.spirit < 40f || player.attackTimer > 0f) return

        player.spirit -= 40f
        player.attackTimer = 0.4f
        player.actionState = PlayerActionState.SPECIAL_SLASH
        soundSynthesizer.playSpecialSkill()

        val skillRange = 220f
        val currentEnemies = _enemies.value.toMutableList()

        for (enemy in currentEnemies) {
            if (enemy.hp <= 0) continue
            val dist = Math.abs(enemy.x - player.x)
            if (dist <= skillRange && Math.abs(enemy.y - player.y) < 90f) {
                val dmg = (player.attackPower * 2.8f) - enemy.defense
                val finalDmg = dmg.coerceAtLeast(25f)
                enemy.hp = (enemy.hp - finalDmg).coerceAtLeast(0f)
                enemy.hitTimer = 0.35f
                enemy.actionState = EnemyActionState.HIT
                enemy.vx = if (player.facingRight) 12f else -12f

                spawnDamageNumber(enemy.x, enemy.y - 50f, "CORTE DE FOGO! ${finalDmg.toInt()}", 0xFFEF4444, true)
                spawnBloodSparks(enemy.x, enemy.y, player.facingRight)
                spawnLevelUpParticles(enemy.x, enemy.y, 15, 0xFFEF4444)

                if (enemy.hp <= 0) {
                    onEnemyKilled(enemy)
                }
            }
        }
        _enemies.value = currentEnemies
    }

    fun handleBlock(isBlocking: Boolean) {
        val player = _playerState.value
        if (player.actionState == PlayerActionState.DEAD) return
        player.isBlocking = isBlocking
        if (isBlocking) {
            player.actionState = PlayerActionState.BLOCK
            player.vx = 0f
        } else if (player.actionState == PlayerActionState.BLOCK) {
            player.actionState = PlayerActionState.IDLE
        }
    }

    fun handleDash() {
        val player = _playerState.value
        if (player.actionState == PlayerActionState.DEAD || player.dashCooldown > 0f || player.spirit < 15f) return

        player.spirit -= 15f
        player.isDashing = true
        player.dashTimer = 0.22f
        player.dashCooldown = 0.8f
        player.invincibleTimer = 0.35f
        player.actionState = PlayerActionState.DASH
        player.vx = if (player.facingRight) player.moveSpeed * 2.6f else -player.moveSpeed * 2.6f
        soundSynthesizer.playDash()
        spawnLevelUpParticles(player.x, player.y, 6, 0xFF06B6D4)
    }

    private fun onEnemyKilled(enemy: EnemyState) {
        enemy.actionState = EnemyActionState.DEAD
        _earnedXpInStage.value += enemy.xpReward
        _earnedGoldInStage.value += enemy.goldReward

        val player = _playerState.value
        player.currentXp += enemy.xpReward

        // Check level up
        if (player.currentXp >= player.nextLevelXp) {
            player.level++
            player.currentXp -= player.nextLevelXp
            player.nextLevelXp = player.level * 130
            player.attrPoints += 3
            player.maxHp = player.maxHealthCalc
            player.hp = player.maxHp
            player.maxSpirit = player.maxSpiritCalc
            player.spirit = player.maxSpirit

            soundSynthesizer.playLevelUp()
            spawnDamageNumber(player.x, player.y - 70f, "SUBIU DE NÍVEL! +3 PTS", 0xFF3B82F6, true)
            spawnLevelUpParticles(player.x, player.y, 25, 0xFF3B82F6)
        }
    }

    // Main 60FPS Game Loop Step
    fun updateFrame(deltaSeconds: Float) {
        if (_isGameOver.value || _isStageCleared.value || isEnginePaused) return

        _stageTime.value += deltaSeconds
        val player = _playerState.value

        // Timers update
        if (player.dashTimer > 0f) {
            player.dashTimer -= deltaSeconds
            if (player.dashTimer <= 0f) {
                player.isDashing = false
                player.actionState = PlayerActionState.IDLE
            }
        }
        if (player.dashCooldown > 0f) player.dashCooldown -= deltaSeconds
        if (player.invincibleTimer > 0f) player.invincibleTimer -= deltaSeconds
        if (player.attackTimer > 0f) {
            player.attackTimer -= deltaSeconds
            if (player.attackTimer <= 0f && !player.isDashing) {
                player.actionState = PlayerActionState.IDLE
            }
        }
        if (player.comboResetTimer > 0f) {
            player.comboResetTimer -= deltaSeconds
            if (player.comboResetTimer <= 0f) {
                player.comboStep = 0
                player.comboCount = 0
            }
        }

        // Spirit meter regeneration
        if (player.spirit < player.maxSpirit) {
            player.spirit = (player.spirit + 12f * deltaSeconds).coerceAtMost(player.maxSpirit)
        }

        // Player physics
        player.vy += 28f * deltaSeconds // Gravity
        player.x += player.vx
        player.y += player.vy

        // Platform collisions
        var onGround = false
        for (platform in _platforms.value) {
            if (player.x + 25f >= platform.x && player.x - 25f <= platform.x + platform.width) {
                if (player.y + 45f >= platform.y && player.y + 45f <= platform.y + platform.height + 15f && player.vy >= 0) {
                    player.y = platform.y - 45f
                    player.vy = 0f
                    onGround = true
                    if (!player.isGrounded) {
                        player.isGrounded = true
                        if (player.actionState == PlayerActionState.JUMP || player.actionState == PlayerActionState.FALL) {
                            player.actionState = PlayerActionState.IDLE
                        }
                    }
                }
            }
        }
        if (!onGround) {
            player.isGrounded = false
            if (player.vy > 0 && player.actionState != PlayerActionState.DASH && player.actionState != PlayerActionState.ATTACK_1 && player.actionState != PlayerActionState.ATTACK_2 && player.actionState != PlayerActionState.ATTACK_3) {
                player.actionState = PlayerActionState.FALL
            }
        }

        // Keep player in stage bounds
        val stageWidth = _currentStage.value.mapWidth
        player.x = player.x.coerceIn(30f, stageWidth - 30f)

        // Camera follow player smooth
        val targetCamX = (player.x - 400f).coerceIn(0f, stageWidth - 800f)
        _cameraX.value += (targetCamX - _cameraX.value) * 0.15f

        // Spawn queue check for incoming waves
        if (enemySpawnQueue.isNotEmpty()) {
            val aliveEnemies = _enemies.value.count { it.hp > 0 }
            if (aliveEnemies < 3) {
                val nextEnemy = enemySpawnQueue.removeAt(0)
                nextEnemy.x = (player.x + 500f).coerceAtMost(stageWidth - 200f)
                val list = _enemies.value.toMutableList()
                list.add(nextEnemy)
                _enemies.value = list
            }
        }

        // Update Enemy AI
        updateEnemyAI(deltaSeconds, player)

        // Update Projectiles
        updateProjectiles(deltaSeconds, player)

        // Update Particles & FX
        updateParticles(deltaSeconds)

        // Check Stage Clear / Victory Condition
        val allEnemiesDefeated = _enemies.value.all { it.hp <= 0 } && enemySpawnQueue.isEmpty()
        if (allEnemiesDefeated && !_isStageCleared.value) {
            _isStageCleared.value = true
            soundSynthesizer.playLevelUp()
        }
    }

    private fun updateEnemyAI(deltaSeconds: Float, player: PlayerState) {
        val currentEnemies = _enemies.value.toMutableList()

        for (enemy in currentEnemies) {
            if (enemy.hp <= 0) continue

            if (enemy.hitTimer > 0f) {
                enemy.hitTimer -= deltaSeconds
                continue
            }
            if (enemy.attackCooldown > 0f) enemy.attackCooldown -= deltaSeconds

            val distToPlayer = player.x - enemy.x
            val absDist = Math.abs(distToPlayer)
            enemy.facingRight = distToPlayer > 0

            when (enemy.type) {
                EnemyType.RONIN_REBEL, EnemyType.YARI_SPEARMAN -> {
                    val attackDist = if (enemy.type == EnemyType.YARI_SPEARMAN) 120f else 80f
                    if (absDist <= attackDist) {
                        // Melee Strike
                        enemy.vx = 0f
                        if (enemy.attackCooldown <= 0f) {
                            enemy.attackCooldown = 1.6f
                            enemy.actionState = EnemyActionState.MELEE_ATTACK
                            performEnemyDamageOnPlayer(player, enemy.attackPower)
                        }
                    } else if (absDist < 600f) {
                        // Pursue player
                        enemy.actionState = EnemyActionState.PURSUE
                        enemy.vx = if (enemy.facingRight) enemy.moveSpeed else -enemy.moveSpeed
                    } else {
                        // Patrol
                        enemy.actionState = EnemyActionState.PATROL
                        if (enemy.x <= enemy.patrolStartX) enemy.vx = enemy.moveSpeed
                        else if (enemy.x >= enemy.patrolEndX) enemy.vx = -enemy.moveSpeed
                    }
                }

                EnemyType.NINJA_ASSASSIN -> {
                    if (absDist < 450f && enemy.attackCooldown <= 0f) {
                        enemy.attackCooldown = 2.2f
                        // Throw shuriken
                        val projVx = if (enemy.facingRight) 10f else -10f
                        val list = _projectiles.value.toMutableList()
                        list.add(
                            Projectile(
                                id = UUID.randomUUID().toString(),
                                x = enemy.x,
                                y = enemy.y - 20f,
                                vx = projVx,
                                vy = 0f,
                                damage = enemy.attackPower,
                                isFromPlayer = false,
                                type = ProjectileType.SHURIKEN
                            )
                        )
                        _projectiles.value = list
                    } else if (absDist > 100f) {
                        enemy.vx = if (enemy.facingRight) enemy.moveSpeed else -enemy.moveSpeed
                    }
                }

                EnemyType.ARCHER -> {
                    if (absDist < 650f && enemy.attackCooldown <= 0f) {
                        enemy.attackCooldown = 2.5f
                        val projVx = if (enemy.facingRight) 9f else -9f
                        val list = _projectiles.value.toMutableList()
                        list.add(
                            Projectile(
                                id = UUID.randomUUID().toString(),
                                x = enemy.x,
                                y = enemy.y - 25f,
                                vx = projVx,
                                vy = -2f,
                                damage = enemy.attackPower,
                                isFromPlayer = false,
                                type = ProjectileType.ARROW
                            )
                        )
                        _projectiles.value = list
                    }
                }

                EnemyType.HEAVY_SAMURAI -> {
                    if (absDist <= 90f) {
                        enemy.vx = 0f
                        if (enemy.attackCooldown <= 0f) {
                            enemy.attackCooldown = 2.8f
                            enemy.actionState = EnemyActionState.MELEE_ATTACK
                            performEnemyDamageOnPlayer(player, enemy.attackPower * 1.5f)
                        }
                    } else if (absDist < 550f) {
                        enemy.vx = if (enemy.facingRight) enemy.moveSpeed else -enemy.moveSpeed
                    }
                }

                // Boss AI (Kage, Hanzo, Takeda, Orochi)
                EnemyType.BOSS_RONIN_KAGE, EnemyType.BOSS_SHADOW_HANZO, EnemyType.BOSS_FLAME_TAKEDA, EnemyType.BOSS_DAIMYO_OROCHI -> {
                    if (absDist <= 110f) {
                        enemy.vx = 0f
                        if (enemy.attackCooldown <= 0f) {
                            enemy.attackCooldown = 1.2f
                            enemy.actionState = EnemyActionState.MELEE_ATTACK
                            performEnemyDamageOnPlayer(player, enemy.attackPower)
                        }
                    } else if (absDist < 700f) {
                        enemy.vx = if (enemy.facingRight) enemy.moveSpeed * 1.2f else -enemy.moveSpeed * 1.2f
                        if (enemy.attackCooldown <= 0f && Math.random() < 0.4) {
                            // Boss ranged fire orbs
                            enemy.attackCooldown = 2.0f
                            val list = _projectiles.value.toMutableList()
                            list.add(
                                Projectile(
                                    id = UUID.randomUUID().toString(),
                                    x = enemy.x,
                                    y = enemy.y - 30f,
                                    vx = if (enemy.facingRight) 11f else -11f,
                                    vy = 0f,
                                    damage = enemy.attackPower * 1.2f,
                                    isFromPlayer = false,
                                    type = ProjectileType.FIREBALL_ORB
                                )
                            )
                            _projectiles.value = list
                        }
                    }
                }
            }

            enemy.x += enemy.vx
            enemy.x = enemy.x.coerceIn(enemy.patrolStartX - 100f, enemy.patrolEndX + 100f)
        }

        _enemies.value = currentEnemies
    }

    private fun performEnemyDamageOnPlayer(player: PlayerState, baseDamage: Float) {
        if (player.invincibleTimer > 0f || player.actionState == PlayerActionState.DEAD) return

        if (player.isBlocking) {
            // Parried / Reduced damage
            val blockedDamage = (baseDamage * 0.15f).coerceAtLeast(1f)
            player.hp = (player.hp - blockedDamage).coerceAtLeast(0f)
            soundSynthesizer.playBlockParry()
            spawnDamageNumber(player.x, player.y - 40f, "BLOQUEOU!", 0xFF3B82F6, false)
            return
        }

        val damageReduction = player.damageReduction
        val finalDamage = (baseDamage - damageReduction).coerceAtLeast(4f)
        player.hp = (player.hp - finalDamage).coerceAtLeast(0f)
        player.hitTimer = 0.25f
        player.invincibleTimer = 0.5f

        soundSynthesizer.playHitImpact()
        spawnDamageNumber(player.x, player.y - 40f, "-${finalDamage.toInt()}", 0xFFEF4444, false)
        spawnBloodSparks(player.x, player.y, !player.facingRight)

        if (player.hp <= 0f) {
            player.actionState = PlayerActionState.DEAD
            _isGameOver.value = true
        }
    }

    private fun updateProjectiles(deltaSeconds: Float, player: PlayerState) {
        val currentProj = _projectiles.value.toMutableList()
        val iterator = currentProj.iterator()

        while (iterator.hasNext()) {
            val proj = iterator.next()
            proj.x += proj.vx
            proj.y += proj.vy
            proj.life -= deltaSeconds

            if (proj.life <= 0f) {
                iterator.remove()
                continue
            }

            // Check collision with player
            if (!proj.isFromPlayer) {
                if (Math.abs(proj.x - player.x) < 30f && Math.abs(proj.y - player.y) < 50f) {
                    performEnemyDamageOnPlayer(player, proj.damage)
                    iterator.remove()
                }
            }
        }

        _projectiles.value = currentProj
    }

    private fun updateParticles(deltaSeconds: Float) {
        val currentParticles = _particles.value.toMutableList()
        val iterator = currentParticles.iterator()

        while (iterator.hasNext()) {
            val p = iterator.next()
            p.x += p.vx
            p.y += p.vy
            p.life -= deltaSeconds
            if (p.life <= 0f) {
                iterator.remove()
            }
        }

        // Spawn ambient falling Sakura Petals
        if (Math.random() < 0.25) {
            val camX = _cameraX.value
            currentParticles.add(
                Particle(
                    x = camX + (Math.random() * 900.0).toFloat(),
                    y = -20f,
                    vx = (Math.random() * 1.5 - 0.5).toFloat(),
                    vy = (Math.random() * 1.5 + 1.0).toFloat(),
                    color = 0xFFF472B6,
                    size = (Math.random() * 6.0 + 4.0).toFloat(),
                    life = 5.0f,
                    maxLife = 5.0f,
                    type = ParticleType.SAKURA_PETAL
                )
            )
        }

        _particles.value = currentParticles

        // Update Damage Numbers
        val currentDmgNumbers = _damageNumbers.value.toMutableList()
        val dmgIterator = currentDmgNumbers.iterator()
        while (dmgIterator.hasNext()) {
            val dn = dmgIterator.next()
            dn.y -= 1.2f
            dn.life -= deltaSeconds
            if (dn.life <= 0f) dmgIterator.remove()
        }
        _damageNumbers.value = currentDmgNumbers
    }

    private fun spawnDamageNumber(x: Float, y: Float, text: String, color: Long, isCritical: Boolean) {
        val list = _damageNumbers.value.toMutableList()
        list.add(
            DamageNumber(
                id = UUID.randomUUID().toString(),
                x = x,
                y = y,
                text = text,
                color = color,
                isCritical = isCritical
            )
        )
        _damageNumbers.value = list
    }

    private fun spawnBloodSparks(x: Float, y: Float, rightDir: Boolean) {
        val list = _particles.value.toMutableList()
        for (i in 0..8) {
            val vx = if (rightDir) (Math.random() * 4.0 + 2.0).toFloat() else -(Math.random() * 4.0 + 2.0).toFloat()
            val vy = (Math.random() * -4.0 - 1.0).toFloat()
            list.add(
                Particle(
                    x = x,
                    y = y - 20f,
                    vx = vx,
                    vy = vy,
                    color = 0xFFDC2626,
                    size = 5f,
                    life = 0.4f,
                    maxLife = 0.4f,
                    type = ParticleType.BLOOD_SPARK
                )
            )
        }
        _particles.value = list
    }

    private fun spawnLevelUpParticles(x: Float, y: Float, count: Int, color: Long) {
        val list = _particles.value.toMutableList()
        for (i in 0 until count) {
            val angle = Math.random() * Math.PI * 2
            val speed = Math.random() * 5.0 + 2.0
            list.add(
                Particle(
                    x = x,
                    y = y - 20f,
                    vx = (Math.cos(angle) * speed).toFloat(),
                    vy = (Math.sin(angle) * speed).toFloat(),
                    color = color,
                    size = 6f,
                    life = 0.6f,
                    maxLife = 0.6f,
                    type = ParticleType.LEVEL_UP_BURST
                )
            )
        }
        _particles.value = list
    }
}
