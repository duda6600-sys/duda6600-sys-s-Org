package com.example.engine

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.model.*
import kotlin.math.cos
import kotlin.math.sin

object PixelRenderer {

    fun drawGameWorld(
        drawScope: DrawScope,
        stage: StageConfig,
        cameraX: Float,
        player: PlayerState,
        enemies: List<EnemyState>,
        platforms: List<Platform>,
        projectiles: List<Projectile>,
        particles: List<Particle>,
        damageNumbers: List<DamageNumber>,
        textMeasurer: TextMeasurer
    ) {
        with(drawScope) {
            val width = size.width
            val height = size.height

            // 1. Draw Sengoku Sunset & Atmosphere Parallax Background
            drawParallaxBackground(stage, cameraX, width, height)

            // 2. Draw Platforms (Wooden bridges, shrine roofs, stone walkways)
            for (p in platforms) {
                val screenX = p.x - cameraX
                if (screenX + p.width < -100f || screenX > width + 100f) continue
                drawPlatform(p, screenX)
            }

            // 3. Draw Projectiles
            for (proj in projectiles) {
                val screenX = proj.x - cameraX
                if (screenX < -50f || screenX > width + 50f) continue
                drawProjectile(proj, screenX)
            }

            // 4. Draw Enemies
            for (enemy in enemies) {
                val screenX = enemy.x - cameraX
                if (screenX < -150f || screenX > width + 150f) continue
                drawEnemy(enemy, screenX, textMeasurer)
            }

            // 5. Draw Main Samurai Player
            val playerScreenX = player.x - cameraX
            drawSamuraiPlayer(player, playerScreenX)

            // 6. Draw Particles (Sakura petals, Katana slash trails, Blood sparks)
            for (pt in particles) {
                val screenX = pt.x - cameraX
                if (screenX < -50f || screenX > width + 50f) continue
                drawParticle(pt, screenX)
            }

            // 7. Draw Floating Damage & Combat Numbers
            for (dn in damageNumbers) {
                val screenX = dn.x - cameraX
                drawDamageNumber(dn, screenX, textMeasurer)
            }
        }
    }

    private fun DrawScope.drawParallaxBackground(
        stage: StageConfig,
        cameraX: Float,
        screenWidth: Float,
        screenHeight: Float
    ) {
        when (stage.theme) {
            EnvironmentTheme.SAKURA_GROVE -> {
                // Sunset Sky
                drawRect(
                    color = Color(0xFF0F172A),
                    size = Size(screenWidth, screenHeight)
                )
                // Golden Sunset Gradient
                drawRect(
                    color = Color(0xFFC2410C).copy(alpha = 0.6f),
                    topLeft = Offset(0f, screenHeight * 0.35f),
                    size = Size(screenWidth, screenHeight * 0.65f)
                )
                // Sun
                drawCircle(
                    color = Color(0xFFFDE047),
                    radius = 80f,
                    center = Offset(screenWidth * 0.75f - (cameraX * 0.05f), screenHeight * 0.4f)
                )
                // Mountains Silhouettes
                drawMountains(cameraX * 0.1f, screenWidth, screenHeight, Color(0xFF1E1B4B))
                drawMountains(cameraX * 0.25f, screenWidth, screenHeight, Color(0xFF312E81))
            }
            EnvironmentTheme.BAMBOO_SHRINE -> {
                drawRect(color = Color(0xFF022C22), size = Size(screenWidth, screenHeight))
                drawRect(
                    color = Color(0xFF065F46).copy(alpha = 0.4f),
                    topLeft = Offset(0f, screenHeight * 0.3f),
                    size = Size(screenWidth, screenHeight * 0.7f)
                )
                drawBambooStalks(cameraX * 0.15f, screenWidth, screenHeight)
            }
            EnvironmentTheme.SUNSET_PASS -> {
                drawRect(color = Color(0xFF450A0A), size = Size(screenWidth, screenHeight))
                drawRect(
                    color = Color(0xFFEA580C).copy(alpha = 0.5f),
                    topLeft = Offset(0f, screenHeight * 0.3f),
                    size = Size(screenWidth, screenHeight * 0.7f)
                )
                drawCircle(
                    color = Color(0xFFF97316),
                    radius = 95f,
                    center = Offset(screenWidth * 0.6f - (cameraX * 0.04f), screenHeight * 0.45f)
                )
                drawMountains(cameraX * 0.1f, screenWidth, screenHeight, Color(0xFF18181B))
            }
            EnvironmentTheme.CASTLE_CITADEL -> {
                drawRect(color = Color(0xFF020617), size = Size(screenWidth, screenHeight))
                drawRect(
                    color = Color(0xFF1E1B4B).copy(alpha = 0.6f),
                    topLeft = Offset(0f, screenHeight * 0.4f),
                    size = Size(screenWidth, screenHeight * 0.6f)
                )
                drawCastleSilhouette(cameraX * 0.12f, screenWidth, screenHeight)
            }
        }
    }

    private fun DrawScope.drawMountains(
        parallaxCamX: Float,
        width: Float,
        height: Float,
        color: Color
    ) {
        val path = Path().apply {
            moveTo(-200f - parallaxCamX % 600, height)
            var x = -200f - parallaxCamX % 600
            while (x < width + 600f) {
                lineTo(x + 150f, height * 0.55f)
                lineTo(x + 300f, height * 0.65f)
                lineTo(x + 450f, height * 0.5f)
                lineTo(x + 600f, height)
                x += 600f
            }
            close()
        }
        drawPath(path, color)
    }

    private fun DrawScope.drawBambooStalks(
        parallaxCamX: Float,
        width: Float,
        height: Float
    ) {
        var x = -100f - (parallaxCamX % 200)
        while (x < width + 200f) {
            drawRect(
                color = Color(0xFF047857).copy(alpha = 0.35f),
                topLeft = Offset(x, 0f),
                size = Size(20f, height)
            )
            x += 80f
        }
    }

    private fun DrawScope.drawCastleSilhouette(
        parallaxCamX: Float,
        width: Float,
        height: Float
    ) {
        val startX = 300f - (parallaxCamX % 1200)
        drawRect(
            color = Color(0xFF0F172A),
            topLeft = Offset(startX, height * 0.4f),
            size = Size(240f, height * 0.6f)
        )
        // Roof Tier 1
        val roofPath1 = Path().apply {
            moveTo(startX - 30f, height * 0.42f)
            lineTo(startX + 120f, height * 0.32f)
            lineTo(startX + 270f, height * 0.42f)
            close()
        }
        drawPath(roofPath1, Color(0xFF1E293B))

        // Roof Tier 2
        drawRect(
            color = Color(0xFF0F172A),
            topLeft = Offset(startX + 40f, height * 0.28f),
            size = Size(160f, height * 0.14f)
        )
        val roofPath2 = Path().apply {
            moveTo(startX + 20f, height * 0.3f)
            lineTo(startX + 120f, height * 0.22f)
            lineTo(startX + 220f, height * 0.3f)
            close()
        }
        drawPath(roofPath2, Color(0xFF334155))
    }

    private fun DrawScope.drawPlatform(platform: Platform, screenX: Float) {
        val color = when (platform.type) {
            PlatformType.GROUND -> Color(0xFF331E0B)
            PlatformType.WOOD_BRIDGE -> Color(0xFF78350F)
            PlatformType.SHRINE_ROOF -> Color(0xFF991B1B)
            PlatformType.STONE_PRACTICE -> Color(0xFF475569)
            PlatformType.CASTLE_TILES -> Color(0xFF1E293B)
        }
        // Base structure
        drawRect(
            color = color,
            topLeft = Offset(screenX, platform.y),
            size = Size(platform.width, platform.height)
        )
        // Top highlight
        drawRect(
            color = Color(0xFFF59E0B).copy(alpha = 0.5f),
            topLeft = Offset(screenX, platform.y),
            size = Size(platform.width, 4f)
        )
        // Wooden planks or stone grid pattern
        var px = screenX
        while (px < screenX + platform.width) {
            drawLine(
                color = Color.Black.copy(alpha = 0.3f),
                start = Offset(px, platform.y),
                end = Offset(px, platform.y + platform.height),
                strokeWidth = 2f
            )
            px += 40f
        }
    }

    private fun DrawScope.drawSamuraiPlayer(player: PlayerState, screenX: Float) {
        val cy = player.y

        // Dash Shadow Trail
        if (player.isDashing) {
            val ghostOffset = if (player.facingRight) -30f else 30f
            drawCircle(
                color = Color(0xFF3B82F6).copy(alpha = 0.4f),
                radius = 28f,
                center = Offset(screenX + ghostOffset, cy - 20f)
            )
        }

        // Body & Blue Kabuto Armor
        val armorBlue = Color(0xFF1D4ED8)
        val armorDark = Color(0xFF0F172A)
        val goldCrest = Color(0xFFF59E0B)

        // Torso armor
        drawRect(
            color = armorBlue,
            topLeft = Offset(screenX - 16f, cy - 35f),
            size = Size(32f, 35f)
        )
        drawRect(
            color = armorDark,
            topLeft = Offset(screenX - 18f, cy - 10f),
            size = Size(36f, 15f)
        )

        // Legs
        val legDx = if (player.actionState == PlayerActionState.RUN) sin(player.x * 0.1f) * 12f else 0f
        drawRect(color = armorDark, topLeft = Offset(screenX - 12f + legDx, cy), size = Size(10f, 25f))
        drawRect(color = armorDark, topLeft = Offset(screenX + 2f - legDx, cy), size = Size(10f, 25f))

        // Kabuto Helmet
        drawRect(color = armorBlue, topLeft = Offset(screenX - 16f, cy - 55f), size = Size(32f, 20f))
        // Helmet Golden Crest (V-Shape horn)
        val crestPath = Path().apply {
            moveTo(screenX - 8f, cy - 62f)
            lineTo(screenX, cy - 55f)
            lineTo(screenX + 8f, cy - 62f)
            lineTo(screenX, cy - 50f)
            close()
        }
        drawPath(crestPath, goldCrest)

        // Glowing Eyes
        val eyeX = if (player.facingRight) screenX + 4f else screenX - 8f
        drawRect(color = Color(0xFF38BDF8), topLeft = Offset(eyeX, cy - 48f), size = Size(6f, 3f))

        // Katana Weapon & Slash Arc Effects
        val katanaX = if (player.facingRight) screenX + 16f else screenX - 16f
        val bladeEndDir = if (player.facingRight) 1f else -1f

        if (player.actionState == PlayerActionState.ATTACK_1 || player.actionState == PlayerActionState.ATTACK_2 || player.actionState == PlayerActionState.ATTACK_3 || player.actionState == PlayerActionState.SPECIAL_SLASH) {
            // Katana Slash Arc Effect
            val arcColor = if (player.actionState == PlayerActionState.SPECIAL_SLASH) Color(0xFFEF4444) else Color(0xFF38BDF8)
            val arcRadius = if (player.actionState == PlayerActionState.SPECIAL_SLASH) 75f else 55f

            val arcPath = Path().apply {
                moveTo(screenX, cy - 30f)
                lineTo(screenX + (bladeEndDir * arcRadius), cy - 60f)
                lineTo(screenX + (bladeEndDir * (arcRadius + 20f)), cy - 10f)
                lineTo(screenX + (bladeEndDir * arcRadius), cy + 20f)
                close()
            }
            drawPath(arcPath, arcColor.copy(alpha = 0.75f))
            drawPath(arcPath, Color.White, style = Stroke(width = 3f))
        } else if (player.isBlocking) {
            // Shield / Blocking Stance Aura
            drawCircle(
                color = Color(0xFF3B82F6).copy(alpha = 0.35f),
                radius = 45f,
                center = Offset(screenX, cy - 20f)
            )
            drawLine(
                color = Color.White,
                start = Offset(screenX, cy - 50f),
                end = Offset(screenX, cy + 10f),
                strokeWidth = 6f
            )
        } else {
            // Sheathed/Held Katana Line
            drawLine(
                color = Color(0xFFE2E8F0),
                start = Offset(katanaX, cy - 20f),
                end = Offset(katanaX + (bladeEndDir * 35f), cy - 35f),
                strokeWidth = 4f
            )
        }
    }

    private fun DrawScope.drawEnemy(
        enemy: EnemyState,
        screenX: Float,
        textMeasurer: TextMeasurer
    ) {
        val cy = enemy.y
        val isBoss = enemy.type.isBoss

        val enemyColor = when (enemy.type) {
            EnemyType.RONIN_REBEL -> Color(0xFFDC2626)
            EnemyType.NINJA_ASSASSIN -> Color(0xFF475569)
            EnemyType.YARI_SPEARMAN -> Color(0xFF1E3A8A)
            EnemyType.ARCHER -> Color(0xFF854D0E)
            EnemyType.HEAVY_SAMURAI -> Color(0xFF334155)
            EnemyType.BOSS_RONIN_KAGE -> Color(0xFF7C3AED)
            EnemyType.BOSS_SHADOW_HANZO -> Color(0xFF0284C7)
            EnemyType.BOSS_FLAME_TAKEDA -> Color(0xFFB91C1C)
            EnemyType.BOSS_DAIMYO_OROCHI -> Color(0xFFD97706)
        }

        val scale = if (isBoss) 1.5f else 1.0f

        // Boss Aura
        if (isBoss) {
            drawCircle(
                color = enemyColor.copy(alpha = 0.25f),
                radius = 65f * scale,
                center = Offset(screenX, cy - 30f)
            )
        }

        // Body
        drawRect(
            color = enemyColor,
            topLeft = Offset(screenX - (16f * scale), cy - (35f * scale)),
            size = Size(32f * scale, 35f * scale)
        )

        // Head
        drawRect(
            color = Color(0xFF18181B),
            topLeft = Offset(screenX - (14f * scale), cy - (55f * scale)),
            size = Size(28f * scale, 20f * scale)
        )

        // Eyes
        val eyeX = if (enemy.facingRight) screenX + 4f else screenX - 8f
        drawRect(
            color = Color(0xFFEF4444),
            topLeft = Offset(eyeX, cy - (48f * scale)),
            size = Size(6f, 3f)
        )

        // Weapon
        val weaponX = if (enemy.facingRight) screenX + (16f * scale) else screenX - (16f * scale)
        val dir = if (enemy.facingRight) 1f else -1f
        drawLine(
            color = Color.White,
            start = Offset(weaponX, cy - 20f),
            end = Offset(weaponX + (dir * 30f * scale), cy - 30f),
            strokeWidth = 3f * scale
        )

        // Enemy Health Bar Overlay
        val barWidth = 50f * scale
        val hpRatio = (enemy.hp / enemy.maxHp).coerceIn(0f, 1f)

        drawRect(
            color = Color.Black.copy(alpha = 0.7f),
            topLeft = Offset(screenX - barWidth / 2, cy - (70f * scale)),
            size = Size(barWidth, 6f)
        )
        drawRect(
            color = if (isBoss) Color(0xFFF59E0B) else Color(0xFFEF4444),
            topLeft = Offset(screenX - barWidth / 2, cy - (70f * scale)),
            size = Size(barWidth * hpRatio, 6f)
        )

        if (isBoss) {
            val nameLayout = textMeasurer.measure(
                text = enemy.type.displayName,
                style = TextStyle(color = Color(0xFFF59E0B), fontSize = 11.sp, fontWeight = FontWeight.Bold)
            )
            drawText(
                textLayoutResult = nameLayout,
                topLeft = Offset(screenX - (nameLayout.size.width / 2f), cy - (90f * scale))
            )
        }
    }

    private fun DrawScope.drawProjectile(proj: Projectile, screenX: Float) {
        when (proj.type) {
            ProjectileType.SHURIKEN -> {
                drawCircle(color = Color(0xFFCBD5E1), radius = 8f, center = Offset(screenX, proj.y))
                drawLine(
                    color = Color.Black,
                    start = Offset(screenX - 10f, proj.y),
                    end = Offset(screenX + 10f, proj.y),
                    strokeWidth = 2f
                )
            }
            ProjectileType.ARROW -> {
                drawLine(
                    color = Color(0xFF78350F),
                    start = Offset(screenX - 15f, proj.y),
                    end = Offset(screenX + 15f, proj.y),
                    strokeWidth = 3f
                )
                drawCircle(color = Color(0xFFEF4444), radius = 4f, center = Offset(screenX + 15f, proj.y))
            }
            ProjectileType.FIREBALL_ORB -> {
                drawCircle(color = Color(0xFFEF4444), radius = 16f, center = Offset(screenX, proj.y))
                drawCircle(color = Color(0xFFFDE047), radius = 10f, center = Offset(screenX, proj.y))
            }
        }
    }

    private fun DrawScope.drawParticle(p: Particle, screenX: Float) {
        val alpha = (p.life / p.maxLife).coerceIn(0f, 1f)
        when (p.type) {
            ParticleType.SAKURA_PETAL -> {
                drawCircle(
                    color = Color(p.color).copy(alpha = alpha),
                    radius = p.size,
                    center = Offset(screenX, p.y)
                )
            }
            ParticleType.BLOOD_SPARK -> {
                drawRect(
                    color = Color(p.color).copy(alpha = alpha),
                    topLeft = Offset(screenX, p.y),
                    size = Size(p.size, p.size)
                )
            }
            else -> {
                drawCircle(
                    color = Color(p.color).copy(alpha = alpha),
                    radius = p.size,
                    center = Offset(screenX, p.y)
                )
            }
        }
    }

    private fun DrawScope.drawDamageNumber(
        dn: DamageNumber,
        screenX: Float,
        textMeasurer: TextMeasurer
    ) {
        val alpha = (dn.life / 0.8f).coerceIn(0f, 1f)
        val style = TextStyle(
            color = Color(dn.color).copy(alpha = alpha),
            fontSize = if (dn.isCritical) 18.sp else 13.sp,
            fontWeight = FontWeight.Black
        )
        val layout = textMeasurer.measure(text = dn.text, style = style)
        drawText(
            textLayoutResult = layout,
            topLeft = Offset(screenX - (layout.size.width / 2f), dn.y)
        )
    }
}
