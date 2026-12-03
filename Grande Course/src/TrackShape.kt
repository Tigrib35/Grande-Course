package racing

import kotlin.math.PI
import kotlin.random.Random

object TrackShape {

    private const val RAMP = 80f
    private const val START_DELAY = 400f
    private const val GAP_MIN = 150f
    private const val GAP_MAX = 500f
    private const val TURN_MIN = 200f
    private const val TURN_MAX = 350f
    private const val POST_END = 2000f
    private val ANGLES = listOf(45f, 60f, 75f, -45f, -60f, -75f)

    data class Turn(val start: Float, val end: Float, val angleDeg: Float) {
        val angleRad: Float get() = angleDeg * PI.toFloat() / 180f
        val length: Float get() = end - start
        val peak: Float get() = angleRad / (length + RAMP)
    }

    private val cache = mutableMapOf<String, List<Turn>>()

    /**
     * Генерирует повороты процедурно, детерминированно по trackId.
     * Доходит до `trackLen + POST_END`, чтобы drawTrack (видимая дистанция 850)
     * и любые запросы headingAt/curvatureAt никогда не выходили за пределы массива.
     * При увеличении length трассы в TrackData.kt всё автоматически пересчитается.
     */
    private fun generate(trackId: String): List<Turn> {
        val trackLen = Tracks.all.firstOrNull { it.id == trackId }?.length ?: 15000f
        val target = trackLen + POST_END

        val seed = trackId.hashCode().toLong() * 2654435761L
        val rng = Random(seed)

        val result = mutableListOf<Turn>()
        var pos = START_DELAY
        var lastSign = 0

        while (pos < target) {
            val gap = GAP_MIN + rng.nextFloat() * (GAP_MAX - GAP_MIN)
            pos += gap

            var angle = ANGLES[rng.nextInt(ANGLES.size)]
            // Чередуем стороны: если знак совпал с предыдущим — инвертируем.
            if (lastSign != 0 && (angle > 0) == (lastSign > 0)) {
                angle = -angle
            }
            lastSign = if (angle > 0) 1 else -1

            val turnLen = TURN_MIN + rng.nextFloat() * (TURN_MAX - TURN_MIN)
            val start = pos
            val end = pos + turnLen
            result.add(Turn(start, end, angle))
            pos = end
        }

        return result
    }

    fun turns(trackId: String): List<Turn> =
        cache.getOrPut(trackId) { generate(trackId) }

    private fun singleCurvature(t: Turn, dist: Float): Float {
        val w = RAMP
        val inStart = t.start - w
        val outEnd = t.end + w
        if (dist <= inStart || dist >= outEnd) return 0f
        return when {
            dist < t.start -> {
                val k = (dist - inStart) / w
                t.peak * (3f * k * k - 2f * k * k * k)
            }
            dist <= t.end -> t.peak
            else -> {
                val k = (outEnd - dist) / w
                t.peak * (3f * k * k - 2f * k * k * k)
            }
        }
    }

    private fun singleHeading(t: Turn, dist: Float): Float {
        val w = RAMP
        val inStart = t.start - w
        val outEnd = t.end + w
        if (dist <= inStart) return 0f
        if (dist >= outEnd) return t.angleRad
        return when {
            dist < t.start -> {
                val k = (dist - inStart) / w
                t.peak * w * (k * k * k - 0.5f * k * k * k * k)
            }
            dist <= t.end ->
                t.peak * w * 0.5f + t.peak * (dist - t.start)
            else -> {
                val k = (outEnd - dist) / w
                t.peak * w * 0.5f + t.peak * t.length +
                        t.peak * w * (0.5f - k * k * k + 0.5f * k * k * k * k)
            }
        }
    }

    fun curvatureAt(dist: Float, trackId: String): Float {
        var total = 0f
        for (t in turns(trackId)) {
            if (dist < t.start - RAMP) break
            if (dist > t.end + RAMP) continue
            total += singleCurvature(t, dist)
        }
        return total
    }

    fun headingAt(dist: Float, trackId: String): Float {
        var total = 0f
        for (t in turns(trackId)) {
            if (dist <= t.start - RAMP) break
            total += singleHeading(t, dist)
        }
        return total
    }
}