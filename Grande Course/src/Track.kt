package racing

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import kotlin.math.floor
import kotlin.math.sin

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
    val hill: Color, val fog: Color,
    val asphaltA: Color, val asphaltB: Color,
    val shoulder: Color,
    val curbA: Color, val curbB: Color,
    val line: Color
)

private fun envColors(env: Environment): EnvColors = when (env) {
    Environment.FOREST -> EnvColors(
        skyTop = Color(0xFF3B87C4), skyBottom = Color(0xFFCAE3F2),
        sun = Color(0xFFFFE6A1), sunGlow = Color(0x33FFE6A1),
        ground = Color(0xFF3A8347), groundShade = Color(0xFF2A6535),
        hill = Color(0xFF548B5A), fog = Color(0xFFB6D6E7),
        asphaltA = Color(0xFF363636), asphaltB = Color(0xFF404040),
        shoulder = Color(0xFF9CA78B),
        curbA = Color(0xFFF2F2F2), curbB = Color(0xFFE53935),
        line = Color(0xFFE8E8E8)
    )
    Environment.DESERT -> EnvColors(
        skyTop = Color(0xFFDE8030), skyBottom = Color(0xFFFFD4A0),
        sun = Color(0xFFFFF0C0), sunGlow = Color(0x40FFCC66),
        ground = Color(0xFFD6A04D), groundShade = Color(0xFFB8863C),
        hill = Color(0xFFB97835), fog = Color(0xFFF0C48C),
        asphaltA = Color(0xFF50463A), asphaltB = Color(0xFF5A5044),
        shoulder = Color(0xFFB58B58),
        curbA = Color(0xFFF2F2F2), curbB = Color(0xFFFF9800),
        line = Color(0xFFFFF8E1)
    )
    Environment.SNOW -> EnvColors(
        skyTop = Color(0xFF6B97C4), skyBottom = Color(0xFFD9EAF5),
        sun = Color(0xFFFFF6DA), sunGlow = Color(0x30FFF6DA),
        ground = Color(0xFFE7F2F7), groundShade = Color(0xFFCBDCE6),
        hill = Color(0xFFEAF5FA), fog = Color(0xFFD5E5EF),
        asphaltA = Color(0xFF4E5864), asphaltB = Color(0xFF586470),
        shoulder = Color(0xFFC8D6DE),
        curbA = Color(0xFFFFFFFF), curbB = Color(0xFFB0C4D6),
        line = Color(0xFFEEF6FB)
    )
    Environment.CITY -> EnvColors(
        skyTop = Color(0xFF040814), skyBottom = Color(0xFF1F2044),
        sun = Color(0xFFE5E8FF), sunGlow = Color(0x30E5E8FF),
        ground = Color(0xFF252735), groundShade = Color(0xFF1A1C28),
        hill = Color(0xFF252C49), fog = Color(0xFF1A1B3A),
        asphaltA = Color(0xFF252936), asphaltB = Color(0xFF2E3243),
        shoulder = Color(0xFF3A3D4F),
        curbA = Color(0xFFE94560), curbB = Color(0xFFE94560),
        line = Color(0xFF00E5FF)
    )
    Environment.COUNTRY -> EnvColors(
        skyTop = Color(0xFF4A8FC7), skyBottom = Color(0xFFB5DDF0),
        sun = Color(0xFFFFE6A1), sunGlow = Color(0x33FFE6A1),
        ground = Color(0xFF66A94D), groundShade = Color(0xFF4C8F3A),
        hill = Color(0xFF478E43), fog = Color(0xFFAED6E8),
        asphaltA = Color(0xFF363636), asphaltB = Color(0xFF404040),
        shoulder = Color(0xFFA8C290),
        curbA = Color(0xFFF2F2F2), curbB = Color(0xFFE53935),
        line = Color(0xFFE8E8E8)
    )
    Environment.VOLCANO -> EnvColors(
        skyTop = Color(0xFF0A0404), skyBottom = Color(0xFF4A1A0E),
        sun = Color(0xFFFF9966), sunGlow = Color(0x30FF5722),
        ground = Color(0xFF292020), groundShade = Color(0xFF1A1212),
        hill = Color(0xFF1A1010), fog = Color(0xFF3A1810),
        asphaltA = Color(0xFF242020), asphaltB = Color(0xFF2E2828),
        shoulder = Color(0xFF3A2828),
        curbA = Color(0xFFFF5722), curbB = Color(0xFFFF9800),
        line = Color(0xFFFFD54F)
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

    drawRect(
        brush = Brush.verticalGradient(listOf(c.skyTop, c.skyBottom), 0f, horizon),
        size = Size(w, horizon)
    )

    val sunX = w * 0.78f
    val sunY = horizon * 0.38f
    drawCircle(c.sunGlow, 55f, Offset(sunX, sunY))
    drawCircle(c.sun, 26f, Offset(sunX, sunY))

    drawRect(c.ground, topLeft = Offset(0f, horizon), size = Size(w, h - horizon))
    val groundH = h - horizon
    for (i in 0..5) {
        val y = horizon + groundH * (i / 6f)
        if (i % 2 == 0) {
            drawRect(c.groundShade.copy(alpha = 0.25f),
                topLeft = Offset(0f, y), size = Size(w, groundH / 6f))
        }
    }

    drawOval(c.hill, topLeft = Offset(-w * 0.25f, horizon - 65f), size = Size(w * 0.75f, 130f))
    drawOval(c.hill, topLeft = Offset(w * 0.45f, horizon - 75f), size = Size(w * 0.85f, 145f))

    if (env == Environment.SNOW) {
        for (i in 0..4) {
            val x = w * (0.08f + i * 0.22f)
            val peak = Path().apply {
                moveTo(x - 100f, horizon + 15f)
                lineTo(x, horizon - 100f - (i % 2) * 35f)
                lineTo(x + 100f, horizon + 15f)
                close()
            }
            drawPath(peak, Color(0xFF829CB0))
            drawCircle(Color.White, 35f, Offset(x, horizon - 78f - (i % 2) * 35f))
        }
    }
    if (env == Environment.VOLCANO) {
        for (i in 0..3) {
            val x = w * (0.2f + i * 0.22f)
            val mountain = Path().apply {
                moveTo(x - 150f, horizon + 10f)
                lineTo(x - 80f, horizon - 90f)
                lineTo(x, horizon - 130f - (i % 2) * 30f)
                lineTo(x + 80f, horizon - 90f)
                lineTo(x + 150f, horizon + 10f)
                close()
            }
            drawPath(mountain, Color(0xFF1A1010))
            drawCircle(Color(0xFFFF5722), 8f,
                Offset(x, horizon - 130f - (i % 2) * 30f))
            drawCircle(Color(0x33FF5722), 22f,
                Offset(x, horizon - 130f - (i % 2) * 30f))
        }
    }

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

    for (i in 0 until segments) {
        val p1 = i / segments.toFloat()
        val p2 = (i + 1) / segments.toFloat()
        val y1 = screenY(p1); val y2 = screenY(p2)
        val c1 = roadCenterAt(p1); val c2 = roadCenterAt(p2)
        val rw1 = roadWidth(p1); val rw2 = roadWidth(p2)

        val worldZ = distance + (1f - p2) * visibleDistance
        val stripe = floor(worldZ / 35f).toInt() % 2 == 0

        drawQuad(
            c1 - rw1 * 0.68f, y1, c1 + rw1 * 0.68f, y1,
            c2 + rw2 * 0.68f, y2, c2 - rw2 * 0.68f, y2,
            if (stripe) c.shoulder else c.shoulder.copy(alpha = 0.85f)
        )
        drawQuad(
            c1 - rw1 / 2f, y1, c1 + rw1 / 2f, y1,
            c2 + rw2 / 2f, y2, c2 - rw2 / 2f, y2,
            if (stripe) c.asphaltA else c.asphaltB
        )
        val curb = if (stripe) c.curbA else c.curbB
        drawQuad(
            c1 - rw1 / 2f - rw1 * 0.055f, y1, c1 - rw1 / 2f, y1,
            c2 - rw2 / 2f, y2, c2 - rw2 / 2f - rw2 * 0.055f, y2, curb
        )
        drawQuad(
            c1 + rw1 / 2f, y1, c1 + rw1 / 2f + rw1 * 0.055f, y1,
            c2 + rw2 / 2f + rw2 * 0.055f, y2, c2 + rw2 / 2f, y2, curb
        )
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
        if (floor(worldZ / 65f).toInt() % 2 == 0) {
            val line1 = 1f + p1 * 3f
            val line2 = 1f + p2 * 3f
            drawQuad(
                c1 - line1 / 2f, y1, c1 + line1 / 2f, y1,
                c2 + line2 / 2f, y2, c2 - line2 / 2f, y2, c.line
            )
        }
    }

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

        for (side in listOf(-1f, 1f)) {
            val x = center + side * (rw / 2f + objectSize * 1.55f)

            if (index % 2 == 0 && p > 0.2f) {
                drawRect(Color(0xFFE0E0E0),
                    topLeft = Offset(x - side * objectSize * 0.05f, y - objectSize * 0.7f),
                    size = Size(objectSize * 0.1f, objectSize * 0.7f))
                drawCircle(Color(0xFFE53935), objectSize * 0.07f,
                    Offset(x - side * objectSize * 0.05f + objectSize * 0.05f,
                        y - objectSize * 0.6f))
            }

            when (env) {
                Environment.FOREST, Environment.COUNTRY, Environment.SNOW -> {
                    val trunk = if (env == Environment.SNOW) Color(0xFF594735) else Color(0xFF684329)
                    drawRect(trunk,
                        topLeft = Offset(x - objectSize * 0.12f, y - objectSize * 1.3f),
                        size = Size(objectSize * 0.24f, objectSize * 1.3f))
                    if (env == Environment.SNOW) {
                        for (layer in 0..2) {
                            val ly = y - objectSize * (1.2f + layer * 0.45f)
                            val r = objectSize * (0.75f - layer * 0.12f)
                            val pine = Path().apply {
                                moveTo(x, ly - r * 1.5f)
                                lineTo(x - r, ly + r); lineTo(x + r, ly + r); close()
                            }
                            drawPath(pine, Color(0xFF285A49))
                        }
                        drawCircle(Color.White, objectSize * 0.16f,
                            Offset(x, y - objectSize * 2.2f))
                    } else {
                        drawCircle(Color(0xFF174D29), objectSize * 0.72f,
                            Offset(x, y - objectSize * 1.8f))
                        drawCircle(Color(0xFF23743A), objectSize * 0.55f,
                            Offset(x - objectSize * 0.2f, y - objectSize * 2f))
                        drawCircle(Color(0xFF368B43), objectSize * 0.42f,
                            Offset(x + objectSize * 0.2f, y - objectSize * 2.1f))
                    }
                }
                Environment.DESERT -> {
                    drawRect(Color(0xFF397B39),
                        topLeft = Offset(x - objectSize * 0.16f, y - objectSize * 2.1f),
                        size = Size(objectSize * 0.32f, objectSize * 2.1f))
                    drawRect(Color(0xFF397B39),
                        topLeft = Offset(x - objectSize * 0.55f, y - objectSize * 1.5f),
                        size = Size(objectSize * 0.4f, objectSize * 0.25f))
                    drawRect(Color(0xFF397B39),
                        topLeft = Offset(x + objectSize * 0.25f, y - objectSize * 1.7f),
                        size = Size(objectSize * 0.35f, objectSize * 0.25f))
                }
                Environment.CITY -> {
                    val bh = objectSize * (2f + (index % 3) * 0.7f)
                    val bw = objectSize * 1.25f
                    drawRect(Color(0xFF343B55),
                        topLeft = Offset(x - bw / 2f, y - bh), size = Size(bw, bh))
                    for (row in 0..2) for (col in 0..1) {
                        drawRect(Color(0xFFFFD66B),
                            topLeft = Offset(x - bw * 0.3f + col * bw * 0.4f,
                                y - bh + objectSize * (0.3f + row * 0.55f)),
                            size = Size(objectSize * 0.16f, objectSize * 0.2f))
                    }
                    drawRect(Color(0xFF44444A),
                        topLeft = Offset(x + side * objectSize, y - objectSize * 2.5f),
                        size = Size(objectSize * 0.09f, objectSize * 2.5f))
                    drawCircle(Color(0xFFFFE7A0), objectSize * 0.2f,
                        Offset(x + side * objectSize, y - objectSize * 2.6f))
                }
                Environment.VOLCANO -> {
                    drawRect(Color(0xFF1A1010),
                        topLeft = Offset(x - objectSize * 0.5f, y - objectSize * 0.6f),
                        size = Size(objectSize, objectSize * 0.6f))
                    if (index % 3 == 0) {
                        drawOval(Color(0xFFFF5722),
                            topLeft = Offset(x - objectSize * 1.2f, y - objectSize * 0.15f),
                            size = Size(objectSize * 2.4f, objectSize * 0.3f))
                    }
                }
            }
        }
    }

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
            val cone = Path().apply {
                moveTo(x, y - coneSize * 2f)
                lineTo(x - coneSize * 0.6f, y)
                lineTo(x + coneSize * 0.6f, y)
                close()
            }
            drawPath(cone, Color(0xFFFF6600))
            drawRect(Color.White,
                topLeft = Offset(x - coneSize * 0.35f, y - coneSize * 1.1f),
                size = Size(coneSize * 0.7f, coneSize * 0.3f))
        }
    }

    drawRect(
        brush = Brush.verticalGradient(
            listOf(c.fog.copy(alpha = 0.85f), c.fog.copy(alpha = 0f)),
            horizon, horizon + (h - horizon) * 0.22f
        ),
        topLeft = Offset(0f, horizon),
        size = Size(w, (h - horizon) * 0.22f)
    )
}