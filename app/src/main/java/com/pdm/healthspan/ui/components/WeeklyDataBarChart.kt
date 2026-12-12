package com.pdm.healthspan.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pdm.healthspan.R
import java.time.LocalDate
import java.time.format.TextStyle
import java.time.temporal.ChronoUnit

@Composable
fun WeeklyDataBarChart(
    data: List<Pair<LocalDate, Int>>,
    objective: Int,
    onNextWeek: () -> Unit,
    onPreviousWeek: () -> Unit,
    onResetToCurrentWeek: () -> Unit,
    chartHeight: Dp = 150.dp
) {
    val today = remember { LocalDate.now() }
    val oldestDate = remember(data) { data.maxOfOrNull { it.first } ?: LocalDate.now() }
    val maxSteps = remember(data, objective) {
        maxOf(data.maxOfOrNull { it.second } ?: 0, objective, 1).toFloat()
    }
    val weekDistance = remember(today, oldestDate) {
            val a = oldestDate.let {
            ChronoUnit.WEEKS.between(
                minOf(it, today),
                today
            ).toInt()
        }

        println("week distance is $a")

        a
    }

    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    val locale = LocalLocale.current.platformLocale

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .clickable(enabled = today != oldestDate) {
                            onResetToCurrentWeek()
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = when {
                            weekDistance <= 0 -> stringResource(R.string.this_week)
                            else -> pluralStringResource(R.plurals.weeks_ago, weekDistance, weekDistance)
                        },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )
                }


                // Back and Foward buttons
                Row(
                    modifier = Modifier.fillMaxSize(),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.End)
                ) {
                    // Back
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .clickable(enabled = true) {
                                onPreviousWeek()
                            }
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_arrow_left),
                            contentDescription = stringResource(R.string.next)
                        )
                    }

                    // Forwards
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .clickable(enabled = weekDistance > 0) {
                                onNextWeek()
                            }
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_arrow_right),
                            contentDescription = stringResource(R.string.back),
                            tint = if(weekDistance > 0) LocalContentColor.current
                                   else Color.Gray
                        )
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(chartHeight + 44.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                data.forEach { [date, steps] ->
                    val isToday = date == today
                    val ratio = (steps / maxSteps).coerceIn(0.03f, 1f)
                    val animatedRatio by animateFloatAsState(ratio, label = "bar")
                    val goalMet = steps >= objective

                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Bottom
                    ) {
                        Text(
                            text = if (steps >= 1000) "${steps / 1000}k" else "$steps",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(4.dp))
                        Box(
                            modifier = Modifier
                                .width(22.dp)
                                .height(chartHeight * animatedRatio)
                                .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                                .background(
                                    when {
                                        isToday -> primary
                                        goalMet -> primary.copy(alpha = 0.7f)
                                        else -> secondary.copy(alpha = 0.5f)
                                    }
                                )
                        )

                        Spacer(Modifier.height(6.dp))

                        Text(
                            text = date.dayOfWeek.getDisplayName(TextStyle.SHORT, locale)
                                .replaceFirstChar { it.uppercase() }
                                .take(3),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                }
            }
        }
    }
}