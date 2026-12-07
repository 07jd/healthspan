package com.pdm.healthspan.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.himanshoe.charty.circular.CircularProgressIndicator
import com.himanshoe.charty.circular.config.CircularProgressConfig
import com.himanshoe.charty.circular.data.CircularRingData
import com.himanshoe.charty.color.ChartyColor
import com.himanshoe.charty.common.config.Animation
import com.pdm.healthspan.R
import java.text.NumberFormat
import kotlin.math.roundToInt

@Composable
fun CircleGraph(
    data: Pair<Int, Int>,
    distance: Float? = null, // if missing uses steps as rough estimate
    height: Dp = 220.dp
) {
    val ringColor = MaterialTheme.colorScheme.primary
    val label = stringResource(R.string.steps)
    val accessibilityLabel = remember(data) { label + ": ${data.first}/${data.second}" }
    val percentage = remember(data) { (data.first.toFloat() / data.second * 100).roundToInt() }
    val distance = remember(distance, data) {
        val meters = distance ?: (data.first * 0.75f)
        if (meters < 1000f) {
            "%.0f m".format(meters)
        } else {
            "%.2f km".format(meters / 1000.0f)
        }
    }
    val ring = remember(data) {
        listOf(
            CircularRingData(
                label = label,
                progress = data.first.toFloat(),
                maxValue = data.second.toFloat(),
                color = ChartyColor.Solid(ringColor)
            )
        )
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(height),
        horizontalArrangement = Arrangement.Start,
        verticalAlignment = Alignment.CenterVertically
    ) {
        CircularProgressIndicator(
            rings = { ring },
            modifier = Modifier
                .weight(.60f)
                .fillMaxHeight(),
            config = CircularProgressConfig(
                animation = Animation.Smooth,
                gapBetweenRings = 12f,
                strokeCap = StrokeCap.Round,
                centerHoleRatio = 0.5f
            ),
            accessibilityDescription = accessibilityLabel
        )

        Column(
            modifier = Modifier
                .weight(.40f)
                .fillMaxHeight()
                .padding(vertical = 24.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Percentage and objective data
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "$percentage%",
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.titleMedium,
                    fontSize = if(percentage < 100.0f) 58.sp else 46.sp
                )

                Text(
                    text = stringResource(R.string.of_step_goal, NumberFormat.getInstance().format(data.second)),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    letterSpacing = 0.5.sp
                )
            }


            // Steps and Distance data
            Column(
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(modifier = Modifier.size(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_foot),
                            contentDescription = stringResource(R.string.steps)
                        )
                    }

                    Text(
                        text = NumberFormat.getInstance().format(data.first),
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.bodyMedium,
                        fontSize = 28.sp
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(modifier = Modifier.size(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_path_distance),
                            contentDescription = stringResource(R.string.distance)
                        )
                    }

                    Text(
                        text = distance,
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.bodyMedium,
                        fontSize = if(distance.length > 6) 25.sp else 28.sp
                    )
                }
            }
        }
    }
}