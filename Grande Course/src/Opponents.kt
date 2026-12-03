package racing

import androidx.compose.runtime.mutableStateListOf
import kotlin.math.abs
import kotlin.math.sin
import kotlin.random.Random

enum class BotStyle { AGGRESSIVE, STEADY, ERRATIC, DEFENSIVE }

data class Opponent(
    val car: CarInfo,
    var x: Float,
    var y: Float,
    var speed: Float,
    var baseSpeed: Float,
    var distance: Float = 0f,
    var targetX: Float = x,
    var nextLaneChange: Float = 650f,
    var laneStep: Int = 0,
    val style: BotStyle,
    val speedFreq: Float = 0.001f,
    val speedPhase: Float = 0f,
    val speedAmp: Float = 8f
)

class Opponents(private val selectedCarId: String) {

    val enemies = mutableStateListOf<Opponent>()

    var playerStartX: Float = 0f
        private set

    var playerStartDist: Float = 0f
        private set

    private val lanes = listOf(-105f, -35f, 35f, 105f)
    private val rng = Random(System.nanoTime())

    init {
        spawn()
    }

    private fun laneIndex(x: Float): Int {
        var best = 0
        var bestDx = Float.MAX_VALUE
        for (i in lanes.indices) {
            val dx = abs(lanes[i] - x)
            if (dx < bestDx) { bestDx = dx; best = i }
        }
        return best
    }

    /**
     * Старт «в линию»: 4 машины на одной дистанции (dist = 0),
     * каждая — на своей полосе. Полосы перемешиваются случайно.
     */
    private fun buildStartLine(): MutableList<Float> {
        val order = lanes.toMutableList()
        order.shuffle(rng)
        return order
    }

    private fun spawn() {
        enemies.clear()

        val availableCars = cars.filter { it.id != selectedCarId }.take(3)
        if (availableCars.isEmpty()) {
            playerStartX = 0f
            playerStartDist = 0f
            return
        }

        val laneOrder = buildStartLine()

        // Первая полоса — игрок, все на dist = 0 (стартовая прямая)
        playerStartX = laneOrder[0]
        playerStartDist = 0f

        val styleOrder = BotStyle.values().toMutableList().also { it.shuffle(rng) }

        availableCars.forEachIndexed { index, car ->
            val startX = laneOrder[index + 1]
            val startDist = 0f

            val style = styleOrder[index % styleOrder.size]

            val styleSpeedMul = when (style) {
                BotStyle.AGGRESSIVE -> 1.08f
                BotStyle.STEADY -> 1.00f
                BotStyle.ERRATIC -> 0.95f
                BotStyle.DEFENSIVE -> 0.90f
            }
            val baseSpeed =
                (car.maxSpeed * 0.78f + rng.nextFloat() * 15f) * styleSpeedMul

            val amp = when (style) {
                BotStyle.AGGRESSIVE -> 10f
                BotStyle.STEADY -> 5f
                BotStyle.ERRATIC -> 20f
                BotStyle.DEFENSIVE -> 3f
            }

            enemies.add(
                Opponent(
                    car = car,
                    x = startX,
                    y = 0f,
                    speed = baseSpeed,
                    baseSpeed = baseSpeed,
                    distance = startDist,
                    targetX = startX,
                    nextLaneChange = 350f + rng.nextFloat() * 700f,
                    laneStep = 0,
                    style = style,
                    speedFreq = 0.0006f + rng.nextFloat() * 0.002f,
                    speedPhase = rng.nextFloat() * 6.283f,
                    speedAmp = amp
                )
            )
        }
    }

    private fun pickNextLane(
        enemy: Opponent,
        playerDist: Float,
        playerX: Float
    ): Int {
        val cur = laneIndex(enemy.x)

        return when (enemy.style) {
            BotStyle.AGGRESSIVE -> {
                val closeBehind = (playerDist - enemy.distance) in 30f..450f
                if (closeBehind) {
                    val playerLane = laneIndex(playerX)
                    val candidates = (0..3).filter { it != playerLane && it != cur }
                    if (candidates.isNotEmpty()) candidates.random(rng)
                    else (0..3).filter { it != cur }.random(rng)
                } else {
                    (0..3).filter { it != cur }.random(rng)
                }
            }
            BotStyle.STEADY -> {
                val dir = when (cur) {
                    0 -> 1
                    3 -> -1
                    else -> if (rng.nextBoolean()) 1 else -1
                }
                (cur + dir).coerceIn(0, 3)
            }
            BotStyle.ERRATIC -> (0..3).filter { it != cur }.random(rng)
            BotStyle.DEFENSIVE -> {
                if (rng.nextFloat() < 0.45f) cur
                else {
                    val dir = if (rng.nextBoolean()) 1 else -1
                    (cur + dir).coerceIn(0, 3)
                }
            }
        }
    }

    fun update(delta: Float, playerDist: Float = 0f, playerX: Float = 0f) {
        enemies.forEach { enemy ->
            val wave = sin(
                enemy.distance * enemy.speedFreq + enemy.speedPhase
            ) * enemy.speedAmp
            enemy.speed = (enemy.baseSpeed + wave).coerceAtLeast(60f)

            enemy.distance += enemy.speed * delta

            if (enemy.distance >= enemy.nextLaneChange) {
                val nextLane = pickNextLane(enemy, playerDist, playerX)
                enemy.targetX = lanes[nextLane]

                val baseInterval = when (enemy.style) {
                    BotStyle.AGGRESSIVE -> 350f
                    BotStyle.STEADY -> 700f
                    BotStyle.ERRATIC -> 450f
                    BotStyle.DEFENSIVE -> 1000f
                }
                enemy.nextLaneChange += baseInterval + rng.nextFloat() * 400f
            }

            val turnSpeed = when (enemy.style) {
                BotStyle.AGGRESSIVE -> 3.0f
                BotStyle.STEADY -> 2.0f
                BotStyle.ERRATIC -> 4.5f
                BotStyle.DEFENSIVE -> 1.8f
            }
            val amount = (turnSpeed * delta).coerceIn(0f, 1f)
            enemy.x += (enemy.targetX - enemy.x) * amount
            enemy.x = enemy.x.coerceIn(-125f, 125f)
        }
    }

    fun reset() {
        spawn()
    }
}