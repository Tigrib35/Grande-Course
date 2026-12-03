
package racing

import androidx.compose.runtime.mutableStateListOf

data class Opponent(
    val car: CarInfo,
    var x: Float,
    var y: Float,
    var speed: Float,
    var distance: Float = 0f,
    var targetX: Float = x,
    var nextLaneChange: Float = 650f,
    var laneStep: Int = 0
)

class Opponents(selectedCarId: String) {

    val enemies = mutableStateListOf<Opponent>()

    private val lanes = listOf(-105f, -35f, 35f, 105f)

    // Каждый бот выбирает свою последовательность перестроений
    private val laneRoutes = listOf(
        listOf(0, 1, 2, 3, 2, 1, 0),
        listOf(1, 2, 3, 2, 1, 0, 1),
        listOf(3, 2, 1, 0, 1, 2, 3)
    )

    init {
        val availableCars = cars
            .filter { it.id != selectedCarId }
            .take(3)

        val startingLanes = listOf(0, 1, 3)

        availableCars.forEachIndexed { index, car ->
            val startX = lanes[startingLanes[index]]

            enemies.add(
                Opponent(
                    car = car,
                    x = startX,
                    y = 0f,
                    speed = 170f + index * 15f,
                    distance = 0f,
                    targetX = startX,
                    nextLaneChange = 650f + index * 180f,
                    laneStep = 0
                )
            )
        }
    }

    fun update(delta: Float) {
        enemies.forEachIndexed { index, enemy ->

            // Каждый бот самостоятельно едет вперёд
            enemy.distance += enemy.speed * delta

            // Самостоятельно решает, когда перестроиться
            if (enemy.distance >= enemy.nextLaneChange) {

                val route = laneRoutes[index % laneRoutes.size]

                enemy.laneStep =
                    (enemy.laneStep + 1) % route.size

                val nextLane = route[enemy.laneStep]

                enemy.targetX = lanes[nextLane]

                // Следующее перестроение через собственную дистанцию
                enemy.nextLaneChange += 650f + index * 170f
            }

            // Плавный самостоятельный поворот к выбранной полосе
            val turnSpeed = 2.2f
            val amount = (turnSpeed * delta).coerceIn(0f, 1f)

            enemy.x += (enemy.targetX - enemy.x) * amount

            // Не даём боту выехать за пределы трассы
            enemy.x = enemy.x.coerceIn(-125f, 125f)
        }
    }

    fun reset() {
        enemies.forEachIndexed { index, enemy ->
            val startingLanes = listOf(0, 1, 3)
            val startX = lanes[startingLanes[index]]

            enemy.x = startX
            enemy.targetX = startX
            enemy.y = 0f
            enemy.distance = 0f
            enemy.laneStep = 0
            enemy.nextLaneChange = 650f + index * 180f
        }
    }
}
