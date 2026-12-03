package racing

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import kotlin.math.floor
import kotlin.math.sin
import kotlin.random.Random

private enum class Environment { FOREST, DESERT, SNOW, CITY, COUNTRY, VOLCANO }

private fun getEnvironment(trackId: String): Environment = when (trackId) {
    "desert" -> Environment.DESERT
    "mountain" -> Environment.SNOW
    "night_city" -> Environment.CITY
    "volcano" -> Environment.VOLCANO
    else -> Environment.FOREST
}

private data class EnvColors(
    val skyTop: Color, val skyBottom: Color,
    val sun: Color, val sunGlow: Color,
    val ground: Color, val groundShade: Color,
    val hill: Color, val hillShade: Color, val fog: Color,
    val asphaltA: Color, val asphaltB: Color, val asphaltEdge: Color,
    val shoulder: Color, val shoulderEdge: Color,
    val curbA: Color, val curbB: Color,
    val line: Color,
    val treeTrunk: Color, val treeLeaf1: Color, val treeLeaf2: Color, val treeLeaf3: Color,
    val rockColor: Color,
    val nightSky: Boolean
)

private fun envColors(env: Environment): EnvColors = when (env) {
    Environment.FOREST -> EnvColors(
        skyTop = Color(0xFF3B87C4), skyBottom = Color(0xFFCAE3F2),
        sun = Color(0xFFFFE6A1), sunGlow = Color(0x55FFE6A1),
        ground = Color(0xFF3A8347), groundShade = Color(0xFF2A6535),
        hill = Color(0xFF548B5A), hillShade = Color(0xFF3E6D47),
        fog = Color(0xFFB6D6E7),
        asphaltA = Color(0xFF363636), asphaltB = Color(0xFF3E3E3E), asphaltEdge = Color(0xFF2A2A2A),
        shoulder = Color(0xFF9CA78B), shoulderEdge = Color(0xFF7A8570),
        curbA = Color(0xFFF2F2F2), curbB = Color(0xFFE53935),
        line = Color(0xFFE8E8E8),
        treeTrunk = Color(0xFF684329),
        treeLeaf1 = Color(0xFF174D29), treeLeaf2 = Color(0xFF23743A), treeLeaf3 = Color(0xFF368B43),
        rockColor = Color(0xFF6E6E68),
        nightSky = false
    )
    Environment.DESERT -> EnvColors(
        skyTop = Color(0xFFDE8030), skyBottom = Color(0xFFFFD4A0),
        sun = Color(0xFFFFF0C0), sunGlow = Color(0x66FFCC66),
        ground = Color(0xFFD6A04D), groundShade = Color(0xFFB8863C),
        hill = Color(0xFFB97835), hillShade = Color(0xFF9A6127),
        fog = Color(0xFFF0C48C),
        asphaltA = Color(0xFF50463A), asphaltB = Color(0xFF5A5044), asphaltEdge = Color(0xFF3F362B),
        shoulder = Color(0xFFB58B58), shoulderEdge = Color(0xFF966F44),
        curbA = Color(0xFFF2F2F2), curbB = Color(0xFFFF9800),
        line = Color(0xFFFFF8E1),
        treeTrunk = Color(0xFF397B39),
        treeLeaf1 = Color(0xFF4E9A4E), treeLeaf2 = Color(0xFF3D803D), treeLeaf3 = Color(0xFF2F6A2F),
        rockColor = Color(0xFFB58B6A),
        nightSky = false
    )
    Environment.SNOW -> EnvColors(
        skyTop = Color(0xFF6B97C4), skyBottom = Color(0xFFD9EAF5),
        sun = Color(0xFFFFF6DA), sunGlow = Color(0x40FFF6DA),
        ground = Color(0xFFE7F2F7), groundShade = Color(0xFFCBDCE6),
        hill = Color(0xFFEAF5FA), hillShade = Color(0xFFB6CCDA),
        fog = Color(0xFFD5E5EF),
        asphaltA = Color(0xFF4E5864), asphaltB = Color(0xFF586470), asphaltEdge = Color(0xFF3C4450),
        shoulder = Color(0xFFC8D6DE), shoulderEdge = Color(0xFFA8BAC8),
        curbA = Color(0xFFFFFFFF), curbB = Color(0xFFB0C4D6),
        line = Color(0xFFEEF6FB),
        treeTrunk = Color(0xFF594735),
        treeLeaf1 = Color(0xFF285A49), treeLeaf2 = Color(0xFF356B56), treeLeaf3 = Color(0xFF4A7F66),
        rockColor = Color(0xFF829CB0),
        nightSky = false
    )
    Environment.CITY -> EnvColors(
        skyTop = Color(0xFF040814), skyBottom = Color(0xFF1F2044),
        sun = Color(0xFFE5E8FF), sunGlow = Color(0x40E5E8FF),
        ground = Color(0xFF252735), groundShade = Color(0xFF1A1C28),
        hill = Color(0xFF252C49), hillShade = Color(0xFF15182C),
        fog = Color(0xFF1A1B3A),
        asphaltA = Color(0xFF252936), asphaltB = Color(0xFF2E3243), asphaltEdge = Color(0xFF181B25),
        shoulder = Color(0xFF3A3D4F), shoulderEdge = Color(0xFF2A2C3A),
        curbA = Color(0xFFE94560), curbB = Color(0xFFE94560),
        line = Color(0xFF00E5FF),
        treeTrunk = Color(0xFF303545),
        treeLeaf1 = Color(0xFF1A3A2A), treeLeaf2 = Color(0xFF254A32), treeLeaf3 = Color(0xFF326038),
        rockColor = Color(0xFF4A5060),
        nightSky = true
    )
    Environment.COUNTRY -> EnvColors(
        skyTop = Color(0xFF4A8FC7), skyBottom = Color(0xFFB5DDF0),
        sun = Color(0xFFFFE6A1), sunGlow = Color(0x55FFE6A1),
        ground = Color(0xFF66A94D), groundShade = Color(0xFF4C8F3A),
        hill = Color(0xFF478E43), hillShade = Color(0xFF326B32),
        fog = Color(0xFFAED6E8),
        asphaltA = Color(0xFF363636), asphaltB = Color(0xFF3E3E3E), asphaltEdge = Color(0xFF2A2A2A),
        shoulder = Color(0xFFA8C290), shoulderEdge = Color(0xFF899E74),
        curbA = Color(0xFFF2F2F2), curbB = Color(0xFFE53935),
        line = Color(0xFFE8E8E8),
        treeTrunk = Color(0xFF684329),
        treeLeaf1 = Color(0xFF1E5A2A), treeLeaf2 = Color(0xFF2E7A38), treeLeaf3 = Color(0xFF459A4A),
        rockColor = Color(0xFF6E6E68),
        nightSky = false
    )
    Environment.VOLCANO -> EnvColors(
        skyTop = Color(0xFF0A0404), skyBottom = Color(0xFF4A1A0E),
        sun = Color(0xFFFF9966), sunGlow = Color(0x40FF5722),
        ground = Color(0xFF292020), groundShade = Color(0xFF1A1212),
        hill = Color(0xFF1A1010), hillShade = Color(0xFF0F0808),
        fog = Color(0xFF3A1810),
        asphaltA = Color(0xFF242020), asphaltB = Color(0xFF2E2828), asphaltEdge = Color(0xFF151010),
        shoulder = Color(0xFF3A2828), shoulderEdge = Color(0xFF221414),
        curbA = Color(0xFFFF5722), curbB = Color(0xFFFF9800),
        line = Color(0xFFFFD54F),
        treeTrunk = Color(0xFF2A1010),
        treeLeaf1 = Color(0xFF1A0808), treeLeaf2 = Color(0xFF261010), treeLeaf3 = Color(0xFF361815),
        rockColor = Color(0xFF3A2020),
        nightSky = true
    )
}

private fun DrawScope.drawQuad(
    x1: Float, y1: Float, x2: Float, y2: Float,
    x3: Float, y3: Float, x4: Float, y4: Float,
    color: Color
) {
    val path = Path().apply {
        moveTo(x1, y1); lineTo(x2, y2); lineTo(x3, y3); lineTo(x4, y4); close()
    }
    drawPath(path, color)
}

private fun DrawScope.drawShadowEllipse(
    cx: Float, cy: Float, rx: Float, ry: Float,
    alpha: Float = 0.35f
) {
    drawOval(
        Color.Black.copy(alpha = alpha),
        topLeft = Offset(cx - rx, cy - ry * 0.5f),
        size = Size(rx * 2f, ry)
    )
}

// ---------- ДЕТАЛИ ОБЪЕКТОВ ----------

private fun DrawScope.drawPine(
    x: Float, y: Float, size: Float, c: EnvColors, snow: Boolean
) {
    // Тень
    drawShadowEllipse(x, y, size * 0.55f, size * 0.18f, 0.3f)
    // Ствол
    drawRect(c.treeTrunk,
        topLeft = Offset(x - size * 0.07f, y - size * 0.9f),
        size = Size(size * 0.14f, size * 0.9f))
    // Три яруса
    val layers = if (snow) 4 else 3
    for (layer in 0 until layers) {
        val ly = y - size * (0.85f + layer * 0.42f)
        val r = size * (0.75f - layer * 0.14f)
        val leaf = when (layer) {
            0 -> c.treeLeaf3
            1 -> c.treeLeaf2
            else -> c.treeLeaf1
        }
        val pine = Path().apply {
            moveTo(x, ly - r * 1.4f)
            lineTo(x - r, ly + r * 0.6f)
            lineTo(x + r, ly + r * 0.6f)
            close()
        }
        drawPath(pine, leaf)
        if (snow) {
            // Снежная шапка
            val snowPath = Path().apply {
                moveTo(x, ly - r * 1.4f)
                lineTo(x - r * 0.5f, ly - r * 0.4f)
                lineTo(x + r * 0.5f, ly - r * 0.4f)
                close()
            }
            drawPath(snowPath, Color.White)
        }
    }
}

private fun DrawScope.drawOak(
    x: Float, y: Float, size: Float, c: EnvColors, rnd: Random
) {
    drawShadowEllipse(x, y, size * 0.7f, size * 0.2f, 0.3f)
    drawRect(c.treeTrunk,
        topLeft = Offset(x - size * 0.1f, y - size * 1.0f),
        size = Size(size * 0.2f, size * 1.0f))
    // Крона из 3-4 кругов
    drawCircle(c.treeLeaf1, size * 0.65f, Offset(x, y - size * 1.8f))
    drawCircle(c.treeLeaf2, size * 0.55f, Offset(x - size * 0.3f, y - size * 1.95f))
    drawCircle(c.treeLeaf2, size * 0.5f, Offset(x + size * 0.32f, y - size * 1.9f))
    drawCircle(c.treeLeaf3, size * 0.38f, Offset(x - size * 0.1f, y - size * 2.15f))
}

private fun DrawScope.drawBush(
    x: Float, y: Float, size: Float, c: EnvColors
) {
    drawShadowEllipse(x, y, size * 0.55f, size * 0.16f, 0.25f)
    drawCircle(c.treeLeaf1, size * 0.5f, Offset(x, y - size * 0.4f))
    drawCircle(c.treeLeaf2, size * 0.4f, Offset(x - size * 0.3f, y - size * 0.5f))
    drawCircle(c.treeLeaf3, size * 0.35f, Offset(x + size * 0.28f, y - size * 0.45f))
}

private fun DrawScope.drawRock(
    x: Float, y: Float, size: Float, color: Color, snow: Boolean
) {
    drawShadowEllipse(x, y, size * 0.55f, size * 0.15f, 0.3f)
    drawOval(color,
        topLeft = Offset(x - size * 0.5f, y - size * 0.55f),
        size = Size(size, size * 0.55f))
    if (snow) {
        drawOval(Color.White,
            topLeft = Offset(x - size * 0.42f, y - size * 0.55f),
            size = Size(size * 0.7f, size * 0.25f))
    } else {
        drawOval(Color.Black.copy(alpha = 0.18f),
            topLeft = Offset(x - size * 0.25f, y - size * 0.2f),
            size = Size(size * 0.5f, size * 0.12f))
    }
}

private fun DrawScope.drawCactus(
    x: Float, y: Float, size: Float, c: EnvColors, variant: Int
) {
    drawShadowEllipse(x, y, size * 0.5f, size * 0.16f, 0.3f)
    val col = c.treeLeaf1
    val lighter = c.treeLeaf2

    // Центральный ствол
    drawRect(col,
        topLeft = Offset(x - size * 0.13f, y - size * 2.0f),
        size = Size(size * 0.26f, size * 2.0f))
    // Светлая полоса (объём)
    drawRect(lighter,
        topLeft = Offset(x - size * 0.06f, y - size * 1.9f),
        size = Size(size * 0.08f, size * 1.8f))

    when (variant) {
        0 -> {
            // Одна "рука" слева
            drawRect(col,
                topLeft = Offset(x - size * 0.55f, y - size * 1.4f),
                size = Size(size * 0.42f, size * 0.22f))
            drawRect(col,
                topLeft = Offset(x - size * 0.55f, y - size * 1.4f),
                size = Size(size * 0.18f, size * 0.8f))
        }
        1 -> {
            // Две "руки" по бокам
            drawRect(col,
                topLeft = Offset(x - size * 0.55f, y - size * 1.4f),
                size = Size(size * 0.4f, size * 0.22f))
            drawRect(col,
                topLeft = Offset(x - size * 0.55f, y - size * 1.4f),
                size = Size(size * 0.18f, size * 0.8f))
            drawRect(col,
                topLeft = Offset(x + size * 0.28f, y - size * 1.7f),
                size = Size(size * 0.4f, size * 0.22f))
            drawRect(col,
                topLeft = Offset(x + size * 0.5f, y - size * 1.7f),
                size = Size(size * 0.18f, size * 0.7f))
        }
        else -> {
            // Просто торчок
            drawCircle(lighter, size * 0.15f, Offset(x, y - size * 2.05f))
        }
    }
}

private fun DrawScope.drawBuilding(
    x: Float, y: Float, size: Float, c: EnvColors, rnd: Random
) {
    val height = size * (2.5f + rnd.nextFloat() * 2.0f)
    val width = size * (1.1f + rnd.nextFloat() * 0.5f)
    val bodyColor = when (rnd.nextInt(3)) {
        0 -> Color(0xFF343B55)
        1 -> Color(0xFF3B3145)
        else -> Color(0xFF2E3644)
    }

    drawShadowEllipse(x, y, width * 0.7f, size * 0.2f, 0.4f)

    drawRect(bodyColor,
        topLeft = Offset(x - width / 2f, y - height),
        size = Size(width, height))

    // Крыша-акцент
    drawRect(Color(0xFF20232E),
        topLeft = Offset(x - width / 2f, y - height),
        size = Size(width, size * 0.15f))

    // Окна — сетка
    val cols = 2 + rnd.nextInt(2)
    val rows = 3 + rnd.nextInt(3)
    val winW = width / (cols + 1) * 0.6f
    val winH = size * 0.16f
    val winColors = arrayOf(
        Color(0xFFFFD66B), Color(0xFFFFD66B),
        Color(0xFF7FD8FF), Color(0xFFFF9ECF),
        Color(0xFF8CFFB0)
    )

    for (row in 0 until rows) {
        for (col in 0 until cols) {
            val lit = rnd.nextFloat() > 0.35f
            val wc = if (lit) winColors[rnd.nextInt(winColors.size)] else Color(0xFF1B2030)
            drawRect(wc,
                topLeft = Offset(
                    x - width / 2f + (width / (cols + 1f)) * (col + 0.7f),
                    y - height + size * 0.4f + row * (winH + size * 0.18f)
                ),
                size = Size(winW, winH))
        }
    }

    // Иногда неоновая вывеска сверху
    if (rnd.nextFloat() < 0.4f) {
        val neon = when (rnd.nextInt(4)) {
            0 -> Color(0xFFFF3E6C)
            1 -> Color(0xFF00E5FF)
            2 -> Color(0xFFFFD54F)
            else -> Color(0xFF9D7BFF)
        }
        drawRect(neon,
            topLeft = Offset(x - width * 0.35f, y - height + size * 0.05f),
            size = Size(width * 0.7f, size * 0.08f))
    }
}

private fun DrawScope.drawLamp(
    x: Float, y: Float, size: Float, side: Float
) {
    val poleH = size * 2.6f
    drawRect(Color(0xFF44444A),
        topLeft = Offset(x + side * size * 0.2f - size * 0.05f, y - poleH),
        size = Size(size * 0.1f, poleH))
    // Рожок в сторону дороги
    val lampX = x + side * size * 0.2f - side * size * 0.35f
    drawRect(Color(0xFF44444A),
        topLeft = Offset(minOf(lampX, x + side * size * 0.2f), y - poleH),
        size = Size(size * 0.35f, size * 0.08f))
    // Светящийся круг
    drawCircle(Color(0x44FFE7A0), size * 0.4f, Offset(lampX, y - poleH - size * 0.1f))
    drawCircle(Color(0xFFFFE7A0), size * 0.16f, Offset(lampX, y - poleH - size * 0.1f))
}

private fun DrawScope.drawRoadSign(
    x: Float, y: Float, size: Float, rnd: Random
) {
    drawRect(Color(0xFF888888),
        topLeft = Offset(x - size * 0.04f, y - size * 1.4f),
        size = Size(size * 0.08f, size * 1.4f))

    when (rnd.nextInt(3)) {
        0 -> {
            // Треугольник «Осторожно»
            val p = Path().apply {
                moveTo(x, y - size * 2.0f)
                lineTo(x - size * 0.5f, y - size * 1.4f)
                lineTo(x + size * 0.5f, y - size * 1.4f)
                close()
            }
            drawPath(p, Color(0xFFFFD54F))
            drawPath(p, Color(0xFF222222), style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.5f))
        }
        1 -> {
            // Круг ограничения
            drawCircle(Color(0xFFE53935), size * 0.4f, Offset(x, y - size * 1.7f))
            drawCircle(Color.White, size * 0.32f, Offset(x, y - size * 1.7f))
            drawRect(Color.Black,
                topLeft = Offset(x - size * 0.18f, y - size * 1.78f),
                size = Size(size * 0.36f, size * 0.08f))
        }
        else -> {
            // Указатель направления
            drawRect(Color(0xFF1E88E5),
                topLeft = Offset(x - size * 0.55f, y - size * 1.85f),
                size = Size(size * 1.1f, size * 0.4f))
            drawRect(Color.White,
                topLeft = Offset(x - size * 0.4f, y - size * 1.72f),
                size = Size(size * 0.7f, size * 0.06f))
        }
    }
}

private fun DrawScope.drawCloud(
    cx: Float, cy: Float, cw: Float, ch: Float, alpha: Float = 0.85f
) {
    val col = Color.White.copy(alpha = alpha)
    drawOval(col,
        topLeft = Offset(cx - cw / 2f, cy - ch / 2f),
        size = Size(cw, ch))
    drawOval(col,
        topLeft = Offset(cx - cw * 0.7f, cy - ch * 0.2f),
        size = Size(cw * 0.7f, ch * 0.7f))
    drawOval(col,
        topLeft = Offset(cx - cw * 0.1f, cy - ch * 0.55f),
        size = Size(cw * 0.7f, ch * 0.85f))
    drawOval(col,
        topLeft = Offset(cx + cw * 0.2f, cy - ch * 0.3f),
        size = Size(cw * 0.55f, ch * 0.55f))
}

// ---------- ОСНОВНАЯ ФУНКЦИЯ ----------

fun DrawScope.drawTrack(
    distance: Float,
    playerOffset: Float,
    trackId: String = "highway"
) {
    val w = size.width
    val h = size.height
    val env = getEnvironment(trackId)
    val c = envColors(env)

    val horizon = h * 0.30f
    val visibleDistance = 850f
    val segments = 120

    // Проекция дороги — интеграл sin(относительного курса)
    val playerHeading = TrackShape.headingAt(distance, trackId)
    val curveSteps = 120
    val aheadStep = visibleDistance / curveSteps
    val curveOffsets = FloatArray(curveSteps + 1)
    var acc = 0f
    for (i in 1..curveSteps) {
        val aheadMid = (i - 0.5f) * aheadStep
        val relHeading = TrackShape.headingAt(distance + aheadMid, trackId) - playerHeading
        acc += sin(relHeading) * aheadStep
        curveOffsets[i] = acc
    }
    fun curveAt(ahead: Float): Float {
        val pos = (ahead / aheadStep).coerceIn(0f, curveSteps.toFloat())
        val i0 = pos.toInt().coerceIn(0, curveSteps - 1)
        val frac = pos - i0
        return curveOffsets[i0] * (1f - frac) + curveOffsets[i0 + 1] * frac
    }

    // ================= НЕБО =================
    drawRect(
        brush = Brush.verticalGradient(listOf(c.skyTop, c.skyBottom), 0f, horizon),
        size = Size(w, horizon)
    )

    // Луна/солнце
    val sunX = w * 0.78f
    val sunY = horizon * 0.38f
    drawCircle(c.sunGlow, 80f, Offset(sunX, sunY))
    drawCircle(c.sunGlow, 45f, Offset(sunX, sunY))
    drawCircle(c.sun, 26f, Offset(sunX, sunY))

    // Звёзды ночью
    if (c.nightSky) {
        val starsRnd = Random(42)
        for (i in 0 until 40) {
            val sx = starsRnd.nextFloat() * w
            val sy = starsRnd.nextFloat() * (horizon * 0.85f)
            val r = 0.5f + starsRnd.nextFloat() * 1.5f
            drawCircle(Color.White.copy(alpha = 0.4f + starsRnd.nextFloat() * 0.5f), r, Offset(sx, sy))
        }
    }

    // Облака (не для вулкана и пустыни)
    if (env != Environment.VOLCANO) {
        val cloudsAlpha = if (c.nightSky) 0.25f else 0.85f
        // Облака плывут со временем — медленная анимация
        val cloudShift = (distance * 0.02f) % (w * 2f)
        drawCloud(w * 0.15f - cloudShift, horizon * 0.35f, 150f, 60f, cloudsAlpha)
        drawCloud(w * 0.55f - cloudShift * 0.7f, horizon * 0.5f, 200f, 70f, cloudsAlpha * 0.9f)
        drawCloud(w * 0.9f - cloudShift * 0.5f, horizon * 0.28f, 120f, 50f, cloudsAlpha)
        drawCloud(w * 1.4f - cloudShift, horizon * 0.55f, 180f, 65f, cloudsAlpha * 0.8f)
    }

    // ================= ЗЕМЛЯ =================
    drawRect(c.ground, topLeft = Offset(0f, horizon), size = Size(w, h - horizon))

    // Полосы-текстура земли
    val groundH = h - horizon
    for (i in 0..5) {
        val y = horizon + groundH * (i / 6f)
        if (i % 2 == 0) {
            drawRect(c.groundShade.copy(alpha = 0.25f),
                topLeft = Offset(0f, y), size = Size(w, groundH / 6f))
        }
    }

    // ================= ДАЛЬНИЙ ПЕЙЗАЖ =================
    // Холмы
    drawOval(c.hill, topLeft = Offset(-w * 0.25f, horizon - 65f), size = Size(w * 0.75f, 130f))
    drawOval(c.hillShade, topLeft = Offset(-w * 0.25f, horizon - 30f), size = Size(w * 0.75f, 65f))
    drawOval(c.hill, topLeft = Offset(w * 0.45f, horizon - 75f), size = Size(w * 0.85f, 145f))
    drawOval(c.hillShade, topLeft = Offset(w * 0.45f, horizon - 35f), size = Size(w * 0.85f, 75f))

    // Снежные горы
    if (env == Environment.SNOW) {
        for (i in 0..4) {
            val x = w * (0.08f + i * 0.22f)
            val peakH = 100f + (i % 2) * 35f
            val peak = Path().apply {
                moveTo(x - 100f, horizon + 15f)
                lineTo(x, horizon - peakH)
                lineTo(x + 100f, horizon + 15f)
                close()
            }
            drawPath(peak, Color(0xFF829CB0))
            // Тень на одной стороне
            val shade = Path().apply {
                moveTo(x, horizon - peakH)
                lineTo(x + 100f, horizon + 15f)
                lineTo(x + 30f, horizon + 15f)
                close()
            }
            drawPath(shade, Color(0xFF5F7790))
            // Снежная шапка
            drawCircle(Color.White, 30f, Offset(x, horizon - peakH + 12f))
        }
    }

    // Вулканы
    if (env == Environment.VOLCANO) {
        for (i in 0..3) {
            val x = w * (0.2f + i * 0.22f)
            val peakTop = horizon - 130f - (i % 2) * 30f
            val mountain = Path().apply {
                moveTo(x - 150f, horizon + 10f)
                lineTo(x - 80f, horizon - 90f)
                lineTo(x, peakTop)
                lineTo(x + 80f, horizon - 90f)
                lineTo(x + 150f, horizon + 10f)
                close()
            }
            drawPath(mountain, Color(0xFF1A1010))
            // Лавовые полосы
            drawCircle(Color(0xFFFF5722), 6f, Offset(x, peakTop + 3f))
            drawCircle(Color(0x33FF5722), 25f, Offset(x, peakTop + 3f))
            // Дым
            for (d in 0..3) {
                val dy = d * 22f
                val dalpha = 0.35f - d * 0.08f
                drawCircle(Color(0xFF4A2A1A).copy(alpha = dalpha),
                    30f + d * 8f,
                    Offset(x + sin(d * 0.7f) * 15f, peakTop - 15f - dy))
            }
        }
    }

    // ================= ГЕОМЕТРИЯ ДОРОГИ =================
    fun roadWidth(p: Float): Float {
        val farW = w * 0.045f
        val nearW = w * 0.58f
        return farW + (nearW - farW) * (p * p)
    }
    fun screenY(p: Float): Float = horizon + (h - horizon) * p
    fun perspective(p: Float): Float = p * p * (3f - 2f * p)
    fun roadCenterAt(p: Float): Float {
        val ahead = (1f - p) * visibleDistance
        return w / 2f + curveAt(ahead) * 0.45f - playerOffset * 0.45f
    }

    // ================= ДОРОГА =================
    for (i in 0 until segments) {
        val p1 = i / segments.toFloat()
        val p2 = (i + 1) / segments.toFloat()
        val y1 = screenY(p1); val y2 = screenY(p2)
        val c1 = roadCenterAt(p1); val c2 = roadCenterAt(p2)
        val rw1 = roadWidth(p1); val rw2 = roadWidth(p2)

        val worldZ = distance + (1f - p2) * visibleDistance
        val stripe = floor(worldZ / 35f).toInt() % 2 == 0

        // Обочина (шире дороги)
        drawQuad(
            c1 - rw1 * 0.68f, y1, c1 + rw1 * 0.68f, y1,
            c2 + rw2 * 0.68f, y2, c2 - rw2 * 0.68f, y2,
            if (stripe) c.shoulder else c.shoulderEdge
        )
        // Асфальт
        drawQuad(
            c1 - rw1 / 2f, y1, c1 + rw1 / 2f, y1,
            c2 + rw2 / 2f, y2, c2 - rw2 / 2f, y2,
            if (stripe) c.asphaltA else c.asphaltB
        )
        // Тёмная кромка асфальта (глубина)
        drawQuad(
            c1 - rw1 / 2f, y1, c1 - rw1 / 2f + rw1 * 0.04f, y1,
            c2 - rw2 / 2f + rw2 * 0.04f, y2, c2 - rw2 / 2f, y2,
            c.asphaltEdge
        )
        drawQuad(
            c1 + rw1 / 2f - rw1 * 0.04f, y1, c1 + rw1 / 2f, y1,
            c2 + rw2 / 2f, y2, c2 + rw2 / 2f - rw2 * 0.04f, y2,
            c.asphaltEdge
        )

        // Бордюры
        val curb = if (stripe) c.curbA else c.curbB
        drawQuad(
            c1 - rw1 / 2f - rw1 * 0.055f, y1, c1 - rw1 / 2f, y1,
            c2 - rw2 / 2f, y2, c2 - rw2 / 2f - rw2 * 0.055f, y2, curb
        )
        drawQuad(
            c1 + rw1 / 2f, y1, c1 + rw1 / 2f + rw1 * 0.055f, y1,
            c2 + rw2 / 2f + rw2 * 0.055f, y2, c2 + rw2 / 2f, y2, curb
        )

        // Сплошные белые линии по краям
        drawQuad(
            c1 - rw1 / 2f + rw1 * 0.02f, y1, c1 - rw1 / 2f + rw1 * 0.05f, y1,
            c2 - rw2 / 2f + rw2 * 0.05f, y2, c2 - rw2 / 2f + rw2 * 0.02f, y2,
            Color(0xCCFFFFFF)
        )
        drawQuad(
            c1 + rw1 / 2f - rw1 * 0.05f, y1, c1 + rw1 / 2f - rw1 * 0.02f, y1,
            c2 + rw2 / 2f - rw2 * 0.02f, y2, c2 + rw2 / 2f - rw2 * 0.05f, y2,
            Color(0xCCFFFFFF)
        )

        // Центральная прерывистая
        if (floor(worldZ / 65f).toInt() % 2 == 0) {
            val line1 = 1f + p1 * 3f
            val line2 = 1f + p2 * 3f
            drawQuad(
                c1 - line1 / 2f, y1, c1 + line1 / 2f, y1,
                c2 + line2 / 2f, y2, c2 - line2 / 2f, y2, c.line
            )
        }
    }

    // Блики на асфальте (мокрый эффект для ночного города)
    if (env == Environment.CITY) {
        val wet = Random(999)
        for (k in 0 until 6) {
            val py = horizon + (h - horizon) * (0.5f + wet.nextFloat() * 0.5f)
            val px = w / 2f + (wet.nextFloat() - 0.5f) * w * 0.45f
            drawOval(Color(0x2200E5FF),
                topLeft = Offset(px - 30f, py - 6f),
                size = Size(60f, 12f))
        }
    }

    // ================= ОБЪЕКТЫ ОБОЧИНЫ =================
    val spacing = if (env == Environment.CITY) 65f else 42f
    val first = floor(distance / spacing).toInt() - 2
    val last = floor((distance + visibleDistance) / spacing).toInt() + 1

    for (index in last downTo first) {
        val z = index * spacing
        val p = 1f - (z - distance) / visibleDistance
        if (p !in 0f..1f) continue
        val t = perspective(p)
        val center = roadCenterAt(p)
        val rw = roadWidth(p)
        val y = screenY(p)
        val objectSize = 5f + t * 38f

        val rnd = Random(index.toLong() * 2654435761L)

        // Столбики-отражатели (каждый второй)
        if (index % 2 == 0 && p > 0.2f) {
            for (side in listOf(-1f, 1f)) {
                val sx = center + side * (rw / 2f + rw * 0.08f)
                drawRect(Color(0xFFE0E0E0),
                    topLeft = Offset(sx - objectSize * 0.05f, y - objectSize * 0.7f),
                    size = Size(objectSize * 0.1f, objectSize * 0.7f))
                drawCircle(Color(0xFFE53935), objectSize * 0.07f,
                    Offset(sx, y - objectSize * 0.6f))
            }
        }

        // Знаки дорожные (редко)
        if (index % 11 == 0 && p > 0.3f) {
            val side = if (rnd.nextBoolean()) -1f else 1f
            val signX = center + side * (rw / 2f + objectSize * 2.0f)
            drawRoadSign(signX, y, objectSize, rnd)
        }

        // Деревья/камни/кусты с каждой стороны
        for (side in listOf(-1f, 1f)) {
            val x = center + side * (rw / 2f + objectSize * 1.55f)

            when (env) {
                Environment.FOREST, Environment.COUNTRY -> {
                    val variant = rnd.nextInt(5)
                    when (variant) {
                        0, 1 -> drawPine(x, y, objectSize, c, snow = false)
                        2 -> drawOak(x, y, objectSize, c, rnd)
                        3 -> drawBush(x, y, objectSize * 0.7f, c)
                        else -> {
                            // Камни + трава
                            drawRock(x, y, objectSize * 0.6f, c.rockColor, snow = false)
                            if (rnd.nextFloat() < 0.6f) {
                                // Пучок травы
                                for (g in 0..3) {
                                    val gx = x + (g - 1.5f) * objectSize * 0.15f
                                    drawLine(
                                        c.treeLeaf2,
                                        Offset(gx, y),
                                        Offset(gx + side * 2f, y - objectSize * 0.35f),
                                        strokeWidth = 1f
                                    )
                                }
                            }
                        }
                    }
                }

                Environment.SNOW -> {
                    val variant = rnd.nextInt(5)
                    when (variant) {
                        0, 1, 2 -> drawPine(x, y, objectSize, c, snow = true)
                        3 -> drawRock(x, y, objectSize * 0.7f, c.rockColor, snow = true)
                        else -> {
                            // Сугроб
                            drawOval(Color.White,
                                topLeft = Offset(x - objectSize * 0.9f, y - objectSize * 0.35f),
                                size = Size(objectSize * 1.8f, objectSize * 0.5f))
                        }
                    }
                }

                Environment.DESERT -> {
                    val variant = rnd.nextInt(5)
                    when (variant) {
                        0, 1 -> drawCactus(x, y, objectSize, c, rnd.nextInt(3))
                        2 -> drawRock(x, y, objectSize * 0.7f, c.rockColor, snow = false)
                        3 -> drawBush(x, y, objectSize * 0.6f, c) // маленький кустик
                        else -> {
                            // Песчаный бугор
                            drawOval(c.groundShade,
                                topLeft = Offset(x - objectSize * 0.8f, y - objectSize * 0.2f),
                                size = Size(objectSize * 1.6f, objectSize * 0.35f))
                        }
                    }
                }

                Environment.CITY -> {
                    if (index % 2 == 0) {
                        drawBuilding(x, y, objectSize, c, rnd)
                    } else {
                        drawLamp(x, y, objectSize, side)
                    }
                }

                Environment.VOLCANO -> {
                    val variant = rnd.nextInt(4)
                    when (variant) {
                        0 -> {
                            // Обгоревшее дерево
                            drawShadowEllipse(x, y, objectSize * 0.4f, objectSize * 0.15f, 0.35f)
                            drawRect(c.treeTrunk,
                                topLeft = Offset(x - objectSize * 0.08f, y - objectSize * 1.6f),
                                size = Size(objectSize * 0.16f, objectSize * 1.6f))
                            // Пара веток
                            drawLine(c.treeTrunk,
                                Offset(x, y - objectSize * 1.2f),
                                Offset(x - objectSize * 0.4f, y - objectSize * 1.6f),
                                strokeWidth = objectSize * 0.06f)
                            drawLine(c.treeTrunk,
                                Offset(x, y - objectSize * 1.4f),
                                Offset(x + objectSize * 0.35f, y - objectSize * 1.85f),
                                strokeWidth = objectSize * 0.06f)
                        }
                        1 -> drawRock(x, y, objectSize * 0.8f, c.rockColor, snow = false)
                        2 -> {
                            // Лавовая лужа
                            drawOval(Color(0xFFFF5722).copy(alpha = 0.85f),
                                topLeft = Offset(x - objectSize * 1.3f, y - objectSize * 0.2f),
                                size = Size(objectSize * 2.6f, objectSize * 0.4f))
                            drawOval(Color(0xFFFFAA44).copy(alpha = 0.8f),
                                topLeft = Offset(x - objectSize * 0.9f, y - objectSize * 0.12f),
                                size = Size(objectSize * 1.8f, objectSize * 0.24f))
                            // Искры
                            val sparksRnd = Random(index.toLong() * 7919L)
                            for (s in 0..3) {
                                drawCircle(
                                    Color(0xFFFFD54F),
                                    objectSize * (0.05f + sparksRnd.nextFloat() * 0.05f),
                                    Offset(
                                        x + (sparksRnd.nextFloat() - 0.5f) * objectSize * 1.5f,
                                        y - objectSize * (0.3f + sparksRnd.nextFloat() * 0.5f)
                                    )
                                )
                            }
                        }
                        else -> {
                            // Пепельный куст
                            drawCircle(Color(0xFF2A1A1A), objectSize * 0.5f,
                                Offset(x, y - objectSize * 0.3f))
                            drawCircle(Color(0xFF3A2020), objectSize * 0.35f,
                                Offset(x - objectSize * 0.25f, y - objectSize * 0.45f))
                        }
                    }
                }
            }
        }
    }

    // ================= КОНУСЫ НА ДОРОГЕ =================
    if (env != Environment.CITY) {
        val coneSpacing = 220f
        val coneFirst = floor(distance / coneSpacing).toInt() - 1
        val coneLast = floor((distance + visibleDistance) / coneSpacing).toInt() + 1
        for (index in coneLast downTo coneFirst) {
            val z = index * coneSpacing + 110f
            val p = 1f - (z - distance) / visibleDistance
            if (p !in 0.25f..1f) continue
            val t = perspective(p)
            val center = roadCenterAt(p)
            val rw = roadWidth(p)
            val y = screenY(p)
            val side = if (index % 2 == 0) -1f else 1f
            val x = center + side * (rw * 0.38f)
            val coneSize = 3f + t * 11f

            // Тень под конусом
            drawOval(Color.Black.copy(alpha = 0.3f),
                topLeft = Offset(x - coneSize * 0.5f, y - coneSize * 0.15f),
                size = Size(coneSize, coneSize * 0.3f))

            val cone = Path().apply {
                moveTo(x, y - coneSize * 2f)
                lineTo(x - coneSize * 0.6f, y)
                lineTo(x + coneSize * 0.6f, y)
                close()
            }
            drawPath(cone, Color(0xFFFF6600))
            // Вторая половина конуса — темнее
            val coneShade = Path().apply {
                moveTo(x, y - coneSize * 2f)
                lineTo(x + coneSize * 0.6f, y)
                lineTo(x, y)
                close()
            }
            drawPath(coneShade, Color(0xFFB34700))
            // Белая полоса
            drawRect(Color.White,
                topLeft = Offset(x - coneSize * 0.35f, y - coneSize * 1.1f),
                size = Size(coneSize * 0.7f, coneSize * 0.3f))
        }
    }

    // ================= ТУМАН У ГОРИЗОНТА =================
    drawRect(
        brush = Brush.verticalGradient(
            listOf(c.fog.copy(alpha = 0.85f), c.fog.copy(alpha = 0f)),
            horizon, horizon + (h - horizon) * 0.22f
        ),
        topLeft = Offset(0f, horizon),
        size = Size(w, (h - horizon) * 0.22f)
    )
}