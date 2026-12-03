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

    /** Старт в линию: все на dist=0, каждый на своей случайной полосе. */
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
        playerStartX = laneOrder[0]
        playerStartDist = 0f

        val styleOrder = BotStyle.values().toMutableList().also { it.shuffle(rng) }

        availableCars.forEachIndexed { index, car ->
            val startX = laneOrder[index + 1]

            val style = styleOrder[index % styleOrder.size]

            // Базовая скорость ближе к максимуму машины: 85-93% + стиль.
            val styleSpeedMul = when (style) {
                BotStyle.AGGRESSIVE -> 1.05f
                BotStyle.STEADY -> 1.00f
                BotStyle.ERRATIC -> 0.95f
                BotStyle.DEFENSIVE -> 0.90f
            }
            val baseSpeed =
                car.maxSpeed * (0.85f + rng.nextFloat() * 0.08f) * styleSpeedMul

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
                    distance = 0f,
                    targetX = startX,
                    nextLaneChange = 200f + rng.nextFloat() * 400f,
                    laneStep = 0,
                    style = style,
                    speedFreq = 0.0006f + rng.nextFloat() * 0.0016f,
                    speedPhase = rng.nextFloat() * 6.283f,
                    speedAmp = amp
                )
            )
        }
    }

    /**
     * Выбор следующей полосы.
     * Приоритет — освободить полосу игрока, когда он рядом.
     */
    private fun pickNextLane(
        enemy: Opponent,
        playerDist: Float,
        playerX: Float
    ): Int {
        val cur = laneIndex(enemy.x)
        val playerLane = laneIndex(playerX)
        val gap = enemy.distance - playerDist
        val playerNear = abs(gap) < 350f

        val candidates = (0..3).filter { it != cur }
        if (candidates.isEmpty()) return cur

        // Окно для проезда: бот в полосе игрока и игрок близко — уходим.
        if (playerNear && cur == playerLane) {
            val away = candidates.filter { it != playerLane }
            if (away.isNotEmpty()) return away.random(rng)
        }

        return when (enemy.style) {
            BotStyle.AGGRESSIVE -> {
                // Не вставать в полосу игрока, если он рядом.
                val away = candidates.filter { it != playerLane }
                if (playerNear && away.isNotEmpty()) away.random(rng)
                else candidates.random(rng)
            }
            BotStyle.STEADY -> {
                val dir = when (cur) {
                    0 -> 1
                    3 -> -1
                    else -> if (rng.nextBoolean()) 1 else -1
                }
                (cur + dir).coerceIn(0, 3)
            }
            BotStyle.ERRATIC -> candidates.random(rng)
            BotStyle.DEFENSIVE -> {
                if (rng.nextFloat() < 0.3f) cur
                else {
                    val dir = if (rng.nextBoolean()) 1 else -1
                    (cur + dir).coerceIn(0, 3)
                }
            }
        }
    }

    fun update(delta: Float, playerDist: Float = 0f, playerX: Float = 0f) {
        enemies.forEach { enemy ->
            val gap = enemy.distance - playerDist   // + = бот впереди

            // ----- 1. Chase / pull-back -----
            val chaseBoost = when {
                gap < -1000f -> 40f
                gap < -600f  -> 30f
                gap < -300f  -> 22f
                gap < -120f  -> 15f
                gap < -50f   -> 8f
                else         -> 0f
            } + when (enemy.style) {
                BotStyle.AGGRESSIVE -> 5f
                BotStyle.STEADY     -> 2f
                BotStyle.ERRATIC    -> 3f
                BotStyle.DEFENSIVE  -> 0f
            }

            val pullBack = when {
                gap > 900f -> -15f
                gap > 500f -> -8f
                gap > 300f -> -3f
                else       -> 0f
            }

            val maxLimit = enemy.car.maxSpeed * 1.15f
            val targetSpeed =
                (enemy.baseSpeed + chaseBoost + pullBack)
                    .coerceIn(50f, maxLimit)

            // Лёгкое колебание для живости
            val wave = sin(
                enemy.distance * enemy.speedFreq + enemy.speedPhase
            ) * enemy.speedAmp * 0.5f

            // Плавно подтягиваем скорость к целевой
            val desired = (targetSpeed + wave).coerceIn(50f, maxLimit)
            enemy.speed += (desired - enemy.speed) * 3f * delta

            enemy.distance += enemy.speed * delta

            // ----- 2. Перестроение -----
            val cur = laneIndex(enemy.x)
            val playerLane = laneIndex(playerX)
            val playerNear = abs(gap) < 350f
            val needGiveWay = playerNear && cur == playerLane

            if (enemy.distance >= enemy.nextLaneChange || needGiveWay) {
                val nextLane = pickNextLane(enemy, playerDist, playerX)
                if (nextLane != cur) {
                    enemy.targetX = lanes[nextLane]
                }

                // Короче интервалы — боты суетятся, но не хаотично.
                val baseInterval = when (enemy.style) {
                    BotStyle.AGGRESSIVE -> 180f
                    BotStyle.STEADY     -> 280f
                    BotStyle.ERRATIC    -> 220f
                    BotStyle.DEFENSIVE  -> 450f
                }
                enemy.nextLaneChange =
                    enemy.distance + baseInterval + rng.nextFloat() * 250f
            }

            // ----- 3. Плавный уход в выбранную полосу -----
            val turnSpeed = when (enemy.style) {
                BotStyle.AGGRESSIVE -> 3.0f
                BotStyle.STEADY     -> 2.0f
                BotStyle.ERRATIC    -> 4.5f
                BotStyle.DEFENSIVE  -> 1.8f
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