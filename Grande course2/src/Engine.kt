
package racing

import kotlin.math.abs
import kotlin.math.sin

class Engine(maxSpeed: Float, grip: Float, braking: Float) {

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

    val trackLen = 5000f

    fun init(withBots: Boolean) {
        x = 0f
        y = 0f
        speed = 0f
        angle = 0f
        dist = 0f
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

    fun update(dt: Float, throttle: Float, steer: Float) {
        if (finished || crashed) return

        time += dt

        // Разгон и торможение
        when {
            throttle > 0f -> speed += 300f * dt
            throttle < 0f -> speed -= braking * dt
            else -> speed -= 80f * dt
        }

        // Поворот
        angle += (steer * grip * 1.8f - angle * 1.5f) * dt

        // Боковое движение
        x += sin(angle) * speed * dt * 0.8f

        if (steer == 0f) {
            angle *= (1f - 1.5f * dt).coerceAtLeast(0f)
        }

        // Выезд за пределы дороги
        if (abs(x) > 145f) {
            speed -= 230f * dt
        }

        // Авария
        if (abs(x) > 260f) {
            crash()
            return
        }

        speed = speed.coerceIn(0f, maxSpeed)

        // Дистанция игрока
        dist += speed * dt

        if (dist >= trackLen) {
            dist = trackLen
            finished = true
        }
    }

    fun rank(): Int {
        return 1
    }
}
