
package racing

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*

enum class RaceMode {
    TIME,
    BOTS
}

@Composable
fun Mode(
    onBack: () -> Unit,
    onPick: (RaceMode) -> Unit
) {
    var selected by remember {
        mutableStateOf(RaceMode.TIME)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0xFF252730),
                        Color(0xFF111218),
                        Color(0xFF08090C)
                    )
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(45.dp)
        ) {

            Text(
                "RACING",
                color = Color.White,
                fontSize = 38.sp,
                fontWeight = FontWeight.Black
            )

            Text(
                "ВЫБОР РЕЖИМА",
                color = Color(0xFFFF3434),
                fontSize = 14.sp,
                letterSpacing = 5.sp
            )

            Spacer(Modifier.height(35.dp))

            Text(
                "КАК БУДЕШЬ ГОНЯТЬ?",
                color = Color.White,
                fontSize = 27.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(25.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalArrangement = Arrangement.spacedBy(22.dp)
            ) {

                ModeCard(
                    title = "НА ВРЕМЯ",
                    subtitle = "TIME ATTACK",
                    description = "Проверь свою скорость. Доберись до финиша и установи лучший результат.",
                    details = "ТВОЙ ГЛАВНЫЙ СОПЕРНИК — ВРЕМЯ",
                    selected = selected == RaceMode.TIME,
                    modifier = Modifier.weight(1f),
                    onClick = {
                        selected = RaceMode.TIME
                    }
                )

                ModeCard(
                    title = "С БОТАМИ",
                    subtitle = "AI RACE",
                    description = "Соревнуйся с компьютерными соперниками. Докажи, что ты лучший гонщик.",
                    details = "ПОБЕДИ СОПЕРНИКОВ",
                    selected = selected == RaceMode.BOTS,
                    modifier = Modifier.weight(1f),
                    onClick = {
                        selected = RaceMode.BOTS
                    }
                )
            }

            Spacer(Modifier.height(25.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {

                OutlinedButton(
                    onClick = onBack,
                    modifier = Modifier.height(58.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = Color.White
                    )
                ) {
                    Text("← НАЗАД")
                }

                Button(
                    onClick = {
                        onPick(selected)
                    },
                    modifier = Modifier
                        .width(280.dp)
                        .height(58.dp),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFB91F2D)
                    )
                ) {
                    Text(
                        "ВЫБРАТЬ РЕЖИМ  →",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun ModeCard(
    title: String,
    subtitle: String,
    description: String,
    details: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val borderColor = if (selected) {
        Color(0xFFFF3434)
    } else {
        Color(0xFF454750)
    }

    val backgroundColor = if (selected) {
        Color(0xFF382027)
    } else {
        Color(0xFF202127)
    }

    Column(
        modifier = modifier
            .fillMaxHeight()
            .background(
                backgroundColor,
                RoundedCornerShape(16.dp)
            )
            .border(
                width = if (selected) 2.dp else 1.dp,
                color = borderColor,
                shape = RoundedCornerShape(16.dp)
            )
            .clickable(onClick = onClick)
            .padding(25.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {

        Column {

            Text(
                subtitle,
                color = Color(0xFFFF5555),
                fontSize = 12.sp,
                letterSpacing = 3.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(18.dp))

            Text(
                title,
                color = Color.White,
                fontSize = 29.sp,
                fontWeight = FontWeight.Black
            )

            Spacer(Modifier.height(16.dp))

            Text(
                description,
                color = Color.LightGray,
                fontSize = 15.sp,
                lineHeight = 23.sp
            )
        }

        Column {

            Text(
                details,
                color = Color(0xFFFF6868),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )

            Spacer(Modifier.height(18.dp))

            Text(
                if (selected) "✓ ВЫБРАНО" else "НАЖМИ, ЧТОБЫ ВЫБРАТЬ",
                color = if (selected) Color(0xFF64E69A) else Color.Gray,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
