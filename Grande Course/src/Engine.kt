package racing

import kotlin.math.abs
import kotlin.math.sin

class Engine(
    maxSpeed: Float,
    grip: Float,
    braking: Float,
    private val trackLen: Float = 5000f
) {
    private val maxSpeed = maxSpeed
    private val grip = grip
    private val braking = braking

    var x = 0f
    var y = 0f
    var speed = 0f
    var angle = 0f

    var finished = false
    var crashed = false
    var time = 0f
    var dist = 0f

    fun init(startX: Float = 0f, startDist: Float = 0f) {
        x = startX
        y = 0f
        speed = 0f
        angle = 0f
        dist = startDist
        finished = false
        crashed = false
        time = 0f
    }

    fun crash() {
        if (!finished) {
            crashed = true
            speed = 0f
        }
    }

    fun update(dt: Float, throttle: Float, steer: Float, trackId: String) {
        if (finished || crashed) return
        time += dt

        when {
            throttle > 0f -> speed += 300f * dt
            throttle < 0f -> speed -= braking * dt
            else -> speed -= 80f * dt
        }

        // Асимметричный руль: набираем умеренно, отпускаем резче.
        val maxSteerAngle = 0.25f + grip * 0.1f
        val targetAngle = steer * maxSteerAngle
        val steerResponse = if (steer == 0f) 8.0f else 4.5f
        angle += (targetAngle - angle) * steerResponse * dt

        x += sin(angle) * speed * dt * 0.8f

        // Плавный центробежный снос (кривизна сглажена в TrackShape).
        val curvature = TrackShape.curvatureAt(dist, trackId)
        x -= curvature * speed * speed * dt * 0.55f

        if (abs(x) > 145f) speed -= 230f * dt
        if (abs(x) > 260f) { crash(); return }

        speed = speed.coerceIn(0f, maxSpeed)
        dist += speed * dt
        if (dist >= trackLen) {
            dist = trackLen
            finished = true
        }
    }

    fun rank(): Int = 1
}