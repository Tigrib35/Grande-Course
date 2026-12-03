
package racing

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope

private enum class Environment {
    FOREST, DESERT, SNOW, CITY, COUNTRY
}

private fun getEnvironment(trackName: String): Environment {
    val name = trackName.lowercase()

    return when {
        "desert" in name || "пустын" in name -> Environment.DESERT
        "snow" in name || "снег" in name || "гор" in name -> Environment.SNOW
        "city" in name || "город" in name || "night" in name -> Environment.CITY
        "country" in name || "холм" in name || "поле" in name -> Environment.COUNTRY
        else -> Environment.FOREST
    }
}

fun DrawScope.drawTrack(
    distance: Float,
    playerOffset: Float,
    trackName: String = "forest"
) {
    val w = size.width
    val h = size.height
    val env = getEnvironment(trackName)

    // Цвет травы в зависимости от окружения
    val grass = when (env) {
        Environment.FOREST -> Color(0xFF347A38)
        Environment.DESERT -> Color(0xFFD6A04D)
        Environment.SNOW -> Color(0xFFE7F2F7)
        Environment.CITY -> Color(0xFF252735)
        Environment.COUNTRY -> Color(0xFF66A94D)
    }

    // Фон
    drawRect(
        color = grass,
        size = size
    )

    // Внешний бордюр
    drawOval(
        color = Color(0xFFE53935),
        topLeft = Offset(w * 0.08f, h * 0.08f),
        size = Size(w * 0.84f, h * 0.82f)
    )

    // Белые участки внешнего бордюра
    drawOval(
        color = Color.White,
        topLeft = Offset(w * 0.10f, h * 0.10f),
        size = Size(w * 0.80f, h * 0.78f)
    )

    // Асфальт
    drawOval(
        color = Color(0xFF414141),
        topLeft = Offset(w * 0.12f, h * 0.12f),
        size = Size(w * 0.76f, h * 0.74f)
    )

    // Внутренний красно-белый бордюр
    drawOval(
        color = Color(0xFFE53935),
        topLeft = Offset(w * 0.265f, h * 0.255f),
        size = Size(w * 0.47f, h * 0.47f)
    )

    drawOval(
        color = Color.White,
        topLeft = Offset(w * 0.28f, h * 0.27f),
        size = Size(w * 0.44f, h * 0.44f)
    )

    // Внутренняя трава
    drawOval(
        color = grass,
        topLeft = Offset(w * 0.30f, h * 0.29f),
        size = Size(w * 0.40f, h * 0.40f)
    )

    // Стартовая линия
    drawRect(
        color = Color.White,
        topLeft = Offset(w * 0.475f, h * 0.115f),
        size = Size(w * 0.05f, h * 0.025f)
    )

    // Пунктирная центральная линия трассы
    val centerX = w / 2f
    val centerY = h / 2f

    drawCircle(
        color = Color(0xFFBDBDBD),
        radius = 3f,
        center = Offset(centerX, centerY - h * 0.29f)
    )
}
