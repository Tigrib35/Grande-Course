
package racing

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.loadImageBitmap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import androidx.compose.ui.Alignment

@Composable
fun Garage(player: Player, onPlay: () -> Unit) {

    var showCarUp by remember { mutableStateOf(false) }
    var showPlayerUp by remember { mutableStateOf(false) }
    var showCarSelect by remember { mutableStateOf(false) }

    val car = player.selectedCar

    val bitmap = remember(car.image) {
        Thread.currentThread()
            .contextClassLoader
            .getResourceAsStream(car.image)
            ?.use { loadImageBitmap(it) }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0xFF202127),
                        Color(0xFF101116),
                        Color(0xFF08090C)
                    )
                )
            )
    ) {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 45.dp, vertical = 25.dp)
        ) {

            // ВЕРХНЯЯ ПАНЕЛЬ

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {

                Column {
                    Text(
                        "RACING",
                        fontSize = 30.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.White
                    )

                    Text(
                        "АВТОМОБИЛЬНЫЙ ГАРАЖ",
                        fontSize = 11.sp,
                        letterSpacing = 3.sp,
                        color = Color(0xFFFF3434)
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(25.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "● ${player.coins} МОНЕТ",
                        color = Color(0xFFFFC857),
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )

                    Text(
                        "УР. ${player.level}  ${player.exp}/${player.expNext} XP",
                        color = Color.White,
                        fontSize = 14.sp
                    )
                }
            }

            Spacer(Modifier.height(20.dp))

            // ЦЕНТРАЛЬНАЯ КАРТОЧКА МАШИНЫ

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .background(
                        Brush.linearGradient(
                            listOf(
                                Color(0xFF292B32),
                                Color(0xFF17181E),
                                Color(0xFF32151B)
                            )
                        ),
                        RoundedCornerShape(18.dp)
                    )
                    .border(
                        1.dp,
                        Color(0xFF45434A),
                        RoundedCornerShape(18.dp)
                    )
            ) {

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(25.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {

                    Text(
                        "ТВОЙ АВТОМОБИЛЬ",
                        color = Color(0xFFFF3434),
                        fontSize = 13.sp,
                        letterSpacing = 4.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(Modifier.height(8.dp))

                    Text(
                        car.name.uppercase(),
                        color = Color.White,
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Black
                    )

                    Spacer(Modifier.height(8.dp))

                    Text(
                        car.description,
                        color = Color.LightGray,
                        fontSize = 14.sp
                    )

                    Spacer(Modifier.height(12.dp))

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {

                        // КРАСНОЕ СВЕЧЕНИЕ ПОД МАШИНОЙ

                        Box(
                            modifier = Modifier
                                .width(400.dp)
                                .height(70.dp)
                                .background(
                                    Color(0x55FF2020),
                                    RoundedCornerShape(100)
                                )
                        )

                        if (bitmap != null) {
                            Image(
                                bitmap = bitmap,
                                contentDescription = car.name,
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .fillMaxWidth(0.8f),
                                contentScale = ContentScale.Fit
                            )
                        } else {
                            Text(
                                "ИЗОБРАЖЕНИЕ НЕ НАЙДЕНО",
                                color = Color.Red
                            )
                        }
                    }

                    Text(
                        "ГОТОВ К ЗАЕЗДУ",
                        color = Color(0xFF56D98B),
                        fontSize = 13.sp,
                        letterSpacing = 3.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(Modifier.height(22.dp))

            // КНОПКИ ГАРАЖА

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                GarageButton(
                    "АВТОПАРК",
                    Color(0xFF343740),
                    Modifier.weight(1f)
                ) {
                    showCarSelect = true
                }

                GarageButton(
                    "УЛУЧШЕНИЯ",
                    Color(0xFF343740),
                    Modifier.weight(1f)
                ) {
                    showCarUp = true
                }

                GarageButton(
                    "ПЕРСОНАЖ",
                    Color(0xFF343740),
                    Modifier.weight(1f)
                ) {
                    showPlayerUp = true
                }

                GarageButton(
                    "НА СТАРТ",
                    Color(0xFFB91F2D),
                    Modifier.weight(1f)
                ) {
                    onPlay()
                }
            }
        }

        // СУЩЕСТВУЮЩИЕ ОКНА

        if (showCarSelect) {
            CarSelect(player) {
                showCarSelect = false
            }
        }

        if (showCarUp) {
            CarUp(player) {
                showCarUp = false
            }
        }

        if (showPlayerUp) {
            PlayerUp(player) {
                showPlayerUp = false
            }
        }
    }
}

@Composable
private fun GarageButton(
    title: String,
    color: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = modifier.height(65.dp),
        shape = RoundedCornerShape(10.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = color,
            contentColor = Color.White
        )
    ) {
        Text(
            title,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp
        )
    }
}
