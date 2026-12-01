package racing

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.loadImageBitmap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import kotlin.system.exitProcess

@Composable
fun MainMenu(
    player: Player,
    onPlay: () -> Unit,
    onSettings: () -> Unit
) {
    var currentIndex by remember(player.selectedCarId) {
        mutableStateOf(
            cars.indexOfFirst { it.id == player.selectedCarId }
                .coerceAtLeast(0)
        )
    }

    val car = cars.getOrNull(currentIndex)

    val bitmap = remember(car?.image) {
        car?.image?.let { image ->
            Thread.currentThread().contextClassLoader
                .getResourceAsStream(image)
                ?.use { loadImageBitmap(it) }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        Color(0xFF17191F),
                        Color(0xFF08090C),
                        Color(0xFF250D12)
                    )
                )
            )
            .padding(45.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(50.dp)
        ) {
            // ЛЕВАЯ ЧАСТЬ МЕНЮ
            Column(
                modifier = Modifier.weight(0.9f),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    "RACING",
                    fontSize = 76.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.White
                )

                Text(
                    "THE ROAD IS YOURS",
                    fontSize = 17.sp,
                    letterSpacing = 5.sp,
                    color = Color(0xFFFF3434)
                )

                Spacer(Modifier.height(55.dp))

                MenuButton("ИГРАТЬ", onPlay)

                Spacer(Modifier.height(15.dp))

                MenuButton("НАСТРОЙКИ", onSettings)

                Spacer(Modifier.height(15.dp))

                MenuButton("ВЫХОД") {
                    exitProcess(0)
                }

                Spacer(Modifier.height(45.dp))

                Text(
                    "KOTLIN RACING PROJECT",
                    color = Color.Gray,
                    fontSize = 12.sp
                )
            }

            // ПРАВАЯ ЧАСТЬ — ВЫБОР МАШИНЫ
            Column(
                modifier = Modifier
                    .weight(1.1f)
                    .fillMaxHeight()
                    .background(
                        Color(0x99151A22),
                        RoundedCornerShape(24.dp)
                    )
                    .border(
                        1.dp,
                        Color(0xFF593039),
                        RoundedCornerShape(24.dp)
                    )
                    .padding(25.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    "ВЫБОР АВТОМОБИЛЯ",
                    color = Color.White,
                    fontSize = 25.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 2.sp
                )

                Spacer(Modifier.height(18.dp))

                if (car != null) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        // ПРЕДЫДУЩАЯ МАШИНА
                        ArrowButton("‹") {
                            currentIndex =
                                (currentIndex - 1 + cars.size) % cars.size
                        }

                        Spacer(Modifier.width(12.dp))

                        // ИЗОБРАЖЕНИЕ МАШИНЫ
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(300.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            if (bitmap != null) {
                                Image(
                                    bitmap = bitmap,
                                    contentDescription = car.name,
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Fit
                                )
                            } else {
                                Text(
                                    "Нет изображения",
                                    color = Color.LightGray
                                )
                            }
                        }

                        Spacer(Modifier.width(12.dp))

                        // СЛЕДУЮЩАЯ МАШИНА
                        ArrowButton("›") {
                            currentIndex =
                                (currentIndex + 1) % cars.size
                        }
                    }

                    Spacer(Modifier.height(12.dp))

                    Text(
                        car.name,
                        color = Color.White,
                        fontSize = 27.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        car.description,
                        color = Color.LightGray,
                        fontSize = 14.sp
                    )

                    Spacer(Modifier.height(18.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        CarStat("СКОРОСТЬ", car.maxSpeed.toInt().toString())
                        CarStat("УСКОРЕНИЕ", "${car.acceleration.toInt()}/10")
                        CarStat("УПРАВЛЕНИЕ", "${car.handling.toInt()}/10")
                    }

                    Spacer(Modifier.height(22.dp))

                    Button(
                        onClick = {
                            player.selectedCarId = car.id
                            Save.save(player)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(58.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFB91F2D),
                            contentColor = Color.White
                        )
                    ) {
                        Text(
                            if (player.selectedCarId == car.id)
                                "МАШИНА ВЫБРАНА ✓"
                            else
                                "ВЫБРАТЬ МАШИНУ",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                    }
                } else {
                    Text(
                        "Машины не найдены",
                        color = Color.White
                    )
                }
            }
        }
    }
}

@Composable
private fun ArrowButton(
    symbol: String,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = Modifier.size(58.dp),
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color(0xFFB91F2D),
            contentColor = Color.White
        ),
        contentPadding = PaddingValues(0.dp)
    ) {
        Text(
            symbol,
            fontSize = 36.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun CarStat(
    title: String,
    value: String
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            title,
            color = Color(0xFFFF5555),
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            value,
            color = Color.White,
            fontSize = 19.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun MenuButton(
    title: String,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = Modifier
            .width(280.dp)
            .height(58.dp),
        shape = RoundedCornerShape(8.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color(0xFFB91F2D),
            contentColor = Color.White
        )
    ) {
        Text(
            text = title,
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 2.sp
        )
    }
}