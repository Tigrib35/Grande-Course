
package racing

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight

@Composable
fun TrackSelect(
    player: Player,
    onBack: () -> Unit,
    onPick: (Track) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF10151D))
            .padding(24.dp)
    ) {
        Text(
            text = "ВЫБОР ТРАССЫ",
            fontSize = 32.sp,
            fontWeight = FontWeight.Black,
            color = Color.White
        )

        Spacer(Modifier.height(8.dp))

        Text(
            text = "Твой уровень: ${player.level}",
            color = Color(0xFFFFD54F),
            fontSize = 16.sp
        )

        Spacer(Modifier.height(20.dp))

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.weight(1f)
        ) {
            items(Tracks.all) { track ->

                val unlocked = player.level >= track.requiredLevel

                val environment = when {
                    "пустын" in track.name.lowercase() -> "🏜️"
                    "снег" in track.name.lowercase() ||
                            "гор" in track.name.lowercase() -> "🏔️"
                    "город" in track.name.lowercase() -> "🌃"
                    "холм" in track.name.lowercase() -> "🌄"
                    else -> "🌲"
                }

                val backgroundColors = when {
                    "пустын" in track.name.lowercase() ->
                        listOf(Color(0xFF9B552A), Color(0xFFE0A64B))

                    "снег" in track.name.lowercase() ||
                            "гор" in track.name.lowercase() ->
                        listOf(Color(0xFF426A91), Color(0xFFB8DCEB))

                    "город" in track.name.lowercase() ->
                        listOf(Color(0xFF242044), Color(0xFF6754A3))

                    "холм" in track.name.lowercase() ->
                        listOf(Color(0xFF28613E), Color(0xFF80B84D))

                    else ->
                        listOf(Color(0xFF174D35), Color(0xFF397E4A))
                }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFF202A38)
                    )
                ) {
                    Column {

                        // Цветная шапка карты
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(105.dp)
                                .background(
                                    Brush.horizontalGradient(backgroundColors)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = environment,
                                fontSize = 54.sp
                            )

                            Text(
                                text = track.name.uppercase(),
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(12.dp),
                                color = Color.White,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Black
                            )
                        }

                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Text(
                                text = track.description,
                                color = Color.LightGray,
                                fontSize = 14.sp
                            )

                            Spacer(Modifier.height(10.dp))

                            Text(
                                text = "Сложность: ${track.difficulty}/5",
                                color = track.theme.accent
                            )

                            Text(
                                text = "Нужен уровень: ${track.requiredLevel}",
                                color = Color.Gray
                            )

                            Text(
                                text = "Награда: x${track.rewardMultiplier}",
                                color = Color(0xFFFFD54F)
                            )

                            Spacer(Modifier.height(12.dp))

                            if (unlocked) {
                                Button(
                                    onClick = { onPick(track) },
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Color(0xFF27AE60)
                                    )
                                ) {
                                    Text("ВЫБРАТЬ ТРАССУ")
                                }
                            } else {
                                Text(
                                    text = "🔒 Откроется на ${track.requiredLevel} уровне",
                                    color = Color(0xFFFF7777)
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        OutlinedButton(
            onClick = onBack,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("НАЗАД")
        }
    }
}
