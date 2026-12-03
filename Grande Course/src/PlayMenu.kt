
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

@Composable
fun PlayMenu(
    onCareer: () -> Unit,
    onQuickRace: () -> Unit,
    onGarage: () -> Unit,
    onBack: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    listOf(
                        Color(0xFF17191F),
                        Color(0xFF08090C),
                        Color(0xFF300D14)
                    )
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(55.dp)
        ) {
            Text(
                "RACING",
                color = Color.White,
                fontSize = 48.sp,
                fontWeight = FontWeight.Black
            )

            Text(
                "ВЫБЕРИ СВОЙ ПУТЬ",
                color = Color(0xFFFF3434),
                fontSize = 15.sp,
                letterSpacing = 4.sp
            )

            Spacer(Modifier.height(55.dp))

            PlayCard(
                "КАРЬЕРА",
                "Развивайся и зарабатывай деньги",
                onCareer
            )

            Spacer(Modifier.height(18.dp))

            PlayCard(
                "БЫСТРАЯ ГОНКА",
                "Выбери режим и трассу",
                onQuickRace
            )

            Spacer(Modifier.height(18.dp))

            PlayCard(
                "ГАРАЖ",
                "Выбирай и улучшай автомобили",
                onGarage
            )

            Spacer(Modifier.weight(1f))

            TextButton(onClick = onBack) {
                Text("← НАЗАД", color = Color.White)
            }
        }
    }
}

@Composable
private fun PlayCard(
    title: String,
    description: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(125.dp),
        shape = RoundedCornerShape(12.dp),
        color = Color(0xFF202127),
        border = BorderStroke(1.dp, Color(0xFF49434A))
    ) {
        Column(
            modifier = Modifier.padding(22.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                title,
                color = Color.White,
                fontSize = 23.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(7.dp))

            Text(
                description,
                color = Color.LightGray,
                fontSize = 13.sp
            )
        }
    }
}
